import AppIntents
import Shared

struct DeleteTaskIntent: AppIntent {
    static var title: LocalizedStringResource = "Delete Task"
    static var description = IntentDescription("Deletes a task from Task Manager.")

    @Parameter(title: "Task Name")
    var taskName: String

    func perform() async throws -> some IntentResult & ProvidesDialog {
        let ok: Bool = await withCheckedContinuation { continuation in
            TaskManagerBridge.shared.deleteTaskByName(title: taskName) { success in
                continuation.resume(returning: success.boolValue)
            }
        }
        if !ok {
            throw NSError(
                domain: "TaskManager",
                code: 3,
                userInfo: [NSLocalizedDescriptionKey: "Task not found"]
            )
        }
        return .result(dialog: IntentDialog(stringLiteral: "Deleted \"\(taskName)\"."))
    }
}
