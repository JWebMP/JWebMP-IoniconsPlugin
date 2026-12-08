package com.jwebmp.plugins.ionic.ionicons;

import java.util.Locale;

/**
 * The preset sizes the {@code ion-icon} element accepts through its {@code size} attribute.
 */
public enum IonIconSize {
    /**
     * {@code size="small"}.
     */
    Small,
    /**
     * {@code size="large"}.
     */
    Large;

    /**
     * Parses the value of an {@code ion-icon} {@code size} attribute.
     *
     * @param value {@code "small"} or {@code "large"}, in any case
     * @return the matching size
     * @throws IllegalArgumentException if the value is null or not an Ionicons preset size
     */
    public static IonIconSize fromAttribute(String value) {
        if (value != null) {
            for (IonIconSize size : values()) {
                if (size.getAttributeValue().equals(value.toLowerCase(Locale.ROOT))) {
                    return size;
                }
            }
        }
        throw new IllegalArgumentException("Unsupported ion-icon size '" + value + "', expected small or large");
    }

    /**
     * The value written to the {@code size} attribute.
     *
     * @return the lower-case attribute value
     */
    public String getAttributeValue() {
        return name().toLowerCase(Locale.ROOT);
    }
}
