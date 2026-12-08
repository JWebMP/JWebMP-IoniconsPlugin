module com.jwebmp.plugins.ionic.ionicons {
    exports com.jwebmp.plugins.ionic.ionicons;

    requires transitive com.jwebmp.core;
    requires transitive com.jwebmp.client;
    requires transitive com.jwebmp.core.base.angular.client;
    requires transitive com.guicedee.vertx.web;
    requires static jakarta.validation;

    provides com.jwebmp.core.services.IPageConfigurator with
            com.jwebmp.plugins.ionic.ionicons.IonIconsPageConfigurator;
    provides com.guicedee.vertx.web.spi.VertxRouterConfigurator with
            com.jwebmp.plugins.ionic.ionicons.IonIconsRoutes;

    opens com.jwebmp.plugins.ionic.ionicons to
            tools.jackson.databind,
            com.google.guice,
            com.jwebmp.core;
}
