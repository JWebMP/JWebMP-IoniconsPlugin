package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.IonIconStyle;
import com.jwebmp.plugins.ionic.ionicons.IonIcons;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the enum against the {@code ionicons.json} icon manifest of the pinned npm release (1,357 icon names).
 */
class IonIconsCatalogueTest {
    private static Set<String> upstreamNames() throws IOException {
        try (var stream = IonIconsCatalogueTest.class.getResourceAsStream("/ionicons-8.1.1-names.txt")) {
            return new TreeSet<>(Arrays.asList(
                    new String(stream.readAllBytes(), StandardCharsets.UTF_8).split("\\R")));
        }
    }

    @Test
    void theCatalogueIsPinnedToTheBundledManifest() {
        assertEquals("8.1.1", IonIcons.IONICONS_VERSION);
    }

    @Test
    void everyUpstreamIconNameIsReachableAndNothingElse() throws IOException {
        Set<String> upstream = upstreamNames();
        assertEquals(1357, upstream.size());

        Set<String> generated = new TreeSet<>();
        for (IonIcons icon : IonIcons.values()) {
            generated.add(icon.getIconName());
            if (icon.isStyled()) {
                generated.add(icon.getIconName(IonIconStyle.Outline));
                generated.add(icon.getIconName(IonIconStyle.Sharp));
            }
        }
        assertEquals(upstream, generated);
    }

    @Test
    void onlyLogoIconsAreUnstyled() {
        for (IonIcons icon : IonIcons.values()) {
            assertEquals(icon.name().startsWith("logo_"), !icon.isStyled(), icon.name());
        }
        assertTrue(IonIcons.valueOf("heart").isStyled());
    }
}
