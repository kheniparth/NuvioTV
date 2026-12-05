# Nuvio progress

Last updated: 2026-12-05. Single source of truth for picking the work back up with any agent.
Update it at the end of every work session (see [AGENTS.md](AGENTS.md)).

## Goal
Fork the official Nuvio apps, add the Live TV feature and its provider settings from Nuvio Enhanced, keep
merging upstream, and ship builds for Android TV / Chromecast and Windows + macOS M1. Full plan:
[LIVE_TV_PORT_PLAN.md](LIVE_TV_PORT_PLAN.md).

## Repos and checkouts (all in WSL Ubuntu on "beast")
| What | GitHub | Base branch | Checkout |
|---|---|---|---|
| TV fork (this repo) | kheniparth/NuvioTV (upstream NuvioMedia/NuvioTV) | `dev` | `~/nuvio/nuvio-tv` |
| Factory's own checkout of the TV fork | same | `dev` | `~/nuvio/factory/nuvio-tv` (do not edit by hand, see Gotchas) |
| Desktop fork | kheniparth/NuvioDesktop (upstream NuvioMedia/NuvioDesktop) | `Dev` | `~/nuvio/nuvio-desktop` |
| Enhanced (reference source, read only) | luqmanfadlli/NuvioMobile-Enhanced | `enhanced` | `~/nuvio/nuvio-enhanced` |
| Earlier Windows build of Enhanced | | `windows-desktop` | `~/nuvio/nuvio-win` |
| Built APKs | | | `~/nuvio/apks/` |

Board: https://github.com/users/kheniparth/projects/2 (gh needs `gh auth refresh -s read:project` to read it).

