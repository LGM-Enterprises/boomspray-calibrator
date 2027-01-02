# Boomspray Calibrator

An Android app for calibrating a boom sprayer in the paddock and working out the mix for each tank.

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="240" alt="Results tab showing the mix for each tank"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="240" alt="Nozzles tab showing readings and status">

## What it does

1. **Nozzles**: time each nozzle for one minute and flag any more than 5% (or 10%) above or below the rated flow for its size and pressure. A built-in chart shows the rated flows.
2. **Setup**: enter tank size, spray width, chemical rate, paddock size, speed and additives. It also works out the boom height, with an optional droplet size check against the product label.
3. **Results**: see the water, herbicide and additives for each full tank and the final part tank.

It shows metric or US units. It works offline, with no accounts, ads or tracking. See the [privacy policy](PRIVACY.md).

Always check calculated rates against the product label before spraying.

## Build

You need Android Studio, or JDK 17 or later plus the Android SDK. Android 10 (API 29) or later is needed to run the app.

```
./gradlew testDebugUnitTest lintDebug assembleDebug
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

Release steps are in [docs/publishing/checklist.md](docs/publishing/checklist.md).

## Contact

Report problems at [GitHub issues](https://github.com/LGM-Enterprises/boomspray-calibrator/issues).

## Licence

The app's own code is free to use, change and share under the [MIT licence](LICENSE).

That licence doesn't cover other people's work:

- The libraries and Material icons in the app are under Apache 2.0. Its text is in the app, under Licences.
- Figures from published guides, such as GRDC's, are credited in the app under Formulas and sources. The guides belong to their owners.
- The [Claude skills](.claude/skills/README.md) in this repository aren't part of the app and keep their own licences.

The store images were made with ChatGPT and Gemini, and the app was built with help from Claude.
