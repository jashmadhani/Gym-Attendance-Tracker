import SwiftUI
import UniformTypeIdentifiers

/// Settings screen v2: user/team management, session defaults, and data management.
struct SettingsView: View {
    @EnvironmentObject var vm: AppViewModel

    @State private var defaultSessions: String = "12"
    @State private var showResetConfirmation = false
    @State private var showFileImporter = false
    @State private var showFileExporter = false
    @State private var showRestoreError = false
    @State private var showRestoreSuccess = false

    var body: some View {
        NavigationStack {
            Form {
                // Active user account
                if let user = vm.activeUser {
                    Section("Account") {
                        HStack(spacing: 12) {
                            Circle()
                                .fill(user.color)
                                .frame(width: 32, height: 32)
                                .overlay(
                                    Text(String(user.displayName.prefix(1)).uppercased())
                                        .font(.caption)
                                        .fontWeight(.bold)
                                        .foregroundColor(.white)
                                )
                            VStack(alignment: .leading) {
                                Text(user.displayName)
                                    .font(.body)
                                    .fontWeight(.medium)
                                Text("Logged in")
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                        }

                        Button("Switch User") {
                            vm.logout()
                        }
                    }
                }

                // People management
                Section("People") {
                    NavigationLink("Manage Users") {
                        UserManagementView()
                    }
                    NavigationLink("Manage Teams") {
                        TeamManagementView()
                    }
                }

                // Session configuration
                Section("Sessions") {
                    HStack {
                        Text("Default per User")
                        Spacer()
                        TextField("12", text: $defaultSessions)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.trailing)
                            .frame(width: 60)
                            .onChange(of: defaultSessions) { newValue in
                                if let value = Int(newValue), value > 0, value <= 999 {
                                    vm.updateDefaultSessions(value)
                                }
                            }
                    }
                }

                // Data management
                Section("Data Management") {
                    ShareLink(
                        item: vm.dataFileURL,
                        preview: SharePreview("GymTracker Data", image: Image(systemName: "doc.text"))
                    ) {
                        Text("Export JSON")
                    }

                    Button("Restore from File") {
                        showFileImporter = true
                    }

                    Button("Reset All Data", role: .destructive) {
                        showResetConfirmation = true
                    }
                }

                // App info
                Section("App") {
                    HStack {
                        Text("Version")
                        Spacer()
                        Text("2.0.0")
                            .foregroundColor(.secondary)
                    }
                }
            }
            .navigationTitle("Settings")
            .onAppear {
                defaultSessions = "\(vm.appData.defaultSessionsPerUser)"
            }
            // Reset confirmation
            .confirmationDialog(
                "Reset All Data",
                isPresented: $showResetConfirmation,
                titleVisibility: .visible
            ) {
                Button("Reset Everything", role: .destructive) {
                    vm.resetAllData()
                    defaultSessions = "12"
                }
                Button("Cancel", role: .cancel) { }
            } message: {
                Text("This will permanently delete all users, teams, attendance records, protein logs, and bag records. This cannot be undone.")
            }

            // Restore error
            .alert("Restore Failed", isPresented: $showRestoreError) {
                Button("OK", role: .cancel) { }
            } message: {
                Text("Could not restore. The file may be invalid or corrupted.")
            }
            // Restore success
            .alert("Restore Successful", isPresented: $showRestoreSuccess) {
                Button("OK", role: .cancel) { }
            } message: {
                Text("All data has been restored from the selected file.")
            }
            // File importer
            .fileImporter(
                isPresented: $showFileImporter,
                allowedContentTypes: [UTType.json]
            ) { result in
                switch result {
                case .success(let url):
                    if vm.restoreFromFile(url: url) {
                        defaultSessions = "\(vm.appData.defaultSessionsPerUser)"
                        showRestoreSuccess = true
                    } else {
                        showRestoreError = true
                    }
                case .failure:
                    showRestoreError = true
                }
            }
        }
    }
}
