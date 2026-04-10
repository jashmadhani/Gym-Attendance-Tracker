import SwiftUI

/// Root view with routing logic:
/// 1. No users → WelcomeView (create first profile)
/// 2. No active user → UserPickerView (select who you are)
/// 3. Active user → main TabView
struct ContentView: View {
    @StateObject private var vm = AppViewModel()

    var body: some View {
        Group {
            if vm.appData.users.isEmpty {
                WelcomeView()
            } else if vm.appData.activeUserId == nil {
                UserPickerView()
            } else {
                mainTabView
            }
        }
        .environmentObject(vm)
        .alert("Data Load Error", isPresented: $vm.loadError) {
            Button("OK", role: .cancel) { }
        } message: {
            Text("Could not read saved data. A fresh session has been started.")
        }
    }

    private var mainTabView: some View {
        TabView {
            DashboardView()
                .tabItem { Label("Dashboard", systemImage: "house.fill") }

            CalendarView()
                .tabItem { Label("Calendar", systemImage: "calendar") }

            ProteinBagListView()
                .tabItem { Label("Protein", systemImage: "flame.fill") }

            SettingsView()
                .tabItem { Label("Settings", systemImage: "gearshape.fill") }
        }
    }
}
