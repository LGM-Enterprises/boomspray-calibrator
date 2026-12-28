# Publishing checklist

Steps only you can do, in order. Store rules were checked on 25 December 2026.
Never share passwords in chat, and never commit `keystore.properties` or a `.jks` file.

## Part 1: Google Play

### 1. Choose the account type

| | Personal | Organisation |
|---|---|---|
| Needs | Legal name and address, ID check | The same for the business, plus a free D-U-N-S number (up to 30 days) and a website |
| Shown publicly | Legal name, country, developer email | Business name, address, email, phone, D-U-N-S number |
| Testing before release | 12 testers for 14 days in a row | Google's tester rule covers personal accounts only |

- [ ] Choose one. If LGM Enterprises is a registered business, organisation is likely the better fit.
  See [Google's guide](https://support.google.com/googleplay/android-developer/answer/13634885).
- [ ] Register at <https://play.google.com/console>, pay the one-off US$25 fee and finish the identity checks.

### 2. Create the upload key

- [ ] Run this in PowerShell and choose your own password when asked:

```powershell
New-Item -ItemType Directory -Force "$HOME\keys"; & "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\keys\boomspray-upload.jks" -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

- [ ] Back up the `.jks` file and its password somewhere safe, away from this computer.
- [ ] In the main project folder, copy `keystore.properties.example` to `keystore.properties` and fill it in.
  Use the full path for `storeFile`, with forward slashes, such as `C:/Users/<you>/keys/boomspray-upload.jks`.

### 3. Build the signed bundle

- [ ] In the main project folder, run:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat bundleRelease
```

The first part tells Gradle to use the Java that comes with Android Studio.

The file to upload is `app/build/outputs/bundle/release/app-release.aab`.

### 4. Create the app in Play Console

- [ ] Click **Create app** and use the answers in [play-console-answers.md](play-console-answers.md).
- [ ] Check the package name carefully. It can't be changed later.
- [ ] Keep the default Google-generated app signing key.
- [ ] Fill in the store listing from `fastlane/metadata/android/en-US/`: title, descriptions, icon,
  feature graphic and phone screenshots. Foldable screenshots are in `docs/publishing/foldable-screenshots/`.
- [ ] Complete every item on the **App content** page.

### 5. Test, then release

- [ ] Upload the `.aab` under **Test and release > Testing > Internal testing**. Add your own email on the
  **Testers** tab, open the opt-in link on your phone and install from Play. You can do this before step 4 is finished.
- [ ] Personal account only: run a **Closed test** (needs step 4 finished). Invite more than 12 people in case some leave.
  At least 12 must stay opted in for 14 days in a row. Keep notes on their feedback, because Google asks about it.
- [ ] Personal account only: on the Dashboard, click **Apply for production**. Review usually takes 7 days or less.
- [ ] Release to **Production**.

From April 2027 Play requires foldable screenshots and basic foldable support for new apps and updates.

## Part 2: F-Droid

F-Droid asks for [6 months of public development](https://f-droid.org/docs/Inclusion_Policy/).
This repo went public on 23 December 2026, so apply from about 23 June 2027.
You can apply earlier if you can show the app has users, for example from Play.

- [ ] Decide who signs the F-Droid copy. **This can't be changed later.**
  - **F-Droid signs it:** simplest, and what the draft recipe does.
  - **You sign it (reproducible build):** F-Droid prefers this. It needs a separate release key, a signed APK on
    GitHub Releases, and a build that exactly matches F-Droid's. This has not been tried yet.
  - Google plans to check developer identity for apps installed outside Play worldwide in 2027. Check how that
    affects each option before you choose.
- [ ] Tag the release commit `v1.0` and push the tag. For later releases, raise `versionCode` and `versionName`
  first and add `changelogs/<versionCode>.txt`.
- [ ] Update [the draft recipe](fdroid/io.github.lgm_enterprises.boomspray.yml): the version, and `commit` set to
  the full 40-character hash of the tagged commit.
- [ ] Create a GitLab account and fork [fdroiddata](https://gitlab.com/fdroid/fdroiddata).
- [ ] On a new branch, add the recipe as `metadata/io.github.lgm_enterprises.boomspray.yml` with LF line endings.
- [ ] Check that the pipeline passes, then open a merge request titled `New app: Boomspray Calibrator`.
- [ ] Answer reviewers' questions there.

Someone who installs from one store can't update from the other, because the signing keys differ.
They would need to uninstall first, which deletes their saved jobs.
