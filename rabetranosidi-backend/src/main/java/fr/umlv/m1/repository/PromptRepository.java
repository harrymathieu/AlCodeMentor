package fr.umlv.m1.repository;

import fr.umlv.m1.model.Prompt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
public class PromptRepository {

    @Inject
    EntityManager em;

    public void persist(Prompt prompt) {
        em.persist(prompt);
    }

    public Prompt findById(Long id) {
        return em.find(Prompt.class, id);
    }

    public List<Prompt> listAll() {
        return em.createQuery("SELECT p FROM Prompt p", Prompt.class).getResultList();
    }

    public void deleteById(Long id) {
        Prompt p = findById(id);
        if (p != null) {
            em.remove(p);
        }
    }
}