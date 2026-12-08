module com.jwebmp.plugins.ionic.ionicons.test {
    requires com.jwebmp.plugins.ionic.ionicons;
    requires com.jwebmp.core;
    requires com.jwebmp.vertx;
    requires com.guicedee.client;
    requires com.guicedee.guicedinjection;
    requires java.net.http;
    requires org.junit.jupiter.api;

    provides com.guicedee.client.services.IGuiceDiscovery with
            com.jwebmp.plugins.ionic.ionicons.test.IonIconsFixtureApplication;

    opens com.jwebmp.plugins.ionic.ionicons.test to
            com.google.guice,
            com.jwebmp.core,
            com.jwebmp.vertx,
            tools.jackson.databind,
            org.junit.platform.commons;
}
