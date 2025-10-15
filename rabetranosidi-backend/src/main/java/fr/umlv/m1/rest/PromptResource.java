package fr.umlv.m1.rest;

import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.services.PromptService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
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
  public Prompt add(Map<String, Object> json) {
    var texte = (String) json.get("textePrompt");
    var reponse = (String) json.get("reponseLLM");
    var modele = (String) json.get("modeleLLM");
    var exerciceId = ((Number) json.get("exerciceId")).longValue();
    var professeurId = ((Number) json.get("professeurId")).longValue();
    return service.add(texte, reponse, modele, exerciceId, professeurId);
  }

  @DELETE
  @Path("/{id}")
  public void delete(@PathParam("id") Long id) {
    service.delete(id);
  }
}