# ReadAloud Describe release checks (`com.listenai.describe`)

Run before every Play release, on one phone: S22 (R5CT61VZ33V, 3-button nav) preferred, else Pixel 9 (41111FDAP0005H, gesture nav). About 10-15 minutes.
Test the `.prtest` build (`com.listenai.describe.prtest`: release config from the same commit as the AAB, built with `-I ~/Documents/reports/release-checks/prtest.init.gradle`). Never touch the owner's Play install of `com.listenai.describe`. Google sign-in cannot complete on a sideloaded build: use an email or throwaway test account.
Record the result with `~/.claude/scripts/release-check-record.py` (see `~/Documents/reports/release-checks/README.md`). Use the check ids below (F1..F10, C1.., X1..) as the `name` prefix, e.g. `F2 offline on launch`.
Pass everywhere means: no crash or ANR, every tap visibly does something, no raw `HTTP 4xx` / exception text, nothing tappable under the status or nav bar.

```sh
P=com.listenai.describe.prtest; S=$(~/.claude/scripts/phone-serial.sh R5CT61VZ33V)   # or 41111FDAP0005H
adb -s $S shell cmd connectivity set-chain3-enabled true                 # block THIS app's network (never airplane mode / Wi-Fi off)
adb -s $S shell cmd connectivity set-package-networking-enabled false $P
adb -s $S shell cmd connectivity set-package-networking-enabled true $P   # unblock, then: set-chain3-enabled false
adb -s $S shell cmd uimode night yes                                     # dark mode; 'night no' to undo
adb -s $S logcat -b crash -d | grep $P                                   # must be empty at the end
```

## 1. Fixed matrix (always run)

| id | Check | How | Pass |
|---|---|---|---|
| F1 | Cold start, fresh install | `adb uninstall $P` (the .prtest copy only), install the .prtest APK from the release commit, launch | first screen within 5 s, onboarding reaches the main screen, no crash |
| F2 | Offline on launch | block network, force-stop, launch | Open the app without a shared image: instructions shown; on-device model works offline once downloaded; no spinner over 10 s |
| F3 | Offline mid-action | Model download: block mid-download. A clear failure + retry, not a stuck percentage | the message shows within 15 s; the control works again after unblocking; no duplicate or lost data |
| F4 | Permission refused for good | BIND_ACCESSIBILITY_SERVICE: setup (accessibility service) and POST_NOTIFICATIONS. Deny twice ("Don't allow" both times), or `pm revoke` + `pm set-permission-flags $P <perm> user-fixed` | the tap says access is off and offers a way to Settings (app info); after allowing, the feature works |
| F5 | No app to open a link | - | skip: no link-opening taps in the core flows |
| F6 | Expired / invalid session | - | skip: no sign-in |
| F7 | Nav bar (3-button on S22, gesture on Pixel 9) | on every screen visited in this run, look at the bottom and top edges; screenshot the main screen and one sheet/dialog | no button, field or last list row under or behind the nav or status bar; lists scroll clear of it |
| F8 | Dark mode | `cmd uimode night yes`, relaunch, repeat C1 | all text and icons readable, dialogs and paywall included |
| F9 | German (long text) | - | skip: English only |
| F10 | Random-tap crash sweep (stands in for the pre-launch report) | `adb -s $S shell monkey -p $P --throttle 300 --pct-syskeys 0 -v 1500` on the .prtest package only (`--pct-syskeys 0` keeps it off system settings). Network unblocked. | the run completes; no `CRASH` / `ANR` in its output and `logcat -b crash` has nothing for $P |

## 2. Core flows

| id | Flow | Steps | Pass |
|---|---|---|---|
| C1 | Share an image | Gallery > share a photo to ReadAloud Describe | a description streams in and is read aloud; Stop stops speech |
| C2 | Blank image | Share a black image | a description or "Couldn't describe this image...", never a stuck placeholder |
| C3 | No TTS | Disable the TTS engine (pm disable-user com.google.android.tts), share an image; re-enable | speech-engine message in place of "Read aloud again" |
| C4 | Open with nothing shared | Launch from the launcher | instructions shown |

## 3. Changed in this release

Filled in by the release agent from the PRs since the last Play release (`git log <last-release-tag-or-sha>..HEAD --merges`). One row per user-visible change; ids X1, X2, ...

| id | PR | Change | Steps | Pass |
|---|---|---|---|---|
| X1 | # | | | |
