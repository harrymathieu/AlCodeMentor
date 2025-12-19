package fr.umlv.m1.rest;

import fr.umlv.m1.dto.GetSubmissionDTO;
import fr.umlv.m1.dto.SubmissionRequest;
import fr.umlv.m1.dto.SubmissionSetFeedbackDTO;
import fr.umlv.m1.model.Submission;
import fr.umlv.m1.services.SubmissionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;


@Path("/api/submissions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubmissionResource {
    @Inject
    SubmissionService service;

    @GET public List<Submission> list(){ return service.listAll(); }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Submission getById(@PathParam("id") Long id){
        return service.getById(id);
    }

    @GET
    @Path("/students/{studentId}")
    public List<Submission> getByStudent(@PathParam("studentId") Long studentId) {
        return service.getByStudent(studentId);
    }

    // recuperer la liste des soumissions sur un exercice
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/exercises/{exerciseId}")
    public List<Submission> getByExercise(@PathParam("exerciseId") Long exerciseId) {
        return service.getByExercise(exerciseId);
    }

    //recuperer la soumission d'un étudiant sur un exercice
    @GET
    @Path("by-student-exercise")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Submission getSubmission( @BeanParam GetSubmissionDTO sub) {
        return service.findSubmission(sub.studentId(), sub.exerciseId());
    }

    @PATCH
    @Path("/{id}/feedback")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Submission updateFeedback(@PathParam("id") Long id, SubmissionSetFeedbackDTO dto) {
        return service.addFeedback(id, dto.feedback());
    }


    @POST
    public Submission add(SubmissionRequest req){
        return service.add(req.studentId(), req.exerciseId(), req.codeSubmit());
    }

    @DELETE
    @Path("exercise/{id}")
    public void deleteSubmissionsByExercise(Long id){
        service.deleteSubmissionsByExercise(id);
    }

}