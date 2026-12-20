# ExamCheck

Open this folder in Android Studio. Use a phone emulator such as Pixel 8 API 35.

1. In Android Settings, use portrait mode, disable auto-rotate, mute **media** volume, turn on airplane mode and keep Location enabled.
2. In the emulator's **… → Battery**, set the charge level to 73%.
3. Run the app. Allow **Precise** location while using the app.
4. With the app open, use **… → Location → Single points**. Search for `32.113510, 34.818186` and click **Set location**. The app accepts points within 150 m of this [Afeka address](https://www.yoys.co.il/phone-972-37688600-engineering-school-Tel-Aviv-Yafo-IL105792.html). If the map is unavailable, run `adb emu geo fix 34.818186 32.113510` from the SDK platform-tools directory using adb on your PATH.
5. Enter the emulator's date as DDMM followed by the battery percentage. For 5 March and 73%, use `050373`. Tap **Sign in**. The app shows the first unmet condition or confirms access.

To demonstrate a failed check, change the charge to 40% and try again. Restore 73% and try an incorrect PIN.

This is a classroom demonstration. The PIN is predictable and should not protect a real exam.
