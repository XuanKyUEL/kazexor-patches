# KazeXor Cryptographic Signing Policy

## Trust Domains

1. **Local Android Test APK Signing (Isolated QA)**
   - Keystore location: outside Git repository (`%USERPROFILE%\.kazexor\signing\kazexor-local-test.jks`), PKCS12, RSA-4096, `SHA256withRSA`, restricted via Windows ACL (`icacls`) to the local maintainer account only.
   - Public certificate SHA-256 fingerprint: `8B:B9:93:86:FA:22:C8:8B:79:6F:90:B9:E0:D0:35:C2:AF:01:5E:A6:2D:F4:E1:E5:96:BA:20:8F:B0:1E:17:D0`.
   - Workflow: `morphe-cli.jar patch --validate` -> `zipalign -p 4` -> `apksigner sign` -> `apksigner verify --verbose --print-certs`.
   - Never commit keystores or passphrases to Git; never echo passphrases to stdout/logs.

2. **Morphe Patch Bundle (`.mpp`) Production Release Signing & Attestation**
   - Managed strictly in `.github/workflows/release.yml` using GitHub repository secret `MORPHE_SIGNING_KEY` (when configured) and `actions/attest-build-provenance@v4` (SLSA/Sigstore GitHub Artifact Attestations).
   - Never replace an established production signing identity without explicit owner approval.
   - Untrusted pull requests (`pull_request` trigger in `ci.yml`) have `contents: read` only and cannot access `MORPHE_SIGNING_KEY`.

3. **Git Commit & Tag Signing**
   - Preserve the maintainer's existing Git identity and signing configuration without overriding it.
