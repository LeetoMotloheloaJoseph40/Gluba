# Security
- HTTPS only; links other than web links are never opened.
- The Jamendo Client ID is injected at build time. It is not in the source, but can be extracted from any APK. The Client Secret is never used.
- The limit of 10 searches per minute is per app session. It reduces accidental overuse but cannot stop someone who copies the Client ID.

Report vulnerabilities privately through the repository's Security tab.
