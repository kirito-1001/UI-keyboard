# UI Keyboard — notes for Claude

Read this first in every session. It exists so that Claude does not have to re-read and re-analyse the whole project.

**This repository is Khaled Yagami's keyboard, "UI Keyboard" (GitHub: kirito-1001/UI-keyboard).**
It is a fork of FlorisBoard. All the changes on top of FlorisBoard (everything named `Ui*`, the toolbar,
the suggestions engine, the settings changes, the README and store text) were written by Claude in chat sessions
with Khaled. He has only a phone, no computer and no programming experience, so Claude does all the coding.

## Working agreement with Khaled (very important)
- Talk to him in **Arabic** (simple, short). Code, commits and this file are in English.
- **Agree on the complete change list first.** Do not edit anything until he says he is done explaining and
  tells you to start ("ابدأ"). Reading code to understand a request is fine.
- **Do not add or change anything in `README.md` until he says development is finished.**
- Commit and push **directly to `main`** (his decision, 2026-11-07). Keep code changes careful, because they cannot be
  compiled in Claude's session (see below).
- Never invent features: describe only what exists in the code.
- Keep Apache-2.0 attribution to FlorisBoard in the README and license files.

## Building
- Claude's session has no network for Gradle, so **the app cannot be compiled or tested there**. Review the code by
  reading it very carefully (imports, types, braces) before pushing.
- Khaled builds the APK on GitHub: Actions tab -> "Build APK" -> "Run workflow" (manual only, `workflow_dispatch`),
  then downloads the `keyboard-debug-apk` artifact. If a build fails he sends the error text.
- The workflow downloads the FrequencyWords lists and builds the bundled word lists with `tools/build_dict.py` and
  `tools/build_pairs.py` into `app/src/main/assets/ime/dict/` (`ar.txt`, `en.txt`, `*_pairs.txt`, `*_triples.txt`).
  Those files are generated at build time and are not committed.
