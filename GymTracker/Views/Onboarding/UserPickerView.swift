import SwiftUI

/// User selection screen shown when there are users but no active profile.
/// Displays a grid of user avatars for quick selection.
struct UserPickerView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var showAddUser = false

    var body: some View {
        VStack(spacing: 24) {
            Spacer()

            Image(systemName: "person.2.fill")
                .font(.system(size: 40))
                .foregroundColor(.accentColor)

            Text("Who's using GymTracker?")
                .font(.title2)
                .fontWeight(.bold)

            // User grid
            LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 2), spacing: 16) {
                ForEach(vm.appData.users) { user in
                    Button {
                        vm.setActiveUser(user.id)
                    } label: {
                        VStack(spacing: 8) {
                            Circle()
                                .fill(user.color)
                                .frame(width: 56, height: 56)
                                .overlay(
                                    Text(String(user.displayName.prefix(1)).uppercased())
                                        .font(.title2)
                                        .fontWeight(.bold)
                                        .foregroundColor(.white)
                                )

                            Text(user.displayName)
                                .font(.headline)
                                .foregroundColor(.primary)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 20)
                        .background(Color(.secondarySystemBackground))
                        .cornerRadius(16)
                    }
                }
            }
            .padding(.horizontal, 24)

            Spacer()

            Button {
                showAddUser = true
            } label: {
                Label("Add New User", systemImage: "plus.circle.fill")
                    .font(.headline)
            }
            .padding(.bottom, 32)
            .sheet(isPresented: $showAddUser) {
                AddUserSheet()
            }
        }
    }
}

/// Lightweight sheet for adding a new user (reused across the app).
struct AddUserSheet: View {
    @EnvironmentObject var vm: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var name: String = ""
    @State private var selectedColor: String = User.colorPresets[0]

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
            .navigationTitle("New User")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Add") {
                        vm.addUser(
                            name: name.trimmingCharacters(in: .whitespaces),
                            colorHex: selectedColor
                        )
                        dismiss()
                    }
                    .disabled(name.trimmingCharacters(in: .whitespaces).isEmpty)
                }
            }
        }
    }
}
