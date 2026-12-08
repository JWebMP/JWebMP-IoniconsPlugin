package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.*;

import com.jwebmp.core.Page;
import com.jwebmp.core.annotations.PageConfiguration;

/**
 * A hosted page whose icon was never assigned: rendering must not emit an {@code ion-icon} with no {@code name}.
 */
@PageConfiguration(url = "/ionicons-missing-icon")
public class IonIconsMissingIconPage extends Page<IonIconsMissingIconPage> {
    public IonIconsMissingIconPage() {
        super("Ionicons missing icon");
        getBody().add(new IonIcon<>());
    }
}
