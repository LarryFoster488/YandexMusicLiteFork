# antiKotleta Glass

Experimental personal visual fork of [YandexMusicLite v1.17.1](https://github.com/KorenskoyR/YandexMusicLite), GPL-3.0. Original attribution and license remain. Clean animated backgrounds, translucent Compose surfaces and Material 3 shapes. Separate app ID for development. No modifications to playback, subscription checks, authentication, or integrity code. Glass is simulated, not optical refraction. Debug build only; not an official release.

## Glass v0.2

Persistent portrait mini-player on My Wave; Material 3 tonal controls and warm accent; darker background; custom illustrated cutlet/Я icon; manual skips stop the old audio while preserving a warmed standby; prioritized single-track prefetch and valid URL cache reuse. Debug builds only. Original authorization, subscription and integrity checks are unchanged. Network improvement needs real device testing.

## Glass v0.3 — UI performance

Compose only the selected tab, preserving its saveable state and a short translation animation. Use cover-derived gradients instead of a full-screen blurred image on the main tabs; keep player blur. Remove expensive custom blurred shadows from the persistent navigation and mini-player. Keep audio changes from v0.2 untouched. No on-device frame timing has been measured yet.

## Glass v0.4 — playback startup

Return a successfully resolved FLAC/HQ playback URL without waiting for the optional quality-variant metadata request; download resolution still collects all variants. Keep the existing codec preference, fallback strategy and original-track selection. Reduce initial Media3 playback buffer from 2500 to 1000 ms, without changing recovery or ahead buffers. Propagate coroutine cancellation through the quality resolver and log successful resolution duration (no URL or credentials in the new log line). Actual latency and stutter rate require on-device tests. The quality detail list for direct FLAC/HQ streaming now shows the selected format rather than waiting for every offered variant.


## Glass v0.5 — steady playback and permanent signing

Raise the initial buffer to 2 seconds of audio; wait for 20 seconds of current-track headroom before warming the next player. Respect explicitly selected light-stream URLs rather than silently replacing them with cached heavy streams. Background playback already uses a media foreground service and network wake mode; OEM battery policy and actual network behavior still need device tests. CI requires the `ANTIKOTLETA_KEYSTORE_B64` and `ANTIKOTLETA_KEYSTORE_PASSWORD` repository secrets, with alias `antikotleta`, and verifies the expected certificate fingerprint before publishing. The private key is not committed. A first installation with this certificate may require uninstalling an older differently signed antiKotleta; future builds use the same certificate. Debug builds only.
