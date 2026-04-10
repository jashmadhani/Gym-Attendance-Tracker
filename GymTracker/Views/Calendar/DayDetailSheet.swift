import SwiftUI

/// Day detail sheet v2: checkmark buttons instead of toggle switches.
/// Shows only the active user's attendance and protein status.
/// Single tap = logged, tap again = unlogged.
struct DayDetailSheet: View {
    let date: CalendarDate
    @EnvironmentObject var vm: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 20) {
                // Date heading
                Text(fullDateString(date))
                    .font(.title3)
                    .fontWeight(.semibold)
                    .padding(.top)

                if let user = vm.activeUser {
                    let gymAttended = vm.isAttending(userId: user.id, on: date)
                    let proteinConsumed = vm.isProteinConsumed(userId: user.id, on: date)

                    // Attendance section
                    VStack(alignment: .leading, spacing: 8) {
                        Text("ATTENDANCE")
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.secondary)

                        Button {
                            vm.toggleAttendance(userId: user.id, on: date)
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: gymAttended ? "checkmark.circle.fill" : "circle")
                                    .font(.title2)
                                    .frame(width: 28, height: 28)
                                    .foregroundColor(gymAttended ? .gymGreen : .secondary)

                                Text("Went to Gym")
                                    .font(.body)
                                    .foregroundColor(.primary)

                                Spacer()
                            }
                            .padding(.vertical, 14)
                            .padding(.horizontal, 16)
                            .background(
                                gymAttended
                                    ? Color.gymGreen.opacity(0.1)
                                    : Color(.tertiarySystemBackground)
                            )
                            .cornerRadius(10)
                        }
                    }

                    // Protein section
                    VStack(alignment: .leading, spacing: 8) {
                        Text("PROTEIN")
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.secondary)

                        Button {
                            vm.toggleProtein(userId: user.id, on: date)
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: proteinConsumed ? "checkmark.circle.fill" : "circle")
                                    .font(.title2)
                                    .frame(width: 28, height: 28)
                                    .foregroundColor(proteinConsumed ? .gymOrange : .secondary)

                                Text("Had Protein")
                                    .font(.body)
                                    .foregroundColor(.primary)

                                Spacer()
                            }
                            .padding(.vertical, 14)
                            .padding(.horizontal, 16)
                            .background(
                                proteinConsumed
                                    ? Color.gymOrange.opacity(0.1)
                                    : Color(.tertiarySystemBackground)
                            )
                            .cornerRadius(10)
                        }
                    }
                }

                Spacer()
            }
            .padding(.horizontal)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Done") { dismiss() }
                }
            }
        }
        .presentationDetents([.medium])
    }
}
