# Message long-press background blur

Independent Kotlin UI helper for the planned single-message blur effect.

## Behavior

- Captures the visible chat content in memory.
- Downscales the snapshot and applies a lightweight separable box blur.
- Draws the blurred snapshot over the chat.
- Cuts a rounded transparent hole over the selected message, revealing the
  original message underneath.
- Releases the temporary bitmap when hidden or detached.

This is original standalone UI code. It is not extracted from or copied from
MBWA or WhatsApp internals.

## Integration contract

This source is not yet integrated into an MBWA app module. The repository
currently has no Android Gradle project or app source tree.

Add the Kotlin source to an Android application/library module. The overlay
host must be a FrameLayout covering the chat area. The capture target must be
inside that FrameLayout and contain the selected message view.

Example wiring (adapt view names to the host app):

~~~kotlin
private lateinit var messageBlur: MessageLongPressBlurController

// After the chat views are inflated:
messageBlur = MessageLongPressBlurController(
    overlayHost = chatOverlayHost,
    captureTarget = chatContent
)

// Inside the existing long-press handler, preserving its current behavior:
messageBlur.showFor(messageBubble)

// When selection/action mode ends, chat scrolls, or the item is recycled:
messageBlur.hide()
~~~

Do not install a second long-click listener if the message already has one.
Call showFor from the existing listener, and call hide on every path that
dismisses selection and when the chat scrolls.

## Limitations and safety

- All controller calls must run on the Android main thread.
- The selected message must be underneath the overlay in the stated hierarchy.
- This prototype captures a visual snapshot; it does not continuously blur
  animated content.
- This is a visual effect, not privacy/security redaction. The original
  content remains in the app view underneath the overlay.
- No APK build, device test, or app integration test has been performed.
- The target app's layout, selection lifecycle, scrolling and recycling hooks
  must be inspected before integration.
