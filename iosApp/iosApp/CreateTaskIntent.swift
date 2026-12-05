import AppIntents
import Shared

struct CreateTaskIntent: AppIntent {
    static var title: LocalizedStringResource = "Create Task"
    static var description = IntentDescription("Creates a new task in Task Manager.")

    @Parameter(title: "Title")
    var title: String

    func perform() async throws -> some IntentResult & ProvidesDialog {
        try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
            TaskManagerBridge.shared.createTask(title: title) { success in
                if success.boolValue {
                    continuation.resume()
                } else {
                    continuation.resume(
                        throwing: NSError(
                            domain: "TaskManager",
                            code: 1,
                            userInfo: [NSLocalizedDescriptionKey: "Failed to create task"]
                        )
                    )
                }
            }
        }
        return .result(dialog: IntentDialog(stringLiteral: "Task \"\(title)\" created."))
    }
}
