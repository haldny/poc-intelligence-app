import AppIntents
import Shared

struct SearchTasksIntent: AppIntent {
    static var title: LocalizedStringResource = "Search Tasks"
    static var description = IntentDescription("Searches tasks by title in Task Manager.")

    @Parameter(title: "Query")
    var query: String

    func perform() async throws -> some IntentResult & ProvidesDialog {
        let titles: [String] = await withCheckedContinuation { continuation in
            TaskManagerBridge.shared.searchTaskTitles(query: query) { titles in
                continuation.resume(returning: titles)
            }
        }
        let dialog = titles.isEmpty ? "No tasks match \"\(query)\"." : titles.joined(separator: ", ")
        return .result(dialog: IntentDialog(stringLiteral: dialog))
    }
}
