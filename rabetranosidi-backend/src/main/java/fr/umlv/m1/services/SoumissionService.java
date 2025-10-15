package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Soumission;
import fr.umlv.m1.model.Student;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class SoumissionService {

  public List<Soumission> listAll() {
    return Soumission.listAll();
  }

  @Transactional
  public Soumission add(Long studentId, Long exerciceId, String code) {
    var s = new Soumission();
    s.setStudent(Student.findById(studentId));
    s.setExercice(Exercice.findById(exerciceId));
    s.setCodeSoumis(code);
    s.setStatut("ENVOYÉ");
    s.setNote(0);
    s.setRetourTests("Non évalué");
    s.persist();
    return s;
  }

  @Transactional
  public void delete(Long id) {
    Soumission.deleteById(id);
  }
}