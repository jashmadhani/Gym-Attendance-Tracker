import SwiftUI

/// Dashboard v2: shows active user's data with quick-tap logging buttons.
/// No more "Log Today" → sheet → toggle flow. One tap = logged.
struct DashboardView: View {
    @EnvironmentObject var vm: AppViewModel

    var body: some View {
        NavigationStack {
            if let user = vm.activeUser {
                ScrollView {
                    VStack(spacing: 16) {
                        quickLogCard(user: user)
                        planSummaryCard(user: user)
                        activeBagCard
                        recentActivityStrip(user: user)
                    }
                    .padding()
                }
                .navigationTitle("Dashboard")
                .toolbar {
                    ToolbarItem(placement: .navigationBarLeading) {
                        Button {
                            vm.logout()
                        } label: {
                            HStack(spacing: 6) {
                                Circle()
                                    .fill(user.color)
                                    .frame(width: 24, height: 24)
                                    .overlay(
                                        Text(String(user.displayName.prefix(1)).uppercased())
                                            .font(.caption2)
                                            .fontWeight(.bold)
                                            .foregroundColor(.white)
                                    )
                                Text(user.displayName)
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                            }
                        }
                    }
                }
            }
        }
    }

    // MARK: - Quick Log Card (single-tap gym + protein for today)

    private func quickLogCard(user: User) -> some View {
        let today = CalendarDate.today()
        let gymAttended = vm.isAttending(userId: user.id, on: today)
        let proteinConsumed = vm.isProteinConsumed(userId: user.id, on: today)

        return VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Today")
                    .font(.headline)
                Spacer()
                Text(fullDateString(today))
                    .font(.caption)
                    .foregroundColor(.secondary)
            }

            HStack(spacing: 12) {
                // Gym button
                Button {
                    vm.toggleAttendance(userId: user.id, on: today)
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: gymAttended ? "checkmark.circle.fill" : "circle")
                            .font(.title2)
                            .frame(width: 28, height: 28)
                            .foregroundColor(gymAttended ? .white : .gymGreen)
                        Text("Gym")
                            .font(.headline)
                            .foregroundColor(gymAttended ? .white : .primary)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 18)
                    .background(gymAttended ? Color.gymGreen : Color(.tertiarySystemBackground))
                    .cornerRadius(12)
                }

                // Protein button
                Button {
                    vm.toggleProtein(userId: user.id, on: today)
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: proteinConsumed ? "checkmark.circle.fill" : "circle")
                            .font(.title2)
                            .frame(width: 28, height: 28)
                            .foregroundColor(proteinConsumed ? .white : .gymOrange)
                        Text("Protein")
                            .font(.headline)
                            .foregroundColor(proteinConsumed ? .white : .primary)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 18)
                    .background(proteinConsumed ? Color.gymOrange : Color(.tertiarySystemBackground))
                    .cornerRadius(12)
                }
            }
        }
        .card()
    }

    // MARK: - Plan Summary Card

    private func planSummaryCard(user: User) -> some View {
        let used = vm.totalUsedForDisplay(userId: user.id)
        let total = vm.sessionsLimit(for: user.id)
        let remaining = vm.sessionsRemaining(for: user.id)
        let overflow = vm.isOverflow(for: user.id)
        let userTeam = vm.team(for: user.id)

        return VStack(alignment: .leading, spacing: 12) {
            HStack {
                if let team = userTeam {
                    Text("Team: \(team.name)")
                        .font(.headline)
                } else {
                    Text("Individual Plan")
                        .font(.headline)
                }
                Spacer()
                Text("\(total) sessions")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }

            HStack {
                Text("\(used)/\(total) used")
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(overflow ? .gymRed : .primary)
                Spacer()
                Text("\(remaining) remaining")
                    .font(.subheadline)
                    .foregroundColor(progressColor(remaining: remaining, total: total))
            }

            // Progress bar
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 6)
                        .fill(Color(.systemGray5))
                        .frame(height: 12)

                    RoundedRectangle(cornerRadius: 6)
                        .fill(progressColor(remaining: remaining, total: total))
                        .frame(
                            width: total > 0
                                ? geo.size.width * min(CGFloat(used) / CGFloat(total), 1.0)
                                : 0,
                            height: 12
                        )
                }
            }
            .frame(height: 12)

            // Team member breakdown
            if let team = userTeam {
                Divider()
                ForEach(team.memberUserIds, id: \.self) { memberId in
                    if let member = vm.appData.users.first(where: { $0.id == memberId }) {
                        HStack(spacing: 6) {
                            Circle()
                                .fill(member.color)
                                .frame(width: 8, height: 8)
                            Text("\(member.displayName): \(vm.sessionsUsed(for: memberId)) used")
                                .font(.subheadline)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
        }
        .card()
    }

    // MARK: - Active Bag Card

    private var activeBagCard: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Current Protein Bag")
                .font(.headline)

            if let bag = vm.activeBag {
                Text(bag.label.isEmpty ? "Unnamed Bag" : bag.label)
                    .font(.body)

                let elapsed = daysBetween(bag.startDate, CalendarDate.today())
                Text("Started: \(shortDateString(bag.startDate)) · Day \(elapsed)")
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            } else {
                Text("No active protein bag")
                    .font(.subheadline)
                    .foregroundColor(.secondary)

                Text("Add one from the Protein tab")
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .card()
    }

    // MARK: - Recent 7 Days Strip

    private func recentActivityStrip(user: User) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Last 7 Days")
                .font(.headline)

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(recentDays, id: \.self) { date in
                        let attended = vm.isAttending(userId: user.id, on: date)
                        let protein = vm.isProteinConsumed(userId: user.id, on: date)

                        VStack(spacing: 4) {
                            Text(dayAbbreviation(date))
                                .font(.caption2)
                                .foregroundColor(.secondary)

                            Text("\(date.day)")
                                .font(.callout)
                                .fontWeight(date == CalendarDate.today() ? .bold : .regular)

                            // Attendance indicator
                            Circle()
                                .fill(attended ? user.color : Color(.systemGray4))
                                .frame(width: 6, height: 6)

                            // Protein indicator
                            Circle()
                                .fill(protein ? user.color.opacity(0.5) : Color.clear)
                                .frame(width: 4, height: 4)
                        }
                        .frame(width: 44, height: 64)
                        .background(
                            date == CalendarDate.today()
                                ? Color.accentColor.opacity(0.1)
                                : Color.clear
                        )
                        .cornerRadius(8)
                    }
                }
            }
        }
        .card()
    }

    private var recentDays: [CalendarDate] {
        let calendar = Calendar.current
        let today = Date()
        return (0..<7).reversed().compactMap { offset in
            guard let date = calendar.date(byAdding: .day, value: -offset, to: today) else { return nil }
            return CalendarDate(
                year: calendar.component(.year, from: date),
                month: calendar.component(.month, from: date),
                day: calendar.component(.day, from: date)
            )
        }
    }

    private func dayAbbreviation(_ date: CalendarDate) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "EEE"
        return formatter.string(from: date.asDate)
    }
}
