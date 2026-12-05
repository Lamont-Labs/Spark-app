# Spark 3 native Android preview

A private, offline journal for gratitude, daily wins, and affirmations. The Compose app lives here; the legacy Expo app at the repository root is unchanged.

- **First Light** introduces the app, offers a focus choice and a first reflection, and keeps reminders opt-in.
- **Today** offers a focus-aware quick entry and shows the live number of reflections saved today.
- **Journal** displays date-grouped reflections with local text search, Gratitude/Wins filters, and private photo previews.
- **Affirm** provides a daily affirmation and a bundled offline library.
- **You** shows actual reflection activity, including the last seven days, plus privacy controls, reminders and local import/export.
- The reflection editor supports keyboard input, prompts, optional mood and photos, and confirmation before discarding unsaved work.

## Build and verify

With JDK 17, Android SDK 35 and Gradle 8.13:

```sh
cd android-native
gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
# With an emulator or test device running:
gradle --no-daemon :app:connectedDebugAndroidTest
```

The GitHub Actions workflow `spark3-android.yml` checks the preview package, offline manifest, APK signature, and Android tests.

**Installation boundary:** The native preview uses `com.lamontlabs.spark.preview`, separate from the older Spark package. The debug artifact is not a production-signed upgrade. A preview already installed with a different debug signer may refuse an update; export any journal and photos before replacing that preview. Do not uninstall an existing app to force a test.

No network permission is requested and Android automatic backup is disabled. Exported files are not encrypted; store them privately. The rebuild does not change the Room schema, app storage paths or archive format.
