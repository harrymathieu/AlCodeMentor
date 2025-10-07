package fr.umlv.m1.config;
// Définit le package de ton projet, ici dans le dossier config

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
// Import des classes nécessaires pour créer un filtre JAX-RS (REST) et gérer les requêtes/réponses

@Provider
// Cette annotation dit à Quarkus que cette classe est un **fournisseur** JAX-RS.
// Ici, cela permet d’enregistrer le filtre pour toutes les requêtes REST automatiquement.

public class CorsFilter implements ContainerResponseFilter {
    // Déclare la classe CorsFilter qui implémente ContainerResponseFilter
    // ContainerResponseFilter permet d’intercepter **toutes les réponses HTTP** envoyées par ton serveur

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        // La méthode filter est exécutée **à chaque réponse HTTP**
        // requestContext contient les informations de la requête entrante
        // responseContext contient les informations de la réponse sortante et permet de la modifier

        // On ajoute les headers CORS pour permettre à ton front (localhost:5173) d’accéder au backend
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        // "*" signifie que toutes les origines peuvent accéder au backend
        // tu peux mettre "http://localhost:5173" pour restreindre au front uniquement

        responseContext.getHeaders().add("Access-Control-Allow-Headers",
                "origin, content-type, accept, authorization");
        // Indique quels headers HTTP sont autorisés côté client (ex: Content-Type, Authorization...)

        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
        // Autorise l’envoi de cookies et autres credentials si nécessaire

        responseContext.getHeaders().add("Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        // Autorise toutes les méthodes HTTP que ton front peut utiliser
    }
}
