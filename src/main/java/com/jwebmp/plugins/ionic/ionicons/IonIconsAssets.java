package com.jwebmp.plugins.ionic.ionicons;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The Ionicons browser runtime ({@code dist/ionicons} of the pinned npm package) packaged in this jar, and the
 * allow-list of the files that may be served from it.
 * <p>
 * The files are a reproducible copy of the npm package (see {@code tools/ionicons} in the repository); the manifest
 * records the package version and integrity and the SHA-256 of every file. Only the files listed in the manifest are
 * ever readable through this class.
 */
public final class IonIconsAssets {
    private static final String MANIFEST = "/META-INF/ionicons/manifest.sha256";
    private static final String ROOT = "/assets/ionicons/";

    private IonIconsAssets() {}

    private static final class Holder {
        private static final Map<String, String> FILES = load();

        private static Map<String, String> load() {
            Map<String, String> files = new LinkedHashMap<>();
            try (InputStream in = IonIconsAssets.class.getResourceAsStream(MANIFEST)) {
                if (in == null) {
                    throw new IllegalStateException("Missing Ionicons manifest " + MANIFEST);
                }
                for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                    if (line.isBlank() || line.startsWith("#")) {
                        continue;
                    }
                    int separator = line.indexOf("  ");
                    files.put(line.substring(separator + 2), line.substring(0, separator));
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            return Collections.unmodifiableMap(files);
        }
    }

    /**
     * The files that may be served.
     *
     * @return the SHA-256 (hex) of each file, keyed by its path relative to the asset root, for example
     *         {@code ionicons.esm.js} or {@code svg/heart-outline.svg}
     */
    public static Map<String, String> manifest() {
        return Holder.FILES;
    }

    /**
     * Whether a request path names a packaged file.
     *
     * @param path the path relative to the asset root
     * @return true only for an exact manifest entry
     */
    public static boolean isAllowed(String path) {
        return path != null && Holder.FILES.containsKey(path);
    }

    /**
     * Reads a packaged file.
     *
     * @param path the path relative to the asset root
     * @return the file content, or empty when the path is not in the manifest
     */
    public static Optional<byte[]> read(String path) {
        if (!isAllowed(path)) {
            return Optional.empty();
        }
        try (InputStream in = IonIconsAssets.class.getResourceAsStream(ROOT + path)) {
            if (in == null) {
                throw new IllegalStateException("Ionicons manifest lists a missing file: " + path);
            }
            return Optional.of(in.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * The media type to serve a packaged file with.
     *
     * @param path a manifest path
     * @return {@code text/javascript} for scripts, {@code image/svg+xml} for icons
     */
    public static String contentType(String path) {
        if (path.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (path.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }
}
