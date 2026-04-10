import SwiftUI

/// List of all protein bag records, sorted with active bags first, then by start date descending.
struct ProteinBagListView: View {
    @EnvironmentObject var vm: AppViewModel
    @State private var showAddForm = false
    @State private var editingBag: ProteinBag? = nil

    /// Bags sorted: active first, then by start date descending.
    private var sortedBags: [ProteinBag] {
        vm.appData.proteinBags.sorted { lhs, rhs in
            if lhs.isActive != rhs.isActive {
                return lhs.isActive
            }
            return lhs.startDate > rhs.startDate
        }
    }

    var body: some View {
        NavigationStack {
            Group {
                if sortedBags.isEmpty {
                    VStack(spacing: 16) {
                        Image(systemName: "bag")
                            .font(.system(size: 48))
                            .foregroundColor(.secondary)
                        Text("No protein bags tracked yet")
                            .font(.headline)
                            .foregroundColor(.secondary)
                        Text("Tap + to add your first bag")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    List {
                        ForEach(sortedBags) { bag in
                            Button {
                                editingBag = bag
                            } label: {
                                HStack {
                                    VStack(alignment: .leading, spacing: 4) {
                                        HStack {
                                            Text(bag.label.isEmpty ? "Unnamed Bag" : bag.label)
                                                .font(.body)
                                                .fontWeight(.medium)
                                                .foregroundColor(.primary)

                                            if bag.isActive {
                                                Text("Active")
                                                    .font(.caption2)
                                                    .fontWeight(.bold)
                                                    .padding(.horizontal, 6)
                                                    .padding(.vertical, 2)
                                                    .background(Color.gymGreen.opacity(0.2))
                                                    .foregroundColor(.gymGreen)
                                                    .cornerRadius(4)
                                            }
                                        }

                                        Text("Started: \(shortDateString(bag.startDate))")
                                            .font(.subheadline)
                                            .foregroundColor(.secondary)

                                        if let duration = bag.durationDays {
                                            Text("Duration: \(duration) days")
                                                .font(.subheadline)
                                                .foregroundColor(.secondary)
                                        } else {
                                            let elapsed = daysBetween(bag.startDate, CalendarDate.today())
                                            Text("Ongoing · Day \(elapsed)")
                                                .font(.subheadline)
                                                .foregroundColor(.secondary)
                                        }
                                    }

                                    Spacer()

                                    Image(systemName: "chevron.right")
                                        .font(.caption)
                                        .foregroundColor(.secondary)
                                }
                            }
                        }
                        .onDelete(perform: deleteBags)
                    }
                }
            }
            .navigationTitle("Protein Bags")
            .toolbar {
                ToolbarItem(placement: .primaryAction) {
                    Button {
                        showAddForm = true
                    } label: {
                        Image(systemName: "plus")
                    }
                }
            }
            .sheet(isPresented: $showAddForm) {
                ProteinBagFormView(bag: nil)
            }
            .sheet(item: $editingBag) { bag in
                ProteinBagFormView(bag: bag)
            }
        }
    }

    private func deleteBags(at offsets: IndexSet) {
        for index in offsets {
            let bag = sortedBags[index]
            vm.deleteProteinBag(id: bag.id)
        }
    }
}
