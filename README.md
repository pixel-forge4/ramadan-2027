# رفيق رمضان (Rafiq Ramadan)

Ramadan companion app for Android, fully Arabic RTL, package `com.pixelforge.ramadan`.

## What the app does

- **Quran reader**: the full mushaf, Tanzil Uthmani text, one sura per page. Basmala on its
  own ornamented line, ayah numbers in ۝ rosettes with Arabic-Indic digits, kashida
  justification to a gold frame, sura and juz cartouche. KFGQPC Uthmani Hafs font.
- **Radio**: live stream from six reciters, with background playback and a media notification.
- **Downloads**: per-sura downloads for each reciter, with sizes shown and a local player.
- **Prayer times**: offline prayer, imsak and iftar times for 1,107 cities, Moroccan method
  (Habous), city search and GPS nearest-city, adhan reminders and a home-screen widget.
- **Khatma planner**: 604-page mushaf, one or two khatmas, pages read, daily pages needed.
- **Adhkar**: morning and evening adhkar with tap counters that reset daily.
- **Daily goals** with a streak, and a countdown to Ramadan 1448.

All app data stays on the device. No account, no sign-in.

## Build

Native Android (Java), no Gradle and no third-party libraries. `build2.sh` builds with
`aapt2`, `ecj`, `d8`, `zipalign` and `apksigner` against `android.jar` (API 34, min API 24).
`build.sh` is the same pipeline from the v2.0 era.

`desk/` and `shim/` are a desktop harness: a small Android graphics shim plus a `Preview`
main class that renders screens to PNG without a device. It is a preview aid only, and it has
produced false screenshots before, so treat its output as a hint and verify rendering on a
real phone.

## Signing

The APKs handed to the owner are signed with a throwaway test key (`CN=Ramadan Test`). They
cannot update a Play install, which is signed by Google under Play App Signing. Play uploads
need the upload key, whose reset is requested from Play Console, App integrity.

## Credits

Quran text: Tanzil Quran Text, Uthmani, v1.1, CC BY 3.0 (tanzil.net). Font: KFGQPC Uthmani
Hafs, free to distribute and bundled by most Quran apps (not OFL). Audio: quranicaudio.com and
mp3quran.net. City data: GeoNames, with curated Arabic names. Adhkar texts are well-known
Quran verses and duas. All code and art original.
