import SwiftUI

/// Month-based calendar grid with attendance and protein indicators.
struct CalendarView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var displayedYear: Int = CalendarDate.today().year
    @State private var displayedMonth: Int = CalendarDate.today().month
    @State private var selectedDate: CalendarDate? = nil

    private let columns = Array(repeating: GridItem(.flexible(), spacing: 2), count: 7)
    private let weekdays = ["S", "M", "T", "W", "T", "F", "S"]

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                // Month / year header with navigation arrows
                HStack {
                    Button {
                        goToPreviousMonth()
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.title3)
                            .fontWeight(.semibold)
                            .padding(8)
                    }

                    Spacer()

                    Text(monthYearString)
                        .font(.title2)
                        .fontWeight(.bold)

                    Spacer()

                    Button {
                        goToNextMonth()
                    } label: {
                        Image(systemName: "chevron.right")
                            .font(.title3)
                            .fontWeight(.semibold)
                            .padding(8)
                    }
                }
                .padding(.horizontal)
                .padding(.vertical, 8)

                // Weekday column headers
                LazyVGrid(columns: columns, spacing: 0) {
                    ForEach(weekdays, id: \.self) { day in
                        Text(day)
                            .font(.caption)
                            .fontWeight(.bold)
                            .foregroundColor(.secondary)
                            .frame(height: 30)
                    }
                }
                .padding(.horizontal, 4)

                // Day cells grid
                LazyVGrid(columns: columns, spacing: 4) {
                    ForEach(Array(grid.enumerated()), id: \.offset) { _, date in
                        if let date = date {
                            CalendarDayCell(date: date)
                                .onTapGesture {
                                    selectedDate = date
                                }
                        } else {
                            Color.clear
                                .frame(height: 56)
                        }
                    }
                }
                .padding(.horizontal, 4)

                Spacer()
            }
            .navigationTitle("Calendar")
            .navigationBarTitleDisplayMode(.inline)
            .sheet(item: $selectedDate) { date in
                DayDetailSheet(date: date)
            }
        }
    }

    // MARK: - Helpers

    private var grid: [CalendarDate?] {
        calendarGrid(year: displayedYear, month: displayedMonth)
    }

    private var monthYearString: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "MMMM yyyy"
        var components = DateComponents()
        components.year = displayedYear
        components.month = displayedMonth
        components.day = 1
        guard let date = Calendar.current.date(from: components) else { return "" }
        return formatter.string(from: date)
    }

    private func goToPreviousMonth() {
        if displayedMonth == 1 {
            displayedMonth = 12
            displayedYear -= 1
        } else {
            displayedMonth -= 1
        }
    }

    private func goToNextMonth() {
        if displayedMonth == 12 {
            displayedMonth = 1
            displayedYear += 1
        } else {
            displayedMonth += 1
        }
    }
}
