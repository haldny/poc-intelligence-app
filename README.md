# Task Manager — KMP + Compose Multiplatform + Agentic AI

POC que demonstra uma única regra de negócio compartilhada (Kotlin Multiplatform) exposta
para **três entry points diferentes**: a UI (Compose Multiplatform), um agente nativo no
Android (Gemini via **AppFunctions**) e um agente nativo no iOS (Siri / Apple Intelligence
via **App Intents**).

A tese central: **o agente de IA não implementa uma segunda lógica de negócio — ele é só
mais um consumidor do mesmo `UseCase`.** A mesma tarefa criada pelo Gemini (Android) ou pela
Siri (iOS) aparece na UI, e vice-versa.

---

## Arquitetura

```mermaid
flowchart TB
    subgraph Shared["shared (commonMain) — sem dependência de IA"]
        subgraph domain["domain"]
            models["Task, TaskRepository"]
            usecase["usecase — Create/List/Complete/Delete/Search/SetCompleted"]
        end
        data["data — Room KMP + InMemory"]
        capability["capability — AgentCapability + impls"]
        di["di — Koin (annotations)"]
        ui["ui — App() + TaskViewModel"]
    end

    subgraph Android["androidApp"]
        taskFunctions["TaskFunctions (@AppFunction)"]
    end

    subgraph IOS["iosApp"]
        appIntents["App Intents (@AppIntent)"]
    end

    ui --> |"UI tradicional (CMP)"| capability
    taskFunctions --> |"AppFunction"| capability
    appIntents --> |"AppIntent"| capability

    capability --> usecase
    usecase --> models
    data --> models

    Gemini["Gemini"] --> taskFunctions
    Siri["Siri / Apple Intelligence"] --> appIntents
```

### O ponto central

Três entradas convergem para o **mesmo `UseCase` → `TaskRepository` → SQLite (Room)**:

| Entry point    | Camada de entrada                     | Agente                    |
|----------------|---------------------------------------|---------------------------|
| UI tradicional | `App()` + `TaskViewModel` (CMP)       | —                         |
| Android        | `TaskFunctions` (`@AppFunction`)      | Gemini                    |
| iOS            | `CreateTaskIntent` etc. (`AppIntent`) | Siri / Apple Intelligence |

Não há lógica de negócio duplicada em nenhum dos três caminhos.

### Estrutura de módulos (nova estrutura KMP oficial, obrigatória com AGP 9)

```
poc-intelligence-app/
├── shared/          # biblioteca KMP (commonMain + androidMain + iosMain + desktopMain)
├── androidApp/      # app Android (Compose + AppFunctions)
├── iosApp/          # projeto Xcode (SwiftUI + App Intents)
└── desktopApp/      # app Desktop (JVM) — janela Compose, para teste rápido
```

O `shared` **não tem nenhuma dependência de IA** — só domínio, use cases, capabilities,
repositório e UI. Cada plataforma decide *como* expor as capabilities para o agente nativo.

O `desktopApp` é um app JVM de janela única que renderiza o mesmo `App()` compartilhado,
usando `platformModule()` com repositório em memória (sem persistência) — serve para testar
a UI rapidamente sem emulador.

### Camada `capability`

O conceito de "Agent Capability" como novo entry point da aplicação:

```kotlin
interface AgentCapability

interface CreateTaskCapability : AgentCapability {
    suspend fun execute(title: String): Task
}

interface ListTasksCapability : AgentCapability {
    suspend fun execute(): List<Task>
    fun observe(): Flow<List<Task>>     // reativo — alimenta a UI
}

interface CompleteTaskCapability : AgentCapability {   // one-way (agentes)
    suspend fun execute(taskId: String): Task
}

interface SetTaskCompletedCapability : AgentCapability { // toggle (UI)
    suspend fun execute(taskId: String, completed: Boolean): Task
}

interface DeleteTaskCapability : AgentCapability {
    suspend fun execute(taskId: String)
}

interface SearchTasksCapability : AgentCapability {
    suspend fun execute(query: String): List<Task>
}
```

`Capability → UseCase → Repository`. Nota: há duas capabilities de "completar" — a
`CompleteTaskCapability` (ação unidirecional, natural para agentes) e a
`SetTaskCompletedCapability` (toggle, para a UI desmarcar).

