package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.*;

import com.guicedee.client.annotations.EnvironmentProperty;
import com.guicedee.client.annotations.GuiceOptions;
import com.guicedee.client.services.IGuiceDiscovery;

import java.util.Collection;
import java.util.List;

/**
 * The application entry point of the shared JWebMP Vert.x fixture (see the JWebMP Examples {@code core-vertx}
 * application): Guiced SPI discovery plus the JWebMP Vert.x connector, hosting the annotated pages of this plugin.
 */
@GuiceOptions(discoveryMode = GuiceOptions.DiscoveryMode.SPI)
@EnvironmentProperty(name = "HTTP_ENABLED", value = "true")
@EnvironmentProperty(name = "HTTP_HOST", value = "127.0.0.1")
public final class IonIconsFixtureApplication implements IGuiceDiscovery<IonIconsFixtureApplication> {
    @Override
    public Collection<Class<?>> classes() {
        return List.of(IonIconsDemoPage.class, IonIconsMissingIconPage.class);
    }
}
