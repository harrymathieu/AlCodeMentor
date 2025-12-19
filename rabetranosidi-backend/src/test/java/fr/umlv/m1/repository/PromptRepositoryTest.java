package fr.umlv.m1.repository;

import fr.umlv.m1.model.Prompt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class PromptRepositoryTest {

    private final EntityManager em;

    public PromptRepositoryTest(EntityManager em) {
        this.em = Objects.requireNonNull(em);
    }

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