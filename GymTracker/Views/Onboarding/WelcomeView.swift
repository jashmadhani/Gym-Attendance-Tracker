import SwiftUI

/// Shown on first launch when no users exist.
/// User enters their name, picks a color, and creates their profile.
struct WelcomeView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var name: String = ""
    @State private var selectedColor: String = User.colorPresets[0]

    var body: some View {
        VStack(spacing: 32) {
            Spacer()

            // Branding
            Image(systemName: "figure.strengthtraining.traditional")
                .font(.system(size: 64))
                .foregroundStyle(
                    LinearGradient(
                        colors: [.accentColor, Color(hex: "#8B5CF6")],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )

            Text("Welcome to GymTracker")
                .font(.largeTitle)
                .fontWeight(.bold)

            Text("Create your profile to get started")
                .font(.subheadline)
                .foregroundColor(.secondary)

            // Name field
            VStack(alignment: .leading, spacing: 8) {
                Text("Your Name")
                    .font(.headline)
                TextField("Enter your name", text: $name)
                    .textFieldStyle(.roundedBorder)
                    .font(.body)
            }
            .padding(.horizontal, 32)

            // Color picker
            VStack(alignment: .leading, spacing: 8) {
                Text("Pick a Color")
                    .font(.headline)
                    .padding(.horizontal, 32)

                LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 4), spacing: 12) {
                    ForEach(User.colorPresets, id: \.self) { hex in
                        Circle()
                            .fill(Color(hex: hex))
                            .frame(width: 44, height: 44)
                            .overlay(
                                Circle()
                                    .stroke(Color.primary, lineWidth: selectedColor == hex ? 3 : 0)
                            )
                            .overlay(
                                selectedColor == hex
                                    ? Image(systemName: "checkmark")
                                        .font(.caption)
                                        .fontWeight(.bold)
                                        .foregroundColor(.white)
                                    : nil
                            )
                            .onTapGesture {
                                selectedColor = hex
                            }
                    }
                }
                .padding(.horizontal, 32)
            }

            Spacer()

            // Get Started button
            Button {
                let user = vm.addUser(
                    name: name.trimmingCharacters(in: .whitespaces),
                    colorHex: selectedColor
                )
                vm.setActiveUser(user.id)
            } label: {
                Text("Get Started")
                    .font(.headline)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(
                        name.trimmingCharacters(in: .whitespaces).isEmpty
                            ? Color.gray
                            : Color.accentColor
                    )
                    .foregroundColor(.white)
                    .cornerRadius(12)
            }
            .disabled(name.trimmingCharacters(in: .whitespaces).isEmpty)
            .padding(.horizontal, 32)
            .padding(.bottom, 32)
        }
    }
}
