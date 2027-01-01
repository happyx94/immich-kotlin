# Changelog

## Unreleased

- Uploads with a non-ASCII file name (`café.jpg`, `照片.jpg`) threw `IllegalArgumentException` before the request
  was sent. File names are now sent as UTF-8, which Immich reads, and `"` and `\` in names are escaped.
- A download that fails partway now deletes its partial temp file. Files returned by download methods are still
  the caller's to delete.

## 0.1.1

- Regenerated from Immich v4.0.1: adds `AlbumsApi.getAlbumContributions` and `AlbumContributionResponseDto`.

## 0.1.0

- First release, generated from Immich v4.0.0.
- `ImmichClient` with API key or access token auth and one property per API tag.
