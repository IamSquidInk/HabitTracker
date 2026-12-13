# [TODO: App name]

A personal habit tracker for Android, built with Kotlin and Jetpack Compose. Log the chores and activities you actually do, keep a simple food diary, and watch your streak grow, all in a sticker-book style UI.

Everything stays on your phone. There are no accounts, no ads and no internet connection needed.

<!-- TODO: add 3-4 screenshots to docs/screenshots/ and uncomment
<p>
  <img src="docs/screenshots/ledger.png" width="200" alt="Ledger" />
  <img src="docs/screenshots/reports.png" width="200" alt="Reports" />
  <img src="docs/screenshots/rewards.png" width="200" alt="Rewards" />
  <img src="docs/screenshots/notifications.png" width="200" alt="Notifications" />
</p>
-->

## Why I made this

[TODO: write this part yourself in your own words: what problem you wanted to solve, what you tried before, what you learned building it.]

## Features

**Productivity ledger**
- Log a task with one tap and a "Record this task?" confirmation, with no hours or minutes to remember
- Two sections: **Usual chores** (washing dishes, laundry, cleaning the litter box) and **Unique activities** (swimming, jogging, ice skating)
- A unique activity is promoted to a usual chore as soon as it reaches your monthly threshold (default 5, adjustable in Settings)
- At the start of each month, a usual chore you didn't log at all drops back to unique. Default chores and anything you move by hand are never changed automatically, and a month with no logs at all is skipped

**Food ledger**
- Log meals with a meal type, a note and a date

**Reports**
- Monthly donut charts for your tasks and your meals

**Rewards**
- A streak counter with a 7-day strip. One missed day is forgiven and shown as a rest day, but two in a row end the streak

**Reminders** (all optional)
- An evening nudge if you haven't logged a task today
- A reminder when a usual chore hasn't been done for a few days
- "Have you eaten?" reminders at times you choose, only if no meal was logged recently

**Make it yours**
- Add, edit and delete categories, with Material icons or emoji
- Light and dark themes

## Coming soon

- Weekly goal bar
- Daily quests that earn coins, and a cosmetic shop with themes
- A collectible sticker set with milestone rewards

## Install

The quickest way is to download the APK from the [Releases page](https://github.com/[TODO: USERNAME]/[TODO: REPO]/releases) and install it on your Android phone.

Step-by-step instructions, including how to build it yourself, are in **[INSTALL.md](INSTALL.md)**.

## Built with

- [Kotlin](https://kotlinlang.org/) and [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3
- [Room](https://developer.android.com/training/data-storage/room) for the local database, with migrations
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) for scheduled reminders
- ViewModel and StateFlow for app state
- Everything stored locally on the device

## Project structure

| File | What it does |
|---|---|
| `MainActivity.kt` | App entry point and theme setup |
| `LedgerScreen.kt` | The main screen, bottom navigation and the flow between screens |
| `LedgerViewModel.kt` | App logic: entries, categories, promotion and demotion, streak, settings |
| `ProductivityEntryScreen.kt` / `FoodEntryScreen.kt` | Screens for logging tasks and meals |
| `ReportsScreen.kt` / `DonutChart.kt` | Monthly reports |
| `RewardsScreen.kt` / `Streak.kt` | Streak card and streak calculation |
| `SettingsScreen.kt` / `NotificationSettingsScreen.kt` / `CategorySettingsScreen.kt` | Settings pages |
| `NotificationConfig.kt` / `ReminderWorkers.kt` / `Notifier.kt` | Reminder settings, scheduling and notifications |
| `Category.kt`, `AppDatabase.kt`, `DatabaseProvider.kt` and the DAO files | Database tables and queries |
| `StickerComponents.kt` / `SettingsComponents.kt` | Reusable UI pieces (cards, buttons, toggles) |
| `ui/theme/` | Colors, typography and the light and dark themes |
| `CategoryIcons.kt` / `CategoryColors.kt` / `IconPickerDialog.kt` | Category icons and colors |

## Credits

- [Fredoka](https://fonts.google.com/specimen/Fredoka) font, used under the SIL Open Font License
- [Material Icons](https://fonts.google.com/icons), used under the Apache License 2.0

## License

[TODO: choose a license, for example MIT, or remove this section]
