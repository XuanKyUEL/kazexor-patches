# Patch Compatibility Inventory

`scripts/portfolio_compatibility_report.py` reads the release-generated `patches-list.json` and summarizes each package channel's patch count, declared stable versions, any-version wildcard targets, and experimental versions. CI appends the highest patch-count applications to its run summary and fails when a compatibility target is malformed or a stable target omits a required version value. Morphe's intentional null-version wildcard is reported separately.

The report describes versions declared by this repository. It does not claim that a declared version is the newest upstream app release. `docs/compatibility/version-sources.json` maps all 52 package channels to a public store or official app page. The weekly watcher in `scripts/upstream_version_watch.mjs` records observed version and listing changes and opens, updates, or closes one review issue as channels need attention. It never edits compatibility declarations.

Google Play version data uses an unofficial scraper; the source registry uses Portugal for TikTok Lite because its public listing is available there. YouTube VR uses its official Meta Quest Store page, and Telegram's direct APK uses its official Android download page. Those two pages do not publish an Android version in page metadata, so the watcher reports their version as unreported instead of inventing one. Some Play listings also report `Varies by device`. A listing update or a newer version is a triage signal; confirm the upstream APK and patch behavior before changing a target. Scheduled runs keep a machine-readable snapshot in `docs/compatibility/upstream-version-snapshot.json`.

Run it locally:

```bash
python scripts/portfolio_compatibility_report.py --root .
```

The JSON form is available for automation:

```bash
python scripts/portfolio_compatibility_report.py --root . --json
```

Run a read-only upstream check locally (requires network access):

```bash
node scripts/upstream_version_watch.mjs --output build/upstream-version-report.json
```
