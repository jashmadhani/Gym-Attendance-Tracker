import SwiftUI

/// Settings sub-screen: list all teams and solo users.
struct TeamManagementView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var showCreateTeam = false
    @State private var editingTeam: Team? = nil

    var body: some View {
        List {
            if vm.appData.teams.isEmpty {
                Section {
                    VStack(spacing: 8) {
                        Text("No teams yet")
                            .font(.headline)
                            .foregroundColor(.secondary)
                        Text("Create a team to share sessions between users")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                }
            }

            // Teams
            ForEach(vm.appData.teams) { team in
                Button {
                    editingTeam = team
                } label: {
                    VStack(alignment: .leading, spacing: 6) {
                        HStack {
                            Text(team.name)
                                .font(.body)
                                .fontWeight(.medium)
                                .foregroundColor(.primary)
                            Spacer()
                            Text("\(team.totalSessions) sessions")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }

                        let memberNames = team.memberUserIds.compactMap { id in
                            vm.appData.users.first { $0.id == id }?.displayName
                        }.joined(separator: ", ")

                        Text(memberNames)
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                }
            }
            .onDelete(perform: deleteTeams)

            // Solo users section
            let soloUsers = vm.appData.users.filter { user in
                !vm.appData.teams.contains { $0.memberUserIds.contains(user.id) }
            }
            if !soloUsers.isEmpty {
                Section("Individual Users") {
                    ForEach(soloUsers) { user in
                        HStack(spacing: 10) {
                            Circle()
                                .fill(user.color)
                                .frame(width: 24, height: 24)
                            Text(user.displayName)
                                .font(.body)
                            Spacer()
                            Text("\(vm.appData.defaultSessionsPerUser) sessions")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
        }
        .navigationTitle("Teams")
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Button {
                    showCreateTeam = true
                } label: {
                    Image(systemName: "plus")
                }
                .disabled(vm.appData.users.count < 2)
            }
        }
        .sheet(isPresented: $showCreateTeam) {
            TeamFormView(team: nil)
        }
        .sheet(item: $editingTeam) { team in
            TeamFormView(team: team)
        }
    }

    private func deleteTeams(at offsets: IndexSet) {
        let teams = vm.appData.teams
        for index in offsets {
            vm.deleteTeam(id: teams[index].id)
        }
    }
}
