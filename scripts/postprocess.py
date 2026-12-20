#!/usr/bin/env python3
"""Small, checked fixes applied to openapi-generator's Kotlin output.

Every replacement must match exactly once; if the generator changes its output the script fails loudly
instead of silently skipping a fix.

Usage: scripts/postprocess.py <generated-kotlin-dir> <immich-version>
"""
import pathlib
import re
import sys

PKG = "io/github/happyx94/immich"


def replace_once(path: pathlib.Path, old: str, new: str) -> None:
    text = path.read_text()
    count = text.count(old)
    if count != 1:
        sys.exit(f"postprocess: expected 1 match in {path}, found {count}:\n{old}")
    path.write_text(text.replace(old, new))


def main() -> None:
    root = pathlib.Path(sys.argv[1])
    immich_version = sys.argv[2].lstrip("v")
    infra = root / PKG / "infrastructure"

    # 1. Don't send optional fields the caller didn't set. With encodeDefaults the generator sent
    #    `"field": null` for every unset optional field, which Immich rejects for optional-but-not-nullable
    #    fields. Required nullable fields have no default, so they are still sent (as null when null).
    replace_once(
        infra / "Serializer.kt",
        "            encodeDefaults = true\n",
        "            encodeDefaults = false\n",
    )

    # 2. ISO_OFFSET_DATE_TIME drops ":00" seconds ("2024-01-01T00:00Z"), which Immich's date-time pattern
    #    rejects. Always write seconds and milliseconds.
    adapter = infra / "OffsetDateTimeAdapter.kt"
    replace_once(
        adapter,
        "        encoder.encodeString(DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(value))\n",
        "        encoder.encodeString(WRITE_FORMAT.format(value))\n",
    )
    replace_once(
        adapter,
        "public object OffsetDateTimeAdapter : KSerializer<OffsetDateTime> {\n",
        "public object OffsetDateTimeAdapter : KSerializer<OffsetDateTime> {\n"
        "    private val WRITE_FORMAT: DateTimeFormatter =\n"
        "        DateTimeFormatter.ofPattern(\"uuuu-MM-dd'T'HH:mm:ss.SSSXXX\", java.util.Locale.ROOT)\n\n",
    )

    # 3. Multipart: leave out parts whose value is null (the generator sent them as empty strings, which
    #    Immich rejects), and send lists/objects as one JSON part (Immich parses e.g. `metadata` as JSON).
    client = infra / "ApiClient.kt"
    replace_once(
        client,
        """                            when (part.body) {
                                is File -> addPartToMultiPart(name, part.headers, part.body)
                                is List<*> -> {
                                    part.body.forEach {
                                        if (it is File) {
                                            addPartToMultiPart(name, part.headers, it)
                                        } else {
                                            addPartToMultiPart(name, part.headers, it, part.serializer)
                                        }
                                    }
                               }
                               else -> addPartToMultiPart(name, part.headers, part.body, part.serializer)
                            }
""",
        """                            when (val partBody = part.body) {
                                null -> Unit
                                is File -> addPartToMultiPart(name, part.headers, partBody)
                                is List<*> ->
                                    if (partBody.all { it is File }) {
                                        partBody.forEach { addPartToMultiPart(name, part.headers, it as File) }
                                    } else {
                                        addPartToMultiPart(name, part.headers, partBody, part.serializer ?: ::encodeJsonPart)
                                    }
                                else -> addPartToMultiPart(
                                    name,
                                    part.headers,
                                    partBody,
                                    part.serializer ?: if (isPlainPart(partBody)) null else ::encodeJsonPart,
                                )
                            }
""",
    )
    replace_once(
        client,
        "    protected inline fun <reified T> requestBody(content: T, mediaType: String?): RequestBody =\n",
        """    /** Values sent as plain text form fields; anything else is sent as JSON. */
    protected fun isPlainPart(value: Any): Boolean =
        value is CharSequence || value is Number || value is Boolean || value is Char || value is Enum<*> ||
            value is java.util.UUID || value is java.time.temporal.TemporalAccessor ||
            value is java.net.URI || value is java.net.URL

    protected fun encodeJsonPart(value: Any?): String =
        Serializer.kotlinxSerializationJson.encodeToString(
            kotlinx.serialization.json.JsonElement.serializer(),
            toJsonElement(value),
        )

    private fun toJsonElement(value: Any?): kotlinx.serialization.json.JsonElement {
        val json = Serializer.kotlinxSerializationJson
        return when (value) {
            null -> kotlinx.serialization.json.JsonNull
            is kotlinx.serialization.json.JsonElement -> value
            is Iterable<*> -> kotlinx.serialization.json.JsonArray(value.map { toJsonElement(it) })
            is Map<*, *> -> kotlinx.serialization.json.JsonObject(
                value.entries.associate { (k, v) -> k.toString() to toJsonElement(v) },
            )
            else -> json.encodeToJsonElement(
                kotlinx.serialization.serializer(value.javaClass),
                value,
            )
        }
    }

    protected inline fun <reified T> requestBody(content: T, mediaType: String?): RequestBody =
""",
    )

    # 4. Download file names: String.replace(String, String) is literal, so the generated "strip the directory"
    #    step never matched. Keep only the last path segment.
    replace_once(
        client,
        r'?.replace(".*[/\\\\]", "")',
        r"?.substringAfterLast('/')?.substringAfterLast('\\')",
    )

    # 5. Version constant and one accessor per API class for ImmichClient.
    (root / PKG / "ImmichApiVersion.kt").write_text(
        f"""// Written by scripts/postprocess.py. Do not edit.
package io.github.happyx94.immich

/** Immich API version this client was generated from. */
public const val IMMICH_API_VERSION: String = "{immich_version}"
"""
    )

    apis = sorted(p.stem for p in (root / PKG / "apis").glob("*Api.kt"))
    lines = [
        "// Written by scripts/postprocess.py. Do not edit.",
        "package io.github.happyx94.immich",
        "",
    ]
    lines += [f"import io.github.happyx94.immich.apis.{a}" for a in apis]
    lines.append("")
    for a in apis:
        base = a[: -len("Api")]
        # APIKeys -> apiKeys, ServerInfo -> serverInfo
        m = re.match(r"^([A-Z]+)(?=[A-Z][a-z]|$)", base)
        prop = (m.group(1).lower() + base[len(m.group(1)):]) if m and len(m.group(1)) > 1 else base[0].lower() + base[1:]
        lines.append(f"/** [{a}] bound to this client's base URL and authentication. */")
        lines.append(f"public val ImmichClient.{prop}: {a} get() = {a}(baseUrl, httpClient)")
        lines.append("")
    (root / PKG / "ImmichApis.kt").write_text("\n".join(lines))


if __name__ == "__main__":
    main()
