# Muzz Chat Exercise - Android Implementation

## AI Usage Transparency

**No AI-generated code is present in this project.** All business logic, architecture decisions, and implementation were done manually.

AI was only used for:
- Initial Gradle dependencies setup
- Generating `@Preview` functions for Compose components
- Rephrasing code comments for clarity
- Proofreading this README

---

## Tech Stack

- **Jetpack Compose** - UI
- **Room** - Local database with Flow support
- **Hilt** - Dependency injection
- **Kotlin Coroutines & Flow** - Async operations and reactive streams
- **Material3** - UI components
- **Clean Architecture** - Separation of concerns (data/domain/ui layers)

---

## Core Implementation Decisions

### 1. User Switching (Bottom Navigation)

The exercise said to provide "some way" to trigger messages from the other user. I considered random auto-replies or a toggle button, but went with a bottom navigation-style switcher because:
- Easy for reviewers to test the app quickly
- Clear visual indication of which user perspective you're viewing
- Hides when keyboard opens to save space
- Looks clean and professional

Note: This isn't a real bottom navigation for screen navigation - it's just a custom switcher for this exercise. In a real app, you'd have proper authentication and user switching.

### 2. Conversation Caching (Map-Based Storage)

When switching between users, the app was showing a loading flash and breaking the slide animation. To fix this, I cache each user's conversation in a `Map<UserID, List<Message>>` in the UI state. This way, switching is instant and animations stay smooth.

### 3. Database Pre-Population

The exercise said "no need to provide any form of login activity", so I pre-populate the database with Mike and Sarah using Room's `onCreate` callback. This keeps the architecture clean - users are still fetched from the database, not hardcoded in the UI.

---

## What Would I Do With More Time?

If this was still an exercise (not a real production app) but I had more time:

- **Multiple Conversations**: Add a conversation list screen to chat with different users, not just Mike and Sarah
- **Dynamic Users**: Allow creating new users instead of fixed ones
- **Message Features**: Timestamps on bubbles, long-press to delete, image support
- **Polish**: Better error handling, loading states, animations for sending messages
- **Tests**: Unit tests for ViewModels and Use Cases, UI tests for chat interactions
- **Accessibility**: Content descriptions, TalkBack support

## Current Limitations

- Only works with two fixed users (Mike and Sarah)
- Single conversation thread
- Text-only messages (no images/media)
- Local storage only (no network/cloud sync)
- No push notifications
- Messages stored in plain text (no encryption)

---

**Built with ❤️ for Muzz**
