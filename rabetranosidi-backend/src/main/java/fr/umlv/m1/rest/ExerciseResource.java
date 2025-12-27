package fr.umlv.m1.rest;

import fr.umlv.m1.dto.CreateExerciseDTO;
import fr.umlv.m1.dto.ExerciseRequest;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.services.ExerciseService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/api/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExerciseResource {

    @Inject
    ExerciseService service;

    @GET
    @Path("/submissions/{submissionId}")
    public Exercise getBySubmission(@PathParam("submissionId") long submissionId) {
        return service.getExerciseBySubmission(submissionId);
    }

    @GET
    public List<Exercise> getExercise(@BeanParam ExerciseRequest request) {
        return service.getExercises(request.professorId(), request.difficulty());
    }

    @GET
    @Path("/{id}")
    public Exercise getExerciseById(@PathParam("id") Long id) {
        return service.getByID(id);
    }

    @POST
    public Exercise add(CreateExerciseDTO dto) {
        return service.add(
                dto.title(),
                dto.statement(),
                dto.difficulty(),
                dto.skeletonCode(),
                dto.solutionExample(),
                dto.testUnitary(),
                dto.professorId()
        );
    }

    @DELETE
    @Path("/{id}")
    public void deleteExerciseById(@PathParam("id") Long id) {
        service.deleteById(id);
    }

    @PATCH
    @Path("/{id}/validate")
    public Exercise validate(@PathParam("id") Long id) {
        return service.validate(id);
    }
}