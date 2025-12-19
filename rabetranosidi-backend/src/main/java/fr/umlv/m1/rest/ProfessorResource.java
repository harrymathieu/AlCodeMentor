package fr.umlv.m1.rest;



import fr.umlv.m1.model.Professor;
import fr.umlv.m1.services.ProfessorService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;


@Path("/api/professors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfessorResource {
    @Inject
    ProfessorService service;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Professor> list(){ return service.listAll(); }

    @Path("/{id}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Professor getProfessorByID(@PathParam("id") Long id){
        return service.getProfessorByID(id);
    }


    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Professor add(Professor p){
        return service.add(p.getLastname(), p.getFirstname());
    }
}