### Camada de UI (reativa)

A tela usa o padrão **ViewModel + UIState + effects**:

- `TaskViewModel` expõe `StateFlow<TaskUiState>` (tasks, busca, refreshing) e um
  `Flow<TaskEffect>` (snack bars).
- A lista vem de `ListTasksCapability.observe()` — um `Flow` do Room. Qualquer escrita no
  banco (pela UI, pelo `adb` ou pela Siri) **re emite a lista e a tela atualiza na hora**.
- `PullToRefreshBox` para refresh manual; `collectAsStateWithLifecycle` para respeitar o
  ciclo de vida.

### Injeção de dependências (Koin Annotations)

O grafo é montado por **Koin Annotations** (processado via KSP), substituindo o antigo
`AppContainer` manual:

```kotlin
@Single
class CreateTaskUseCase(private val repository: TaskRepository) { ... }

@Single(binds = [CreateTaskCapability::class])
class CreateTaskCapabilityImpl(private val createTask: CreateTaskUseCase) :
    CreateTaskCapability { ... }

@KoinViewModel
class TaskViewModel(
    private val listTasks: ListTasksCapability,
    private val searchTasks: SearchTasksCapability,
    // ...
) : ViewModel()

@Module
@ComponentScan("com.poc.taskmanager")
class AppModule

@KoinApplication(modules = [AppModule::class])
class KoinApp
```

- As **capabilities** e **use cases** são declarados com `@Single` (e `@Single(binds=...)` para
  ligar a interface à implementação).
- O `TaskViewModel` usa `@KoinViewModel` e recebe as capabilities pelo construtor.
- O `@Module @ComponentScan("com.poc.taskmanager")` escaneia o pacote e o
  `@KoinApplication` gera `KoinApp().startKoin { ... }`.
- **Persistência por plataforma** via `expect fun platformModule()`: Android/iOS fornecem
  `RoomTaskRepository` (com `buildDatabase()`), o desktop fornece `InMemoryTaskRepository`.
- No iOS, a `TaskManagerBridge` e a UI resolvem as capabilities do **mesmo grafo Koin**
  (chamando `ensureKoin()`), evitando leituras desatualizadas entre o App Intent e a tela.

---

## Tecnologias e versões

| Tecnologia                      | Versão             | Observação                             |
|---------------------------------|--------------------|----------------------------------------|
| Kotlin Multiplatform            | `2.3.21`           | travado pela versão do KSP             |
| KSP                             | `2.3.11`           | KSP fixa o Kotlin na linha 2.3.x       |
| AGP                             | `9.2.1`            | exige a nova estrutura de módulos      |
| Gradle                          | `9.6.0`            | —                                      |
| Compose Multiplatform           | plugin `1.10.3`    | acessores `compose.*` estão deprecados |
| Compose (foundation/runtime/ui) | `1.11.1`           | coordenadas `org.jetbrains.compose.*`  |
| Compose Material 3              | `1.9.0`            | —                                      |
| Lifecycle (KMP)                 | `2.10.0`           | `org.jetbrains.androidx.lifecycle`     |
| Room (KMP)                      | `2.8.4`            | + `sqlite-bundled 2.5.0`               |
| Koin (core / annotations)       | `4.1.1` / `2.3.1`  | `koin-ksp-compiler 2.3.1` (rota KSP)   |
| AppFunctions                    | `1.0.0-alpha10`    | ver decisão abaixo                     |
| kotlinx-coroutines              | `1.11.0`           | + `kotlinx-coroutines-swing` (desktop) |
| compileSdk / targetSdk / minSdk | `37` / `37` / `36` | AppFunctions exige API 36+             |

---

## Decisões técnicas (e por quê)

1. **Kotlin travado em 2.3.x** — o KSP mais recente (`2.3.11`) não acompanha o Kotlin 2.4.
   Manter o alinhamento KSP↔Kotlin evita quebra de build.

2. **Room 2.8.x (estável) em vez de Room 3.0 (alpha)** — reduz risco no POC. A troca é
   pontual (`androidx.room` → `androidx.room3`) se decidir migrar depois.

