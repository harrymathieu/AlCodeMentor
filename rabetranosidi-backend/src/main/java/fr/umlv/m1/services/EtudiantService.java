package fr.umlv.m1.services;

import fr.umlv.m1.model.Etudiant;
import jakarta.annotation.PostConstruct;
import fr.umlv.m1.repository.EtudiantRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

import jakarta.enterprise.event.Observes;
import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class EtudiantService {

  @Inject
  EtudiantRepository repository;


  @Transactional
  void onStart(@Observes StartupEvent ev) {
    if (repository.listAll().isEmpty()) {
        var e1 = new Etudiant();
        e1.nom = "RABETRANO";
        e1.prenom = "Mathieu";

        var e2 = new Etudiant();
        e2.nom = "SIDI";
        e2.prenom = "Mouayad";

        repository.persist(e1);
        repository.persist(e2);
     }
  }

  public List<Etudiant> listAll() {
    return repository.listAll();
  }

  @Transactional
  public Etudiant add(String nom, String prenom) {
    Etudiant e = new Etudiant();
    e.nom = nom;
    e.prenom = prenom;
    repository.persist(e);
    return e;
  }

  @Transactional
  public void delete(Long id) {
    repository.deleteById(id);
  }
}

