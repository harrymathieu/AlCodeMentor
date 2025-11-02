package fr.umlv.m1.rest;

import fr.umlv.m1.model.Student;
import fr.umlv.m1.services.StudentService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/students")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentResource {
    @Inject StudentService service;

    @GET public List<Student> list(){ return service.listAll(); }

    @Path("/{id}")
    @GET public Student getStudentByID( @PathParam("id") long id) {
        return service.getStudentByID(id);
    }

    @POST public Student add(Student etu){
        return service.add(etu.getLastname(), etu.getFirstname());
    }

    @DELETE @Path("/{id}") public void delete(@PathParam("id") Long id){ service.delete(id); }
}

