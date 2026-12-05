import AppIntents
import Shared

struct ListTasksIntent: AppIntent {
    static var title: LocalizedStringResource = "List Tasks"
    static var description = IntentDescription("Lists all tasks in Task Manager.")

    func perform() async throws -> some IntentResult & ProvidesDialog {
        let titles: [String] = try await withCheckedThrowingContinuation { continuation in
            TaskManagerBridge.shared.listTaskTitles { titles in
                continuation.resume(returning: titles)
            }
        }
        let dialog: String = titles.isEmpty
            ? "You have no tasks yet."
            : titles.joined(separator: ", ")
        return .result(dialog: IntentDialog(stringLiteral: dialog))
    }
}