## Past work
- 2026-11-17: Forked both apps. Wrote LIVE_TV_PORT_PLAN.md. Factory set up on the TV fork (`.factory/`).
- 2026-11-17: Live TV steps 1-11 (issues #2-#15) all merged: data layer, settings storage and screen, Channels,
  Guide, in-player channel switching, Sports (more leagues), On Demand, live preview, bootstrap script
  (`scripts/livetv-bootstrap.sh`), upstream sync script (`scripts/upstream-sync.sh`). Upstream synced (PR #29).
  APK `~/nuvio/apks/nuvio-tv-livetv-20261117.apk`.
- 2026-11-17/18: Bugs from the first real-device test fixed and merged: #37 channel switch 404 (PR #43),
  #38 Sports never loads (PR #41), #39 no EPG/logos (PR #42), #40 preview as a side panel (PR #44),
  bootstrap on fresh installs (PR #36).

- 2026-11-18/20: Follow-up fixes merged: #59, #64, #70-#75, #79-#82 (see Current state). Remaining work
  filed as #83-#85 and desktop briefs D1-D8; queued on Paperclip.
- 2026-11-20: #85 TMDB key done: Parth added `TMDB_API_KEY` to the factory props; agents added a missing-key
  guard in `app/build.gradle.kts` (PR #90, merged `56d94fb8e`).
- 2026-11-21: TEC-51 Sports timeout fixed (PR #89) and TEC-52 offline Live TV error finished with the fail-fast
  follow-up (PR #95); both merged into `dev` after Tester3 passes.
- 2026-11-27: TEC-421 install/update over network ADB merged (PR #100): `scripts/tv-install.sh` installs the
  signed release with `adb install -r`, never uninstalls, and keeps the signed-in account. TEC-426 added the
  no-direct-Stalker rule to AGENTS.md (PR #101).
- 2026-11-27/28: TEC-427 shell-gated Live TV import provider (PR #102) and TEC-428 `scripts/tv-livetv.sh`
  (PR #103) merged. The run-as `livetv-bootstrap.sh` / `.py` and their proto test were deleted because they
  only worked on debuggable builds. Signed release builds now take the M3U/Xtream proxy sources from
  `/mnt/d/stalker/.env` over `content call`, with no typing, no uninstall and no re-login (LiveTvImportTest
  10/10).

- 2026-12-03: Detail page showed "Source addon sufficient" for stalker items: a catalog-side lookup stayed in the
  shared in-flight map and reached callers with no source addon. Flights are now keyed by source too
  (branch `fix/meta-source-sufficient-leak`). Signed build of the branch (PR #109) installed on the
  Chromecast with `tv-install.sh`; owner verified on the TV. Default `adb` (port 5037) hung that day;
  `ADB_SERVER_SOCKET=localfilesystem:/tmp/adb-custom.sock` reached the TV.
- TEC-364 in-app updater owner merged (PR #110, commit `7ea3963ce51302b8f17104deebb75cd85240f305`): full builds
  now default `GITHUB_OWNER="kheniparth"` and `GITHUB_REPO="NuvioTV"`, so the updater checks the fork's GitHub
  Releases instead of upstream NuvioMedia's. The stable and beta channels both work; both release paths keep
  working and all existing updater tests pass. Unit tests pin behaviour: same tag is not newer, beta tag sorting
  and selection work, dismissals track per-tag, and failure paths don't crash.

## Current state (2026-12-05)
- TEC-365 local release pipeline scripts are on `dev` (PR #98, merge `1ea232830`): `scripts/init-release-key.sh`
  and `scripts/release-local.sh`. Tester3 batch TEC-414 failed on two script bugs (second `main` worktree + APK
  path pointing at the source worktree instead of `$HOME/nuvio/factory/build/<name>/`); both were fixed, and
  PR #98 merged after the tester re-run. A dry run on a scratch `main` built five signed release APKs and
  published nothing. Tag conflict `1.2.0-beta.3` (local-only) is escalated as TEC-417 — do not delete or
  bump here. Keystore stays under `/mnt/d/secrets/nuvio` (never commit). Next: `dev`→`main`, then the first
  real release N.
- Signed release build Live TV sources work off `/mnt/d/stalker/.env`: `scripts/tv-livetv.sh` imports the
  M3U/Xtream proxy through the app's shell-gated provider, so an `adb install -r` no longer needs `run-as`,
  typing, an uninstall or a re-login. An unchanged rerun reports "already up to date" and writes nothing.
- TV fork `dev` has the full Live TV feature plus every fix filed so far. All Live TV issues through #82 are closed:
  Sports load (#70), category-left layout (#71), Guide names and focus (#72, #81), episode sort latest-first (#74, #80),
  CH+/CH- and Page Up/Down (#75), orange copper test icon (#79), Stalker stream release and 403 retry (#82),
  release builds keep Live TV settings (#52). Apart from the TEC-76 batch, none of these has had one combined
  release-build pass on a device yet (TEC-6).
- TEC-51 Sports fixed on `dev` (PR #89, merge `17a46a13f`): the ESPN fan-out is cut to today+tomorrow, scores
  and channels load in parallel, and the load budget is 15 s, so games render in 4–5 s instead of the
  "Couldn't load scores" timeout. Tester3 passed (Sports unit tests 16/16).
- TEC-52 Live TV offline fixed on `dev` (PR #88, merge `08fba9cd7`; fail-fast follow-up PR #95, merge
  `3e82305a5`): a DNS/connection failure shows "No connection — check your network" after the first load
  attempt (9.4 s on the emulator, was 75 s). Tester3 passed steps 1–2; the 403 recovery path was unchanged
  but could not be re-observed because the source issued no 403 that session. The fail-fast lives in the
  shared player load policy, so a VOD DNS/connection failure also stops retrying the same URL.

- #85 TMDB key closed: the factory props now have `TMDB_API_KEY`, and a missing or blank key warns
  `TMDB_API_KEY missing: metadata will not load` on debug while `:app:assembleFullRelease` fails (PR #90).
- TEC-542 sidebar D-pad focus fix merged (PR #105, merge `917fd0da8`): when Live TV is enabled, the user can now
  press D-pad down from Sports and reach Settings. Sidebar items scroll into view when focused on both modern and
  legacy implementations. Emulator acceptance tests 1–5 all pass.
- TEC-542 follow-up: UpstreamSyncScriptTest stabilized (commits `47e344ac0`, `b9310e6c9`): isolated the test's
  dated branch name and inherited `GIT_*` environment variables to prevent collisions during parallel / full builds.
  Full build.sh PASS (179s).
- Real-TV testing is on hold (owner); emulator only, TV steps are queued as owner tests.
- Desktop fork: Live TV data layer, settings page and `scripts/desktop-livetv.sh` are merged on `Dev` (see
  `~/nuvio/nuvio-desktop/PROGRESS.md`). GitHub Issues are disabled on the fork; remaining desktop work is
  tracked on the Paperclip board (paperclip.kheni.site, company TechMuzz).
- Work is now also queued on Paperclip (Parth's agent board). Paperclip tasks for NuvioTV link the GitHub issue;
  check the issue's labels and open PRs before starting so the factory and Paperclip agents don't both build it.

## Next steps
1. TEC-365: promote `dev`→`main` and cut the first signed release N (after the TEC-417 tag decision).
2. #83 one combined release build (`:app:assembleFullRelease`, which now needs `TMDB_API_KEY` in
   `local.properties`) and test pass of everything merged 2026-11-19/20, emulator now, Chromecast steps queued.
   Failures become new bug issues.
3. #84 revert the orange test icon (#79) after Parth signs off a stable build (`later`).
4. Merge upstream into both forks before each round (`scripts/upstream-sync.sh` for TV), test upstream's new
   features along with ours.
5. Desktop fork Live TV, remaining: D4 Channels + nav + libmpv playback with headers, D5 Guide/Sports/On
   Demand, D6 in-player channel switching, then D7 Windows packaging and D8 macOS arm64 build in CI. D1-D3
   (fork setup, data layer + storage, settings page) and the `desktop-livetv.sh` source script are merged.
   Do not merge Enhanced into it (~1,050 compile errors). Bring the TV fixes over
   (Stalker one stream per MAC, ESPN one day at a time, category-left layout, Down = next channel).

## How to build and test (TV)
- Checks: `bash .factory/build.sh` (Gradle in WSL on a native-disk copy: `:app:assembleFullDebug
  :app:testFullDebugUnitTest`). One Gradle build needs ~13 GB of WSL's ~23 GB: never run two at once.
- `:app:assembleFullRelease` fails with `TMDB_API_KEY missing: metadata will not load` when the key is absent or
  blank; debug builds only warn and still run.
- Debuggable APK: build with `-Pdebuggable=true`. Package `com.nuviodebug.com`.
- adb: WSL `~/Android/Sdk/platform-tools/adb` only.
- Devices: Android TV emulator in WSL (AVD `nuvio_tv`, `emulator-5554`, run it as a long-lived background job);
  Chromecast with Google TV at 192.168.2.10 (adb TLS: `adb mdns services`, then `adb connect <ip:port>`).
- Live TV sources: `NUVIO_TV_IP=<tv> scripts/tv-livetv.sh` (or `NUVIO_TV_SERIAL=emulator-5554`, plus
  `NUVIO_PACKAGE=com.nuviodebug.com` for debug builds) reads `/mnt/d/stalker/.env` and imports the M3U/Xtream
  proxy sources through the app's shell-gated provider. It works on the signed release build with no `run-as`
  and writes only Live TV settings, so an unchanged rerun reports "already up to date". Rerun it after
  onboarding or an update that clears Live TV settings; `--dry-run` prints the masked payload and sends
  nothing. Builds older than TEC-427 have no import provider and are reported as such.
- Saved login: `~/nuvio/nuvio-enhanced/scripts/tv-login.sh` types NUVIO_EMAIL/NUVIO_PASSWORD from that repo's
  `.env` into the sign-in screen over adb. Signing key: `keystore/debug.keystore` in nuvio-enhanced.
- Upstream: `bash scripts/upstream-sync.sh` from a clean `dev` (creates `sync/upstream-YYYYMMDD`, runs checks,
  does not push).

## The factory
- Lives in `.factory/` (see `.factory/README.md`, `FLOW.md`). Windows task `nuvio-tv-tick` runs the router every
  10 min: Cursor and DeepSeek implement issues labelled `implement`, a Claude review run reviews and merges.
- Status: `bash ~/nuvio/factory/nuvio-tv/.factory/status`. Pause: `.factory/freeze`. UI: `.factory/ui/tui.py`.
- Labels are intents (`architect`, `implement`, `review`, `later`, `owner-check`), never worker names.
- Worker rules: `.factory/AGENTS.md`; PR handoff format: `.factory/handoff.md`.

## Decisions (do not reopen)
- Live TV code lives in `com.nuvio.tv.livetv`; upstream files change only at wiring points (listed in
  LIVE_TV_PORT_PLAN.md) so upstream merges stay cheap.
- UI is rewritten with NuvioTV's TV components; Enhanced's phone UI and `tvFocus*` hacks are not ported.
- Stalker content inside normal title streams goes through the stalker bridge Stremio addon, not Live TV.
- Never change native player library versions or upstream workflows. Never touch `NuvioMedia/*` on GitHub.
- No testing on the real TV / Chromecast (owner hold from 2026-11-18 02:07 UTC, until the owner says otherwise).
  Use the emulator and queue TV tests as "Owner tests" in the PR handoff.

## Gotchas
- The Stalker MAC allows one stream at a time: a second device gets HTTP 403.
- Screencap of hardware-decoded video is black on the Chromecast; check `dumpsys media_session` instead.
- Never leave uncommitted edits in `~/nuvio/factory/nuvio-tv`: they break the review run's `git pull --ff-only`.
- Never run the router by hand near a scheduled tick (:01/:11/:21...); two routers race. Run it from a Windows
  cwd (C:\), not `\\wsl.localhost`.
- A dead worker leaves its `issue-N.txt` marker in `%USERPROFILE%\.claude\scheduled-tasks\nuvio-tv\dispatch`,
  so the issue is never retried: delete the marker.
- `CLAUDE.md` and `scripts/*` are gitignored upstream (whitelisted scripts excepted); agent rules go in AGENTS.md.

## Secrets (never commit)
`/mnt/d/stalker/.env` (Stalker host, MAC, addon token), nuvio-enhanced `.env` (login), keystores and their
passwords, `local.properties` (includes `TMDB_API_KEY`; factory copy is
`~/nuvio/factory/NuvioTV.local.properties`), release signing at `/mnt/d/secrets/nuvio/nuvio-release.jks` and
`/mnt/d/secrets/nuvio/release.env` (created by `scripts/init-release-key.sh`).
