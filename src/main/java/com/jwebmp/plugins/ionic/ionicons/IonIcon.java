package com.jwebmp.plugins.ionic.ionicons;

import com.jwebmp.core.base.html.Italic;
import jakarta.validation.constraints.NotNull;

/**
 * An Ionicons icon, rendered as the {@code ion-icon} web component.
 * <pre>
 * new IonIcon&lt;&gt;(IonIcons.heart).setStyle(IonIconStyle.Outline).setSize(IonIconSize.Large)
 * // renders &lt;ion-icon name="heart-outline" size="large"&gt;&lt;/ion-icon&gt;
 * </pre>
 * The component only renders the element; {@link IonIconsPageConfigurator} supplies the Ionicons runtime that
 * upgrades it in the browser.
 *
 * @param <J> this component, for fluent calls
 */
public class IonIcon<J extends IonIcon<J>> extends Italic<J> {
    private static final String TAG = "ion-icon";

    private IonIcons icon;
    private IonIconStyle style = IonIconStyle.Filled;
    private IonIconSize size;

    /**
     * An icon without a selection. An icon must be assigned with {@link #setIcon(IonIcons)} before rendering.
     */
    public IonIcon() {
        this(null);
    }

    /**
     * A filled icon.
     *
     * @param icon the icon to display
     */
    public IonIcon(IonIcons icon) {
        super();
        this.icon = icon;
        setTag(TAG);
    }

    /**
     * Creates an icon from a full Ionicons name, for example {@code "heart-outline"} or {@code "logo-github"}.
     *
     * @param iconName the name as written in the Ionicons catalogue
     * @return the icon, with the style taken from the name's suffix
     * @throws IllegalArgumentException if the name is not an Ionicons {@value IonIcons#IONICONS_VERSION} icon
     */
    public static IonIcon<?> of(String iconName) {
        if (iconName == null) {
            throw new IllegalArgumentException("Unknown Ionicons " + IonIcons.IONICONS_VERSION
                    + " icon name: 'null'");
        }
        for (IonIconStyle candidate : new IonIconStyle[] {IonIconStyle.Outline, IonIconStyle.Sharp}) {
            if (iconName.endsWith(candidate.getSuffix())) {
                String base = iconName.substring(0, iconName.length() - candidate.getSuffix().length());
                IonIcons found = IonIcons.fromName(base);
                // validates the style exists for this icon
                found.getIconName(candidate);
                return new IonIcon<>(found).setStyle(candidate);
            }
        }
        return new IonIcon<>(IonIcons.fromName(iconName));
    }

    @Override
    public void preConfigure() {
        if (!isConfigured()) {
            if (icon == null) {
                throw new IllegalStateException("An IonIcon cannot be rendered without an icon");
            }
            addAttribute("name", icon.getIconName(style));
            if (size != null) {
                addAttribute("size", size.getAttributeValue());
            }
        }
        super.preConfigure();
    }

    /**
     * Returns the assigned icon.
     *
     * @return the icon, or null if none has been assigned
     */
    public IonIcons getIcon() {
        return icon;
    }

    /**
     * Sets the assigned icon.
     *
     * @param icon the icon to display
     * @return this component
     * @throws IllegalArgumentException if the current style does not exist for the icon
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J setIcon(IonIcons icon) {
        if (icon != null) {
            icon.getIconName(style);
        }
        this.icon = icon;
        return (J) this;
    }

    /**
     * Returns the style of the icon.
     *
     * @return the style, {@link IonIconStyle#Filled} by default
     */
    public IonIconStyle getStyle() {
        return style;
    }

    /**
     * Sets the style of the icon.
     *
     * @param style the style, null selects {@link IonIconStyle#Filled}
     * @return this component
     * @throws IllegalArgumentException if the assigned icon is not published in that style (logo icons are filled
     *                                  only)
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J setStyle(IonIconStyle style) {
        IonIconStyle requested = style == null ? IonIconStyle.Filled : style;
        if (icon != null) {
            icon.getIconName(requested);
        }
        this.style = requested;
        return (J) this;
    }

    /**
     * Returns the preset size.
     *
     * @return the size, or null for the default (font-size driven) size
     */
    public IonIconSize getSize() {
        return size;
    }

    /**
     * Sets the preset size.
     *
     * @param size the size, null removes the preset
     * @return this component
     */
    @NotNull
    @SuppressWarnings("unchecked")
    public J setSize(IonIconSize size) {
        this.size = size;
        return (J) this;
    }
}