- Min SDK 26 (Android 8.0). Application id is `com.k.uikeyboard` (merged into `main` on 2026-12-09 at Khaled's request; the old `dev.patrickgold.florisboard` app is a separate install); `namespace` and the Kotlin packages stay `dev.patrickgold.florisboard`; the app name is "UI Keyboard".

## Where the custom code is
| What | Where |
| --- | --- |
| Toolbar (logo, edit slot, language box, emoji slot, hide) and its popup menus | `app/src/main/kotlin/dev/patrickgold/florisboard/ime/uikb/UiToolbar.kt` |
| Panel opened by the logo (grid of all toolbar actions) | `ime/uikb/ActionsPanel.kt` |
| Features for the two customizable toolbar slots | `ime/uikb/UiFeature.kt` |
| Edit-text and numeric panels, key/theme/string helpers | `ime/uikb/*.kt` |
| Toolbar action list and its order (Settings > Smartbar > Toolbar buttons) | `ime/smartbar/quickaction/QuickActionArrangement.kt`, `app/settings/smartbar/ToolbarButtonsScreen.kt` |
| Suggestions: word list, completion | `ime/nlp/UiDictionary.kt` |
| Suggestions: learning from the user's typing, stored on the phone | `ime/nlp/UiLearned.kt` |
| Suggestions: how the slots are filled | `ime/nlp/latin/LatinLanguageProvider.kt` (`suggest`) |
| Suggestion bar layout | `ime/smartbar/CandidatesRow.kt` |
| Settings home screen | `app/settings/HomeScreen.kt` |
| In-app changelog | `app/settings/about/UiChangelog.kt` |
| About screen (developer name + mailto) | `app/settings/about/AboutScreen.kt` |
| Strings | `app/src/main/res/values/strings.xml` and `values-ar/strings.xml` (Ui strings are near the end) |
| Preferences | `app/AppPrefs.kt` |

## How some things work
- Toolbar layout: `[logo] | [edit slot, language box (140dp), emoji slot] | [hide]`. Tapping the logo opens the actions
  grid (`UiPanel.ACTIONS`). The two slots can be changed by long-pressing them; long-pressing the language box opens the
  language / numeric / symbols / themes / settings menu.
- Suggestions work on the phone only. The Arabic word list is matched on a normalized key (no diacritics; alef forms,
  alef maqsura and ta marbuta unified). Learning is off in password fields and in incognito mode; the Typing
  settings have a button that clears what was learned. Suggestions are **off by default** (Settings > Typing).
- Suggestions only, never auto-correct (Khaled's decision).
- The in-app changelog: add a new `UiChangelogEntry` **at the top** of `UiChangelogEntries`. `version` is the 7-character
  commit sha of the code commit, so commit the code first and then add the entry in a second commit.
- Fastlane store text/images: `fastlane/metadata/android/en-US` is updated for UI Keyboard; the es-AR, es-ES and
  pl-PL folders and `featureGraphic.png` are still the FlorisBoard originals.

## Done so far
Language add + switch, toolbar slots and icon size/order settings, per-key customization with reset, key corner
roundness, custom keyboard font, themes with a picture background, recently-copied-text chip, emoji panel,
edit-text panel, opening screen, About screen with developer credit and in-app changelog, suggestions engine
(word list + learning + next word + clear learned data), bilingual README, new icon and screenshots.
Typo correction in the first suggestion slot (slots left to right: closest correction, most used learned word,
word-list word), "Voice input" as a normal reorderable toolbar action shown in the logo grid, and faint (25% opacity)
dividers on the settings home. Khaled tested these on 2026-11-07 and they work; they are merged into `main`.

Prediction improvements (2026-11-14): next-word lists are built from Wikipedia plus OpenSubtitles dialogue text
(`tools/build_pairs.py`, dialogue counted x3); completion while typing uses the previous words (learned and bundled
pairs/triples that start with the typed letters come first); learning keeps a last-used time and ranks recent use
higher (`UiLearned`, file entries are `count@minutes`, old files still load); a word picked from the suggestions
counts twice. Built-in voice typing (`ime/uikb/UiVoice.kt`) and the settings added since the last notes (shortcut
buttons dialog, hint size, popup corners, western digits with the Arabic digit as a secondary popup key) exist too.

Cards and passkeys (2026-11-17, commit 2427089): Settings section "البطاقات ومفاتيح المرور" (`app/settings/vault/VaultScreen.kt`),
logo-grid action `KeyCode.VAULT` opening `UiPanel.VAULT` (`ime/uikb/VaultPanel.kt`). Data in `ime/uikb/UiVault.kt`: AES-GCM with an
Android Keystore key that is NOT tied to the fingerprint (so it survives lock changes); the app asks the fingerprint / screen lock
first via `UiVaultAuthActivity` (androidx.biometric). No CVV is stored. Pictures are per entry, faded 50%, stored unencrypted.
Added/edited/deleted only in Settings; the keyboard panel only inserts values (commitText, no clipboard). Untested (not compiled).
Entry cards (`ime/uikb/VaultViews.kt`): taller (min 128dp), title pill in the top-right third with card-network badge (VISA / Mastercard / AMEX from the number prefix;
badge left of Arabic names, right of others), data cells and pill use the blurred picture + dark tint when the entry has a picture. The panel has round settings and back buttons.
Built-in voice typing no longer stops by itself (watchdog, immediate restarts); only a missing permission pauses it.

One-handed mode removed (2026-11-19, Khaled's decision): `ime/onehanded/`, its prefs, settings entries, toolbar action (key codes -110..-112),
strings and dimens are gone; saved toolbar arrangements are cleaned by `QuickActionArrangement.withoutOneHandedActions()`. The theme elements
`one-handed-panel` / `one-handed-panel-button` (and their strings) were kept on purpose because the bundled theme JSON files mention them.
A floating / draggable keyboard was discussed and not built (IME window is fixed to the bottom; risky without a compiler).

Cards hint (2026-11-19): the period key of the characters layout (GROUP_RIGHT, code 46) shows a small faded credit-card icon as a hint
(`TextKey.vaultHint`, drawn in `TextKeyboardLayout`, follows the hint size/fade settings) and has the cards shortcut (`KeyCode.VAULT`) as a long-press key in every language.

Logo grid drag and drop (2026-11-24, commit 21d8a52): `ime/uikb/ActionsPanel.kt` - long press a tile and drag to reorder (initial-pass pointer handling, animateItem for smooth shifting,
auto-scroll at the edges, drop animation); the order is saved into `QuickActionArrangement.dynamicActions` (hidden actions keep their place), same order as Settings > Toolbar buttons. Untested (not compiled).

Settings redesign (2026-11-25, untested, not compiled): list preferences open inline under the option, sliders show inline with a default button, every option is a card
(page #EFEFF1 / card #F8F8FA, dark #121212 / #1E1E1E chosen by Claude). Done by patched copies of jetpref sources in `tools/jetpref-patch/` that the CI workflow copies over
the jetpref checkout before building it (`LocalPrefCardColor` set in `lib/compose/FlorisScreen.kt`; null = old look). Slider values apply on release, lists apply on selection.
The app's own custom dialogs (hint size, vault unlock time, color picker, text fields, confirmations) and screens using JetPrefListItem directly stay unchanged.
Emoji size option (first item of Settings > Emoji, `app/settings/media/EmojiSizePreference.kt`, pref `emoji.sizeLevel` 1..5, level 1 = old default, factor in `emojiSizeFactor()` used by `EmojiPaletteView`).

Cards grouping + inline corner/hint options (2026-11-26, untested, not compiled): inside each `PreferenceGroup` the first card has big top corners (23dp), the last big bottom corners,
the middle ones 7dp, gap 3dp, like the settings home (`PrefGroupState` / `LocalPrefGroupState` in `tools/jetpref-patch`, positions reported with `onGloballyPositioned`; cards outside a group stay 20dp).
Key corners, popup corners and hint size now open inline under their option (`KeyCornersContent`, `HintSizeContent` in `settings/keyboard/KeyCornersDialog.kt`); vault unlock time and shortcut buttons stay dialogs (Khaled's choice).

Hidden settings entries + renamed texts (2026-11-26): removed from the screens (prefs/code kept): "Display keyboard labels in subtype language" and "Language packs" (Settings > Languages), the keyboard "Accent color" (Settings > Appearance;
the separate one in Advanced > Other stays). Arabic texts: subtype -> "لغة" ("لغات الإدخال", "إضافة لغة", "تعديل اللغة", "حدد اللغة", "اللغات المسبقة").

Suggestion reliability fix (2026-11-27, untested, not compiled): `NlpManager` numbers suggestion requests with `suggestionRequestSeq` instead of the time (two requests in the same millisecond dropped the newer one),
skips outdated requests, and `assembleCandidates` now runs fully inside `internalSuggestionsGuard` (the inner withLock was removed: Mutex is not reentrant). `LatinLanguageProvider.suggest` falls back to the letters before the cursor
when the editor reports no composing text / current word (apps such as Gemini). Khaled's report: suggestions sometimes do not work / vanish after the first letter / next word missing (example app: Gemini); next-word gaps may have other causes (after punctuation, digits, one-letter words) - ask for exact examples if it persists.

Picking a suggestion in apps without a composing region (Gemini, 2026-11-27, untested): `EditorInstance.commitCompletion` (the branch where `content.composing` is not valid) now deletes the typed letters before the cursor
(`deleteSurroundingText`) before committing the chosen word, so the word replaces them instead of being appended. Phantom space is inactive while typing, so `determine` is not affected.

Faster typo correction (2026-11-27, untested, not compiled): `UiDictionary.corrections` only looks at words whose length is within the allowed edits (`byLength` index) and skips words whose letter fingerprint (`masks`, 64-bit) differs too much
(max 2 bits for 1 edit, 6 for 2 edits; a safe bound, so results are the same as before, only faster).

Khaled tested on 2026-11-27 (builds 121387b and earlier): the settings redesign, the suggestion fixes (ordering, fallback typed word, replace typed letters in Gemini) work well. He rejected extra prediction ideas (punctuation/sentence-start/one-letter/Arabic prefixes, learned-words screen, separate switches, export, bar font size) as unnecessary.

Suggestion picked in front of an existing word (2026-11-28, untested): `EditorInstance.commitCompletion` - when letters of a word follow the cursor, the chosen word replaces only the typed letters before the cursor and a space is added
(the existing word stays); only if the chosen word equals typed+rest (case-insensitive) the whole word is replaced as before. Trade-off explained to Khaled: fixing a word from its middle with a different word leaves the rest.

Khaled tested build 3b89937 on 2026-11-29: everything works without problems (suggestion fixes, settings redesign, pick-in-front-of-word fix). Claude can read Actions results with `gh run list -R kirito-1001/UI-keyboard` (and `gh run view --log-failed`), so build errors need not be pasted by him; the build itself is still started by him.

Key merge (2026-11-29, untested, not compiled): Settings > Key customization: "Merge with another key..." moves a letter into the long-press menu of another letter key (`KeyCustomization.mergeInto`, stored by normalized key code, so it applies to every language that has both keys;
if the target key does not exist in a layout, or is itself merged/hidden, the source key stays visible: `TextKey.isMergedAway`). The merged letter becomes the main long-press key of the target, followed by its own popups and hint symbols/digits, then the target's former popups (`TextKey.addMergedKeys`,
source computed with a temporary `TextKey` and `compute(evaluator, asMergeSource = true)`). No chains. "Move inside row" was removed (`moveBy` stays in the data class only so old saved settings load; `applyKeyMoves` is gone; `isDefault` ignores it).

Khaled tested build 59919d9 on 2026-11-30 (includes the key merge, 1557635): builds and works well. A first run failed only because the KSP plugin could not be downloaded (temporary network issue); a re-run succeeded.

New icon set (2026-12-01, untested, not compiled): icons Khaled sent as pictures were first drawn by hand (he said they looked different), so they are now TRACED from his pictures (contours of the images as filled polygon paths, scale 5.25 px per unit; down/left/right chevrons are rotations of the traced up chevron; Undo/Redo are his two pictures) in `ime/uikb/UiIcons.kt`. Only SelectAllFrame is hand drawn (he did not send a picture for it). (Copy, SearchLines, Eraser, CancelCircle, PasteWavy, Cut, SelectAllFrame, ChevronUp/Down/Left/Right, Undo, Redo, Cards, ClearClipboard; helpers `icon`, `strokePath`, `fillPath`, `rr`).
Used app-wide: edit panel (`EditTextPanel.kt`, Arabic label "جميع" renamed to "الكل"), `computeImageVector` (logo grid, toolbar, Settings > Toolbar buttons, keys), clipboard panel (clear all, paste item), settings home (Cards), vault hint on the period key.
Emoji / clipboard / voice actions in the logo grid and in Toolbar buttons settings now show the same PNG pictures as the two toolbar slots (`uiPictureIconRes` in `UiFeature.kt`, used by `QuickActionButton` and `ToolbarButtonsScreen`).
Only icons Khaled sent were changed; still default (he has not sent them): language switch, settings, themes, incognito, auto-correct, forward delete, hide keyboard, shift, backspace/space/enter, voice-key in the old computeImageVector (replaced by the picture in the grid only).
He may send more icons for those later.

Logo-menu action names and tooltips (`QuickAction.computeDisplayName` / `computeTooltip`) now use `uiString` (the app's language from Settings > Languages/"settings language"), not the language being typed (2026-12-01, untested, not compiled).

Khaled tested build 783b156 on 2026-12-02 (new icon set traced from his pictures, logo-menu names in the app language): builds and works well.

Cards auto-fill (2026-12-03, untested, not compiled): tapping the card NUMBER in the keyboard cards panel types it, then `ime/uikb/UiCardFill.kt` sends IME action NEXT (after 350 ms, never submits) and, in each new field (hook in `FlorisImeService.onStartInputView`), types expiry / holder chosen from the field's hint/label/name; stops at CVV, password fields, unknown fields (unless fallback order switch is on), other app, 15 s timeout. Never starts from focus alone. Prefs `uiVaultAutoFill`, `uiVaultFillFallback` (default on). Settings > Cards now has a top card with unlock duration + the two switches; tabs have icons (`UiIcons.Cards`, new `UiIcons.Key` traced from his picture) and equal width in settings and in the keyboard panel. Success depends on the browser exposing field hints.

Voice typing states (2026-12-05, untested, not compiled): `UiVoice.phase` (PREPARING / READY / HEARING from the recognizer callbacks) drives the voice bar: amber pill + "Getting ready" between phrases, green pill with rings + "Speak now" when ready, "Hearing you" on speech; a short tone (ToneGenerator on the alarm stream) plays only on the first ready state after start/continue (other sounds stay muted). Restart after each result is immediate (queued before the text is written); a finished phrase that cannot be written (no input connection) is kept in `pending` and written on the next restart/phrase. Reason: Khaled could not tell when it listens / stops and some speech was lost.

Offer to save logins (2026-12-05, untested, not compiled): `ime/uikb/UiLoginSave.kt`. The service (`onUpdateSelection` -> `onContent`, `onStartInputView` -> `onNewField`) watches the text of single-line fields and password fields (memory only, dropped after 60 s, other app, incognito, own app, or pref `uiVaultOfferSave` off). When the user leaves a password field for another field after typing a user name + password, a bar (`UiLoginSaveBar`, shown by `Smartbar` instead of the toolbar) asks "Save this login to the wallet?"; "Save" turns the question into a site-name field (browsers do not tell the address, so the user types it; non-browser apps get the app label as default) and the button into "OK"; while naming, `EditorInstance.commitChar/commitText/deleteBackwards/commitCompletion` and `KeyboardManager.handleEnter` route keys into the bar (`captureText` etc.). OK asks the fingerprint (auth target "save" -> `UiVault.unlock` -> `UiLoginSave.onUnlocked`, data open only during the write); same site+user with another password asks "Update?"; same password = "Already saved". Fifth card in Settings > Wallet. Manifest `<queries>` got a https VIEW intent (to recognise browsers). Logo-grid action `KeyCode.VAULT` renamed "Wallet" / "المحفظة" (strings `ui__vault__action`). Only text typed with this keyboard is seen (not pasted/voice/autofilled).

Login-save improvements (2026-12-05, untested, not compiled): user name fields may be text, number or phone (not only e-mail); a password field is also recognised by its hint/label/name ("password", "passwd", "pwd", "كلمة المرور", "كلمة السر") for browsers that do not flag it (Khaled's example: UC Browser); the bar is also offered when Enter is pressed inside a password field (`UiLoginSave.onEnter`, called from `KeyboardManager.handleEnter`) and when the input finishes after a password was typed (`onInputFinished`, from `FlorisImeService.onFinishInput`; the bar waits up to 60 s and shows when the keyboard opens again in the same app).

Login-save update fix (2026-12-05, untested, not compiled): the "Update the saved password?" question did not appear because the saved entry was only matched by the exact site name; now user name (case-insensitive) + site compared loosely (`siteKey`: no scheme/www/m./path/domain ending, prefix match) and the keyboard is shown again after the fingerprint screen (`showKeyboardSoon`) so the update question / result is seen.

Review fixes (2026-12-06, untested, not compiled): (1) `UiCardFill` no longer uses the fallback order in a field whose hint is known but not a card field (`Kind.OTHER` stops the filling; fallback only when the field announces nothing). (2) `UiLoginSave` watches nothing in incognito mode, in the keyboard's own app and when the switch is off (`allowed`). (3) The bar timer restarts at "Save" / "OK" (3 min while naming; `NAME_KEEP_MS`). (4) Khaled's request: the fingerprint is only asked when something is really written. `UiVault.peekLogins` decrypts the saved logins in memory without opening the wallet (the Keystore key is not tied to the fingerprint): a login with the same user name + password is never offered; after the site name, same site+user+password = "Already saved" and same site+user with another password = "Update?" are decided without the fingerprint.

Full review (2026-12-07, untested, not compiled): read the code written since the last tested build (vault, login save, card fill, voice, learning, dictionary, commitCompletion) and checked resources/manifest/prefs by script (all consistent). Fixed: `UiLearned.prune` removed nothing when most entries had count 1 (lists grew without limit and were sorted on every learn): it now removes the lowest counts, oldest first; a cancelled / impossible fingerprint check for a login save left the bar stuck in "waiting for the fingerprint" (`UiLoginSave.onAuthCancelled`, called from `UiVaultAuthActivity`: back to the name / update question). Not changed (noted): learned-word completion normalizes every learned word on each call (O(n), up to 20k words); `UiLearned` writes the whole file on the calling thread every 10 s; the vault images are stored unencrypted (known design). Sub-agent review could not run (usage limit).

Khaled tested on 2026-12-09 (builds up to about e726b81): cards auto-fill, voice typing states and login save work well. Decisions: change the application id (new id not chosen yet; a new id installs as a separate app and does not carry the old wallet data, so wallet backup first); encrypted wallet backup (export/import with a password) - agree design and look first, no code yet; no wallet lock on screen-off (unlock duration is enough); he will send a screenshot of the login-save bar in a light theme (its colors are hard-coded dark, fix afterwards). Al Rajhi (OneSpan) blocks untrusted keyboards: no workaround, use the system keyboard for that app; test again after a Play Store release.

Performance fix (2026-12-09, untested, not compiled): `UiLearned` caches the normalized form of each learned word (`Entry.norm`, `normOf`) and writes the file on a single background thread (`writer`; synchronous only when `force`; a failed write sets `writeFailed` so the next save retries; the writer never takes the object lock, so waiting for it under the lock is safe).

Wallet backup + login bar colors (2026-12-09, untested, not compiled): Settings > Wallet has a "Backup" group (export / import). `UiVault.createBackup` / `importBackup`: file `.uikb` = "UIKB1" + salt(16) + iv(12) + AES-GCM(JSON `VaultBackup`: cards, logins, images as base64); key = PBKDF2WithHmacSHA256 (210000 iterations) from a password chosen by the user (min 6 chars, typed twice); pictures are included. Import only ADDS (skips same card number+expiry, same site+user+password); wrong password or foreign file -> error text. UI in `VaultScreen.kt` (SAF CreateDocument / OpenDocument, `UiVault.pickerOpen` keeps the settings from locking meanwhile). The login-save bar (`UiLoginSaveBar`) now has fixed colors: white site field with dark text, green (0xFF2FB36A) / grey (0xFF6B6F73) buttons with white text (it was unreadable in light themes).
Application id change (done 2026-12-09 on branch `new-app-id`, NOT on main; the Build APK workflow can be run on that branch; only `applicationId`, RestoreScreen warning check and obtainium ids changed) is a SEPARATE commit (new id `com.k.uikeyboard`, chosen by Khaled 2026-12-09) so that the old app (without backup) can be replaced by a build that has the backup first: order = build the backup commit, install it over the old app, export the wallet, then build the id commit and import.

Khaled tested build a4253f4 on 2026-12-09 (wallet backup, readable login-save bar, UiLearned performance fix): "everything works smoothly". The branch `new-app-id` was then merged into `main` at his request (2026-12-09); builds from main now install as the separate app `com.k.uikeyboard`. He still has to import his wallet backup there.

Smartbar settings cleanup (2026-12-09, untested): the three options that had no effect with `UiToolbar` (flip toggles, auto expand/collapse, extended actions placement) are hidden from `SmartbarScreen.kt` (prefs kept); the group now only holds "suggestion display mode" and is titled "Suggestions" / "الاقتراحات".

Key customization preview (2026-12-09, untested, not compiled): `KeyCustomizationScreen.kt` now shows the REAL keyboard drawing (`TextKeyboardLayout(isPreview = true)` inside `FlorisImeTheme` / `ProvideKeyboardRowBaseHeight` / window `SnyggBox` / `ProvideKeyboardFont`) fixed at the top; only the lower part (reset all + editing tools) scrolls (`scrollable = false`, inner `verticalScroll`). The test field of the screen was removed (`previewFieldVisible = false`). Its own keyboard comes from `layoutManager.computeKeyboardAsync` (a fresh object, not the live one) and `UiPreviewEvaluator` (`ime/uikb/UiKeyPreview.kt`, marker `ShowsAllKeys`): `TextKey.compute` does not hide removed/merged keys for it, so they are shown; a Canvas overlay dims them with a line, draws the selection border and maps taps (`touchBounds`) to keys. Keys are identified by their computed data (comma key = suggestions key). Speed fix (2026-12-10, untested): the preview keyboard is built on `Dispatchers.Default` and only once per language (colors and the dim marks are read live), because opening the screen was slow.

Key customization popup editor (2026-12-10, commit 8abefe2, untested, not compiled): `KeyCustomizationScreen.kt` - under "Key:" a row of small squares (long-press items of the selected key, 4 visible, scrolls sideways), the big key square, then a dashed drop tray (60dp; hint "You can drag items here...");
long press an item and drag: key -> tray (item leaves its key) and tray -> key row (added to the key); tray items have a red x to delete. Reset all keys is at the end of the page and also clears the tray. The preview keyboard has no window background any more.
Data: `KeyCustomization.removedPopups` (codes) / `addedPopups` (`PopupItem(code,label)`), `KeyCustomizations.tray`; applied in `TextKey.applyPopupEdits` (after merged keys; `compute(..., popupEdits = false)` gives the original menu to the editor). Items with code <= 0 (e.g. the cards shortcut on the period key) and merged letters are not draggable; removing a hint (symbol/digit) also hides its hint label.

Popup editor layout fix (2026-12-10, commit 46324cd, untested, not compiled): tray directly under the keyboard (first item of the selected-key section), then "Key:", the row of 40dp item squares (wraps its content, drop target together with the key preview below it), then `BigKeyPreview`: the real key drawing (`SnyggBox(FlorisImeUi.Key)`, key shape override, color override, font) with `LocalDensity` scaled by 1.6 so size, corners and text are 60% bigger. The dragged item uses `absoluteOffset` (plain `offset` mirrored the horizontal movement in RTL).

Popup editor fixes (2026-12-10, commit 9f5fa89, untested, not compiled): the items row is limited to 4 squares (`widthIn(max = 4 x 40dp + 3 gaps)`, scrolls sideways); the dragged-item ghost is placed inside a `LayoutDirection.Ltr` provider (in RTL a Box child starts at the RIGHT edge, so `absoluteOffset` measured from the window's left edge put it far from the finger; found from Khaled's screen recording).

Numeric pad digit order (2026-12-10, commit a6d0eb7, untested, not compiled): `NumericPanel.kt` digit rows are no longer reversed: left to right 1 2 3 / 4 5 6 / 7 8 9 (Khaled's request); the last row (# 0 *) is unchanged.

Key customization draft + save (2026-12-10, commit b8b7e54, untested, not compiled): `KeyCustomizationScreen.kt` keeps all edits in `draft` (`KeyCustomizations`) and writes the pref only when the pill Save button (top bar `actions`) is pressed; `hasChanges` = draft != saved; back arrow / `BackHandler` with changes ask Save / Discard / Cancel (strings `ui__keys__*`). The preview shows the draft: `UiPreviewEvaluator.customizationsOverride` (state) is read by `TextKey.customizationsOf(evaluator)` (hidden/merged/popup edits) and by `TextKeyButton` (colors); the live keyboard never sees it. Arrows (`Icons.Filled.KeyboardArrowLeft/Right`, forced LTR so they do not mirror) on both sides of the items row when more than 4 items, visible only on the side that has more items. The dragged-item ghost uses `Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset` (the earlier LTR provider inside the ghost did not help: the PARENT Box placed it at the right edge in RTL).

Key customization first-open fix (2026-12-10, commit 0a0ed82, untested, not compiled): the preview was blank for more than 10 s after the app started because `LayoutManager.loadLayoutAsync` fails with "No indexed entry found" while `keyboardManager.resources.layouts` / `popupMappings` (LiveData, start as emptyMap, filled by the background extension indexing) are still empty, and `mergeLayouts` then returns an EMPTY keyboard without error; the effect was keyed on the subtype only, so it never rebuilt. Now the effect is keyed on `resourcesReady` (both indexes non-empty), retries up to 8 times (1 s apart) while the built keyboard has no keys, and a spinner replaces the preview (hint text hidden) until it is ready. The scrolling items row is clipped with `RoundedCornerShape(8.dp)` (sharp cut corners at its ends).

Wallet card dialog (2026-12-10, commit 7c862ba, untested, not compiled): `VaultScreen.kt` add/edit card dialog - expiry is two fields (month, year; hints from `ui__vault__card_month/year`) stored as before in `MM/YY`; card number (max 19), month (max 2, 01..12) and year (max 2) accept digits only (Arabic-Indic digits converted; helpers `vaultDigitsOnly/vaultSplitExpiry/vaultJoinExpiry`). Khaled has not yet confirmed 107a361 (first-open fix).

Key customization gear marks (2026-12-11, commit 0b84c3b, untested, not compiled): the preview Canvas in `KeyCustomizationScreen.kt` draws a small green gear (bottom-left of the key) on every key with a non-default customization (popup edits, hidden, merged, colors) and on keys that received a merged letter (`mergedInto`); preview only, shows the draft. Khaled tested 7c862ba and earlier on 2026-12-10: "everything works well" (incl. first-open fix and card dialog).

Back up & Restore section (2026-12-11, commit d544493, untested, not compiled): main-settings entry "النسخ الاحتياطي والاستعادة" (`Routes.Settings.BackupHome`, `advanced/BackupHomeScreen.kt`; removed from Settings > Other; home list now 13 entries) opens the existing `BackupScreen` / `RestoreScreen`. The backup is ONE file `.uikb2` = "UIKB2" + salt(16) + iv(12) + AES-GCM(zip) (`UiVault.encryptBackupFile` / `decryptBackupFile`, PBKDF2 210000, password typed twice, min 6, always required); the zip holds the old FlorisBoard backup content plus `wallet/wallet.json` (`VaultBackup`, made by `UiVault.snapshotBackup` after the fingerprint via `rememberWalletGate()` in `advanced/BackupUi.kt`; wallet checkbox in `Backup.FilesSelector.wallet`). Restore (`RestoreScreen`) detects the file kind (`UiVault.backupFileKind`: 0 plain zip = old unencrypted backups, 1 = old wallet-only `.uikb` -> password -> fingerprint -> `UiVault.mergeBackup`, 2 = new): password dialog, then metadata + option cards; the wallet is only ADDED (`mergeBackup`, also in "erase" mode). The wallet backup group was removed from `VaultScreen.kt` (`createBackup`/`importBackup` stay in `UiVault`). Options of both screens are grouped cards (`OptionCardGroup`). Khaled tested 0b84c3b on 2026-12-11: gear marks work (he reported no problems).

Suggestions switch fix + rename (2026-12-11, commit 2dff2bc, untested, not compiled): word suggestions kept working with the switch off because `NlpManager.suggest` called the word provider regardless (and `isSuggestionOn()` is true when the emoji suggestions pref, default on, is on). Now the word provider only runs while `prefs.suggestion.enabled` is on (so no learning either while it is off; emoji `:` suggestions keep their own pref) and switching it off clears the shown suggestions. Settings > "Other" renamed "Preferences" / "التفضيلات" (`settings__other__title`). Changelog card added at Khaled's wording (the wallet line also says "or a new login" although only the card dialog changed).

Backup folder + result cards (2026-12-11, untested, not compiled): Back up screen has a "choose where to save the file" card (`OpenDocumentTree`, persistable permission, pref `smartbar.uiBackupFolder`) and a destination "save in the chosen folder" (`Backup.Destination.FOLDER`, written with `DocumentsContract.createDocument`); backup and restore results show `ResultCardDialog` (`advanced/BackupUi.kt`, green/red card, ring with round-capped check / cross) instead of toasts, and the screen closes only after "OK". Khaled has not yet confirmed build 8e40927 (suggestions switch fix, "Preferences" rename).

Backup password choice + folder rules (2026-12-12, untested, not compiled): the destination "save in the chosen folder" was removed; "Local files" (`Destination.FILE_SYS`) writes straight into the chosen folder when one is set (else the file picker), the folder card is hidden for "Via share" (renamed from "Third-party app via share menu"). Pressing "Back up" first shows `PasswordChoiceDialog` (with / without password + warning); without password the backup is the plain `.zip` (restore opens it directly, wallet included), with password it is the `.uikb2`; order: choice -> fingerprint (if wallet) -> password dialog -> save.

Glass home effect (glow + translucent cards on the settings home, 2026-12-12) was tried twice and REVERTED at Khaled's request (the result looked bad); the home is back to plain opaque cards. Do not propose it again unless he asks.

Extensions entry hidden (2026-12-12, untested): `HomeScreen.kt` no longer shows "Extensions / الإضافات والملحقات" (kept as a comment; `Routes.Ext.*` and importing a file through the activity intent still work); the home list has 12 entries (`HomeSheetItem(..., n, 12)`).

Khaled tested the latest build (a96c8e4) on 2026-12-12: "all the modifications work well". This covers the backup folder chooser, result cards, the password choice dialog, the suggestions switch fix, the "Preferences" rename, the hidden Extensions entry and the reverted home screen.

Khaled finished (2026-12-12) importing his wallet backup into `com.k.uikeyboard` and deleting the old branches `new-app-id` and `typo-suggestions` in GitHub.

Glass theme (2026-12-12): added and then REMOVED at Khaled's request (2026-12-13, he did not like it). `UiThemeDef` keeps the optional `gradient`, `text`, `hidden` fields; the red theme (index 4) stays `hidden = true` (so saved theme numbers do not shift); a saved theme number >= `UiThemes.size` is reset to -1 in `ProvideUiTheme`. Do not propose the glass theme again unless he asks.

Custom themes phase 1 (2026-12-13, untested, not compiled): Settings > Appearance > "ثيمات مخصصة" (`app/settings/theme/UiCustomThemesScreen.kt`: list of saved themes as cards with edit/delete icons and a "New" pill at the top left; editor with 8 picture slots: background, letters/digits, symbols switch, enter, delete, language, space, shift, plus letter color white/black, Save pill at the top left, leave dialog). Data in `ime/uikb/UiCustomTheme.kt`: `UiCustomThemes` (JSON file `filesDir/ui_custom_themes/themes.json` + pictures, background max 1600 px, others 512 px), pref `theme.uiCustomThemeId` (empty = none). Exclusive modes: choosing a custom theme sets `uiThemeIndex = -1` and clears the picture theme; choosing a picture or ready theme (and its cancel button) clears `uiCustomThemeId`. Drawing: `ProvideUiTheme` decodes the pictures once into `LocalUiCustomTheme` and uses a base color theme (dark keys for white letters, light keys for black letters); `UiThemeBackgroundImage` draws the background picture; `UiCustomKeyPicture` (called first inside the key box in `TextKeyboardLayout.TextKeyButton`) draws a key picture cropped to the key shape, dimmed while pressed and while caps lock is on for shift (`uiCustomSlotFor(code)`). Phase 2 (not built yet): crop + image editing tools (move/zoom in a frame, rotate, mirror, brightness, contrast, saturation) for all slots and for the old "pick a picture" option.

Custom themes card (2026-12-13, commit f0d19a1, untested, not compiled): Settings > Appearance: the "Custom themes" entry is now `UiCustomThemesCard` (`app/settings/theme/UiCustomThemesCard.kt`): picture background `res/drawable-nodpi/ui_custom_card_bg.jpg` (Khaled's second picture), white 2.5dp rim, soft glow, `shadow(10.dp)`, 112dp tall, big brush icon `UiIcons.Brush` (traced from his picture, 20 units), dark text. "Themes" renamed "Ready themes" / "الثيمات الجاهزة", sub-label "قوالب جاهزة:". Khaled dropped the frosted-glass button effect idea (do not propose again).

Custom themes phase 1 tested by Khaled on 2026-12-13: works well. Phase 2 (2026-12-13, commit 345f03b, untested, not compiled): picture editor `app/settings/theme/UiImageEditor.kt` (`UiImageEditorDialog`, full-screen Dialog: one finger moves, two fingers zoom 1..5x inside a frame of the needed shape, rotate 90, mirror, brightness / contrast / saturation sliders, Done pill, Cancel). `UiImageEdit` + `uiDrawEdited` (one Matrix + ColorMatrix routine used by both the preview Canvas and `uiRenderEdited` for the saved picture), `uiDecodeBitmap`, frame shapes `uiSlotAspect` (background 1.4, letters 0.7, space 3.3, others 1.0) and saved widths `uiSlotOutWidth` (1600 / 768 / 512). Used by the custom theme editor (`UiCustomThemes.saveBitmap`) and by the old "pick a picture as background" option (`saveThemeBitmap` in `UiThemesSettings.kt`, `importThemeImage` removed; `UiCustomThemes.importImage` is now unused).

Custom theme slots EDIT / LOGO / SUGGEST (2026-12-14, commit 6b8a746, untested, not compiled): `UiCustomSlot` now has 11 slots. EDIT = all buttons of the edit text panel (`pictureSlot` param of `UiDispatchKey` / `UiTapKey` in `UiKeys.kt`, drawn only while the key is enabled), LOGO = tiles of the logo grid (`QuickActionButton`, `INTERACTIVE_TILE`, shape 20%), SUGGEST = `KeyCode.SUGGESTIONS_TOGGLE` key (picture hidden while suggestions are ON because the key is green then; `UiCustomKeyPicture(hidden = ...)`). The numbers/symbols switch needed no change (slot SYMBOLS already exists). `UiCustomSlotPicture` is the shared drawing function. The theme editor rows show `SlotPreview` (the key itself in its shape, symbol on top, picture covering it) instead of the add-photo square. Crop frame for EDIT = 1.2.

Theme pickers as cards (2026-12-14, commit ef965c1, untested, not compiled): Settings > Appearance > Ready themes > day / night (`app/settings/theme/ThemeManagerScreen.kt`) show each theme as a card (3 per row inside a rounded group card per extension, name under the card, green border + check when selected) that previews mini keys (letter, delete, ?123, space, green enter) in the theme's own colors. Colors come from `UiThemePalette.kt` (`uiThemePalette`: reads the stylesheet JSON from assets / the extension zip, resolves `@defines` vars for `window`, `key`, `key[code=10]`; Material You `dynamic-*` colors use typical Material values; anything unreadable falls back to default day / night colors; borderless themes (transparent key background) draw letter keys with no background, the space key as a pill (`key[code=32]` background) and the enter key as a circle). Text on the cards ("A" / "?123" / "English" or "ب" / "؟١٢٣" / "عربي") uses `uiString`, so it follows the app language. Selection logic and the bottom test keyboard are unchanged.

Custom themes list preview (2026-12-14, untested): `UiCustomThemesScreen` (the list, not the editor) now has `previewFieldVisible = true`, so the test field and keyboard show under the cards and tapping a card shows the applied theme on the keyboard (same as Ready themes).

Custom theme names + sharing (2026-12-14, commit 746199c, untested, not compiled): `UiCustomTheme.name` (optional, max 30, edited with a text field at the top of the editor, saved with the theme, shown under the card). Card icons are 24dp and always laid out from the right: share, edit, delete (`CompositionLocalProvider(LocalLayoutDirection provides Rtl)` around the Row). Share = `UiThemeShare.export` (`ime/uikb/UiThemeShare.kt`): a zip `NAME.uikbtheme` in `cacheDir/ui_shared/` (FileProvider path `ui_shared`, authority `${packageName}.provider.file`) holding `uikb_theme.json` (format `uikb-theme`, version 1, name, light) FIRST and one `SLOT.jpg` per picture; sent with ACTION_SEND, mime `application/vnd.uikeyboard.theme+zip`. Receiving: manifest filters of `FlorisAppActivity` (VIEW content + SEND) accept that mime (besides the old extension mime / octet-stream; labels now `ui__import__label`); `FlorisAppActivity` LaunchedEffect asks `UiThemeShare.isThemeFile` (zip with the marker entry) before the old extension import; `UiThemeShare.import` validates (max 40 entries, 6 MB per entry, 30 MB total, only `SLOT.jpg` names, every picture must decode, max 4096 px side, at least one picture), never replaces a theme, skips an identical theme (SHA-256 of letter color + pictures: result "already had" and the saved one is applied), otherwise saves a new theme; then `uiApplyCustomTheme` (public in `UiCustomThemesScreen.kt`, same logic as tapping a card), navigates to the custom themes page (only when the IME is set up) and shows `ResultCardDialog` (added / existed / invalid).

Backup + font card (2026-12-15, commit 1b8e7f7, untested, not compiled): Back up / Restore no longer offer keyboard/theme extensions (`Backup.FilesSelector.imeKeyboard/imeTheme` removed; old backups' extension folders are ignored). New options: custom themes (`customThemes`: one `.uikbtheme` per theme in `custom_themes/`, written by `UiThemeShare.writeTo`, restored through `UiThemeShare.import`, so identical themes are skipped; "erase" mode calls `UiCustomThemes.deleteAll`; a dangling `uiCustomThemeId` is cleared) and prediction word base (`learnedWords`: `learned_words/ui_learned.txt`, `UiLearned.exportTo` / `mergeFrom` keeping the higher count and later time, replace when erasing). Both rows show on restore only when the file contains them. The font section (Settings > Appearance) is now a card (`KeyboardFontSettings.kt`, no outline on the preview box). Changelog card added (the family joke line is Arabic only at Khaled's request).
Lessons: a string value starting with `?` or `@` must be escaped in strings.xml (`\?123`); no early `return@key` inside a compose `key {}` block (D8 NON_LOCAL_RETURN error).

Theme picker redesign + Add menu (2026-12-15, commit see changelog, untested, not compiled): day/night theme cards (`ThemeManagerScreen.kt`) now show 3 keys with the traced `UiIcons.KeyGlyph` (vertical), a space key (`SpaceGlyph`) and an enter key (`EnterGlyph`) in the theme's colors; borderless themes draw only glyphs (space keeps its background); under each card a sun (day screen) / moon (night screen) icon replaces the name; group titles are "UI keyboard theme" and "UI keyboard theme (Material You)" (ids ending ".my"); the card letters/language strings are no longer used. Custom themes page: "Add" pill opens a menu with "New" (`UiIcons.NewCircle`) and "Add from storage" (`UiIcons.ImportTray`; OpenDocument `*/*`, `UiThemeShare.isThemeFile` + `import`, applies the theme, `ResultCardDialog`).

Picker fixes (2026-12-15, untested, not compiled): theme cards are drawn left to right (`LocalLayoutDirection` Ltr: space left, enter right, check mark top right); the icon under a card is a moon for a dark card and a sun for a light one (`palette.window.luminance() < 0.5f`) on both day and night screens; custom theme cards have three equal pills (`CardPill`: share, edit, delete in red tint) under the picture instead of small round icons on it (still laid out from the right).

## Pending / open
- The live translator idea was dropped by Khaled (2026-11-23). Do not propose it again unless he asks.
- The "100 times more frequent" rule in `UiDictionary.corrections` may need tuning if corrections feel too eager.
- Cloud AI features for the keyboard were discussed and not chosen (he chose on-device suggestions).
- Saved e-mail address suggestions in e-mail fields (with optional auto-save) were planned and then dropped by Khaled (2026-11-28, "not practical"). Nothing was built. Do not propose again unless he asks.
- Egyptian-dialect words for the Arabic dictionary (arz Wikipedia / egyptian-dialogue / filtered YouTube-comments corpus) were discussed and dropped by Khaled (2026-11-30). Nothing was built. Do not propose again unless he asks.

- Liquid-glass keyboard effect (like github.com/SenthilOMG1/LiquidGboard, a GPL-3.0 Gboard patcher: do NOT copy its code): POSTPONED by Khaled (2026-12-15). Idea if revived: an optional switch in Appearance (default off): translucent glass keys with a bright rim, translucent keyboard background and, on Android 12+ only, real window blur (`setBackgroundBlurRadius`, needs a translucent IME window and cross-window blur allowed by the phone; what is behind the keyboard is usually only a plain background because the app is pushed up). Mock images (Android 11 vs 12) were sent. Risk: IME window changes cannot be tested without a compiler. Earlier glass attempts (home, theme, card button) were rejected by him: ask what he disliked first.
- Translator (like Samsung's): POSTPONED again by Khaled (2026-12-03, no code written); he says it will most likely use ML Kit later. Findings so far: ML Kit `com.google.mlkit:translate:17.0.3` (minSdk 23, ~30 MB per language pack, models are downloaded dynamically from Google, cannot be bundled or imported by hand, RemoteModelManager lists/downloads/deletes, requireWifi supported, quality 'casual and simple'); it needs network to download packs, so the INTERNET permission (the app has none) may be added by the library: check the merged permissions after a build. Khaled does NOT want a separate extension app. Options he was given: (1) one app with the permission, (2) two build variants of the same app (one without translator and without internet, one with both), (3) postpone. Cloud translation (Gboard style, Cloud Translation API: first 500k chars/month free, then $20 per 1M chars, needs an API key) was dropped by him. Open-source alternative without internet (Opus-MT ONNX int8 from Xenova/opus-mt-ar-en and en-ar: encoder_model_int8 51.6 MB + decoder_model_merged_int8 58.9 MB per direction, user imports the files with a file picker) was explained; big and risky because the engine (tokenizer, decoding) would be written without a compiler. Planned design if revived: section "المترجم" in main Settings (language packs list: download/delete, Wi-Fi only switch), translate action in the logo grid (he will send the icon), panel with from/to languages + swap, text taken from the input field and the translation inserted directly into it (his decision 2026-12-02). Mock images were sent. Not verified: whether ML Kit sends usage data to Google (needed for the privacy page). DESIGN DECISION (2026-12-03): Khaled wants the translation to look like Samsung Keyboard's (his screenshot: Samsung_Notes, 2026-12-02): a translation bar ABOVE the suggestion row while the letter keyboard stays visible (close X on the left, rounded text field with the typed text, language chip such as EN on the right), the translation is inserted directly into the text field; NOT a separate full panel (this replaces the panel mock that was sent). The screenshot is only in the chat attachments, so ask him to resend it if needed.

## Git notes
- A stop hook may warn that a branch has "unpushed commits and no remote branch" even after a successful push. Check
  with `git ls-remote --heads origin`; running `git fetch origin +BRANCH:refs/remotes/origin/BRANCH` fixes the warning.
- Claude's session cannot delete remote branches (git and API deletes are refused); Khaled deletes them in GitHub.
- Commit messages end with the `Co-Authored-By` and `Claude-Session` lines the session asks for.

## Keep this file current
At the end of every task, update "Done so far" and "Pending / open" in a few lines (this file only, not the README).
