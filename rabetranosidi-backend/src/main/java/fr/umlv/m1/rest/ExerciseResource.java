package fr.umlv.m1.rest;

import fr.umlv.m1.dto.ExerciseRequest;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.services.ExerciseService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExerciseResource {
    @Inject
    ExerciseService service;

    @GET public List<Exercise> list(@BeanParam ExerciseRequest request){
        return service.getExerises(request.professorId, request.difficulty);
    }

    @POST
    public Exercise add(Map<String,Object> json){
        String titre = (String) json.get("titre");
        String enonce = (String) json.get("enonce");
        String diff   = (String) json.get("difficulte");
        Long profId   = json.get("professorId")==null? null : ((Number)json.get("professorId")).longValue();
        return service.add(titre, enonce, diff, profId);
    }
}
