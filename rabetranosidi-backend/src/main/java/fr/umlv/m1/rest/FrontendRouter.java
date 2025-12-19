package fr.umlv.m1.rest; // Adapte le package

import io.vertx.ext.web.Router;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class FrontendRouter {

    public void init(@Observes Router router) {
        // Cette route capture TOUT (/*) ce qui n'a pas été géré avant
        router.route("/*").handler(ctx -> {
            String path = ctx.normalizedPath();

            // 1. Si c'est une requête API (/api/...), on laisse passer (ça renverra 404 si ça n'existe pas)
            // 2. Si c'est un fichier statique (.js, .css, .ico), on laisse passer
            if (path.startsWith("/api") || path.contains(".")) {
                ctx.next();
            } else {
                // 3. Pour tout le reste (routes React : /students, /create...), on sert l'index.html
                ctx.reroute("/index.html");
            }
        });
    }
}