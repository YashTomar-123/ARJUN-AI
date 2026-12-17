# ARJUN implementation plan v1.1

## Sprint 1 — Foundation
- [x] Lock hybrid / routine / long-memory decisions
- [x] Define request, reply, memory and action-risk models
- [x] Implement fail-closed autonomy policy
- [x] Implement online -> on-device -> fallback router contract
- [x] Define ARJUN system prompt and Room memory DAO/entity
- [x] Add Room database, memory repository and application container
- [x] Persist Online / Offline / Manual mode with DataStore
- [x] Add command dashboard mode selector
- [x] Add GitHub Actions debug APK build workflow
- [x] Add autonomy policy unit tests
- [ ] Wire dedicated ViewModel and real command pipeline
- [ ] Add Online / Offline / Manual mode selector and persisted preference

## Build pipeline
- GitHub Actions workflow is committed at `.github/workflows/android-build.yml`.
- Build status and APK artifact still need confirmation in the repository Actions tab.
- Local build has not yet been run; this is not a verified APK.

## Sprint 2 — Intelligence and operating modes
- Online provider adapter with secure user-configured credentials
- On-device model adapter selected after hardware benchmark
- Manual mode: user selects provider/mode and confirms tool execution
- Prompt assembly, timeout, cancellation and visible source/mode indicator

## Sprint 3 — Long-term memory
- Save, search, inspect, export and delete memories
- Consent gate for sensitive data
- Setting controlling whether memory can be sent to online AI

## Sprint 4 — Safe phone automation
- Camera flow: open preview, user readiness/confirmation, then capture
- No covert camera/microphone activation
- Notification listener and supported quick-reply actions
- WorkManager reminders and routine jobs
- Explicit approval UI for sensitive actions

## Sprint 5 — Safe browser and video
- WebView Safe Browsing and strict content policy
- Search filtering and learning-focused recommendations
- Media3 playback controls and user-configured media actions
- No DRM bypass or claims of device-wide visibility into encrypted app traffic

## Sprint 6 — Research and college workflow
- Research task planner, source collection and citations
- Source credibility checks and cross-source comparison
- Exportable research summaries
- User-provided syllabus/PYQ ingestion
- Topic frequency and marks/pattern analysis only from supplied papers
- Automatic notes, revision sheets, study plans and answer-writing practice
- Clear distinction between sourced facts, inference and uncertain predictions

## Sprint 7 — Decision support and hardening
- Explain pros/cons, risks, evidence and consequences for user decisions
- Separate factual/legal/safety considerations from personal values
- Unit tests for policy, routing, memory and document analysis
- Permission/privacy review, crash handling and physical-device testing
- Build, install and test APK; publish only after verification
