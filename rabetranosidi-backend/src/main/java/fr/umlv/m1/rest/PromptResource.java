package fr.umlv.m1.rest;
import  fr.umlv.m1.dto.*;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.services.PromptService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import io.quarkiverse.langchain4j.jlama.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Path("/prompts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PromptResource {
    @Inject PromptService service;

    @GET public List<Prompt> list(){ return service.listAll(); }


    //@Transactional
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Prompt add(PromptRequest prompt) {
      Objects.requireNonNull(prompt);
      return service.add(prompt.textPrompt(),prompt.professorId());
    }

    @Path("{id}/exercise")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Exercise getExercise(@PathParam("id") Long promptId){
        return service.getExercise(promptId);
    }

    @DELETE @Path("/{id}")
    public void delete(@PathParam("id") Long id){ service.delete(id); }

    @PATCH
    @Path("/{id}/regenerate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Prompt regenerate(@PathParam("id") long id, PromptRegenerateRequest newPrompt) {
        return service.regenerate(id, newPrompt.textPrompt());
    }

    @POST
    @Path("/{id}/correction")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Prompt requestCorrection(@PathParam("id") Long id, CorrectionRequest request) {
        // Vérification de sécurité simple
        if (request == null || request.instruction() == null || request.instruction().isBlank()) {
            throw new BadRequestException("L'instruction est vide");
        }

        // Appel au service
        return service.requestCorrection(id, request.instruction());
    }
}