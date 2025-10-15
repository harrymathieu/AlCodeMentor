package fr.umlv.m1.services;

import fr.umlv.m1.model.Professor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ProfesseurService {

  public List<Professor> listAll() {
    return Professor.listAll();
  }

  @Transactional
  public Professor add(String name, String lastname) {
    var p = new Professor();
    p.setName(name);
    p.setLastname(lastname);
    p.persist();
    return p;
  }

  @Transactional
  public void delete(Long id) {
    Professor.deleteById(id);
  }
}
