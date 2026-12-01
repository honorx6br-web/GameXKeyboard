# GameX Keyboard
Black 3D-style RGB Android keyboard starter project with English, German and Bengali layouts.


## Build APK without a PC (GitHub Actions)
1. Create a public GitHub repository called `GameXKeyboard`.
2. Upload all files and folders in this project to the repository root (including `.github/workflows/build-apk.yml`).
3. Open the repository's **Actions** tab and choose **Build GameX Keyboard APK**.
4. Run workflow using **Run workflow** (or push to main/master to trigger it).
5. Wait for the run to finish. Download the `GameXKeyboard-debug-apk` artifact from the completed run.
6. Extract the ZIP artifact and install `app-debug.apk` on Android. If prompted, allow install from that source.
7. In Android Settings, enable GameX Keyboard and then select it as your input keyboard.


## Notes
- Bengali layout currently uses a simple Bengali character-key arrangement, not phonetic transliteration or a full Unicode conjunct/kar support engine.
- German layout uses QWERTZ.
- RGB-style key glow is a touch feedback effect; continuous rainbow lighting and extensive theme customization are not yet implemented.
- Keyboard text is processed locally by Android InputConnection. This starter app has no network permissions and no analytics.
