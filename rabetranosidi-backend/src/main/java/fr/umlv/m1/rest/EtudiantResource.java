package fr.umlv.m1.rest;

import fr.umlv.m1.model.Etudiant;
import fr.umlv.m1.services.EtudiantService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/etudiants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EtudiantResource {

    @Inject
    EtudiantService service;

    @GET
    public List<Etudiant> list() {
        return service.listAll();
    }

    @POST
    public Etudiant add(Etudiant etu) {
        return service.add(etu.nom, etu.prenom);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") Long id) {
        service.delete(id);
    }
}
