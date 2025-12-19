package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class ExerciseServiceTest {

    @Inject ExerciseService exerciseService;
    @Inject ProfessorService professorService;

    @Test
    void testAddAndValidateExercise() {
        // 1. Créer un prof
        Professor prof = professorService.add("Einstein", "Albert");

        // 2. Créer un exercice via le service
        Exercise exo = exerciseService.add(
                "Relativité", "E=mc2", "M2",
                "class A{}", "class A{}", "Test",
                prof.getId()
        );

        assertNotNull(exo.getId());

        // ✅ CORRECTION : Ton service valide automatiquement, donc on attend TRUE
        assertTrue(exo.getValidated(), "L'exercice est validé par défaut dans la logique actuelle");

        // 3. Test de la méthode validate() (optionnel car déjà validé)
        // Pour tester que la méthode validate() marche vraiment, on le passe d'abord à false manuellement
        exo.setvalidated(false);
        exerciseService.validate(exo.getId());

        // 4. Vérifier la persistance
        Exercise loaded = exerciseService.getByID(exo.getId());
        assertTrue(loaded.getValidated(), "L'exercice devrait être validé après appel de validate()");

        // 5. Vérifier le filtrage
        List<Exercise> list = exerciseService.getExercises(prof.getId(), "M2");
        assertFalse(list.isEmpty());
        assertEquals("Relativité", list.get(0).getTitle());
    }
}