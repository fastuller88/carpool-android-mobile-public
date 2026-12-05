# Communication contracts and local state

## Registration handoff

The native Firebase registration token identifies an app installation for push delivery. It is not the user's account authentication token. The wrapper supplies it to the web entry URL as `registrationToken`; the iOS flow additionally supplies `device=ios`.

The frontend's `App.vue` captures registration context, and its store carries registration data through account/session workflows. The backend user controller stores registration tokens in `Users.registrationTokenFCM`. The push helper reads registered tokens and prepares notification delivery. This is a cross-component flow; native token acquisition alone does not prove the token has reached a backend account.

```mermaid
sequenceDiagram
    participant N as Native application
    participant F as Firebase SDK
    participant W as Embedded web frontend
    participant A as Backend account API
    participant D as Users documents
    N->>F: Obtain app registration token
    F-->>N: Registration token callback/result
    N->>W: Load entry URL with registrationToken
    W->>W: Read and retain registration context
    W->>A: Account/session workflow with registration context
    A->>D: Maintain registrationTokenFCM
```

## Notification context

The backend push helper constructs a title, body, and navigation URL; Android delivery includes the `REDIRECT_NOTIFICATION` action. The native handlers use the URL to reopen the relevant web context. Displaying the notification is separate from applying a booking response: acceptance, rejection, chat persistence, and reservation changes still happen through the web/API workflows.

| Value | Meaning | Not interchangeable with |
| --- | --- | --- |
| Firebase registration token | Installation-specific push destination. | Account bearer token or participant ID. |
| `url` | Destination to load after an incoming link or notification. | Booking confirmation or authorization decision. |
| Title/body | Notification presentation content. | Durable conversation history. |
| Web session state | Authentication and UI context maintained by the web application. | Native Firebase registration state. |

## Persistence boundary

The app's local state is not a relational business database. The backend remains the source for journeys, reservations, messages, and profiles. Browser cookies/storage and native preferences have different lifecycles; the repository does not establish an offline booking synchronization protocol.

## Cross-repository source anchors

- [Frontend registration-context entry](https://github.com/fastuller88/carpool-frontend-public/blob/main/src/App.vue)
- [Frontend account/session actions](https://github.com/fastuller88/carpool-frontend-public/blob/main/src/store.js)
- [Backend account registration-token handling](https://github.com/fastuller88/carpool-backend-public/blob/main/api/controllers/lomodeboaUserListController.js)
- [Backend push delivery helper](https://github.com/fastuller88/carpool-backend-public/blob/main/api/controllers/admin/lomodeboaSubscribeController.js)
- [Backend user schema](https://github.com/fastuller88/carpool-backend-public/blob/main/api/models/lomodeboaUserModel.js)

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
