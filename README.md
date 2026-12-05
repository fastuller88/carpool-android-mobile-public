<p align="center">
  <img src="docs/assets/kombicar-logo.png" alt="Kombicar" width="360">
</p>

# Carpool Android Mobile

This is the Kombicar Android mobile application, implemented with WebView and selected from the latest dedicated Kombicar Android project reviewed in this portfolio. It hosts the web product and includes Firebase Messaging integration, notification-related navigation, a splash screen, and connection handling.

The earlier Android repository targeted Vaya Llevando (`com.vayallevando`). It is retained separately as a private historical archive; this repository represents the Kombicar Android client.

## Part of the Carpool product

The mobile client provides access to the web experience. Journey construction, search, booking, chat, and participant workflows belong to the paired web frontend and backend; they are not independently reimplemented as native mobile business logic here.

[Web frontend](https://github.com/fastuller88/carpool-frontend-public) · [Backend](https://github.com/fastuller88/carpool-backend-public)

## Architecture and implementation guides

- [Product architecture and boundaries](docs/architecture.md)
- [Native components and source map](docs/components.md)
- [Startup, notification, and navigation sequences](docs/workflows.md)
- [Communication contracts and local state](docs/communication.md)
- [Platform integration and configuration surfaces](docs/platform-integration.md)
- [Local configuration](docs/configuration.md)
- [Behavior verification baseline](docs/verification-plan.md)

## Configuration

Read [local configuration](docs/configuration.md) before preparing an isolated environment. Working Firebase configuration and signing credentials are not included. Examples are intentionally invalid.

## Historical implementation

Original source and commit chronology are preserved in this sanitized history, with provider configuration and local/generated artifacts removed. No device build or end-to-end notification test has been run as part of this preparation.

Java · Android WebView · Firebase Messaging · Gradle

## Mobile ecosystem

[Android Mobile](https://github.com/fastuller88/carpool-android-mobile-public) · [iOS Mobile](https://github.com/fastuller88/carpool-ios-mobile-public) · [Web frontend](https://github.com/fastuller88/carpool-frontend-public) · [Backend](https://github.com/fastuller88/carpool-backend-public)
