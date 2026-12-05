# Local configuration

The application expects `app/google-services.json`. Obtain configuration for a separate Firebase Android app registered with the intended package name, and place that file locally at the expected path. `docs/examples/google-services.example.json` illustrates the structure with intentionally invalid values; it is not working provider configuration.

The preserved Gradle wrapper remains in the repository. Downloaded Gradle distributions, caches, build output, and release APKs are excluded. Configure the Android SDK through your development environment or an untracked `local.properties` file. Supply signing material privately if preparing a release; no keystore is provided.

The reviewed source declares `com.kombicar`, version name `1.5`, version code `14`, and compile/target SDK 33. These are historical project settings, not a claim of compatibility with the latest SDK or store requirements.

## Runtime boundary

The app source still contains its historical website destination. Review that destination and point an isolated test setup at an environment you control before running the app. This cleanup did not contact the website or providers, issue tokens, send notifications, or revoke credentials.

Firebase client configuration identifies a client application; it is different from a server service-account private key. The real project configuration and API-key values were removed from the publication copy and its reachable history, irrespective of whether the provider permits such client values to be distributed.

Navigation and notification logic are preserved. This is a source/history sanitization, not a toolchain upgrade, a runtime security audit, or a verified device build. The later modernization should independently define device-token transport, logging, permissions, and WebView policies.
