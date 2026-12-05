import AppIntents
import Shared

struct CompleteTaskIntent: AppIntent {
    static var title: LocalizedStringResource = "Complete Task"
    static var description = IntentDescription("Marks a task as completed in Task Manager.")

    @Parameter(title: "Task Name")
    var taskName: String

    func perform() async throws -> some IntentResult & ProvidesDialog {
        let ok: Bool = await withCheckedContinuation { continuation in
            TaskManagerBridge.shared.completeTaskByName(title: taskName) { success in
                continuation.resume(returning: success.boolValue)
            }
        }
        if !ok {
            throw NSError(
                domain: "TaskManager",
                code: 2,
                userInfo: [NSLocalizedDescriptionKey: "Task not found"]
            )
        }
        return .result(dialog: IntentDialog(stringLiteral: "Completed \"\(taskName)\"."))
    }
}
