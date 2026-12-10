# AGENTS.md — KazeXor Patches Engineering & Governance Rules

All contributors and automated engineering sessions operating in `k4z3x0r/kazexor-patches` MUST follow these permanent rules without exception.

## Branching & Release Governance

- **RULE 01 — Never develop directly on `main`.** `main` is strictly for reviewed stable production releases.
- **RULE 02 — All new development targets `dev`.** All features, bug fixes, documentation updates, compatibility updates, and CI changes land on `dev` (or short-lived `feature/*`, `fix/*`, `refactor/*`, `docs/*` branches merged into `dev`).
- **RULE 03 — Stable releases use the reviewed `dev` → `main` pull request.** Do not push direct commits to `main` to ship fixes or documentation updates.
- **RULE 04 — Prefer 24–48 hours of development validation before stable publication.** Wait 1–2 days after a `dev` pre-release to observe regressions and community feedback before merging the automatic `dev` → `main` PR, except for justified and documented urgent bug fixes.
- **RULE 16 — Never force push `main`.**
- **RULE 17 — Never automatically publish incomplete or unverified work.** Do not auto-merge the stable-release PR or ship an unverified stable release.

## Provenance, Originality & Upstream Ethics

- **RULE 05 — Do not distribute copied patches without clear and demonstrable substantial improvements.**
- **RULE 06 — Preserve complete upstream attribution and licensing.** Keep accurate `owner/repo` links, copyright headers, and GPL-3.0 §7(b)/(c)/(e) & third-party notices across `README.md`, `NOTICE`, `THIRD_PARTY_NOTICES.md`, and `docs/UPSTREAM.md`.
- **RULE 07 — Prefer upstream pull requests when independent maintenance would create unnecessary fragmentation.**
- **RULE 08 — Never use AI-generated rewrites to disguise copied code.** Variable renaming, formatting changes, or fingerprint rephrasing do not make a copied patch original.
- **RULE 09 — Never claim originality without adequate provenance evidence.** Document actual original vs. derivative distinctions in `docs/PROVENANCE.md`.

## Quality, Documentation & Verification

- **RULE 10 — Every distributed patch requires applicable verification.** Run Gradle build/tests, `AnimalSniffer` API 26 checks, all 18 CI gates, and Morphe CLI / ART verification where stock APKs are available.
- **RULE 11 — Keep `README.md` concise and synchronized with actual contents.** Reflect exact live counts from `patches-list.json` and avoid marketing bloat or outdated claims.
- **RULE 12 — Document genuinely original functionality and significant improvements clearly.**
- **RULE 13 — Do not publish inaccurate compatibility claims.** Separate declared targets, automated checks, and actual hardware testing honestly.
- **RULE 14 — Investigate community feedback and reported defects promptly.**
- **RULE 15 — Never fabricate test results or engineering evidence.** Record exact statuses (`PASS`, `FAIL`, `NOT_RUN`, `BLOCKED`, `NOT_APPLICABLE`) backed by real command output.
- **RULE 18 — Prioritize community value, originality, quality, security, and maintainability over patch counts.**

## Technical Safety Invariants

- **Non-Root & Policy Purity:** Zero `su`, Magisk, KernelSU, LSPosed/Xposed, `Runtime.exec`, `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`; zero paid-tier, Widevine DRM, Play Billing, watermark, or View-Once bypasses; fail-closed Chess.com live-match fair play.
- **Zero Hardcoded Obfuscation:** No hardcoded `LX/*`, `Lp/*`, or `0x7f......` hex IDs; guard `RETURN_VOID` parameter hooks via `ReturnVoidSafety` / `ReturnHookSafety`; outline Android API 28+ calls; keep Discord `bootstrap.js` strictly 7-bit ASCII ES5.
