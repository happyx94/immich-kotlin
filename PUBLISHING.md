# Publishing

Releases go to Maven Central through the Central Portal (`com.vanniktech.maven.publish`), triggered by pushing a
`v*` tag. `.github/workflows/release.yml` skips the publish step when the secrets below are missing.

Repository secrets:

| Secret | Value |
| --- | --- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token username |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token password |
| `SIGNING_KEY` | ASCII-armored private GPG key |
| `SIGNING_KEY_PASSWORD` | the key's passphrase |

Release steps:

1. Update `CHANGELOG.md` and the version table in `README.md`.
2. `git tag v0.1.0 && git push origin v0.1.0`
3. Check the Release workflow, then <https://central.sonatype.com/artifact/io.github.happyx94/immich-kotlin>.

Local check: `./gradlew publishToMavenLocal` (unsigned unless `signingInMemoryKey` is set).
