# Contributing

Contributions are accepted under the [MIT license](../LICENSE). Vulnerabilities: [SECURITY.md](SECURITY.md).

Issues and pull requests from outside are closed until version 0.0.1 of Ariane.

One subject per pull request, a title such as `feat(core): add the lock file`, and a test that failed before a fix. Everything is written in English.

## Checks

```bash
scripts/check-wrapper.sh
./gradlew check
```

A new library changes `gradle/verification-metadata.xml` in the same pull request, with its reason.
