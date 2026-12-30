import BackgroundTasks
import Shared
import SwiftUI

@main
struct PeshehodIOSApp: App {
    init() {
        BGTaskScheduler.shared.register(forTaskWithIdentifier: "kmp_master_dispatcher_task", using: .main) { task in
            MainViewControllerKt.handleBackgroundTask(task: task)
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea()
        }
    }
}
