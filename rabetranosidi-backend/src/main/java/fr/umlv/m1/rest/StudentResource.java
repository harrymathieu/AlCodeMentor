package fr.umlv.m1.rest;

import fr.umlv.m1.dto.ExecutionResult;
import fr.umlv.m1.dto.StudentExecutionRequest;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.services.CodeRunnerService;
import fr.umlv.m1.services.StudentService;
import fr.umlv.m1.services.SubmissionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import jakarta.ws.rs.core.Response;

@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {
    @Inject StudentService service;

    // --- NOUVELLES INJECTIONS POUR LA PARTIE CODE ---//
    @Inject
    ExerciseRepository exerciseRepository;

    @Inject
    CodeRunnerService runnerService; // Le moteur de compilation

    @Inject
    SubmissionService submissionService; // Pour sauvegarder les rendus
    // -----------------------------------------//
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Student> list(){ return service.listAll(); }

    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @GET public Student getStudentByID( @PathParam("id") long id) {
        return service.getStudentByID(id);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Student add(Student etu){
        return service.add(etu.getLastname(), etu.getFirstname());
    }

    @DELETE
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public void delete(@PathParam("id") Long id){ service.delete(id); }


    // -----------------------------------------------------------
    // PARTIE 2 : NOUVELLES FONCTIONNALITÉS (Execute & Submit)
    // -----------------------------------------------------------

    /**
     * Action "LANCER LE CODE" (Sandbox).
     * URL : POST /students/execute
     * L'étudiant teste son code sans sauvegarder.
     */
    @POST
    @Path("/execute")
    public Response executeCode(StudentExecutionRequest request) {
        // Validation simple
        if (request.exerciseId() == null || request.studentCode() == null) {
            return Response.status(400).entity("ID exercice et code requis").build();
        }

        // 1. Récupérer l'exercice pour avoir les tests secrets
        Exercise exercise = exerciseRepository.findById(request.exerciseId());
        if (exercise == null) {
            return Response.status(404).entity("Exercice introuvable").build();
        }

        // 2. Compilation et Test (Code Etudiant vs Tests Unitaire de l'Exercice)
        ExecutionResult result = runnerService.compileAndTest(
                request.studentCode(),
                exercise.getTestUnitary()
        );

        return Response.ok(result).build();
    }

    /**
     * Action "SOUMETTRE".
     * URL : POST /students/{id}/submit
     * L'étudiant {id} soumet sa solution pour l'exercice donné.
     * Le système valide et enregistre le résultat.
     */
    @POST
    @Path("/{id}/submit")
    public Response submitCode(@PathParam("id") Long studentId, StudentExecutionRequest request) {
        // Validation
        if (request.exerciseId() == null) return Response.status(400).entity("ExerciseId manquant").build();

        Exercise exercise = exerciseRepository.findById(request.exerciseId());
        if (exercise == null) return Response.status(404).entity("Exercice introuvable").build();

        // 1. On exécute les tests
        ExecutionResult result = runnerService.compileAndTest(
                request.studentCode(),
                exercise.getTestUnitary()
        );

        // 2. On sauvegarde la soumission avec le statut calculé (VALIDE ou ECHEC)
        // Utilise la méthode createWithStatus que nous avons ajoutée dans SubmissionService
        submissionService.createWithStatus(
                studentId,
                request.exerciseId(),
                request.studentCode(),
                result.testsPassed()
        );

        // 3. On renvoie le résultat de l'exécution (pour afficher les erreurs à l'étudiant)
        return Response.ok(result).build();
    }
}

