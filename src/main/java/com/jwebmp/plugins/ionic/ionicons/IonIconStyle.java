package com.jwebmp.plugins.ionic.ionicons;

/**
 * The three styles Ionicons 5 and later publish for each general-purpose icon.
 */
public enum IonIconStyle {
    /**
     * The default, filled icon (no name suffix).
     */
    Filled(""),
    /**
     * The outlined icon ({@code -outline}).
     */
    Outline("-outline"),
    /**
     * The sharp-cornered icon ({@code -sharp}).
     */
    Sharp("-sharp");

    private final String suffix;

    IonIconStyle(String suffix) {
        this.suffix = suffix;
    }

    /**
     * The suffix appended to the base icon name.
     *
     * @return the suffix, empty for {@link #Filled}
     */
    public String getSuffix() {
        return suffix;
    }
}
