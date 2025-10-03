package fr.umlv.m1.services;
import  fr.umlv.m1.*;

import fr.umlv.m1.model.Etudiant;
import fr.umlv.m1.repository.EtudiantRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EtudiantService {
    @Inject
    EtudiantRepository repo;

    public void ajouter(String nom, String prenom) {
        repo.save(new Etudiant(null, nom, prenom));
    }

    public List<Etudiant> lister() {
        return repo.findAll();
    }
}
