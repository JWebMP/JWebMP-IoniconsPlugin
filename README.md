# JWebMP Ionicons Plugin

JWebMP components for [Ionicons](https://ionic.io/ionicons) 8.1.1 (the `ion-icon` web component, MIT).

```java
new IonIcon<>(IonIcons.heart)                                   // <ion-icon name="heart">
new IonIcon<>(IonIcons.home).setStyle(IonIconStyle.Outline)    // <ion-icon name="home-outline">
        .setSize(IonIconSize.Large)                              //   size="large"
IonIcon.of("logo-github")                                        // by catalogue name
```

- `IonIcons` has one constant per base icon name (515); `IonIconStyle` selects the filled, outline or sharp variant
  (logo icons are filled only). Unknown names, unsupported styles and sizes throw `IllegalArgumentException`, and an
  `IonIcon` with no icon is not rendered (the core logs it). The catalogue is verified against the 1,357 names of the
  upstream `ionicons.json` in the test suite. All fluent setters return the generic self type `J`.
- Ionicons 5 and later have no stylesheet or icon font; the v4 `ios-`/`md-` name prefixes and user-agent sniffing
  are gone.

## Delivery: npm, never a CDN

- **Angular builds** declare `ionicons` through `@TsDependency("ionicons")` (installed from npm by the Angular build)
  and call `defineCustomElements(window)` from the boot module.
- **Hosted pages** get one `<script type="module" src="/assets/ionicons/ionicons.esm.js">`. The runtime and the 1,357
  `svg/*.svg` icons are packaged in the jar and served same-origin by `IonIconsRoutes` (Vert.x router SPI). Only files
  listed in `META-INF/ionicons/manifest.sha256` are served; every other path under `/assets/ionicons/` is a 404. To
  host the files elsewhere, copy `node_modules/ionicons/dist/ionicons` and call
  `IonIconsPageConfigurator.setBasePath("https://static.example.com/ionicons")`.

The packaged files are an unmodified copy of `dist/ionicons` from the pinned npm tarball (3.2 MB, 1,364 files, jar
about 0.7 MB). `tools/ionicons` holds `package.json` and `package-lock.json` (exact version, `sha512` integrity) and
`sync.mjs`, which copies the files and writes the SHA-256 manifest; the tests check every packaged file against it.
Node 22 or later is needed to regenerate:

```sh
cd tools/ionicons
npm ci --ignore-scripts
npm audit signatures && npm audit
npm run verify          # fails if the committed copy differs from the pinned package
npm run sync            # regenerates src/main/resources/assets/ionicons and the manifest
```

Supply-chain check of the pinned package (npm 11.20.0, Node 26.12.1, 2026-12-09):

| Command | Result |
| --- | --- |
| `npm audit signatures` | 3 packages have verified registry signatures; 2 packages have verified attestations |
| `npm audit` | found 0 vulnerabilities |

The locked tree is `ionicons@8.1.1` and its dependency `@stencil/core@4.45.6` (not redistributed). 8.1.1 is the npm
`latest` release and contains the upstream SVG-sanitisation hardening (GHSA-xg58-2j88-q7f7).

## Licence

Ionicons is MIT licensed; see `NOTICE` and `META-INF/licenses/ionicons-LICENSE.txt` in the jar. The wrapper's own
licence is unchanged (GPL-3.0, `LICENSE`) pending an owner decision.

Requires JDK 25, Maven 4 and the `com.jwebmp:parent:2.0.3-SNAPSHOT` reactor. The module name is
`com.jwebmp.plugins.ionic.ionicons`.

```sh
mvn -o verify
```
