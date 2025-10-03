package fr.umlv.m1.rest;
import fr.umlv.m1.*;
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
    public List<Etudiant> getAll() {
        return service.lister();
    }

    @POST
    public void add(Etudiant e) {
        service.ajouter(e.nom(), e.prenom());
    }
}
