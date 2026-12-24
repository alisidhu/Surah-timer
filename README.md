# Surah Timer

A small Android TV app that opens one YouTube video at the same time every day.

The TV's own Power On Timer turns the TV on. A few minutes later this app shows a 12 second countdown and hands the video to YouTube. No phone, server or Google Home is needed.

## Why not Google Home?

If you have a Google Nest speaker or Home Assistant, you can probably do this without an app. Use that if you already have it.

This app is for homes that only have an Android TV. On the Hisense TV it was built for:

- The "Ask Google" action, which could ask for a video, found no supported device. It needs a device such as a Nest speaker.
- The device actions covered things like power, volume and play or pause, but not opening a chosen video.
- The scheduled power on and off actions ran in Google Home, but the TV did not respond.

Other TVs may behave differently, so try Google Home first. What this app adds is simple: the exact video you chose, every day, with no speaker, server or phone.

## How it behaves

- Waits up to 5 minutes for the network.
- If the TV boots or wakes late, it still plays within 30 minutes of the set time.
- Press Back during the countdown to skip that day.
- Turning the TV off is left to the viewer.
- The app has no internet permission. It only checks whether a connection exists.

## Install

Download [surah-timer.apk](release/surah-timer.apk). Turn on USB debugging on the TV, then:

```
adb connect TV_IP:5555
adb install -r surah-timer.apk
adb shell appops set com.alisidhu.surahtimer SYSTEM_ALERT_WINDOW allow
adb shell dumpsys deviceidle whitelist +com.alisidhu.surahtimer
```

The first permission lets the app open the video by itself. Without it only the test button works. The app shows "Permission: OK" once it is set.

## Set the time

Use the buttons in the app, or adb. This sets 20:00 and turns the timer on:

```
adb shell am start -n com.alisidhu.surahtimer/.MainActivity --ei hour 20 --ei minute 0
```

Change the video:

```
adb shell am start -n com.alisidhu.surahtimer/.MainActivity --es link https://youtu.be/VIDEO_ID
```

Turn the timer off:

```
adb shell am start -n com.alisidhu.surahtimer/.MainActivity --ez enabled false
```

Then set the TV's Power On Timer to Daily, 3 minutes earlier. On Hisense: Settings, Device Preferences, Timer.

## Remote control

With Tailscale on the TV and the phone, the same adb commands work from anywhere. `scripts/tvon.sh TV_IP` wakes a TV that is in standby. Never open port 5555 on the router.

## Build

```
./build.sh test
./build.sh
```

Needs a JDK and the Android SDK. `key.jks` in this repo signs the APK in `release/`, so your own build installs over it. Its password is `surahtimer`.

This key is public, so the signature does not prove who built an APK. Only install builds from this repo or your own. To use a private key, set `KEYSTORE` to a new file name and the build creates it.

## License

MIT, see [LICENSE](LICENSE).
