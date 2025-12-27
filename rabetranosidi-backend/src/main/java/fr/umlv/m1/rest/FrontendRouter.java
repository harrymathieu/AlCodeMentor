package fr.umlv.m1.rest;

import io.vertx.ext.web.Router;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class FrontendRouter {

    public void init(@Observes Router router) {
        router.route("/*").handler(ctx -> {
            String path = ctx.normalizedPath();
            if (path.startsWith("/api") || path.contains(".")) {
                ctx.next();
            } else {
                // Redirige tout le reste vers index.html pour le SPA React
                ctx.reroute("/index.html");
            }
        });
    }
}