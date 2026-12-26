#!/usr/bin/env bash
# Regenerates client/src/generated/kotlin from Immich's OpenAPI spec for one release tag.
# Usage: ./scripts/regenerate.sh <immich-tag>      e.g. ./scripts/regenerate.sh v4.0.0
# Needs: java 11+ on PATH (or JAVA_HOME), curl, python3.
set -euo pipefail

TAG="${1:?usage: ./scripts/regenerate.sh <immich-tag>}"
cd "$(dirname "$0")/.."

GENERATOR_VERSION=7.28.0
GENERATOR_SHA256=5790e99b92fb0d3c423aebe524222fbb7b835e7088bafcc4f241f93f73845b00
JAR="build/openapi-generator/openapi-generator-cli-${GENERATOR_VERSION}.jar"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"

if [ ! -f "$JAR" ]; then
  mkdir -p "$(dirname "$JAR")"
  curl -fsSL --retry 5 --retry-all-errors --retry-delay 5 -o "$JAR.tmp" \
    "https://repo1.maven.org/maven2/org/openapitools/openapi-generator-cli/${GENERATOR_VERSION}/openapi-generator-cli-${GENERATOR_VERSION}.jar"
  if command -v sha256sum >/dev/null; then SHA="sha256sum"; else SHA="shasum -a 256"; fi
  echo "${GENERATOR_SHA256}  $JAR.tmp" | $SHA -c - >/dev/null
  mv "$JAR.tmp" "$JAR"
fi

mkdir -p spec
curl -fsSL --retry 5 --retry-all-errors --retry-delay 5 -o spec/immich-openapi-specs.json \
  "https://raw.githubusercontent.com/immich-app/immich/${TAG}/open-api/immich-openapi-specs.json"
echo "$TAG" > spec/IMMICH_VERSION

OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT

# Type choices (see README, "Generated code"):
# - integer -> Long: many Immich integers are byte counts above Int.MAX_VALUE.
# - number -> Double instead of BigDecimal.
# - free-form objects -> JsonElement, so they (de)serialize without a custom serializer.
# - `size` stays `size` (the generator would rename it to propertySize).
# - the crop/rotate/mirror `parameters` union and the passkey response -> JsonObject.
"$JAVA" -jar "$JAR" generate \
  -g kotlin \
  -i spec/immich-openapi-specs.json \
  -o "$OUT" \
  --library jvm-okhttp4 \
  --package-name io.github.happyx94.immich \
  --type-mappings integer=kotlin.Long,number=kotlin.Double,AnyType=JsonElement,object=JsonElement \
  --import-mappings JsonElement=kotlinx.serialization.json.JsonElement \
  --name-mappings size=size \
  --schema-mappings AssetEditActionItemDto_parameters=kotlinx.serialization.json.JsonObject,AssetEditActionItemResponseDto_parameters=kotlinx.serialization.json.JsonObject,PasskeyAuthenticationFinishDto_response=kotlinx.serialization.json.JsonObject,PasskeyAuthenticationFinishDto_response_response=kotlinx.serialization.json.JsonObject \
  --additional-properties=serializationLibrary=kotlinx_serialization,enumUnknownDefaultCase=true,explicitApi=true,dateLibrary=java8,omitGradleWrapper=true,sortParamsByRequiredFlag=true \
  --global-property apiDocs=false,modelDocs=false,apiTests=false,modelTests=false \
  > "$OUT.log" 2>&1 || { cat "$OUT.log"; rm -f "$OUT.log"; exit 1; }
rm -f "$OUT.log"

rm -rf client/src/generated/kotlin
mkdir -p client/src/generated/kotlin
cp -R "$OUT/src/main/kotlin/." client/src/generated/kotlin/
python3 scripts/postprocess.py client/src/generated/kotlin "$TAG"

echo "Generated from Immich $TAG ($(find client/src/generated/kotlin -name '*.kt' | wc -l | tr -d ' ') files)."
