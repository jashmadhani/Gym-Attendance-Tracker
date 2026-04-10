import SwiftUI

// MARK: - Hex Color Initializer

extension Color {
    /// Creates a Color from a hex string (e.g. "#3B82F6" or "3B82F6").
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let r, g, b: Double
        switch hex.count {
        case 6:
            r = Double((int >> 16) & 0xFF) / 255.0
            g = Double((int >> 8) & 0xFF) / 255.0
            b = Double(int & 0xFF) / 255.0
        default:
            r = 1; g = 1; b = 1
        }
        self.init(red: r, green: g, blue: b)
    }
}

// MARK: - App Color Palette

extension Color {
    static let userMe   = Color(hex: "#3B82F6")  // Blue
    static let userDad  = Color(hex: "#22C55E")   // Green

    static let gymGreen  = Color(hex: "#22C55E")
    static let gymOrange = Color(hex: "#F59E0B")
    static let gymRed    = Color(hex: "#EF4444")
}

// MARK: - Card Modifier

/// Standard card background used throughout the app: padded, rounded, secondary background.
struct CardModifier: ViewModifier {
    func body(content: Content) -> some View {
        content
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .cornerRadius(12)
    }
}

extension View {
    func card() -> some View {
        modifier(CardModifier())
    }
}

// MARK: - Progress Color

/// Returns a traffic-light color based on how many sessions remain.
/// >50% remaining = green, 20–50% = orange, <20% = red.
func progressColor(remaining: Int, total: Int) -> Color {
    guard total > 0 else { return .gymRed }
    let ratio = Double(remaining) / Double(total)
    if ratio > 0.5 { return .gymGreen }
    if ratio > 0.2 { return .gymOrange }
    return .gymRed
}
