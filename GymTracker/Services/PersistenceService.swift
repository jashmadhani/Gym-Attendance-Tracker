import Foundation

/// Handles all read/write operations to the JSON data file on disk.
/// The file is stored in the app's Documents directory and exposed to the iOS Files app.
final class PersistenceService {
    private let fileName = "gymtracker_data.json"

    /// URL to the primary data file in the Documents directory.
    var fileURL: URL {
        FileManager.default
            .urls(for: .documentDirectory, in: .userDomainMask)[0]
            .appendingPathComponent(fileName)
    }

    /// Saves the entire app state to disk as pretty-printed JSON.
    /// Uses atomic writes to prevent partial/corrupt files on crash.
    func save(_ data: AppData) {
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.prettyPrinted, .sortedKeys]
        do {
            let jsonData = try encoder.encode(data)
            try jsonData.write(to: fileURL, options: [.atomic])
        } catch {
            print("[PersistenceService] Save failed: \(error)")
        }
    }

    /// Loads app state from the Documents directory.
    /// Returns nil if the file doesn't exist or is corrupt.
    func load() -> AppData? {
        guard FileManager.default.fileExists(atPath: fileURL.path) else { return nil }
        do {
            let jsonData = try Data(contentsOf: fileURL)
            let decoder = JSONDecoder()
            return try decoder.decode(AppData.self, from: jsonData)
        } catch {
            print("[PersistenceService] Load failed: \(error)")
            return nil
        }
    }

    /// Loads app state from an arbitrary user-provided URL (used by Settings > Restore).
    /// Handles security-scoped resource access for files picked via fileImporter.
    func loadFromURL(_ url: URL) -> AppData? {
        let accessing = url.startAccessingSecurityScopedResource()
        defer {
            if accessing { url.stopAccessingSecurityScopedResource() }
        }
        do {
            let jsonData = try Data(contentsOf: url)
            let decoder = JSONDecoder()
            return try decoder.decode(AppData.self, from: jsonData)
        } catch {
            print("[PersistenceService] Restore failed: \(error)")
            return nil
        }
    }
}
