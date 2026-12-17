# ARJUN Security & Reliability Audit

Audit date: 2026-12-17
Scope: source files currently committed to the repository. This is a static code review, not a device penetration test.

## Fixes committed

1. **Caller-controlled risk labels were trusted.** A caller could label a sensitive tool as ROUTINE. AutonomyPolicy now classifies a small allowlist by action name, requires approval for sensitive/destructive actions, permanently blocks listed prohibited actions, and denies unknown action names even if the caller labels them ROUTINE.
2. **Coroutine cancellation could be swallowed.** ModelRouter previously used runCatching, which could convert cancellation into a normal provider failure. It now rethrows CancellationException and falls back only for ordinary provider exceptions.
3. **Saved memory could inject prompt instructions.** Memory context is now limited, sensitive entries are excluded, text is escaped and delimited as untrusted data. This is a mitigation, not a guarantee against prompt injection.

## Verification performed

- Core Kotlin sources (`AssistantModels`, `AutonomyPolicy`, `ModelRouter`, `ArjunSystemPrompt`) compiled successfully with Kotlin/JVM and the coroutines runtime.
- A local runtime smoke harness passed 12 assertions covering routine allowlist, sensitive approval, caller risk-label spoofing, unknown-action denial, prohibited-action denial, photo-capture approval, online selection, offline routing, provider failure fallback, missing-model fallback and cancellation propagation.
- The first GitHub Actions Android build attempt failed during SDK setup because the setup action requested the removed legacy `tools` SDK package. The workflow was corrected to install `platform-tools` only; the corrected commit has not yet produced a new run result. The Gradle build task was never reached in the failed attempt.

## Tests added

- AutonomyPolicyTest: allowlisted routine action, spoofed risk label, destructive action, prohibited action, unknown action, photo-capture approval.
- ModelRouterTest: online selection, offline-only routing, provider failure fallback, cancellation propagation, missing-model fallback.

## Important limitations / residual risks

- **Tests have not yet been executed by CI.** No GitHub Actions run was returned for the latest commit at audit time. Do not treat tests as passing until the workflow reports success.
- **No APK/device test has been performed.** Runtime behavior, Android permissions, lifecycle and Redmi 13C 5G compatibility remain unverified.
- **No real AI provider is connected.** ModelRouter is an interface/fallback foundation, not a functioning chatbot.
- **No ToolGateway is implemented.** AutonomyPolicy is not yet wired to real device actions. Every future adapter must call it immediately before execution; never rely on an LLM's risk label.
- **Manual mode is a UI preference only.** The current router accepts a boolean onlineAllowed and does not yet implement a complete user-selected provider/action workflow.
- **Memory database is not encrypted with an application-level database encryption layer.** Android app sandboxing and disabled backup are useful protections, but rooted-device/forensic access is not covered.
- **Memory prompt delimiters reduce, but do not eliminate, prompt-injection risk.** Keep retrieved content out of privileged system instructions where provider APIs allow separate untrusted context.
- **No network/API key handling, TLS pinning, rate limiting, abuse monitoring, or provider privacy review exists yet**, because provider adapters are not implemented.
- Browser filtering, WhatsApp quick replies, camera capture, media controls and research ingestion are requirements only, not implemented capabilities.

## Release gate

Do not label ARJUN production-ready until:
1. GitHub Actions build and unit tests pass.
2. APK installs and launches on the target Redmi device.
3. Instrumented tests cover persistence, permission denial, lifecycle and error handling.
4. Tool adapters are connected through a deny-by-default ToolGateway.
5. Sensitive-action approval, unknown-action denial, data deletion and memory privacy are tested end-to-end.
6. Provider/API privacy and secret storage are reviewed.
