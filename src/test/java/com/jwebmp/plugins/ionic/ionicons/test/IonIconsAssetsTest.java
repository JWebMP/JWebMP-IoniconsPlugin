package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.IonIconsAssets;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the packaged npm copy against its manifest, independent of Node.
 */
class IonIconsAssetsTest {
    @Test
    void everyPackagedFileMatchesItsManifestHash() throws Exception {
        Map<String, String> manifest = IonIconsAssets.manifest();
        assertEquals(1364, manifest.size());
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (Map.Entry<String, String> entry : manifest.entrySet()) {
            byte[] content = IonIconsAssets.read(entry.getKey()).orElseThrow(() -> new AssertionError(entry.getKey()));
            assertEquals(entry.getValue(), HexFormat.of().formatHex(digest.digest(content)), entry.getKey());
        }
    }

    @Test
    void theManifestCoversTheRuntimeAndAllIconSvgs() {
        Map<String, String> manifest = IonIconsAssets.manifest();
        assertTrue(manifest.containsKey("ionicons.esm.js"));
        assertEquals(1357, manifest.keySet().stream().filter(p -> p.startsWith("svg/") && p.endsWith(".svg")).count());
        assertTrue(manifest.containsKey("svg/heart.svg"));
        assertTrue(manifest.containsKey("svg/logo-github.svg"));
    }

    @Test
    void unlistedPathsCannotBeRead() {
        assertTrue(IonIconsAssets.read("../../META-INF/ionicons/manifest.sha256").isEmpty());
        assertTrue(IonIconsAssets.read("svg/../ionicons.esm.js").isEmpty());
        assertTrue(IonIconsAssets.read("manifest.sha256").isEmpty());
        assertTrue(IonIconsAssets.read(null).isEmpty());
        assertFalse(IonIconsAssets.isAllowed("svg/no-such-icon.svg"));
    }

    @Test
    void theManifestRecordsTheLockedPackageAndTheMitLicenceIsPackaged() throws Exception {
        try (InputStream manifest = getClass().getClassLoader().getResourceAsStream("META-INF/ionicons/manifest.sha256")) {
            String header = new String(manifest.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(header.contains("# ionicons 8.1.1  https://registry.npmjs.org/ionicons/-/ionicons-8.1.1.tgz"));
            assertTrue(header.contains("# package integrity sha512-VJjbZjjyzFmI0MAtlUKRprLpD4MbGbwcijk2aduu"));
        }
        try (InputStream licence = getClass().getClassLoader().getResourceAsStream("META-INF/licenses/ionicons-LICENSE.txt")) {
            String text = new String(licence.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(text.startsWith("The MIT License (MIT)"));
            assertTrue(text.contains("Ionic"));
        }
    }
}
