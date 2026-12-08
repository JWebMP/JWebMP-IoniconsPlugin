package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.ionic.ionicons.IonIcon;
import com.jwebmp.plugins.ionic.ionicons.IonIconSize;
import com.jwebmp.plugins.ionic.ionicons.IonIconStyle;
import com.jwebmp.plugins.ionic.ionicons.IonIcons;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IonIconTest {
    private static String render(IonIcon<?> icon) {
        Page<?> page = new Page<>();
        page.getBody().add(new DivSimple<>().add(icon));
        return page.toString(true);
    }

    @Test
    void filledIconRendersTheBaseName() {
        assertTrue(render(new IonIcon<>(IonIcons.radio)).contains("<ion-icon name=\"radio\"></ion-icon>"));
    }

    @Test
    void underscoresInTheConstantBecomeDashes() {
        assertTrue(render(new IonIcon<>(IonIcons.arrow_back)).contains("name=\"arrow-back\""));
    }

    @Test
    void styleAndSizeAreRenderedAsAttributes() {
        String html = render(new IonIcon<>(IonIcons.heart).setStyle(IonIconStyle.Sharp).setSize(IonIconSize.Small));
        assertTrue(html.contains("<ion-icon name=\"heart-sharp\" size=\"small\"></ion-icon>"), () -> html);
    }

    @Test
    void ofParsesAFullCatalogueName() {
        IonIcon<?> outline = IonIcon.of("home-outline");
        assertSame(IonIcons.home, outline.getIcon());
        assertEquals(IonIconStyle.Outline, outline.getStyle());
        assertEquals(IonIconStyle.Filled, IonIcon.of("logo-github").getStyle());
        assertSame(IonIcons.logo_github, IonIcon.of("logo-github").getIcon());
    }

    @Test
    void anIconWithoutAnAssignedIconCannotBeRendered() {
        IonIcon<?> icon = new IonIcon<>();
        IllegalStateException failure = assertThrows(IllegalStateException.class, icon::preConfigure);
        assertTrue(failure.getMessage().contains("without an icon"));
    }

    @Test
    void logoIconsRejectTheOutlineAndSharpStyles() {
        IonIcon<?> icon = new IonIcon<>(IonIcons.logo_github);
        assertThrows(IllegalArgumentException.class, () -> icon.setStyle(IonIconStyle.Outline));
        assertEquals(IonIconStyle.Filled, icon.getStyle(), "a rejected style must not be applied");
        assertThrows(IllegalArgumentException.class, () -> IonIcon.of("logo-github-outline"));
        assertThrows(
                IllegalArgumentException.class, () -> new IonIcon<>().setStyle(IonIconStyle.Sharp).setIcon(IonIcons.logo_github));
    }

    @Test
    void unknownNamesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> IonIcons.fromName("no-such-icon"));
        assertThrows(IllegalArgumentException.class, () -> IonIcons.fromName("home-outline"), "styles are not base names");
        assertThrows(IllegalArgumentException.class, () -> IonIcons.fromName(null));
        assertThrows(IllegalArgumentException.class, () -> IonIcon.of("no-such-icon-outline"));
        assertThrows(IllegalArgumentException.class, () -> IonIcon.of(null));
    }

    @Test
    void unsupportedSizesAreRejected() {
        assertSame(IonIconSize.Large, IonIconSize.fromAttribute("LARGE"));
        assertThrows(IllegalArgumentException.class, () -> IonIconSize.fromAttribute("huge"));
        assertThrows(IllegalArgumentException.class, () -> IonIconSize.fromAttribute(null));
    }

    @Test
    void theV4NamePrefixesAreGone() {
        // Ionicons 4 used ios-/md- prefixed names; Ionicons 5+ use -outline/-sharp suffixes instead.
        assertThrows(IllegalArgumentException.class, () -> IonIcons.fromName("ios-heart"));
        assertThrows(IllegalArgumentException.class, () -> IonIcons.fromName("md-heart"));
    }
}
