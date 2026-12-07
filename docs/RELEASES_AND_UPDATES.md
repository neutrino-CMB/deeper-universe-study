# Release and update strategy

NEXUS is currently distributed as a GitHub Actions debug APK for testing. A successful CI build is not an installable update channel by itself.

## Requirements before in-app update checks ship

1. Create a persistent Android release-signing key. Keep it in GitHub Actions secrets (never commit the keystore, passwords, or signing material).
2. Build release APKs with the same signing identity for every version. Android only accepts an in-place APK update when package identity and signing certificate match.
3. Publish versioned APKs and release notes to GitHub Releases. Attach SHA-256 checksums.
4. Add an in-app update check that reads the latest stable GitHub Release, compares version codes, and shows a quiet update prompt.
5. Download the release APK through Android DownloadManager or an equivalent safe download flow, verify its checksum, then hand off to the Android package installer.
6. The user must confirm installation. Android does not permit an ordinary app to silently install its own update. On Huawei devices, the system package installer and the user's install-permission settings also apply.
7. Keep a manual GitHub Releases download path available if the in-app flow is unavailable.

## Current status

- GitHub Actions currently builds a debug APK artifact for testing.
- Persistent release signing, versioned GitHub Releases, checksum verification, in-app update checking, and installer handoff are not implemented yet.
- Do not describe NEXUS as auto-updating until the signed release pipeline and device tests are complete.
