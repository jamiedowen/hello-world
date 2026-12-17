# Countdown

An Android countdown / count-up app with fully resizable home-screen widgets, in the style of "Days to".

- **Count down** to holidays, races and events, or **count up** from a date (sobriety, streaks), with a one-tap "Reset to today".
- Show the number as days, weeks, months, weeks + days, years/months/days, or "sleeps", with your own text under it ("days sober").
- **Widgets of any size**: drag the edges from 1×1 up to full screen; the layout rescales to fit. One widget per event, as many as you like.
- Customise: your own photo as background (with position and darken), solid colours or gradients, 60+ icons or any emoji, 8 number fonts, 4 layouts, text colour, shadow and corner roundness, with a live preview at several widget sizes.
- Widgets roll over just after midnight.

## Install on your phone

1. Open the repository's **Actions** tab → latest **Build APK** run → download the `Countdown-apk` artifact and unzip it.
2. Copy `app-release.apk` to the phone and open it (allow "Install unknown apps" for your browser or My Files when asked).
3. Long-press the home screen → **Widgets** → **Countdown**, drop it, pick an event, then resize. You can also press **Add widget to home screen** in an event's editor.

To change which event a widget shows: long-press it → **Settings**.

## Build locally

Needs the Android SDK (Android Studio). `./gradlew assembleRelease`

Fonts: Poppins, Bebas Neue and Pacifico (SIL Open Font License); Material Symbols (Apache 2.0).
