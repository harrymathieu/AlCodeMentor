package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Professor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ExerciceService {

  public List<Exercice> listAll() {
    return Exercice.listAll();
  }

  @Transactional
  public Exercice add(String titre, String enonce, String difficulte, Long professeurId) {
    var exo = new Exercice();
    exo.setTitre(titre);
    exo.setEnonce(enonce); ;
    exo.setDifficulte(difficulte); ;
    exo.setProfessor(Professor.findById(professeurId)); ;
    exo.persist();
    return exo;
  }

  @Transactional
  public void delete(Long id) {
    Exercice.deleteById(id);
  }
}