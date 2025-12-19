package fr.umlv.m1.model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class PromptTest {

    private final EntityManager em;

    @Inject
    public PromptTest(EntityManager em) {
        this.em = em;
    }

    @Test
    void shouldRequireTextPrompt() {
        assertThrows(NullPointerException.class, () -> new Prompt(null));
    }

    @Test
    @Transactional
    void shouldCascadeRemovalToExercise() {
        // 1. Setup
        Prompt prompt = new Prompt("Génère un exo");
        Exercise exo = new Exercise("Auto", "Statement", "L3");
        prompt.setExercise(exo);

        em.persist(prompt);
        em.flush();
        Long exerciseId = exo.getId();
        assertNotNull(exerciseId);

        // 2. Suppression du prompt
        em.remove(prompt);
        em.flush();
        em.clear();

        // 3. Vérification (OrphanRemoval doit avoir supprimé l'exercice)
        Exercise deletedExo = em.find(Exercise.class, exerciseId);
        assertNull(deletedExo, "L'exercice devrait être supprimé via la cascade");
    }
}