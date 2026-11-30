import SwiftUI
import Shared

@main
struct RadioStationsApp: App {

    init() {
        InitKoinIosKt.doInitKoinIos()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea()
        }
    }
}
