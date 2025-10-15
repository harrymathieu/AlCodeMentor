package fr.umlv.m1.rest;
import  fr.umlv.m1.dto.*;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.services.PromptService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import io.quarkiverse.langchain4j.jlama.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/prompts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PromptResource {

  @Inject
  PromptService service;

  @GET
  public List<Prompt> list() {
    return service.listAll();
  }

  @POST
  public Prompt add(Prompt prompt) {
    return service.add(prompt.getTextePrompt());
  }

  @DELETE
  @Path("/{id}")
  public void delete(@PathParam("id") Long id) {
    service.delete(id);
  }
}