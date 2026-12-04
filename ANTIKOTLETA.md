# antiKotleta Glass

Experimental personal visual fork of [YandexMusicLite v1.17.1](https://github.com/KorenskoyR/YandexMusicLite), GPL-3.0. Original attribution and license remain. Clean animated backgrounds, translucent Compose surfaces and Material 3 shapes. Separate app ID for development. No modifications to playback, subscription checks, authentication, or integrity code. Glass is simulated, not optical refraction. Debug build only; not an official release.

## Glass v0.2

Persistent portrait mini-player on My Wave; Material 3 tonal controls and warm accent; darker background; custom illustrated cutlet/Я icon; manual skips stop the old audio while preserving a warmed standby; prioritized single-track prefetch and valid URL cache reuse. Debug builds only. Original authorization, subscription and integrity checks are unchanged. Network improvement needs real device testing.

## Glass v0.3 — UI performance

Compose only the selected tab, preserving its saveable state and a short translation animation. Use cover-derived gradients instead of a full-screen blurred image on the main tabs; keep player blur. Remove expensive custom blurred shadows from the persistent navigation and mini-player. Keep audio changes from v0.2 untouched. No on-device frame timing has been measured yet.
