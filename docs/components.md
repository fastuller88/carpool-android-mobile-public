# Android components and source map

```mermaid
flowchart TB
    OS[Android launcher / notification tap] --> Splash[SplashActivity]
    Splash -->|Forward intent extras| Main[MainActivity]
    Main --> Browser[Android WebView]
    Main --> Chrome[GeoWebChromeClient]
    Main --> Client[GeoWebViewClient]
    Chrome --> Media[Camera and image chooser]
    Chrome --> Geo[Geolocation callbacks]
    Client --> Nav[URL routing / page lifecycle]
    Main --> Network[Connection and retry UI]
    FCM[Firebase Messaging] --> Service[MyFirebaseMessagingService]
    Service --> Notice[Notification channel and PendingIntent]
    Notice --> Splash
```

| Component | Source responsibility |
| --- | --- |
| `SplashActivity` | Displays the splash layout, waits 2.5 seconds, forwards available extras to `MainActivity`, then finishes. |
| `MainActivity` | Initializes the WebView, permission requests, Firebase token retrieval, initial URL, file-result callbacks, loading indicators, and connection checks. |
| `GeoWebViewClient` | Nested navigation client: routes links, handles page lifecycle and load/HTTP errors, and participates in loading/offline presentation. |
| `GeoWebChromeClient` | Nested browser integration: geolocation, permission requests, and file/camera chooser callbacks. |
| `MyFirebaseMessagingService` | Reads incoming message context, builds a notification and a navigation PendingIntent, and receives token-renewal callbacks. |
| `DetectConnection` | Separate connectivity helper retained in source. The primary activity also has its own `isConnected()` implementation; its presence does not imply every check goes through this helper. |
| Manifest | Declares the launcher, exported activities, message service, receiver, permissions, and application configuration. |
| Resources | Splash/main layouts, connection UI, progress indicator, theme, icons, strings, and network configuration. |

## Source anchors

- [Main activity and nested browser clients](../app/src/main/java/com/kombicar/MainActivity.java)
- [Splash activity](../app/src/main/java/com/kombicar/SplashActivity.java)
- [Messaging service](../app/src/main/java/com/kombicar/MyFirebaseMessagingService.java)
- [Connectivity helper](../app/src/main/java/com/kombicar/DetectConnection.java)
- [Manifest](../app/src/main/AndroidManifest.xml)
- [Main layout](../app/src/main/res/layout/activity_main.xml)
- [Splash layout](../app/src/main/res/layout/activity_splash.xml)

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
