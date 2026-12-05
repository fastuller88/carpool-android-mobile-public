# Android startup, push, and device workflows

## Startup and registration

```mermaid
sequenceDiagram
    participant OS as Android
    participant S as SplashActivity
    participant M as MainActivity
    participant F as Firebase Messaging
    participant W as WebView
    OS->>S: Launch activity
    S->>S: Display splash for 2.5 seconds
    S->>M: Start and forward intent extras
    M->>M: Configure WebView, permissions and UI
    M->>F: getToken()
    alt Token request succeeds
        F-->>M: Registration token
        M->>M: Select base or intent destination
        M->>W: Load URL with registrationToken
    else Token request fails
        F-->>M: Failure
        M->>M: Log failure and return from callback
    end
```

Initial loading is tied to token acquisition in the reviewed `onCreate` flow. This should not be documented as a token-independent offline startup. The application stores `token` and `globalUrl` in activity fields; no separate native account database is shown.

## Notification arrival and tap

```mermaid
sequenceDiagram
    participant F as Firebase Messaging
    participant H as MyFirebaseMessagingService
    participant OS as Android notification UI
    participant S as SplashActivity
    participant M as MainActivity
    F->>H: onMessageReceived
    H->>H: Read notification title/body and data.url
    H->>OS: Post channel notification with PendingIntent
    OS->>S: Participant taps notification
    S->>M: Forward URL extra
    M->>M: Obtain registration token and select destination
    M->>M: Load destination through existing routing
```

This sequence applies to the custom handler when it is invoked. It is not a claim that all background/terminated-state message types follow an identical callback path. The handler reads both a notification payload and data URL; document these together when preparing test messages. `onNewToken` logs the refreshed token, while initial token retrieval and URL handoff occur in `MainActivity`; automatic backend resynchronization is not demonstrated by the renewal callback alone.

## Navigation

The `loadUrl` helper checks configured Kombicar and PayPhone URL prefixes and otherwise falls back to the base destination. Link interception additionally handles WhatsApp HTTP links. On the newer request callback, `tel:` and `whatsapp:` are opened through Android intents. These paths are not a claim of support for arbitrary app deep links or an exhaustive URI-validation policy.

The activity's initial base URL and prefix checks are separate source expressions. Follow the actual routing code when reproducing behavior rather than assuming all spelling/host variations are normalized.

## Image selection and camera

```mermaid
sequenceDiagram
    participant W as Web form
    participant C as GeoWebChromeClient
    participant OS as Android chooser/camera
    participant M as MainActivity
    W->>C: Request file selection
    C->>OS: Launch image chooser and optional camera intent
    OS->>M: Activity result
    M->>M: Resolve selected URI or captured-image path
    M-->>W: Return result through file callback
```

The code retains separate callbacks for older and newer Android versions. A multiple-selection flag is requested by the chooser, but the newer result path constructs a result from one data string or camera path; do not infer full multi-image behavior without testing. The actual upload is performed by the web form, not by a separate native transport API.

## Connectivity and page lifecycle

The main layout includes a progress indicator, a no-connection view, and a retry action. Error callbacks and `onPageFinished` change visibility based on activity state and connection checks. Retry invokes the existing destination-loading path. A network interface being present is not evidence that the website or backend responded successfully; the source does not implement an offline reservation queue.

[Main activity](../app/src/main/java/com/kombicar/MainActivity.java) · [Push handler](../app/src/main/java/com/kombicar/MyFirebaseMessagingService.java)

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
