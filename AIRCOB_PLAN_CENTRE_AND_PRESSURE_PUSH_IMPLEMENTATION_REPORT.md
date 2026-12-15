# Aircob Plan Centre & Pressure Push — Implementation Report

## Source baseline
Built on the latest `Aircob-Milestone-4-Chat-Experience-Upgrade.zip` project supplied in this conversation. The existing shared orb, chat experience, home navigation, theme system, and Productivity Hub are retained.

## Visual direction
- The Plan destination is now connected to the Home bottom-navigation Plan item.
- The layout borrows the supplied dashboard reference's information hierarchy: compact two-column metric cards, a prominent weekly activity chart, and stacked rounded dashboard sections.
- It deliberately continues to use Aircob's existing `MaterialTheme` palette, `Paper`, `Ink`, `MutedInk`, theme surfaces, outline tokens, and typography. No new black/fitness palette was introduced.
- The screen adapts to Aircob light/dark appearance and the user's existing accent-colour settings.

## Plan Centre functionality
- Dashboard greeting based on local time and saved profile name.
- Productivity metrics based on locally stored tasks, goals, focus sessions and upcoming events.
- Weekly task-completion chart based on task completion dates (not fabricated activity values).
- Week date selector and date-specific agenda.
- Local tasks with priority, estimated minutes, optional due text, completion and deletion.
- Local events with date/time and notes, upcoming-event preview, and a local 15-minute reminder notification.
- Local goals with progress display.
- Local habit tracking with per-day completion.
- 25-minute focus timer with daily focus-minute accumulation.
- Daily journal saved per date.
- Brain Dump / Smart Inbox with locally saved draft text.
- All user-entered Plan data is stored in app-private SharedPreferences JSON and remains on the device after app restarts.

## AI Planning Studio
The Plan screen exposes the 20 requested AI workflows:
1. AI Daily Planner
2. AI Weekly Planner
3. Smart Scheduling
4. Priority Intelligence
5. Task Breakdown
6. Schedule Optimiser
7. Conflict Detection
8. Deadline Intelligence
9. Time Estimation
10. Smart Rescheduling
11. AI Daily Briefing
12. AI Weekly Review
13. Goal Coach
14. Habit Coach
15. Meeting Preparation
16. Natural Language Planning
17. AI Task Assistant
18. Productivity Insights
19. Plan Recovery
20. Personal Recommendations

Each workflow sends a purpose-specific instruction plus the current local task, event, goal, habit, focus and profile context through the existing `AircobAiGateway`. AI output is presented as a recommendation. The app does not silently modify or reschedule saved data.

**External dependency:** These AI workflows require a compatible secure HTTPS endpoint configured in Personalisation Studio. No AI model or provider credentials are bundled in the APK. Without that endpoint, the UI explains that AI is not connected and displays the connection error returned by the gateway.

## Pressure Push
- Added a dedicated Pressure Push card to Plan.
- Tone choices: Day-one friend, Naija energy, Global mix, and Quiet discipline.
- Message templates intentionally blend familiar American/UK/Nigerian expressions with occasional Spanish, French and Japanese encouragement. Slang is kept friendly and non-abusive; the messages avoid shame, toxic hustle pressure and unrealistic promises.
- Three local daily delivery slots: morning, noon and evening. Default times are 08:00, 13:00 and 19:00 and can be edited in settings using `HH:mm`.
- User can pause or enable delivery. Android 13+ notification permission is requested when the user opts in (or when an existing onboarding preference requests daily delivery).
- Delivery uses Android's inexact repeating alarms; Android may defer them for battery optimisation. They are not guaranteed exact-to-the-minute alarms.
- A boot receiver restores the three Pressure Push schedules after device restart.
- The on-screen card also offers an immediate message and message rotation without waiting for a notification.

## Android manifest changes
- Added `POST_NOTIFICATIONS` and `RECEIVE_BOOT_COMPLETED` permissions.
- Registered event reminder, Pressure Push and boot restoration receivers.

## Verification performed
- Android manifest parsed as valid XML.
- ZIP archive integrity checked after packaging.
- Kotlin compiler parser pass found no syntax-token errors in `PlanCentre.kt`. A full Kotlin/Android compile was not possible because this environment has no Android SDK, Gradle installation, or project Gradle wrapper; the standalone compiler therefore reports missing Android/Compose dependencies.
- No physical-device test or live AI endpoint test has been performed.

## Known limitations / next verification
- Full Gradle build and runtime testing must be done in GitHub Actions and on a device.
- AI actions are workflow prompts over the existing configurable gateway, not a bundled AI model. Their actual quality and structured output depend on the connected backend.
- AI suggestions require user review; task/event creation or rescheduling is not auto-applied.
- Event reminders fire 15 minutes before the event and require notification permission. They are local-only and are not synced to Google Calendar or another cloud calendar.
- Plan records are local to this installation; no cloud sync or cross-device sync has been added.
- The focus timer currently offers a 25-minute session and records completed 25-minute blocks locally.
- Task due-date input is stored as user-entered text; event date/time uses `yyyy-MM-dd HH:mm` local time.
