# PN Cinema identity and control readability

- Full in-app brand: PHUC NGUYEN CINEMA. Launcher label: PN Cinema.
- PN film-frame artwork is retained in `design-assets/branding`, with adaptive color and monochrome vectors, round icon, and legacy density variants.
- Selection heading: 13sp semibold; status filter: 13sp medium; sheet toggle: 14sp medium. Static Roboto fonts support API 26 without variable-font weight requirements.
- Chevrons use the design's vector paths at 14dp with 4dp drawable padding. Details points up; collapse and status menu point down.
- Legend uses 12sp text, 4dp vertical gaps and an 8dp column gap in portrait. Landscape keeps a vertical legend; its Chú thích button sits at the upper right so the sheet cannot cover it at larger font sizes.

## Verification

Pixel 5 / Android 11 (API 30): checked portrait and landscape with system font scale 1.3, including retained selected seats, readable labels, chevrons, and the OS-rendered adaptive icon in App info. The Android 13 themed monochrome icon is packaged but was not runtime-tested on API 30.

- `testDebugUnitTest`: 18 tests, zero failures.
- `connectedDebugAndroidTest`: 6 tests, zero failures; also run at font scale 1.3.
- `lintDebug assembleDebug`: successful; lint has zero errors and 15 warnings.
- README AI log is unchanged.

Screenshots:

- [Portrait at 130% font](portrait-font130.png)
- [Landscape at 130% font](landscape-font130.png)
- [Status menu at 130% font](status-menu-font130.png)
- [Android-rendered PN icon](system-icon.png)
