package fr.umlv.m1.rest;



import fr.umlv.m1.model.Professor;
import fr.umlv.m1.services.ProfesseurService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/professeurs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfesseurRessource {

  @Inject
  ProfesseurService service;

  @GET
  public List<Professor> list() {
    return service.listAll();
  }

  @POST
  public Professor add(Professor p) {
    return service.add(p.getName(), p.getLastname());
  }

  @DELETE
  @Path("/{id}")
  public void delete(@PathParam("id") Long id) {
    service.delete(id);
  }
}
