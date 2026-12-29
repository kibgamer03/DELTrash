# DELTrash release signing

The release workflow expects these GitHub Actions repository secrets:

- `DELTRASH_KEYSTORE_BASE64` — Base64 contents of the private `.jks` file.
- `DELTRASH_STORE_PASSWORD` — keystore password.
- `DELTRASH_KEY_ALIAS` — key alias.
- `DELTRASH_KEY_PASSWORD` — private-key password.

Create each secret in GitHub:
`Repository → Settings → Secrets and variables → Actions → New repository secret`.

On Windows PowerShell, convert the downloaded keystore to Base64:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes(".\\DELTrash-release.jks"))
```

Copy the complete output into `DELTRASH_KEYSTORE_BASE64`. Do not commit the keystore,
passwords, or Base64 output to the repository.

Increase `versionCode` in `app/build.gradle.kts` before every release.

Keep a secure offline backup of the keystore and both passwords. If the keystore
is lost, future APKs cannot update installations signed with this key.
