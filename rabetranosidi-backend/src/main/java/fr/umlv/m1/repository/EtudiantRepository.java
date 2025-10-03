package fr.umlv.m1.repository;

import fr.umlv.m1.model.Etudiant;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EtudiantRepository implements PanacheRepository<Etudiant> {
    // Hérite déjà de findAll(), persist(), deleteById() etc.
}
