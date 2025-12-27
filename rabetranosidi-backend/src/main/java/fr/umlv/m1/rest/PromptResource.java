package fr.umlv.m1.rest;

import fr.umlv.m1.dto.*;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.services.CodeRunnerService;
import fr.umlv.m1.services.PromptService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Objects;

@Path("/api/prompts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PromptResource {

    @Inject
    PromptService service;

    @Inject
    CodeRunnerService runnerService;

    @GET
    public List<Prompt> list() {
        return service.listAll();
    }

    @POST
    public Prompt add(PromptRequest prompt) {
        Objects.requireNonNull(prompt);
        return service.add(prompt.textPrompt(), prompt.professorId());
    }

    @GET
    @Path("/{id}/exercise")
    public Exercise getExercise(@PathParam("id") Long promptId) {
        return service.getExercise(promptId);
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") Long id) {
        service.delete(id);
    }

    @PATCH
    @Path("/{id}/regenerate")
    public Prompt regenerate(@PathParam("id") long id, PromptRegenerateRequest newPrompt) {
        return service.regenerate(id, newPrompt.textPrompt());
    }

    @POST
    @Path("/{id}/correction")
    public Prompt requestCorrection(@PathParam("id") Long id, CorrectionRequest request) {
        if (request == null || request.instruction() == null || request.instruction().isBlank()) {
            throw new BadRequestException("L'instruction est vide");
        }
        return service.requestCorrection2(id, request.instruction());
    }

    @POST
    @Path("/{id}/check")
    public ExecutionResult checkExercise(@PathParam("id") Long id) {
        Exercise exo = service.getExercise(id);
        if (exo == null) {
            throw new NotFoundException("Exercice non trouvé");
        }
        return runnerService.compileAndTest(exo.getSolutionExample(), exo.getTestUnitary());
    }
}