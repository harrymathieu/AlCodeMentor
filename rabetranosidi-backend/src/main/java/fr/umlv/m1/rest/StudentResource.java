package fr.umlv.m1.rest;

import fr.umlv.m1.dto.ExecutionResult;
import fr.umlv.m1.dto.StudentExecutionRequest;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.services.CodeRunnerService;
import fr.umlv.m1.services.ExerciseService; // J'ai remplacé Repository par Service
import fr.umlv.m1.services.StudentService;
import fr.umlv.m1.services.SubmissionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {

    @Inject StudentService studentService;
    @Inject ExerciseService exerciseService; // Utilise le Service, pas le Repository !
    @Inject CodeRunnerService runnerService;
    @Inject SubmissionService submissionService;

    @GET
    public List<Student> list() {
        return studentService.listAll();
    }

    @GET
    @Path("/{id}")
    public Student getStudentByID(@PathParam("id") long id) {
        return studentService.getStudentByID(id);
    }

    @POST
    public Student add(Student etu) {
        return studentService.add(etu.getLastname(), etu.getFirstname());
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") Long id) {
        studentService.delete(id);
    }

    @POST
    @Path("/execute")
    public Response executeCode(StudentExecutionRequest request) {
        if (request.exerciseId() == null || request.studentCode() == null) {
            return Response.status(400).entity("ID exercice et code requis").build();
        }
        // Utilisation du service pour récupérer l'exercice
        Exercise exercise = exerciseService.getByID(request.exerciseId());
        if (exercise == null) {
            return Response.status(404).entity("Exercice introuvable").build();
        }
        ExecutionResult result = runnerService.compileAndTest(request.studentCode(), exercise.getTestUnitary());
        return Response.ok(result).build();
    }

    @POST
    @Path("/{id}/submit")
    public Response submitCode(@PathParam("id") Long studentId, StudentExecutionRequest request) {
        if (request.exerciseId() == null) {
            return Response.status(400).entity("ExerciseId manquant").build();
        }
        Exercise exercise = exerciseService.getByID(request.exerciseId());
        if (exercise == null) {
            return Response.status(404).entity("Exercice introuvable").build();
        }

        ExecutionResult result = runnerService.compileAndTest(request.studentCode(), exercise.getTestUnitary());

        submissionService.createWithStatus(
                studentId,
                request.exerciseId(),
                request.studentCode(),
                result.testsPassed()
        );
        return Response.ok(result).build();
    }
}