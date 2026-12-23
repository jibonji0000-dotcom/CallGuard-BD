# CallGuard BD v0.2.0

A Kotlin + Jetpack Compose Android prototype for local caller labels and spam screening.

## v0.2.0 updates
- Refreshed purple dashboard and custom launcher icon.
- Search saved labels and phone numbers; delete saved entries.
- Validate and normalize Bangladesh mobile numbers in `01XXXXXXXXX`, `8801XXXXXXXXX`, and `+8801XXXXXXXXX` formats.
- Keep original operator-prefix lookup with a clear Mobile Number Portability limitation.
- Updated GitHub Actions Gradle setup and APK artifact name.

## Identification limitations
Caller labels are available only for numbers the user saves locally. There is no verified public subscriber-name database or cloud lookup service. Prefix lookup indicates original number-block allocation only; Mobile Number Portability can change the current network. It cannot reveal a subscriber's name from the prefix.

## Call screening
On Android 10+, the user must explicitly grant CallGuard the system Call Screening role. Saved entries marked as spam are rejected by the screening service. Incoming-call behavior and notification visibility can vary by Android version and device manufacturer. Test with numbers you control.

## Build on GitHub using a phone
1. Upload the contents of this project folder to the root of your GitHub repository, including the hidden `.github` directory.
2. Open the repository's Actions tab and enable Actions if prompted.
3. Choose **Build CallGuard APK** and tap **Run workflow**, or push a commit to `main`.
4. Open the completed run and download artifact **CallGuard-BD-v0.2.0-debug**.
5. Extract the downloaded artifact ZIP and install `app-debug.apk`.

This is a debug APK for testing, not a Play Store release. The workflow must still be run on GitHub to verify the cloud build.
