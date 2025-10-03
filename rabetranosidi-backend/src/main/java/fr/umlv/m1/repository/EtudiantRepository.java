package fr.umlv.m1.repository;
import fr.umlv.m1.*;
import fr.umlv.m1.model.Etudiant;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class EtudiantRepository  {
    @PersistenceContext
    EntityManager em;

    public void save(Etudiant e) {
        em.persist(e);
    }

    public List<Etudiant> findAll() {
        return em.createQuery("SELECT e FROM Etudiant e", Etudiant.class)
                 .getResultList();
    }
}
