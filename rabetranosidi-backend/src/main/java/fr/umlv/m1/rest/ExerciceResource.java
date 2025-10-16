package fr.umlv.m1.rest;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.services.ExerciceService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/exercices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExerciceResource {
    @Inject ExerciceService service;

    @GET public List<Exercice> list(){ return service.listAll(); }

    @POST
    public Exercice add(Map<String,Object> json){
        String titre = (String) json.get("titre");
        String enonce = (String) json.get("enonce");
        String diff   = (String) json.get("difficulte");
        Long profId   = json.get("professorId")==null? null : ((Number)json.get("professorId")).longValue();
        return service.add(titre, enonce, diff, profId);
    }
}
