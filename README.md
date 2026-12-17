# ARJUN — Personal AI Command Centre

ARJUN is a user-controlled Android assistant for study, research, safe browsing, media controls and practical phone automation.

## User requirements

- **Video control:** playback controls and user-configured media actions.
- **Safe browsing:** strict content filtering, safer search and learning-focused recommendations.
- **Decision clarification:** explain likely benefits, risks, facts and consequences when asked whether something is right or wrong. Distinguish facts from opinions; the user makes the final decision.
- **Phone control:** permission-based actions such as opening the camera, preparing a photo capture, and capturing only when the user is ready or explicitly confirms. No covert camera or microphone use.
- **Automatic research:** browse and gather sources for college work, compare information, and produce cited summaries.
- **Exam preparation:** analyse supplied PYQs, syllabus and exam pattern; identify repeated/high-priority topics; create revision plans, structured notes and answer-writing practice. Do not invent past-paper trends or guarantee marks.
- **Automatic message replies:** supported Android notification quick-reply actions where available; ask approval before sending by default. Respect app and platform restrictions.
- **AI operating modes:** Online, Offline and Manual, selectable by the user. Manual mode means the user chooses the mode/provider/action rather than ARJUN switching automatically.

## Architecture decisions

- Hybrid AI: online + on-device + transparent offline fallback.
- Autonomy: routine tasks may run automatically; sensitive actions require explicit approval.
- Long-term memory: user-controlled, inspectable, exportable and deletable.
- Private memory is not sent to online AI unless the user explicitly enables that setting.

Architecture:
Compose UI -> ViewModel -> AssistantUseCase -> AutonomyPolicy -> ModelRouter
AssistantUseCase -> MemoryRepository (Room)
AssistantUseCase -> ToolGateway -> Android capability adapters

## Safety and permissions

- Camera, microphone, notifications, accessibility and other capabilities require clear permission and user-facing controls.
- Camera capture is visible and user-initiated/confirmed; never covert.
- Sending messages, calls, purchases, sharing data, changing security/privacy settings and deleting data require approval.
- Unknown actions fail closed. Prohibited actions never execute.
- Safe browsing must not claim to inspect encrypted traffic inside other apps or bypass DRM.

## Project status

This repository is a foundation scaffold, not a finished assistant or APK. Provider networking, local model runtime, research pipeline, exam-document ingestion, camera workflow, WhatsApp quick replies, browser/video adapters, tests and device integration remain to be implemented and verified.
