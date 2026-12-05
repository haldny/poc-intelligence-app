import AppIntents

struct TaskManagerShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: CreateTaskIntent(),
            phrases: [
                "Create a task in \(.applicationName)",
                "Add a task to \(.applicationName)"
            ],
            shortTitle: "Create Task",
            systemImageName: "plus.circle"
        )
        AppShortcut(
            intent: ListTasksIntent(),
            phrases: [
                "List my tasks in \(.applicationName)"
            ],
            shortTitle: "List Tasks",
            systemImageName: "list.bullet"
        )
        AppShortcut(
            intent: CompleteTaskIntent(),
            phrases: [
                "Complete a task in \(.applicationName)"
            ],
            shortTitle: "Complete Task",
            systemImageName: "checkmark.circle"
        )
        AppShortcut(
            intent: DeleteTaskIntent(),
            phrases: [
                "Delete a task in \(.applicationName)"
            ],
            shortTitle: "Delete Task",
            systemImageName: "trash"
        )
        AppShortcut(
            intent: SearchTasksIntent(),
            phrases: [
                "Search my tasks in \(.applicationName)"
            ],
            shortTitle: "Search Tasks",
            systemImageName: "magnifyingglass"
        )
    }
}
