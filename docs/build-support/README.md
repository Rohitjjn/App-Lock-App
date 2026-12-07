# Build support files

Files the build or the docs need that must **not** live under `app/src/main/res/`.

Android's resource merger accepts only `*.xml`, `*.ttf`, `*.ttc` and `*.otf` in a
resource directory, so anything else placed next to the fonts fails the build with
`Resource and asset merger: The file name must end with .xml, .ttf, .ttc or .otf`.

| File | Why it is here |
|---|---|
| `FONT-LICENSES.md` | The IBM Plex licence notice that travels with `app/src/main/res/font/*.ttf`. |
