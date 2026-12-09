# Changelog

All notable changes are listed here. Format based on Keep a Changelog.

## Unreleased

### Security
- Encrypt saved passwords with the Android Keystore, disable backups.
- Session cookie gets SameSite=Lax and Secure under HTTPS.
- Sandbox CSP on inline previews.

### Build
- CI runs unit tests and a debug build on every pull request.
- Release workflow pins actions by SHA, runs tests, and sets the version from the tag.
- Dependabot for GitHub Actions and Gradle.

### Docs
- Rewritten README, added SECURITY.md and this changelog.
