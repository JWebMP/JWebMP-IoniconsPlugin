package com.jwebmp.plugins.ionic.ionicons;

import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.Script;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import jakarta.validation.constraints.NotNull;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Page configurator for Ionicons.
 * <p>
 * Ionicons 5 and later are delivered as the {@code ion-icon} web component, not as a stylesheet and icon font. Two
 * delivery paths are supported:
 * <ul>
 *   <li><b>Angular builds</b> declare the {@code ionicons} npm package ({@link TsDependency}) and register the
 *       custom element from the boot module ({@code defineCustomElements(window)}).</li>
 *   <li><b>Hosted pages</b> (a rendered {@code Page}) receive one {@code <script type="module">} reference to the
 *       Ionicons runtime ({@code ionicons.esm.js}). The runtime loads the individual SVG icons relative to its own
 *       location, so the script and the {@code svg/} folder must be served from the same base path. The default
 *       base path is the pinned jsDelivr copy of the npm package; to self-host, copy
 *       {@code node_modules/ionicons/dist/ionicons} to a served folder and call {@link #setBasePath(String)}.</li>
 * </ul>
 * The browser reference is only added when this configurator is {@linkplain #isEnabled() enabled}.
 *
 * @see <a href="https://ionic.io/ionicons/usage">Ionicons usage</a>
 */
@PluginInformation(
        pluginName = "IonIcons",
        pluginUniqueName = "ion-icons",
        pluginDescription = "The premium icon set for Ionic Framework, as the ion-icon web component.",
        pluginVersion = IonIcons.IONICONS_VERSION,
        pluginDependancyUniqueIDs = "",
        pluginCategories = "fonts, icons",
        pluginSubtitle = "The premium icon set for Ionic Framework.",
        pluginGitUrl = "https://github.com/JWebMP/JWebMP-IoniconsPlugin",
        pluginSourceUrl = "https://github.com/ionic-team/ionicons",
        pluginWikiUrl = "https://github.com/JWebMP/JWebMP-IoniconsPlugin/wiki",
        pluginOriginalHomepage = "https://ionic.io/ionicons",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/ionicons",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2026/12/09",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "ionicons",
        pluginModuleName = "com.jwebmp.plugins.ionic.ionicons",
        pluginStatus = PluginStatus.DevelopmentStarted)
@TsDependency(value = "ionicons", version = "^" + IonIcons.IONICONS_VERSION)
@NgBootImportReference(value = "defineCustomElements", reference = "ionicons/loader")
@NgBootConstructorBody("defineCustomElements(window);")
public class IonIconsPageConfigurator implements IPageConfigurator<IonIconsPageConfigurator> {
    /**
     * The default location of the Ionicons runtime: the pinned npm release on jsDelivr.
     */
    public static final String DEFAULT_BASE_PATH =
            "https://cdn.jsdelivr.net/npm/ionicons@" + IonIcons.IONICONS_VERSION + "/dist/ionicons/";

    /**
     * The runtime entry point, relative to the base path.
     */
    public static final String RUNTIME_FILE = "ionicons.esm.js";

    private static final Pattern SAFE_BASE_PATH = Pattern.compile("[A-Za-z0-9._~:/@%+\\-]+");
    private static final Pattern URL_SCHEME = Pattern.compile("^([A-Za-z][A-Za-z0-9+.\\-]*):.*");

    private static volatile boolean enabled = true;
    private static volatile String basePath = DEFAULT_BASE_PATH;

    /**
     * A new instance of the page configurator.
     */
    public IonIconsPageConfigurator() {
        // No config needed
    }

    /**
     * If this configurator is enabled.
     *
     * @return true when the runtime reference is added to rendered pages
     */
    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Enables or disables the runtime reference on rendered pages.
     *
     * @param mustEnable the new state
     */
    public static void setEnabled(boolean mustEnable) {
        enabled = mustEnable;
    }

    /**
     * The folder the Ionicons runtime and its {@code svg/} icons are served from.
     *
     * @return the base path, always ending in a slash
     */
    public static String getBasePath() {
        return basePath;
    }

    /**
     * Sets the folder the Ionicons runtime and its {@code svg/} icons are served from.
     *
     * @param newBasePath an absolute {@code http(s)} URL, a root-relative path or a relative path; null or blank
     *                    restores {@link #DEFAULT_BASE_PATH}. A missing trailing slash is added.
     * @throws IllegalArgumentException if the value contains characters that are not valid in a URL path or
     *                                  uses a scheme other than http or https
     */
    public static void setBasePath(String newBasePath) {
        if (newBasePath == null || newBasePath.isBlank()) {
            basePath = DEFAULT_BASE_PATH;
            return;
        }
        String candidate = newBasePath.strip();
        var scheme = URL_SCHEME.matcher(candidate);
        if (!SAFE_BASE_PATH.matcher(candidate).matches()
                || (scheme.matches()
                        && !scheme.group(1).toLowerCase(Locale.ROOT).matches("https?"))) {
            throw new IllegalArgumentException("Unsupported Ionicons base path: '" + newBasePath + "'");
        }
        basePath = candidate.endsWith("/") ? candidate : candidate + "/";
    }

    @NotNull
    @Override
    public IPage<?> configure(IPage<?> page) {
        if (enabled()) {
            // Added to the head directly: configurator order is not guaranteed, and the page reference
            // inserters would append a cache-busting query to a CDN module URL.
            String source = basePath + RUNTIME_FILE;
            boolean present = page.getHead().getChildren().stream()
                    .anyMatch(child -> child instanceof Script<?, ?> existing
                            && source.equals(existing.getAttribute("src")));
            if (!present) {
                page.getHead().add(new Script<>(source, "module"));
            }
        }
        return page;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }
}
