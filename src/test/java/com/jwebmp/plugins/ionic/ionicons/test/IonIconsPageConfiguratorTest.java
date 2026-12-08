package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.plugins.ionic.ionicons.IonIconsPageConfigurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static org.junit.jupiter.api.Assertions.*;

@Execution(ExecutionMode.SAME_THREAD)
class IonIconsPageConfiguratorTest {
    private static final String RUNTIME = "<script src=\"%sionicons.esm.js\" type=\"module\"></script>";

    @AfterEach
    void restoreDefaults() {
        IonIconsPageConfigurator.setEnabled(true);
        IonIconsPageConfigurator.setBasePath(null);
    }

    private static String renderedHead(Page<?> page) {
        return page.toString(true);
    }

    @Test
    void defaultBasePathIsSameOriginAndNeverACdn() {
        assertEquals("/assets/ionicons/", IonIconsPageConfigurator.getBasePath());
        String html = renderedHead(new Page<>());
        assertTrue(html.contains(RUNTIME.formatted("/assets/ionicons/")), () -> html);
        assertFalse(html.contains("://"), () -> "no external origin expected: " + html);
    }

    @Test
    void aSelfHostedBasePathIsUsedAndGetsATrailingSlash() {
        IonIconsPageConfigurator.setBasePath("/static/ion");
        String html = renderedHead(new Page<>());
        assertTrue(html.contains(RUNTIME.formatted("/static/ion/")), () -> html);
        assertFalse(html.contains("/assets/ionicons/ionicons.esm.js"), () -> html);
    }

    @Test
    void theRuntimeIsOnlyReferencedOncePerPage() {
        Page<?> page = new Page<>();
        String first = renderedHead(page);
        String second = renderedHead(page);
        assertEquals(1, first.split("ionicons.esm.js", -1).length - 1);
        assertEquals(1, second.split("ionicons.esm.js", -1).length - 1);
    }

    @Test
    void disablingTheConfiguratorRemovesTheReference() {
        IonIconsPageConfigurator.setEnabled(false);
        assertFalse(renderedHead(new Page<>()).contains("ionicons.esm.js"));
    }

    @Test
    void anAbsoluteHttpsBasePathIsAcceptedForSelfHostingElsewhere() {
        IonIconsPageConfigurator.setBasePath("https://static.example.com/ionicons");
        assertTrue(renderedHead(new Page<>()).contains(RUNTIME.formatted("https://static.example.com/ionicons/")));
    }

    @Test
    void unsafeOrNonWebBasePathsAreRejected() {
        for (String bad : new String[] {
            "javascript:alert(1)//", "data:text/javascript,1", "file:///etc/", "/a\"onload=\"x", "/a b/", "/a<b>/", "ftp://host/dir/"
        }) {
            assertThrows(IllegalArgumentException.class, () -> IonIconsPageConfigurator.setBasePath(bad), bad);
        }
        assertEquals(IonIconsPageConfigurator.DEFAULT_BASE_PATH, IonIconsPageConfigurator.getBasePath());
    }

    @Test
    void aBlankBasePathRestoresTheDefault() {
        IonIconsPageConfigurator.setBasePath("/custom/");
        IonIconsPageConfigurator.setBasePath("  ");
        assertEquals(IonIconsPageConfigurator.DEFAULT_BASE_PATH, IonIconsPageConfigurator.getBasePath());
    }

    @Test
    void angularBuildsDeclareTheNpmPackageAndRegisterTheCustomElement() {
        TsDependency dependency = IonIconsPageConfigurator.class.getAnnotation(TsDependency.class);
        assertEquals("ionicons", dependency.value());
        assertEquals("^8.1.1", dependency.version());
        NgBootImportReference reference = IonIconsPageConfigurator.class.getAnnotation(NgBootImportReference.class);
        assertEquals("ionicons/loader", reference.reference());
        assertEquals("defineCustomElements", reference.value());
        assertEquals(
                "defineCustomElements(window);",
                IonIconsPageConfigurator.class.getAnnotation(NgBootConstructorBody.class).value());
    }

    @Test
    void theModuleDescriptorIsActive() {
        Module module = IonIconsPageConfigurator.class.getModule();
        assertTrue(module.isNamed());
        assertEquals("com.jwebmp.plugins.ionic.ionicons", module.getName());
        assertTrue(module.getDescriptor().provides().stream()
                .anyMatch(p -> p.service().equals("com.jwebmp.core.services.IPageConfigurator")
                        && p.providers().contains(IonIconsPageConfigurator.class.getName())));
    }
}
