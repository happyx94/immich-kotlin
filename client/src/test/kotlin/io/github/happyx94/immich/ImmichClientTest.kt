package io.github.happyx94.immich

import io.github.happyx94.immich.infrastructure.ClientException
import io.github.happyx94.immich.infrastructure.Serializer
import io.github.happyx94.immich.models.AssetMediaStatus
import io.github.happyx94.immich.models.AssetMetadataUpsertItemDto
import io.github.happyx94.immich.models.AssetOrder
import io.github.happyx94.immich.models.AssetResponseDto
import io.github.happyx94.immich.models.AssetTypeEnum
import io.github.happyx94.immich.models.AssetVisibility
import io.github.happyx94.immich.models.LoginCredentialDto
import io.github.happyx94.immich.models.MetadataSearchDto
import io.github.happyx94.immich.models.SignUpDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

class ImmichClientTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun serverUrl() = server.url("/").toString()

    private fun json(body: String, code: Int = 200) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    private fun bodyJson(request: RecordedRequest) =
        Json.parseToJsonElement(request.body.readUtf8()).jsonObject

    @Test
    fun pingSendsApiKeyAndParsesResponse() {
        server.enqueue(json("""{"res":"pong"}"""))
        val immich = ImmichClient(serverUrl(), apiKey = "test-key")

        assertEquals("pong", immich.server.pingServer().res)

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/server/ping", request.path)
        assertEquals("test-key", request.getHeader("x-api-key"))
        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun accessTokenIsSentAsBearer() {
        server.enqueue(json("""{"major":4,"minor":0,"patch":0,"prerelease":null,"featureLevel":12}"""))
        val immich = ImmichClient(serverUrl(), ImmichAuth.AccessToken("tok"))

        val version = immich.server.getServerVersion()
        assertEquals(4L, version.major)
        assertNull(version.prerelease)

        val request = server.takeRequest()
        assertEquals("/api/server/version", request.path)
        assertEquals("Bearer tok", request.getHeader("Authorization"))
        assertNull(request.getHeader("x-api-key"))
    }

    @Test
    fun noAuthSendsNoCredentials() {
        server.enqueue(json("""{"res":"pong"}"""))
        ImmichClient(serverUrl(), auth = null).server.pingServer()
        val request = server.takeRequest()
        assertNull(request.getHeader("x-api-key"))
        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun keyIsNotSentToAnotherHostOnRedirect() {
        val other = MockWebServer()
        other.start()
        try {
            other.enqueue(json("""{"res":"pong"}"""))
            server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", other.url("/api/server/ping")))
            val immich = ImmichClient(serverUrl(), apiKey = "test-key")

            assertEquals("pong", immich.server.pingServer().res)

            assertEquals("test-key", server.takeRequest().getHeader("x-api-key"))
            assertNull(other.takeRequest().getHeader("x-api-key"))
        } finally {
            other.shutdown()
        }
    }

    @Test
    fun listAlbumsSendsQueryAndToleratesUnknownFieldsAndEnumValues() {
        val albumId = UUID.randomUUID()
        server.enqueue(
            json(
                """
                [{
                  "albumName": "Trip",
                  "albumThumbnailAssetId": null,
                  "albumUsers": [],
                  "assetCount": 3000000000,
                  "createdAt": "2026-01-02T03:04:05.678Z",
                  "description": null,
                  "hasSharedLink": false,
                  "id": "$albumId",
                  "isActivityEnabled": true,
                  "isPinned": false,
                  "shared": false,
                  "updatedAt": "2026-01-02T03:04:05+02:00",
                  "order": "some-future-order",
                  "fieldAddedInAFutureRelease": {"nested": [1, 2]}
                }]
                """.trimIndent(),
            ),
        )
        val immich = ImmichClient(serverUrl(), apiKey = "k")

        val albums = immich.albums.getAllAlbums(isShared = true)

        val album = albums.single()
        assertEquals(albumId, album.id)
        assertEquals("Trip", album.albumName)
        assertEquals(3_000_000_000L, album.assetCount)
        assertNull(album.description)
        assertEquals(AssetOrder.unknown_default_open_api, album.order)
        assertEquals(OffsetDateTime.of(2026, 1, 2, 3, 4, 5, 678_000_000, ZoneOffset.UTC), album.createdAt)
        assertEquals("/api/albums?isShared=true", server.takeRequest().path)
    }

    @Test
    fun searchPostsJsonWithoutUnsetFields() {
        server.enqueue(json("""{"assets":{"count":0,"items":[],"nextCursor":null,"nextPage":null}}"""))
        val immich = ImmichClient(serverUrl(), apiKey = "k")

        val result = immich.search.searchAssets(
            MetadataSearchDto(
                isFavorite = true,
                type = AssetTypeEnum.IMAGE,
                takenAfter = OffsetDateTime.of(2024, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC),
                size = 50,
            ),
        )

        assertEquals(0L, result.assets.count)
        assertNull(result.assets.nextPage)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/search/metadata", request.path)
        assertTrue(request.getHeader("Content-Type")!!.startsWith("application/json"))
        val body = bodyJson(request)
        assertEquals(setOf("isFavorite", "type", "takenAfter", "size"), body.keys)
        assertEquals("IMAGE", body["type"]!!.jsonPrimitive.content)
        // Immich's date-time pattern requires seconds.
        assertEquals("2024-01-01T00:00:00.000Z", body["takenAfter"]!!.jsonPrimitive.content)
    }

    @Test
    fun uploadSendsMultipartWithFileFieldsAndJsonMetadata() {
        val assetId = UUID.randomUUID()
        server.enqueue(json("""{"id":"$assetId","status":"created"}""", code = 201))
        val photo = tmp.newFile("IMG_0001.jpg").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }
        val immich = ImmichClient(serverUrl(), apiKey = "k")
        val created = OffsetDateTime.of(2025, 6, 1, 12, 30, 0, 0, ZoneOffset.ofHours(2))

        val response = immich.assets.uploadAsset(
            assetData = photo,
            fileCreatedAt = created,
            fileModifiedAt = created,
            xImmichChecksum = "abc123",
            visibility = AssetVisibility.timeline,
            metadata = listOf(
                AssetMetadataUpsertItemDto(key = "mobile-app", value = mapOf("iCloudId" to JsonPrimitive("x1"))),
            ),
        )

        assertEquals(assetId, response.id)
        assertEquals(AssetMediaStatus.created, response.status)

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/api/assets", request.path)
        assertEquals("abc123", request.getHeader("x-immich-checksum"))
        assertTrue(request.getHeader("Content-Type")!!.startsWith("multipart/form-data; boundary="))
        val body = request.body.readUtf8()
        assertTrue(body.contains("""Content-Disposition: form-data; name="assetData"; filename="IMG_0001.jpg""""))
        assertTrue(body.contains("Content-Type: image/jpeg"))
        assertEquals("2025-06-01T12:30:00.000+02:00", part(body, "fileCreatedAt"))
        assertEquals("timeline", part(body, "visibility"))
        val metadata = Json.parseToJsonElement(part(body, "metadata")!!).jsonArray
        assertEquals("mobile-app", metadata[0].jsonObject["key"]!!.jsonPrimitive.content)
        assertEquals("x1", metadata[0].jsonObject["value"]!!.jsonObject["iCloudId"]!!.jsonPrimitive.content)
        // Optional fields that were not set must not be sent as empty strings.
        assertNull(part(body, "isFavorite"))
        assertNull(part(body, "duration"))
        assertFalse(body.contains("name=\"sidecarData\""))
    }

    @Test
    fun loginThenUseToken() {
        server.enqueue(
            json(
                """{"accessToken":"t0k","isAdmin":false,"isOnboarded":true,"name":"A","profileImagePath":"",
                "shouldChangePassword":false,"userEmail":"a@example.com","userId":"${UUID.randomUUID()}"}""",
                code = 201,
            ),
        )
        val anonymous = ImmichClient(serverUrl(), auth = null)
        val login = anonymous.authentication.login(LoginCredentialDto(email = "a@example.com", password = "pw"))
        assertEquals("t0k", login.accessToken)
        val loginBody = bodyJson(server.takeRequest())
        assertEquals("a@example.com", loginBody["email"]!!.jsonPrimitive.content)

        server.enqueue(json("""{"res":"pong"}"""))
        ImmichClient(serverUrl(), ImmichAuth.AccessToken(login.accessToken)).server.pingServer()
        assertEquals("Bearer t0k", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun requiredNullableFieldIsSentAsNullAndUnsetOptionalsAreLeftOut() {
        server.enqueue(json("""{"message":"Validation failed"}""", code = 400))
        try {
            ImmichClient(serverUrl(), auth = null).authentication.signUpAdmin(
                SignUpDto(email = "a@example.com", name = null, password = "pw"),
            )
            fail("expected ClientException")
        } catch (e: ClientException) {
            assertEquals(400, e.statusCode)
        }
        val body = bodyJson(server.takeRequest())
        assertEquals(JsonNull, body["name"])
        assertEquals(setOf("email", "name", "password"), body.keys)
    }

    @Test
    fun downloadKeepsOnlyTheFileNameFromContentDisposition() {
        val id = UUID.randomUUID()
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/octet-stream")
                .setHeader("Content-Disposition", "attachment; filename=\"../../evil.jpg\"")
                .setBody("jpegbytes"),
        )
        val file = ImmichClient(serverUrl(), apiKey = "k").assets.downloadAsset(id)
        try {
            assertEquals("/api/assets/$id/original", server.takeRequest().path)
            assertEquals("jpegbytes", file.readText())
            assertTrue(file.name.startsWith("evil"))
            assertTrue(file.name.endsWith(".jpg"))
            assertEquals(java.io.File(System.getProperty("java.io.tmpdir")).canonicalPath, file.parentFile.canonicalPath)
        } finally {
            file.delete()
        }
    }

    @Test
    fun clientErrorThrowsWithStatus() {
        server.enqueue(json("""{"message":"Invalid API key","statusCode":401}""", code = 401))
        try {
            ImmichClient(serverUrl(), apiKey = "bad").server.pingServer()
            fail("expected ClientException")
        } catch (e: ClientException) {
            assertEquals(401, e.statusCode)
        }
    }

    @Test
    fun assetResponseDecodesWithOptionalFieldsMissing() {
        val id = UUID.randomUUID()
        val asset = Serializer.kotlinxSerializationJson.decodeFromString(
            AssetResponseDto.serializer(),
            """
            {"checksum":"c","createdAt":"2026-01-01T00:00:00.000Z","duration":null,
             "fileCreatedAt":"2026-01-01T00:00:00.000Z","fileModifiedAt":"2026-01-01T00:00:00.000Z",
             "hasMetadata":true,"height":4000,"id":"$id","isArchived":false,"isEdited":false,
             "isFavorite":false,"isOffline":false,"isTrashed":false,"localDateTime":"2026-01-01T00:00:00.000Z",
             "originalFileName":"a.jpg","originalPath":"/a.jpg","ownerId":"$id","thumbhash":null,
             "type":"IMAGE","updatedAt":"2026-01-01T00:00:00.000Z","visibility":"timeline","width":3000,
             "stack":null}
            """.trimIndent(),
        )
        assertEquals(id, asset.id)
        assertEquals(4000L, asset.height)
        assertNull(asset.stack)
        assertNull(asset.exifInfo)
    }

    @Test
    fun uploadSendsNonAsciiAndQuotedFileNames() {
        val assetId = UUID.randomUUID()
        server.enqueue(json("""{"id":"$assetId","status":"created"}""", code = 201))
        val photo = tmp.newFile("café 照片.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        val sidecar = tmp.newFile("say \"hi\" \\ there.xmp").apply { writeText("<x/>") }
        val immich = ImmichClient(serverUrl(), apiKey = "k")
        val now = OffsetDateTime.of(2025, 6, 1, 12, 30, 0, 0, ZoneOffset.UTC)

        immich.assets.uploadAsset(assetData = photo, fileCreatedAt = now, fileModifiedAt = now, sidecarData = sidecar)

        // Names go out as UTF-8 (what browsers send and what Immich decodes), quotes and backslashes escaped.
        val body = server.takeRequest().body.readUtf8()
        assertTrue(body.contains("Content-Disposition: form-data; name=\"assetData\"; filename=\"café 照片.jpg\"\r\n"))
        assertTrue(
            body.contains("Content-Disposition: form-data; name=\"sidecarData\"; filename=\"say \\\"hi\\\" \\\\ there.xmp\"\r\n"),
        )
    }

    @Test
    fun downloadDeletesPartialTempFileWhenTheBodyFails() {
        val prefix = "partial-" + UUID.randomUUID()
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "application/octet-stream")
                .setHeader("Content-Disposition", "attachment; filename=\"$prefix.jpg\"")
                .setBody(okio.Buffer().write(ByteArray(256 * 1024)))
                .setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY),
        )
        try {
            ImmichClient(serverUrl(), apiKey = "k").assets.downloadAsset(UUID.randomUUID())
            fail("expected the download to fail")
        } catch (e: java.io.IOException) {
            // expected
        }
        val tmpDir = File(System.getProperty("java.io.tmpdir"))
        assertEquals(emptyList<String>(), tmpDir.list()!!.filter { it.startsWith(prefix) })
    }

    @Test
    fun baseUrlIsNormalized() {
        assertEquals("https://immich.example.com/api", ImmichClient.normalizeBaseUrl("https://immich.example.com"))
        assertEquals("https://immich.example.com/api", ImmichClient.normalizeBaseUrl("https://immich.example.com/api/"))
        assertEquals("https://example.com/photos/api", ImmichClient.normalizeBaseUrl("https://example.com/photos/"))
    }

    @Test
    fun toStringHidesSecrets() {
        val immich = ImmichClient("https://immich.example.com", apiKey = "super-secret")
        assertFalse(immich.toString().contains("super-secret"))
        assertFalse(ImmichAuth.AccessToken("tok-secret").toString().contains("tok-secret"))
    }

    @Test
    fun apiVersionMatchesSpec() {
        assertTrue(IMMICH_API_VERSION.matches(Regex("""\d+\.\d+\.\d+.*""")))
    }

    /** Returns the value of a simple (non-file) multipart field, or null when the field is absent. */
    private fun part(body: String, name: String): String? {
        val marker = "Content-Disposition: form-data; name=\"$name\"\r\n"
        val start = body.indexOf(marker)
        if (start < 0) return null
        val headersEnd = body.indexOf("\r\n\r\n", start) + 4
        val end = body.indexOf("\r\n--", headersEnd)
        return body.substring(headersEnd, end)
    }
}
