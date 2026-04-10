import SwiftUI

/// Form for creating or editing a protein bag record.
/// Validates that end date (if provided) is after start date.
struct ProteinBagFormView: View {
    @EnvironmentObject var vm: AppViewModel
    @Environment(\.dismiss) var dismiss

    /// If non-nil, we're editing an existing bag; otherwise creating a new one.
    let bag: ProteinBag?

    @State private var label: String = ""
    @State private var startDate: Date = Date()
    @State private var endDate: Date = Date()
    @State private var isStillActive: Bool = true

    private var isEditing: Bool { bag != nil }

    /// End date validation: must be after start date when provided.
    private var isEndDateValid: Bool {
        isStillActive || endDate > startDate
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Bag Details") {
                    TextField("e.g. Whey Chocolate 2kg", text: $label)
                }

                Section("Dates") {
                    DatePicker("Start Date", selection: $startDate, displayedComponents: .date)

                    Toggle("Still Active", isOn: $isStillActive)

                    if !isStillActive {
                        DatePicker("End Date", selection: $endDate, displayedComponents: .date)

                        if !isEndDateValid {
                            Text("End date must be after start date.")
                                .font(.caption)
                                .foregroundColor(.gymRed)
                        }
                    }
                }

                // Duration summary when end date is valid
                if !isStillActive && isEndDateValid {
                    Section("Summary") {
                        let cal = Calendar.current
                        let days = cal.dateComponents([.day], from: startDate, to: endDate).day ?? 0
                        Text("Duration: \(days) days")
                            .foregroundColor(.secondary)
                    }
                }
            }
            .navigationTitle(isEditing ? "Edit Bag" : "New Bag")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") {
                        save()
                    }
                    .disabled(!isEndDateValid)
                }
            }
            .onAppear {
                if let bag = bag {
                    label = bag.label
                    startDate = bag.startDate.asDate
                    if let end = bag.endDate {
                        endDate = end.asDate
                        isStillActive = false
                    } else {
                        isStillActive = true
                    }
                }
            }
        }
    }

    private func save() {
        let cal = Calendar.current
        let start = CalendarDate(
            year: cal.component(.year, from: startDate),
            month: cal.component(.month, from: startDate),
            day: cal.component(.day, from: startDate)
        )

        let end: CalendarDate? = isStillActive ? nil : CalendarDate(
            year: cal.component(.year, from: endDate),
            month: cal.component(.month, from: endDate),
            day: cal.component(.day, from: endDate)
        )

        if let existing = bag {
            var updated = existing
            updated.label = label
            updated.startDate = start
            updated.endDate = end
            vm.updateProteinBag(updated)
        } else {
            let newBag = ProteinBag(
                id: UUID(),
                label: label,
                startDate: start,
                endDate: end
            )
            vm.addProteinBag(newBag)
        }

        dismiss()
    }
}
