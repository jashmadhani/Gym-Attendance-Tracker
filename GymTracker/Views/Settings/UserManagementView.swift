import SwiftUI

/// Settings sub-screen: list all users with add, edit, and swipe-to-delete.
struct UserManagementView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var showAddUser = false
    @State private var editingUser: User? = nil

    var body: some View {
        List {
            ForEach(vm.appData.users) { user in
                Button {
                    editingUser = user
                } label: {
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

                        Text(user.displayName)
                            .font(.body)
                            .foregroundColor(.primary)

                        Spacer()

                        if user.id == vm.appData.activeUserId {
                            Text("Active")
                                .font(.caption2)
                                .fontWeight(.bold)
                                .padding(.horizontal, 6)
                                .padding(.vertical, 2)
                                .background(Color.gymGreen.opacity(0.2))
                                .foregroundColor(.gymGreen)
                                .cornerRadius(4)
                        }

                        Image(systemName: "chevron.right")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
            }
            .onDelete(perform: deleteUsers)
        }
        .navigationTitle("Manage Users")
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Button {
                    showAddUser = true
                } label: {
                    Image(systemName: "plus")
                }
            }
        }
        .sheet(isPresented: $showAddUser) {
            AddUserSheet()
        }
        .sheet(item: $editingUser) { user in
            EditUserSheet(user: user)
        }
    }

    private func deleteUsers(at offsets: IndexSet) {
        let users = vm.appData.users
        for index in offsets {
            vm.deleteUser(id: users[index].id)
        }
    }
}

/// Sheet for editing an existing user's name and color.
struct EditUserSheet: View {
    @EnvironmentObject var vm: AppViewModel
    @Environment(\.dismiss) var dismiss
    let user: User
    @State private var name: String = ""
    @State private var selectedColor: String = ""

    var body: some View {
        NavigationStack {
            Form {
                Section("Name") {
                    TextField("Enter name", text: $name)
                }
                Section("Color") {
                    LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 4), spacing: 12) {
                        ForEach(User.colorPresets, id: \.self) { hex in
                            Circle()
                                .fill(Color(hex: hex))
                                .frame(width: 40, height: 40)
                                .overlay(
                                    Circle()
                                        .stroke(Color.primary, lineWidth: selectedColor == hex ? 3 : 0)
                                )
                                .overlay(
                                    selectedColor == hex
                                        ? Image(systemName: "checkmark")
                                            .font(.caption2)
                                            .fontWeight(.bold)
                                            .foregroundColor(.white)
                                        : nil
                                )
                                .onTapGesture {
                                    selectedColor = hex
                                }
                        }
                    }
                    .padding(.vertical, 4)
                }
            }
            .navigationTitle("Edit User")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        var updated = user
                        updated.displayName = name.trimmingCharacters(in: .whitespaces)
                        updated.colorHex = selectedColor
                        vm.updateUser(updated)
                        dismiss()
                    }
                    .disabled(name.trimmingCharacters(in: .whitespaces).isEmpty)
                }
            }
            .onAppear {
                name = user.displayName
                selectedColor = user.colorHex
            }
        }
    }
}
