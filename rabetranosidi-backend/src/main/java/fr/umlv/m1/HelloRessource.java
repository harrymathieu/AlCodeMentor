package fr.umlv.m1;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/hello")
public class HelloRessource {
  @GET
  @Produces(MediaType.TEXT_PLAIN)
  public String hello() {
      //juste un test
      return "Bonjour depuis Quarkus";
  }
}
