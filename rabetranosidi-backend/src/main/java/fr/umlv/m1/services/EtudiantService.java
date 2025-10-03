package fr.umlv.m1.services;

import fr.umlv.m1.model.Etudiant;
import fr.umlv.m1.repository.EtudiantRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class EtudiantService {

    @Inject
    EtudiantRepository repository;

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
