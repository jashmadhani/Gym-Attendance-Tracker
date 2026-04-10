import Foundation
import SwiftUI

struct User: Codable, Identifiable, Equatable {
    let id: UUID
    var displayName: String
    var colorHex: String

    /// Resolved SwiftUI color from the hex string.
    var color: Color {
        Color(hex: colorHex)
    }

    /// Preset color options for user profile creation.
    static let colorPresets: [String] = [
        "#3B82F6", // Blue
        "#22C55E", // Green
        "#8B5CF6", // Purple
        "#F59E0B", // Orange
        "#EC4899", // Pink
        "#6366F1", // Indigo
        "#14B8A6", // Teal
        "#EF4444", // Red
    ]
}
