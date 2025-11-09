package fr.umlv.m1.rest;

import fr.umlv.m1.dto.CreateExerciseDTO;
import fr.umlv.m1.dto.ExerciseRequest;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.services.ExerciseService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExerciseResource {
    @Inject
    ExerciseService service;

    /*@GET public List<Exercise> list(){
        return service.listAll();
    }*/
// String titre, String enonce, String difficulte, Long professorId


    @GET
    public List<Exercise> getExercise(@BeanParam  ExerciseRequest request){
        return service.getExercises(request.professorId(), request.difficulty());
    }

    @Path("/{id}")
    @GET
    public Exercise getExerciseById(@PathParam("id") Long id){
        return service.getByID(id);
    }

    @POST
    @Transactional
    public Exercise add(CreateExerciseDTO dto){
        return service.add(dto.title(), dto.statement(), dto.difficulty(), dto.skeletonCode(), dto.solutionExample(), dto.professorId() );
    }

}
