# Agent Execution Policy

All automated and human engineering sessions in `k4z3x0r/kazexor-patches` operate under the permanent 40-rule constitution recorded in [`AGENTS.md`](../AGENTS.md).

Key operational invariants:
1. All development targets `dev`; `main` receives changes exclusively through reviewed `dev -> main` pull requests.
2. Prefer 24–48 hours of development pre-release observation before stable promotion (unless a documented urgent hotfix requires a shorter window).
3. Never fabricate test evidence, APK hashes, signing certificates, or Morphe catalog status.
4. Never commit, print, or upload signing keys, keystore passwords, or user private data.
5. Never install over, clear, or uninstall production apps on connected test devices; use isolated clone packages only.
6. Never submit external upstream PRs or send external emails without explicit owner approval.
