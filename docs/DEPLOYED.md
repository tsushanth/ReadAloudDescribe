# Deploy notes (Google Play, com.listenai.describe)

The app is not live in production yet: versionCode 11 sits on production as a draft
because the production track has no countries selected (see below).

## 0.3.6 (versionCode 15): 2026-12-31 ~06:00 UTC, production 100%, SENT for review
- Built on the Mac mini from main cba9ba70 (PR #18, squash; tree equal to the built branch). AAB sha256 68d2246eb84ef864...
- Fixes the Dec 24 rejection (Broken Functionality: users cannot scroll): the main screen Column had no verticalScroll, so the
  shared image's description and Read aloud were unreachable. Build 14 failed this on the S22 and was replaced, never sent.
- Phone checks (S22, .prtest from the same tree): scroll, Gallery share + describe + Read aloud/Stop, no freeze while describing
  (p99 46 ms), monkey 1500 clean. Record: release-checks/com.listenai.describe/15.json (pass).
- Uploaded with play-submit.py; Play refused auto-send, so the edit was saved and "Send 3 changes for review" pressed in
  Play Console (the release plus the pending 177 countries + rest of world). Feed entry kreative-koala-legal #426.
- Rollback: fix forward as 16.

## 0.3.5 (versionCode 14): 2026-12-30 ~02:25 UTC, production SAVED, NOT SENT for review

- Play state before: production 13 (0.3.4) completed (live; 12 and 13 were not recorded here), internal 11, alpha 2.
- Main `8807cc7` (bump PR #14; detached worktree at origin/main, tree identical, llama.cpp submodule
  be4a6a63). Ships the tap-feedback audit (#13) and the shared in-app update module (#11, #12; Play prompt
  behind remote flag, default off). Bundle SHA-256
  `4b759c0e8f7864a5013bf67b6dd02f88ea20c9ca07986398c8a166dbd860b94f`, upload key ED:D1…52:F7, copy
  ~/Documents/ReadAloudDescribe-releases/0.3.5-14/.
- Production release 0.3.5 (14) at 100%, notes "Improvements and fixes.". The API refused to send it for review
  ("Changes cannot be sent for review automatically"), so the edit was committed with
  changesNotSentForReview=true. **To go live: Play Console > Publishing overview > Send changes for review.**
- Not phone-tested (S22 offline at release time); 13 JVM unit tests pass on main.
- Rollback: new versionCode from main `c04b21d`.

## Current Play state (checked 2026-12-18 22:50)

| Track | versionCode | status |
|---|---|---|
| internal | 11 (0.3.2) | completed |
| closed (alpha) | 2 (0.1.0) | completed |
| open (beta) | none | |
| production | 11 (0.3.2) | draft |

## 0.3.2 (versionCode 11): 2026-12-18

- Main `940a1d0` (PR #6), android tree `a417546691c2ef9783925888596859c638733b9e`,
  tag `play/0.3.2-11`. Bundle SHA-256
  `42ec247b0ad9591aac2e1189d184974477b6e9f0fd9832d51cbae8048cacfc07`, upload key
  ED:D1…52:F7 (same as vc10).
- Fix: the model picker radio rows were announced as "Unlabeled" (the focusable row
  node had no label of its own). They now expose a RadioButton node with content
  description "Fast model, about 640 MB download" and the checked state. Gesture and
  translate buttons say what they change. The app's own reader falls back to child
  text. 7 JVM unit tests pass.
- Smoke test: release bundle installed via bundletool on an API 34 emulator; app
  launches, uiautomator dump shows the labelled radio nodes; tapping toggles them.
- Play: the accessibility declaration is accepted (API edits work again). The API
  refused a completed production release with "Release in track targeting no
  countries"; per-release `countryTargeting` is only accepted for staged releases,
  and track country availability is read-only in the API. So vc11 was committed as
  internal `completed` and production `draft`.
- To go live: in Play Console > Production > Countries/regions, add the same
  countries as ReadAloud (com.listenai: 177 countries plus "rest of world"), then
  edit the draft release (vc11) and roll out to 100%.

## 0.3.1 (versionCode 10): released to internal testing 2026-12-18

- targetSdk / compileSdk 36. Signed release bundle built from `android/` tree
  `481cd617cc1014375479f7068ff6d2543761192c`.
- Bundle SHA-256: `bbde384f059fb4b15d27cfc062bdecec16c644c9c6c8f4869820d015718b2ae2`
- The accessibility service declares `isAccessibilityTool="true"`.
- Blocked: the Play API rejects every edit to this app, including one with no
  changes, with "Your accessibility permission declaration needs to be updated."
  The declaration has to be updated in Play Console before any upload.
- Not tested on a device. The repo has no unit tests.
- 2026-12-18: rebuilt from main `fd9cff2` (bundle SHA-256
  `dc5548cf2092ca91f26b44496f4a1dd9f6e42b515d234ab86e641ece7d1f11ec`, upload key
  ED:D1…52:F7, targetSdk 36). The bundle upload to an edit succeeded, but the commit
  (internal track, `changesInReviewBehavior=ERROR_IF_IN_REVIEW`) was refused with the
  same 403 "Your accessibility permission declaration needs to be updated." Play state is
  unchanged (internal 9, alpha 2). The declaration is still not updated.

- 2026-12-18 ~17:25: released to the internal track through Play Console on the S22
  (the API path was still refused). Built from main `afe8281` (android tree
  `481cd617cc1014375479f7068ff6d2543761192c`, same as above), bundle SHA-256
  `62ef41b5b876c61fc79f7953418e003ded0c1b34e4889d674c5584f6f601962d`, upload key
  ED:D1…52:F7. The release replaces versionCode 9; no other queued change was sent with
  it. The API read confirms `internal: completed [10]`.
- After that release the API still refused an empty edit with the same 403, so the
  accessibility declaration itself still has to be filed (as an accessibility tool) in
  Play Console before API edits work again.

After the declaration is accepted, release versionCode 10 to the closed testing track, then update the table above and tag the commit `v0.3.1`.
If anything under `android/` changed since the tree listed above, rebuild first.

## Building

Release signing needs `ANDROID_UPLOAD_STORE_FILE`, `ANDROID_UPLOAD_STORE_PASSWORD`,
`ANDROID_UPLOAD_KEY_ALIAS` and `ANDROID_UPLOAD_KEY_PASSWORD` in
`~/.gradle/gradle.properties`. Use JDK 17 and initialise the `third_party/llama.cpp`
submodule:

    cd android && ./gradlew :app:bundleRelease
