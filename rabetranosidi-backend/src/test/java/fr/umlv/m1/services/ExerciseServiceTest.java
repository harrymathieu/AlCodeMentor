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

    // Champs finaux
    private final ExerciseService exerciseService;
    private final ProfessorService professorService;

    // ✅ Injection par constructeur (Consigne respectée)
    @Inject
    public ExerciseServiceTest(ExerciseService exerciseService, ProfessorService professorService) {
        this.exerciseService = exerciseService;
        this.professorService = professorService;
    }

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

        // Vérification de la validation par défaut (TRUE dans votre logique actuelle)
        assertTrue(exo.getValidated(), "L'exercice est validé par défaut dans la logique actuelle");

        // 3. Test de la méthode validate()
        // On force à false pour vérifier que la méthode validate() fait bien son travail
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