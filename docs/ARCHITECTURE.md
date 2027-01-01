# Architecture and roadmap

## Current shape

Hybrid Chat is an original Android app prototype.

- **UI layer:** Jetpack Compose screens and components in `app/src/main/java/dev/hybrid/chat/MainActivity.kt`.
- **In-memory state:** sample contacts, sample threads, and message lists are currently held in Compose state.
- **Messaging behavior:** composing and sending a message appends it only to the local in-memory list.
- **Blur behavior:** long-pressing one message triggers a Compose blur on the chat layer. A duplicate of the selected bubble is drawn above the blurred layer so the selected message remains sharp.
- **Reusable View helper:** `feature/message-blur` contains a standalone Kotlin View-based blur helper for possible future use in a View-based chat layout. It is not currently wired into the Compose screen.

## Design boundaries

The application is not a WhatsApp client or an MBWA APK rebuild. It does not connect to private WhatsApp endpoints, reuse proprietary WhatsApp/MBWA code, or claim compatibility with WhatsApp accounts.

The MBWA v3.4.3 and v2.8.0f release APKs are historical feature references only. Any third-party code, assets, or services must be used only where the relevant rights and terms permit.

## Roadmap

### Phase 1 — local UI prototype

- [x] Conversation list and local search
- [x] Contact list
- [x] Chat screen and local compose/send interaction
- [x] Basic settings screen
- [x] Long-press message background blur prototype
- [ ] Extract UI and state into separate packages/ViewModel
- [ ] Add automated UI/unit tests
- [ ] Verify blur behavior and scrolling on Android 13 devices

### Phase 2 — local persistence

- [ ] Add a local database and migrations
- [ ] Persist draft and message history
- [ ] Add user-editable profile and preferences
- [ ] Add export/delete controls for local data

### Phase 3 — real messaging service

- [ ] Choose a legitimate backend and review its data handling
- [ ] Add user authentication and session management
- [ ] Add message delivery, sync, retry, and offline handling
- [ ] Define a reviewed end-to-end encryption design before storing real conversations
- [ ] Add push notification support with privacy-safe previews

### Phase 4 — richer communication

- [ ] Attachments and media handling
- [ ] Group conversations
- [ ] Voice notes
- [ ] Calls only after selecting and reviewing an appropriate service

## Release readiness checklist

A production release must not be marked complete until:

1. A reproducible CI build succeeds.
2. Unit and UI tests pass.
3. App is installed and exercised on supported Android versions and screen sizes.
4. Storage, backup, logs, and notification previews are reviewed for privacy.
5. Backend authentication, authorization, transport security, rate limits, and abuse reporting are implemented.
6. Security review is completed for any encryption claims.
7. A release build is signed using a protected key that is not committed to the repository.

## Current limits

This repository currently contains a **UI prototype**, not a complete production messenger. It has no backend, account system, cross-device message delivery, permanent message storage, end-to-end encryption, attachments, calls, or push notifications. Demo content is not real contact or message data.
