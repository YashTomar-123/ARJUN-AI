# AI and Phone Automation

## Implemented in this milestone
- OpenAI-compatible chat-completions HTTP client.
- HTTPS-only provider endpoint validation.
- API key encrypted with AES-GCM using a key generated in Android Keystore.
- Model and base URL are configurable in the app's AI settings.
- Chat history is sent only when the user presses Send; the latest 20 messages are included.
- User-initiated camera handoff via Android camera intent.
- User-initiated HTTPS/HTTP website handoff to the installed browser.
- No camera or microphone background access; no automatic WhatsApp sending.

## Setup
1. Open ARJUN > AI settings.
2. Enter an HTTPS-compatible API base URL, model ID and provider API key.
3. Save settings. The key is encrypted at rest with Android Keystore.
4. Send a test message. Provider API usage may incur charges.

A ChatGPT consumer subscription does not itself provide API access or API credits. Never commit API keys to the repository.

## Safety boundaries
- The model response is text only; it cannot directly invoke Android actions.
- Camera and browser handoffs require a visible user tap.
- No AccessibilityService is registered in this milestone.
- No WhatsApp message sending, call placement, background recording, silent screenshot, DRM bypass or hidden activity collection is implemented.
- A future action gateway must independently classify action names, show a human-readable confirmation and enforce per-action permissions. Never trust model-provided risk labels.

## Not yet production-ready
This milestone is a first online-chat integration, not the complete phone automation product. It still requires device testing, API error/rate-limit handling, streaming/cancellation UX, encrypted conversation storage, local/offline model integration, prompt-injection tests, and an audited allowlisted action gateway. Do not describe unimplemented modules as complete.
