# Contributing

Keep changes small and focused.

- **Bugs**: open an issue with your Immich server version, the call you made and what came back. Redact API keys,
  tokens and server URLs.
- **Generated code**: don't edit `client/src/generated` by hand. Change `scripts/regenerate.sh` or
  `scripts/postprocess.py`, run `./scripts/regenerate.sh "$(cat spec/IMMICH_VERSION)"` and commit the result. CI
  fails if the generated sources don't match.
- **Pull requests**: one topic per PR, with a test (`client/src/test` uses OkHttp's MockWebServer). Run
  `./gradlew build` first.

By contributing you agree that your contribution is licensed under the Apache License 2.0.
