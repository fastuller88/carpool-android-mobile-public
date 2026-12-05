# Architecture and product boundaries

The mobile app hosts the Carpool web experience and connects it with device services. Journey publishing, discovery, reservations, chat, and participant reputation are implemented in the web frontend and backend. The mobile repositories do not contain separate native implementations of those business rules.

```mermaid
flowchart LR
    Person[Participant] --> App[Mobile application]
    App --> Container[Embedded web renderer]
    Container --> Web[Carpool web frontend]
    Web -->|HTTP API| API[Carpool backend]
    Web <-->|Socket.IO| Realtime[Backend realtime channel]
    API --> DB[(MongoDB)]
    Device[Firebase device registration] --> App
    App -->|Registration context in initial URL| Web
    API --> FCM[Firebase notification delivery]
    FCM --> App
    App -->|Notification destination| Container
```

The web-to-backend arrows run from JavaScript loaded in the embedded renderer. The mobile source is not a second REST implementation of the booking API. Likewise, chat and seat-change socket behavior belongs to the loaded web application; the native shell receives push notifications through a different channel.

## Responsibility matrix

| Layer | Responsibility |
| --- | --- |
| Native application | Startup, embedded browser, notification callbacks, and platform-specific navigation/device integration. |
| Web frontend | UI screens, authentication flow, construction of journeys/bookings, chat UI, and API/socket consumption. |
| Backend | Accounts, profiles, journeys, capacity, booking responses, messages, ratings, and notification preparation. |
| Firebase / platform notification services | Device registration and delivery mechanisms configured outside the repository. |
| MongoDB | Backend domain documents. No native MongoDB client or native transport database is established by this source. |

## Website versus bundled application

The client loads the configured website rather than shipping a second copy of the Vue application. A native app version and a deployed web version therefore describe different release boundaries. This historical repository alone does not establish which web/backend deployment was served to a particular installed binary.

The website addresses retained in source describe historical configuration. This review did not contact them or establish their current ownership or availability. See [local configuration](configuration.md) before preparing an isolated environment.


[Android Mobile](https://github.com/fastuller88/carpool-android-mobile-public) · [iOS Mobile](https://github.com/fastuller88/carpool-ios-mobile-public) · [Web frontend](https://github.com/fastuller88/carpool-frontend-public) · [Backend](https://github.com/fastuller88/carpool-backend-public)

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
