package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional; // Important si on crée des données dans le test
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
        assertFalse(exo.getValidated(), "L'exercice ne doit pas être validé par défaut");

        // 3. Valider l'exercice
        exerciseService.validate(exo.getId());

        // 4. Vérifier la persistance
        Exercise loaded = exerciseService.getByID(exo.getId());
        assertTrue(loaded.getValidated(), "L'exercice devrait être validé");
        
        // 5. Vérifier le filtrage
        List<Exercise> list = exerciseService.getExercises(prof.getId(), "M2");
        assertFalse(list.isEmpty());
        assertEquals("Relativité", list.get(0).getTitle());
    }
}