# Behavior verification baseline

These are acceptance scenarios for a future controlled device run or modernization. They are not passing automated tests supplied by this documentation.

| Area | Scenario and observation to verify |
| --- | --- |
| Clean installation | Configure an isolated Firebase project and website; verify the first displayed screen. |
| Registration timing | Delay or fail token acquisition; observe whether the web page loads and how retry occurs. |
| Account association | Sign in and confirm registration is associated with the intended backend account. |
| Token renewal | Rotate the registration token and verify that the web/backend registration is updated through a defined flow. |
| Notification states | Exercise foreground, background, terminated, and already-open application states separately. |
| Notification navigation | Open a valid journey/chat URL; distinguish opening context from submitting a business action. |
| Incoming URL | Test empty, malformed, already-queried, and external destinations using controlled inputs. |
| Connectivity | Disconnect/reconnect while loading, navigating, and returning from another app. |
| Web session | Restart the app and test sign-in/sign-out separately from native registration state. |
| Permissions | Test allowed, denied, and previously denied platform permissions on supported versions. |
| Provider configuration | Verify missing/invalid configuration produces a documented setup outcome. |
| Release boundary | Record native revision, web deployment revision, backend revision, and device/OS version together. |

A successful syntax/configuration check does not establish push delivery or a working device build. The original source should be the baseline against which behavior changes are evaluated. Security and toolchain modernization should be reviewed separately from this historical documentation.

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
