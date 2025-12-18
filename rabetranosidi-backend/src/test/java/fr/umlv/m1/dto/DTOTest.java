package fr.umlv.m1.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DTOTest {

    @Test
    void shouldCreateDTO_WhenAllFieldsAreValid() {
        CreateExerciseDTO dto = new CreateExerciseDTO(
            "Titre", "Enoncé", "L1", "class A{}", "class A{}", "Test", 1L
        );
        assertNotNull(dto);
        assertEquals("Titre", dto.title());
    }

    @Test
    void shouldThrowException_WhenTitleIsNull() {
        // On vérifie que le constructeur lance bien une exception si null
        assertThrows(NullPointerException.class, () -> {
            new CreateExerciseDTO(null, "Enoncé", "L1", "Code", "Sol", "Test", 1L);
        });
    }

    @Test
    void testPromptRequest_Validation() {
        // Cas Invalide (Prompt null)
        assertThrows(NullPointerException.class, () -> {
            new PromptRequest(null, 1L);
        });
    }

    // Tu peux faire pareil pour les autres champs obligatoires
}