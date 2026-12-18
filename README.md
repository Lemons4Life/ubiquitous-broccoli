# FaceCheck (Android, offline)

FaceCheck is a minimal Android image face detector intended for MacroDroid.
It uses the **bundled** Google ML Kit face-detection artifact. The model is
packaged with the app; the app has no INTERNET permission and does not upload
images.

## Build the APK

1. Open this folder in Android Studio.
2. Allow Gradle to sync (internet may be needed once to download build dependencies).
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install `app/build/outputs/apk/debug/app-debug.apk` on your phone.

The phone can run detections without Wi-Fi or mobile data after installation.

## MacroDroid integration

The app receives an explicit activity intent:

- Package: `com.facecheck.offline`
- Activity: `com.facecheck.offline.MainActivity`
- Action: `com.facecheck.offline.DETECT`
- String extra key: `image_path`
- String extra value: the full path to the image saved by MacroDroid

Optional extras:
- `request_id`: a unique text ID for correlating results
- `image_uri`: alternatively pass a `content://` or `file://` URI

It also accepts standard Android `ACTION_SEND` image intents with `EXTRA_STREAM`,
and `ACTION_VIEW` image URIs.

After processing, FaceCheck broadcasts:

- Action: `com.facecheck.offline.RESULT`
- Package target: `com.arlosoft.macrodroid`
- Boolean extra: `face_detected`
- Integer extra: `face_count`
- String extra: `result` (`TRUE` or `FALSE`)
- String extra: `error` (empty on success)
- String extra: `request_id`

### Suggested MacroDroid setup

Make two macros because an Android broadcast result is asynchronous:

**Macro A — Scan**
1. Take picture and save it to a file.
2. Launch app / send intent to `com.facecheck.offline.MainActivity`.
3. Set action to `com.facecheck.offline.DETECT`.
4. Add string extra `image_path` with the exact saved image path.
5. Add a unique `request_id` if you want to correlate overlapping scans.

**Macro B — FaceCheck result**
1. Trigger: Intent Received.
2. Match action: `com.facecheck.offline.RESULT`.
3. Match sender/package if MacroDroid exposes that filter.
4. Read boolean extra `face_detected` (or string extra `result`).
5. If true, run the face-found actions; otherwise run the no-face actions.

The result is asynchronous, so do not put dependent actions immediately after
the send-intent action in Macro A. Put the continuation in Macro B, or use a
MacroDroid wait/variable arrangement that waits for the result broadcast.

## Important about your 10-second file deletion

FaceCheck starts reading the image immediately after the intent arrives and
sends its result after ML Kit finishes. For reliability, move the delete-file
action out of the immediate capture sequence: delete the photo after the
result broadcast, or keep your 10-second cleanup only as a fallback. If the
phone is busy or the image is large, detection can take longer than 10 seconds.

## Notes

- This detects whether one or more human faces are present; it does not identify
  who the person is.
- Face boxes are not currently returned; the macro receives face/no-face and count.
- Build-time Gradle downloads are separate from runtime detection. The installed
  app itself does not need internet.


## Publish on GitHub and build the APK automatically

1. Create a new repository on GitHub named `FaceCheck-Android`.
2. Extract this project ZIP on your computer.
3. Upload the **contents** of the `FaceCheck_Android` folder to the repository root (so `settings.gradle.kts` and `app/` are at the top level).
4. Commit to `main`.
5. Open the repository's **Actions** tab. The `Build FaceCheck APK` workflow will build the APK.
6. Open the completed workflow run and download the `FaceCheck-debug-apk` artifact.

The workflow builds a debug APK; it is suitable for testing and sideloading, not a Play Store release.

### Git command-line publishing

From inside the extracted project folder:

```bash
git init
git add .
git commit -m "Initial FaceCheck Android app"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/FaceCheck-Android.git
git push -u origin main
```

Replace `YOUR-USERNAME` with your GitHub username. GitHub authentication may prompt you to sign in.

### Build requirements

The GitHub Actions workflow uses JDK 17 and Gradle 8.9. Gradle downloads Android build dependencies during the build. This is a build-time requirement; the installed FaceCheck app does not require internet for face detection.
