package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.*;

import com.jwebmp.core.Page;
import com.jwebmp.core.annotations.PageConfiguration;
import com.jwebmp.core.base.html.DivSimple;

/**
 * A hosted page with one icon per supported rendering feature.
 */
@PageConfiguration(url = "/ionicons")
public class IonIconsDemoPage extends Page<IonIconsDemoPage> {
    public IonIconsDemoPage() {
        super("Ionicons");
        DivSimple<?> icons = new DivSimple<>();
        icons.setID("icons");
        icons.add(new IonIcon<>(IonIcons.heart));
        icons.add(new IonIcon<>(IonIcons.home).setStyle(IonIconStyle.Outline).setSize(IonIconSize.Large));
        icons.add(new IonIcon<>(IonIcons.logo_github));
        getBody().add(icons);
    }
}