3. **`Dispatchers.Default` no Room, não `Dispatchers.IO`** — `Dispatchers.IO` é `internal`
   no alvo Kotlin/Native (iOS), então não compila em `commonMain`. `Default` é multiplataforma.

4. **Somente `iosArm64` + `iosSimulatorArm64`** — as libs modernas (Compose/AndroidX KMP) não
   publicam mais a variante `iosX64` (simulador, Intel).

5. **AppFunctions `alpha10`** — a API mais limpa (`suspend fun` sem `AppFunctionContext` e sem
   `runBlocking`). O artefato `appfunctions-service` foi **removido** na alpha10.

6. **Ponte Swift↔Kotlin manual (completion handlers)** em vez de SKIE — sem plugin/build-step
   extra; `suspend` vira callback no Swift. O `Boolean` do Kotlin vira `KotlinBoolean`
   (usar `.boolValue`).

7. **Complete/Delete por nome no iOS** — os App Intents de completar/excluir recebem o
   **título** da tarefa (parâmetro `String`), e a bridge Kotlin resolve título→id antes de
   chamar a capability. Motivo: parâmetros de `AppEntity` (seletor de tarefas) **não aparecem
   na galeria do Shortcuts**; `String` aparece sempre. Trade-off aceito: perde-se a resolução
   por entidade da Siri, mas os 5 atalhos ficam listados.

8. **UI reativa (Flow) em vez de polling** — `observeTasks(): Flow<List<Task>>` do Room
   alimenta o `StateFlow` da tela. É o que faz mudanças feitas via `adb`/Siri refletirem
   instantaneamente, sem recarregar manualmente.

9. **Koin Annotations via KSP (não o Compiler Plugin)** — o `koin-ksp-compiler:2.3.1` com
   `@Single`/`@KoinViewModel`/`@Module @ComponentScan` é o caminho estável e documentado. O
   Koin Compiler Plugin (`io.insert-koin.compiler.plugin`) é o sucessor, mas exige Kotlin
   2.3.20+ e teve divergência de API/versão nesta stack — a rota KSP evita isso.

10. **Sem `Context` em campo estático** — o `Context` é fornecido ao Koin pelo
    `androidContext(this@Application)` no `startKoin`, não por campo estático
    (evita `StaticFieldLeak` do lint).

11. **Info.plist explícito + scheme no xcodegen** — o Compose Multiplatform exige a chave
    `CADisableMinimumFrameDurationOnPhone = true` no Info.plist (senão crasha no launch), e o
    xcodegen precisa do bloco `schemes:` para o Xcode habilitar o botão de Play. O framework
    Kotlin/Native também precisa de `binaryOption("bundleId", ...)` explícito.

---

## Screenshots (testes de snapshot)

Os testes de UI do desktop (`:shared:desktopTest`) geram goldens versionados que mostram o
estado real da tela. As imagens abaixo são esses goldens (regravados com
`SNAPSHOT_RECORD=true`):

| Estado | Screenshot |
|--------|-----------|
| Vazio (sem tarefas) | ![app-empty-state](shared/src/desktopTest/resources/snapshots/app-empty-state-small.png) |
| Lista preenchida | ![app-populated-list](shared/src/desktopTest/resources/snapshots/app-populated-list-small.png) |

---

## Como rodar e testar

### Pré-requisitos

- JDK 21, Android SDK (plataforma `android-37`), Xcode 26+, `xcodegen`.

### Build

```bash
# Android (APK debug)
./gradlew :androidApp:assembleDebug

# Testes da lógica compartilhada (domínio + use cases + capabilities)
./gradlew :shared:testAndroidHostTest

# Testes de UI (Compose Multiplatform) — rodam no target JVM desktop, sem emulador
./gradlew :shared:desktopTest

# Testes de snapshot (golden) — compara a UI renderizada contra PNGs versionados
./gradlew :shared:desktopTest                 # compara (falha se mudou)
SNAPSHOT_RECORD=true ./gradlew :shared:desktopTest   # regrava os goldens

# iOS (gera o .xcodeproj e compila para o simulador)
cd iosApp
xcodegen generate
xcodebuild -project iosApp.xcodeproj -target iosApp \
  -sdk iphonesimulator -configuration Debug \
  ONLY_ACTIVE_ARCH=YES ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build
```

### Rodar o app (abrir a UI)

