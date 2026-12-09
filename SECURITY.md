# Security

## Reporting a vulnerability

Please use GitHub's private vulnerability reporting on this repository (Security tab, Report a vulnerability). Do not open a public issue for security problems.

## Threat model

ShareWith serves files you choose to people on your local network. It is built for trusted or semi-trusted Wi-Fi.

In scope:

- Another device on the same network trying to read files you did not share.
- Guessing the password or hijacking an approved session.
- Path traversal out of a shared folder.

Out of scope:

- Someone who can already read your network traffic when HTTPS is off.
- A rooted or compromised phone.
- Files you chose to share.

## Protections

- Paths are rejected if they contain `..` or leave the shared root after canonicalization.
- Login is limited to 5 attempts, then locked for 60 seconds per IP.
- Password comparison is constant time. CSRF token on the login form.
- Sessions are random UUIDs, bound to the client IP, and expire after 1 hour.
- Session cookie is HttpOnly and SameSite=Lax, and Secure when HTTPS is on.
- Saved passwords are encrypted with an Android Keystore key. Backups are disabled.
- Folder ZIP downloads are capped in depth and file count.
- Inline previews are served with a sandboxing Content-Security-Policy.

## Known limits

- HTTP is the default. Passwords and cookies are readable on the network unless you enable HTTPS.
- Open mode has no authentication by design.
- The app requests all-files access, so it cannot be published on Google Play.
