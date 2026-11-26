# Filter layout and menu alignment

Scope: shorten landscape filter feedback, align the status popup with the right edge of its trigger, and preserve the full status label on narrow screens. Ticket expansion, legend and reset positioning are unchanged.

The filter bar measures the widest status label rather than the current selection. When a single row cannot fit, the status control occupies a second 48dp row. Selecting another filter does not change this decision. Landscape feedback stays in one row, with concise counts; the full condition and outside-selection explanation remain available in its accessibility description.

Verification on Pixel 5 / Android 11:

- Before the fix, new regression tests reproduced a three-line landscape message and a 320dp status control with only 174px for a 310px label.
- After the fix: 18 unit tests and 8 Android tests pass. All 8 Android tests also pass at system font scale 1.3.
- `testDebugUnitTest lintDebug assembleDebug connectedDebugAndroidTest`: successful. Lint: 0 errors, 14 warnings.
- Manual inspection: right-aligned landscape popup, landscape empty-filter feedback with selected seats, 320dp portrait status at font scale 1.0 and 1.3.
- README AI log is unchanged.

Screenshots: [landscape menu](menu-landscape130.png), [landscape filtering](empty-landscape130.png), [320dp portrait](portrait320.png).

The two-row filter bar uses an additional 48dp on narrow screens. At 320dp width and 130% font on the short emulator viewport, the portrait header and fixed footer still leave no usable map area, even without an empty-filter message. This limitation needs a separate compact portrait layout; this change does not reposition the legend, reset button or ticket to address it.

A later cold-boot run at 320dp/130% had two failures: a System UI ANR blocked window focus, and expanded-map height fell below 48dp. The final default-density run passed all 8 tests. A title auto-size experiment did not solve the narrow height limit and was reverted.