#### Desktop (JVM) — mais rápido, sem emulador

```bash
./gradlew :desktopApp:run
```

Abre uma janela nativa com a mesma UI `App()` (dados em memória, sem persistência).

#### Android (emulador)

```bash
$ANDROID_HOME/emulator/emulator -avd Pixel_9_Pro &
./gradlew :androidApp:installDebug
adb shell am start -n com.poc.taskmanager/.MainActivity
```

#### iOS (simulador)

```bash
xcrun simctl list devices available          # descobre o nome do simulador
xcrun simctl boot "iPhone 17"                # ajuste o nome
open -a Simulator

cd iosApp
xcodegen generate
xcodebuild -project iosApp.xcodeproj -target iosApp \
  -sdk iphonesimulator -configuration Debug \
  ONLY_ACTIVE_ARCH=YES ARCHS=arm64 CODE_SIGNING_ALLOWED=NO build
xcrun simctl install booted build/Debug-iphonesimulator/TaskManager.app
xcrun simctl launch booted com.poc.taskmanager.ios
```

> Em ambos, a UI consome o mesmo `Room`/grafo Koin — o que você fizer na tela é visível
> pelos agentes, e vice-versa (a lista é reativa: atualiza sozinha).

### Android — AppFunctions via `adb`

```bash
# Instalar
./gradlew :androidApp:installDebug

# Conferir que as 5 funções foram indexadas
adb shell cmd app_function list-app-functions | grep -A 20 com.poc.taskmanager

# Criar tarefa
adb shell "cmd app_function execute-app-function --package com.poc.taskmanager --function com.poc.taskmanager.appfunctions.TaskFunctions#createTask --parameters '{\"title\":\"Estudar AppFunctions\"}'"

# Listar
adb shell "cmd app_function execute-app-function --package com.poc.taskmanager --function com.poc.taskmanager.appfunctions.TaskFunctions#listTasks --parameters '{}'"

# Buscar
adb shell "cmd app_function execute-app-function --package com.poc.taskmanager --function com.poc.taskmanager.appfunctions.TaskFunctions#searchTasks --parameters '{\"query\":\"estudar\"}'"

# Completar (troque <ID> pelo id retornado no listTasks)
adb shell "cmd app_function execute-app-function --package com.poc.taskmanager --function com.poc.taskmanager.appfunctions.TaskFunctions#completeTask --parameters '{\"taskId\":\"<ID>\"}'"

# Deletar (troque <ID>)
adb shell "cmd app_function execute-app-function --package com.poc.taskmanager --function com.poc.taskmanager.appfunctions.TaskFunctions#deleteTask --parameters '{\"taskId\":\"<ID>\"}'"
```

> O `adb` fala direto com o mesmo `AppFunctionService` que o Gemini usaria — é o teste
> end-to-end determinístico (a integração Gemini→AppFunctions está em private preview).
> Com a UI aberta, uma tarefa criada por aqui **aparece na tela na hora** (lista reativa).

### iOS — App Intents

```bash
open iosApp/iosApp.xcodeproj
```

Rode o app no simulador e teste via **Atalhos (Shortcuts)**: as intents
`Create Task`, `List Tasks`, `Complete Task`, `Delete Task` e `Search Tasks` aparecem
registradas. `Complete`/`Delete` pedem o **nome** da tarefa (não o ID).

### Prova do conceito

Crie uma tarefa pelo `adb` (agente Android) com a UI aberta — ela aparece na lista sem
recarregar. Crie uma pelo Shortcuts (agente iOS) e volte ao app — a lista reflete. Os três
entry points batem no mesmo `UseCase` e no mesmo banco.

---

## Gotchas conhecidos (AppIntents iOS)

- **`perform()` precisa declarar as capacidades de retorno** — se retorna `.result(dialog:)`,
  a assinatura deve ser `-> some IntentResult & ProvidesDialog`, senão crasha em runtime com
  "perform() returned types not declared in method signature".
- **Atalhos com parâmetro `AppEntity` não aparecem na galeria do Shortcuts** — por isso os
  intents de complete/delete usam `String` (nome).
- **`CADisableMinimumFrameDurationOnPhone = true`** é obrigatório no Info.plist (senão o
  Compose Multiplatform aborta no launch).
