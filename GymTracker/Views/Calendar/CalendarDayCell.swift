import SwiftUI

/// Calendar day cell v2: shows only the active user's attendance and protein indicators.
struct CalendarDayCell: View {
    let date: CalendarDate
    @EnvironmentObject var vm: AppViewModel

    private var isToday: Bool {
        date == CalendarDate.today()
    }

    var body: some View {
        VStack(spacing: 2) {
            Text("\(date.day)")
                .font(.callout)
                .fontWeight(isToday ? .bold : .regular)
                .foregroundColor(isToday ? .accentColor : .primary)

            if let user = vm.activeUser {
                // Active user's attendance dot (6pt)
                Circle()
                    .fill(vm.isAttending(userId: user.id, on: date) ? user.color : Color.clear)
                    .frame(width: 6, height: 6)

                // Active user's protein dot (4pt, 50% opacity)
                Circle()
                    .fill(vm.isProteinConsumed(userId: user.id, on: date) ? user.color.opacity(0.5) : Color.clear)
                    .frame(width: 4, height: 4)
            }
        }
        .frame(height: 56)
        .frame(maxWidth: .infinity)
        .background(
            RoundedRectangle(cornerRadius: 8)
                .stroke(isToday ? Color.accentColor : Color.clear, lineWidth: 2)
        )
    }
}
