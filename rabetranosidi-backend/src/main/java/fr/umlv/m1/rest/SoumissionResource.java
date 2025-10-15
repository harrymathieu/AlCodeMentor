package fr.umlv.m1.rest;

import fr.umlv.m1.model.Soumission;
import fr.umlv.m1.services.SoumissionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/soumissions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SoumissionResource {

  @Inject
  SoumissionService service;

  @GET
  public List<Soumission> list() {
    return service.listAll();
  }

  @POST
  public Soumission add(Map<String, Object> json) {
    var studentId = ((Number) json.get("studentId")).longValue();
    var exerciceId = ((Number) json.get("exerciceId")).longValue();
    var code = (String) json.get("codeSoumis");
    return service.add(studentId, exerciceId, code);
  }

  @DELETE
  @Path("/{id}")
  public void delete(@PathParam("id") Long id) {
    service.delete(id);
  }
}