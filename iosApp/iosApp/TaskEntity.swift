import AppIntents
import Shared

struct TaskEntity: AppEntity {
    static var typeDisplayRepresentation: TypeDisplayRepresentation =
        TypeDisplayRepresentation(name: "Task")
    static var defaultQuery = TaskQuery()

    var id: String
    var title: String

    var displayRepresentation: DisplayRepresentation {
        DisplayRepresentation(title: "\(title)")
    }

    init(id: String, title: String) {
        self.id = id
        self.title = title
    }
}

struct TaskQuery: EntityQuery {
    func entities(for identifiers: [String]) async throws -> [TaskEntity] {
        var result: [TaskEntity] = []
        for id in identifiers {
            if let summary = try await fetchTask(id: id) {
                result.append(TaskEntity(id: summary.id, title: summary.title))
            }
        }
        return result
    }

    func suggestedEntities() async throws -> [TaskEntity] {
        try await fetchTasks().map { TaskEntity(id: $0.id, title: $0.title) }
    }

    private func fetchTasks() async throws -> [TaskSummary] {
        try await withCheckedThrowingContinuation { continuation in
            TaskManagerBridge.shared.listTasks { summaries in
                continuation.resume(returning: summaries)
            }
        }
    }

    private func fetchTask(id: String) async throws -> TaskSummary? {
        try await withCheckedThrowingContinuation { continuation in
            TaskManagerBridge.shared.taskById(id: id) { summary in
                continuation.resume(returning: summary)
            }
        }
    }
}
