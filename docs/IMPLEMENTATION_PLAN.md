# Implementation plan v1.0

## Sprint 1 — Foundation
- [x] Lock hybrid / routine / long-memory decisions
- [x] Define request, reply, memory and action-risk models
- [x] Implement fail-closed autonomy policy
- [x] Implement online -> on-device -> fallback router contract
- [x] Define ARJUN system prompt and Room memory DAO/entity
- [ ] Add Room database, repository and dependency injection
- [ ] Wire ViewModel and command screen

## Sprint 2 — Intelligence
- Online provider adapter with secure user-configured credentials
- On-device model adapter selected after hardware benchmark
- Prompt assembly, timeout, cancellation and source indicator

## Sprint 3 — Memory
- Save, search, inspect, export and delete memories
- Consent gate for sensitive data
- Setting controlling whether memory can be sent to online AI

## Sprint 4 — Android automation
- Notification listener and supported quick-reply actions
- WorkManager reminders and routine jobs
- Explicit approval UI for sensitive actions

## Sprint 5 — Browser and media
- WebView Safe Browsing and strict content policy
- Media3 playback controls; no DRM bypass

## Sprint 6 — Hardening
- Unit tests for policy and routing
- Permission/privacy review and crash handling
- Build, install and test on physical Android device
