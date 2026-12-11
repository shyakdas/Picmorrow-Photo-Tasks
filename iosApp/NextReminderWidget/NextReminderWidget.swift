import SwiftUI
import WidgetKit

// Home screen widget for the next reminder. The app writes the reminder into the App Group
// defaults (NextReminderWidgetBridge in the shared module); this extension only reads them.
// Keep the keys below in step with NextReminderWidgetBridge.
private enum NextReminderStore {
    static let appGroup = "group.com.picmorrow.app"
    static let titleKey = "nextReminder.title"
    static let fireDateKey = "nextReminder.fireDate"

    static func read() -> NextReminderEntry.Reminder? {
        guard let defaults = UserDefaults(suiteName: appGroup),
              defaults.object(forKey: fireDateKey) != nil else { return nil }
        let fireDate = Date(timeIntervalSince1970: defaults.double(forKey: fireDateKey))
        guard fireDate > Date() else { return nil }
        let title = defaults.string(forKey: titleKey) ?? ""
        return NextReminderEntry.Reminder(title: title, fireDate: fireDate)
    }
}

struct NextReminderEntry: TimelineEntry {
    struct Reminder {
        let title: String
        let fireDate: Date
    }

    let date: Date
    let reminder: Reminder?
}

struct NextReminderProvider: TimelineProvider {
    func placeholder(in context: Context) -> NextReminderEntry {
        NextReminderEntry(
            date: Date(),
            reminder: .init(title: "Water the plants", fireDate: Date().addingTimeInterval(3600))
        )
    }

    func getSnapshot(in context: Context, completion: @escaping (NextReminderEntry) -> Void) {
        completion(context.isPreview ? placeholder(in: context) : NextReminderEntry(date: Date(), reminder: NextReminderStore.read()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<NextReminderEntry>) -> Void) {
        let reminder = NextReminderStore.read()
        let entry = NextReminderEntry(date: Date(), reminder: reminder)
        // Ask again once the reminder is due, so a passed reminder drops off; the app reloads on changes.
        let policy: TimelineReloadPolicy = reminder.map { .after($0.fireDate) } ?? .never
        completion(Timeline(entries: [entry], policy: policy))
    }
}

struct NextReminderWidgetView: View {
    let entry: NextReminderEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("Next reminder")
                .font(.caption)
                .foregroundStyle(.secondary)
            if let reminder = entry.reminder {
                Text(reminder.title.isEmpty ? "Untitled task" : reminder.title)
                    .font(.headline)
                    .lineLimit(2)
                Text(reminder.fireDate, style: .relative)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            } else {
                Text("No reminders coming up")
                    .font(.headline)
                Text("Tap to snap a new task")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        .widgetBackground()
    }
}

private extension View {
    // iOS 17 widgets need a container background; iOS 16 draws its own.
    @ViewBuilder
    func widgetBackground() -> some View {
        if #available(iOSApplicationExtension 17.0, *) {
            containerBackground(.fill.tertiary, for: .widget)
        } else {
            padding()
        }
    }
}

@main
struct NextReminderWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "NextReminderWidget", provider: NextReminderProvider()) { entry in
            NextReminderWidgetView(entry: entry)
        }
        .configurationDisplayName("Next reminder")
        .description("Shows your next photo task reminder.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
