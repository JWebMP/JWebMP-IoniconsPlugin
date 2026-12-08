package com.jwebmp.plugins.ionic.ionicons;

import com.guicedee.vertx.web.spi.VertxRouterConfigurator;
import io.vertx.core.buffer.Buffer;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

import java.util.Optional;

/**
 * Serves the packaged Ionicons runtime same-origin at {@link IonIconsPageConfigurator#DEFAULT_BASE_PATH}.
 * <p>
 * Only exact entries of the {@linkplain IonIconsAssets#manifest() manifest} are served; every other path under the
 * prefix (including traversal attempts and the manifest itself) answers 404.
 */
public class IonIconsRoutes implements VertxRouterConfigurator<IonIconsRoutes> {
    /**
     * Public so the service loader can instantiate it.
     */
    public IonIconsRoutes() {
        // Nothing needed
    }

    @Override
    public Router builder(Router router) {
        String prefix = IonIconsPageConfigurator.DEFAULT_BASE_PATH;
        router.get(prefix + "*").handler(this::serve);
        return router;
    }

    private void serve(RoutingContext context) {
        String prefix = IonIconsPageConfigurator.DEFAULT_BASE_PATH;
        String path = context.normalizedPath();
        String name = path.startsWith(prefix) ? path.substring(prefix.length()) : null;
        if (!IonIconsAssets.isAllowed(name)) {
            context.response().setStatusCode(404).end();
            return;
        }
        context.vertx()
                .<Optional<byte[]>>executeBlocking(() -> IonIconsAssets.read(name), false)
                .onSuccess(content -> {
                    if (content.isEmpty()) {
                        context.response().setStatusCode(404).end();
                        return;
                    }
                    context.response()
                            .putHeader("Content-Type", IonIconsAssets.contentType(name))
                            .putHeader("X-Content-Type-Options", "nosniff")
                            .putHeader("Cache-Control", "public, max-age=86400")
                            .end(Buffer.buffer(content.get()));
                })
                .onFailure(context::fail);
    }
}
