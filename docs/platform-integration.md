# Android platform integration and configuration surfaces

## Declared capabilities

The manifest declares internet/network-state access, location-related capabilities, camera access, and legacy external-storage access. The main activity also requests selected permissions at runtime and handles their results. Manifest declarations, runtime permission outcomes, and browser-origin permissions are different layers.

| Surface | Purpose in the historical source |
| --- | --- |
| Location | Web geolocation and device location permission paths. |
| Camera / image storage | Image chooser and capture results for web forms. |
| Internet / network state | Remote web content and connection/retry presentation. |
| Firebase service / receiver | Notification delivery callbacks. |
| Splash and main activities | Launcher, notification entry, and web host. |

This inventory documents existing declarations, not which permissions a new platform version requires. No permission set was expanded during documentation or sanitization.

## Browser settings

The activity enables JavaScript, DOM storage, geolocation-related behavior, file access, and a user-agent suffix; it also configures cache behavior and cookies. Browser settings support the web experience but do not independently prove a native feature is working. Page navigation and SSL-error handling live in the nested browser client and require a separate device/security review for modernization.

## Configuration locations

- [App build settings](../app/build.gradle): package, version, SDK and dependencies.
- [Manifest](../app/src/main/AndroidManifest.xml): components and permissions.
- [Network configuration](../app/src/main/res/xml/network_security_config.xml): platform network settings.
- [Local provider setup](configuration.md): Firebase example and expected private file.

The preserved app uses `com.kombicar`, version 1.5 / code 14, and SDK settings documented in the source. This repository does not assert current store compliance or that a release can be signed without private developer configuration.

## Evidence and scope

This guide describes the historical source through static inspection. It is not a claim that a device build, provider delivery, permission dialog, or store submission has been tested. The publication changes documentation and configuration examples, not application logic. Runtime behavior depends on the platform version, provider configuration, and web deployment.
