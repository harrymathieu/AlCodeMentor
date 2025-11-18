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

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Exercise> getValidatedExercises(){
        return service.listExerciseValidated();
    }

    @GET
    @Path("/submissions/{submissionId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Exercise getBySubmission(@PathParam("submissionId") long submissionId){
        return service.getExerciseBySubmission(submissionId);
    }


    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public List<Exercise> getExercise(@BeanParam  ExerciseRequest request){
        return service.getExercises(request.professorId(), request.difficulty());
    }


    @Path("/{id}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Exercise getExerciseById(@PathParam("id") Long id){
        return service.getByID(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Exercise add(CreateExerciseDTO dto){
        return service.add(dto.title(), dto.statement(), dto.difficulty(), dto.skeletonCode(), dto.solutionExample(), dto.testUnitary(),dto.professorId() );
    }

    @Path("/{id}")
    @DELETE
    public void deleteExerciseById(@PathParam("id") Long id) {
        service.deleteById(id);
    }

    @PATCH
    @Path("/{id}/validate")
    @Transactional
    public Exercise validate(@PathParam("id") Long id) {
        Exercise exo = Exercise.findById(id);
        if (exo == null) {
            throw new NotFoundException("Exercise not found");
        }
        exo.setvalidated(true);
        return exo;
    }


}
