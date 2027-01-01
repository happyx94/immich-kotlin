# immich-kotlin

Unofficial Kotlin client for the [Immich](https://immich.app) API, generated from Immich's OpenAPI spec.

immich-kotlin by Lu Labs, maintained by [@happyx94](https://github.com/happyx94). Not affiliated with or endorsed
by the Immich project.

Immich ships TypeScript and Dart clients. If you write a Kotlin or Java app (Android, a desktop tool, a backend job)
you usually end up hand-writing the few endpoints you need. This library is the whole API, generated, typed, and
regenerated when Immich releases.

## Install

```kotlin
dependencies {
    implementation("io.github.happyx94:immich-kotlin:0.1.0")
}
```

JVM 8+ and Android (java.time needs API 26+, or core library desugaring below that). Depends on OkHttp 4.12 (works
with 5.x) and kotlinx.serialization.

## Versions

Each release is generated from one Immich release. Use the one that matches your server; nearby server versions
usually work since Immich rarely removes fields.

| immich-kotlin | Immich API |
| --- | --- |
| 0.1.0 | v4.0.0 |
| 0.1.1 | v4.0.1 |

The version is also in code: `IMMICH_API_VERSION`.

## Usage

```kotlin
val immich = ImmichClient("https://immich.example.com", apiKey = System.getenv("IMMICH_API_KEY"))

immich.server.pingServer()                       // ServerPingResponse(res=pong)
val albums = immich.albums.getAllAlbums()

val found = immich.search.searchAssets(
    MetadataSearchDto(isFavorite = true, type = AssetTypeEnum.IMAGE, size = 50),
)

val uploaded = immich.assets.uploadAsset(
    assetData = File("IMG_0001.jpg"),
    fileCreatedAt = OffsetDateTime.now(),
    fileModifiedAt = OffsetDateTime.now(),
)
```

Every API tag has a property on `ImmichClient` (`albums`, `assets`, `search`, `people`, `timeline`, `sharedLinks`,
...) that returns the generated class in `io.github.happyx94.immich.apis`. Models are in
`io.github.happyx94.immich.models`. Method and parameter names match the operation ids in the
[Immich API docs](https://api.immich.app/).

Auth:

- API key: `ImmichClient(url, apiKey = "...")`, sent as `x-api-key`.
- Session token: `ImmichClient(url, ImmichAuth.AccessToken(token))`, sent as `Authorization: Bearer`. Get one with
  `ImmichClient(url, auth = null).authentication.login(LoginCredentialDto(email, password))`.

Credentials are only sent to the server's own scheme, host and port, so a redirect to another host doesn't carry
them. Pass your own `OkHttpClient` as the last argument for timeouts, logging or proxies.

Calls are blocking; run them off the main thread (e.g. `withContext(Dispatchers.IO)`). HTTP 4xx and 5xx throw
`ClientException` / `ServerException` with `statusCode`. Each method also has a `...WithHttpInfo` variant that
returns the raw status and headers.

Methods that download a file (`downloadAsset`, `viewAsset`, `playAssetVideo`, ...) return a `File` in the
system temp directory. Delete it when you're done with it; it's only removed automatically when the JVM exits.

## Generated code

The sources in `client/src/generated` come from
[openapi-generator](https://openapi-generator.tech) (`kotlin`, `jvm-okhttp4`, kotlinx.serialization) and are
committed so you can read them. `scripts/regenerate.sh <immich-tag>` rebuilds them; a daily workflow does that for
new Immich releases and opens a pull request.

Choices worth knowing:

- Unknown JSON fields are ignored and unknown enum values decode to `unknown_default_open_api`, so a newer server
  doesn't break an older client.
- All integers are `Long` (Immich sends byte counts larger than `Int`), all numbers are `Double`.
- Optional fields left at their default are not sent, so the server applies its own default. Required fields that
  are nullable are always sent. Sending an explicit `null` for an optional field isn't supported yet.
- Free-form objects are `JsonElement`, and the crop/rotate/mirror edit `parameters` are a `JsonObject`.
- A few fixes are applied after generation (`scripts/postprocess.py`): dates always include seconds, unset multipart
  fields are left out, list/object multipart fields such as upload `metadata` are sent as JSON, and upload file
  names are sent as UTF-8 with quotes escaped.

## Not covered

- Coroutines/suspend APIs, Kotlin Multiplatform. The client is JVM only.
- Uploading from an `InputStream` or Android `Uri`; uploads take a `java.io.File`.
- Realtime WebSocket events (socket.io). They aren't in the OpenAPI spec.
- The JSON-lines body of `sync.getSyncStream()`; the generated method discards it. Use `httpClient` directly for it.

## License

Apache-2.0. See [LICENSE](LICENSE). The copy of Immich's OpenAPI spec in `spec/` stays under Immich's license (see
[spec/README.md](spec/README.md)) and isn't shipped in the jar. Immich is a trademark of its owners; this project
just talks to its API.
