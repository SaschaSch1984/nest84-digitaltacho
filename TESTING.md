# Testing and provenance

This is a derivative of the existing DigitalTacho 0.4.9 Android project, not a reconstruction. The original source includes 46 Kotlin files (application and tests combined), Android resources, Gradle scripts and wrapper.

Historical result from the maintainer's 2026-10-07 report on the **private** version: 31 passed unit tests and zero lint errors. These results have not been independently repeated here and do not establish that the edited public preview passes.

The public preview strips unverified bitmap assets and legacy manufacturer-specific icons, retains the generic vector icon, adds a neutral vector background, and changes the weather consent, ride sync, credential handling and backup behavior. It also includes a CSV formula-injection guard and Gradle distribution checksum.

Static review covers archive integrity, source/resource references, network destinations, credentials and bundled binary licenses. Current local environment lacks a configured Android SDK and Gradle dependency cache. Full build, unit tests and Android lint must run in GitHub Actions or a configured Android development environment.

```bash
./gradlew --no-daemon --no-configuration-cache testDebugUnitTest lintDebug assembleDebug
```

Instrumentation tests are included, but require a configured Android emulator or device: `./gradlew connectedDebugAndroidTest`. Real-world GPS accuracy, offline use, accessibility, consent controls and both manual-sync success/failure paths should be tested separately. Do not test against a real server without authorization; use a test server and synthetic rides.

The workflow checks the original authentic Gradle wrapper JAR (older upstream version) by SHA-256 and the Gradle 9.4.1 distribution via the official checksum. No production signature, APK release, or private credentials are provided.
