package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Soumission;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.SoumissionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class SoumissionService {
    @Inject
    SoumissionRepository repo;

    public List<Soumission> listAll(){ return repo.listAll(); }

    @Transactional
    public Soumission add(Long studentId, Long exerciceId, String code){
        var s = new Soumission();
        s.setStudent(Student.findById(studentId));
        s.setExercice(Exercice.findById(exerciceId));
        s.setCodeSoumis(code);
        s.setStatut("ENVOYE");
        repo.persist(s);
        return s;
    }
}