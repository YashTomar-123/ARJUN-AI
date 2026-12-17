# ARJUN — Personal AI Command Centre

Decisions: Hybrid AI; routine autonomy; long-term user-controlled memory.

Architecture:
Compose UI -> ViewModel -> AssistantUseCase -> AutonomyPolicy -> ModelRouter
AssistantUseCase -> MemoryRepository (Room)
AssistantUseCase -> ToolGateway -> Android capability adapters

Routing: online model when enabled and available; otherwise on-device model; otherwise honest offline fallback. Never upload private memory without the user's setting/consent.

Routine actions may run automatically. Sending messages, calls, purchases, data sharing, security changes and deletion require approval. Unknown actions fail closed. Prohibited actions never execute.

This is a foundation scaffold, not a finished assistant or APK. Provider networking, local model runtime, WhatsApp, browser/video adapters and device integrations remain to be implemented and tested.
