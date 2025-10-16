package fr.umlv.m1;


import fr.umlv.m1.model.*;
import fr.umlv.m1.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class DataSeeder {

    @Inject StudentRepository   studentRepo;
    @Inject ProfessorRepository professorRepo;

    @Transactional
    void onStart(@Observes StartupEvent ev){
        if (professorRepo.count()==0){
            professorRepo.persist(new Professor("Forax","Rémi"));
            professorRepo.persist(new Professor("RABETRANO","Mathieu"));
            professorRepo.persist(new Professor("SIDI","Mouayad"));
        }
        if (studentRepo.count()==0){
            studentRepo.persist(new Student("Doe","John"));
            studentRepo.persist(new Student("Dupont","Alice"));
        }
    }
}
