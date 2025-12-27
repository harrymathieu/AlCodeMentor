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

    @GET
    public List<Submission> list() {
        return service.listAll();
    }

    @GET
    @Path("/{id}")
    public Submission getById(@PathParam("id") Long id) {
        return service.getById(id);
    }

    @GET
    @Path("/students/{studentId}")
    public List<Submission> getByStudent(@PathParam("studentId") Long studentId) {
        return service.getByStudent(studentId);
    }

    @GET
    @Path("/exercises/{exerciseId}")
    public List<Submission> getByExercise(@PathParam("exerciseId") Long exerciseId) {
        return service.getByExercise(exerciseId);
    }

    @GET
    @Path("/by-student-exercise")
    public Submission getSubmission(@BeanParam GetSubmissionDTO sub) {
        return service.findSubmission(sub.studentId(), sub.exerciseId());
    }

    @PATCH
    @Path("/{id}/feedback")
    public Submission updateFeedback(@PathParam("id") Long id, SubmissionSetFeedbackDTO dto) {
        return service.addFeedback(id, dto.feedback());
    }

    @POST
    public Submission add(SubmissionRequest req) {
        return service.add(req.studentId(), req.exerciseId(), req.codeSubmit());
    }

    @DELETE
    @Path("/exercise/{id}")
    public void deleteSubmissionsByExercise(@PathParam("id") Long id) {
        service.deleteSubmissionsByExercise(id);
    }
}