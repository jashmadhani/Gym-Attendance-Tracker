import SwiftUI

/// Form for creating or editing a team.
/// Requires team name, 2+ members, and a session pool size.
struct TeamFormView: View {
    @EnvironmentObject var vm: AppViewModel
    @Environment(\.dismiss) var dismiss

    let team: Team?

    @State private var name: String = ""
    @State private var selectedMemberIds: Set<UUID> = []
    @State private var totalSessions: String = "12"

    private var isEditing: Bool { team != nil }

    /// Users available to join this team (not already in a different team).
    private var availableUsers: [User] {
        vm.appData.users.filter { user in
            let otherTeams = vm.appData.teams.filter { $0.id != team?.id }
            return !otherTeams.contains { $0.memberUserIds.contains(user.id) }
        }
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Team Name") {
                    TextField("e.g. Me & Dad", text: $name)
                }

                Section("Members (select 2 or more)") {
                    ForEach(availableUsers) { user in
                        Button {
                            if selectedMemberIds.contains(user.id) {
                                selectedMemberIds.remove(user.id)
                            } else {
                                selectedMemberIds.insert(user.id)
                            }
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: selectedMemberIds.contains(user.id)
                                      ? "checkmark.circle.fill"
                                      : "circle")
                                    .foregroundColor(selectedMemberIds.contains(user.id) ? .gymGreen : .secondary)
                                    .font(.title3)

                                Circle()
                                    .fill(user.color)
                                    .frame(width: 24, height: 24)

                                Text(user.displayName)
                                    .font(.body)
                                    .foregroundColor(.primary)
                            }
                        }
                    }
                }

                Section("Shared Sessions") {
                    HStack {
                        Text("Total Sessions")
                        Spacer()
                        TextField("12", text: $totalSessions)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.trailing)
                            .frame(width: 60)
                    }
                }
            }
            .navigationTitle(isEditing ? "Edit Team" : "New Team")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        save()
                    }
                    .disabled(
                        name.trimmingCharacters(in: .whitespaces).isEmpty
                        || selectedMemberIds.count < 2
                    )
                }
            }
            .onAppear {
                if let team = team {
                    name = team.name
                    selectedMemberIds = Set(team.memberUserIds)
                    totalSessions = "\(team.totalSessions)"
                }
            }
        }
    }

    private func save() {
        let sessions = Int(totalSessions) ?? 12

        if let existing = team {
            var updated = existing
            updated.name = name.trimmingCharacters(in: .whitespaces)
            updated.memberUserIds = Array(selectedMemberIds)
            updated.totalSessions = max(1, sessions)
            vm.updateTeam(updated)
        } else {
            vm.createTeam(
                name: name.trimmingCharacters(in: .whitespaces),
                memberIds: Array(selectedMemberIds),
                totalSessions: max(1, sessions)
            )
        }
        dismiss()
    }
}
