package sk.upjs.ics.entity;

import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EntityValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = jakarta.validation.Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void allowsNullIdsAndZeroPointValuesForNewEntities() {
        var now = OffsetDateTime.now();
        var entities = List.of(
                new Algorithm(null, "Caesar", AlgorithmType.SUBSTITUTION),
                new Lesson(null, null, "Lesson", "Content"),
                new Challenge(null, 1L, "DEF", "ABC", 1, 0),
                new Hint(null, 1L, "Hint", 0),
                new Attempt(null, 1L, null, 0, now),
                new Achievement(null, "Achievement", "Description", "{}"),
                new User(null, Map.of(), List.of(), "learner", "salt:hash", 0, now, false));

        entities.forEach(entity -> assertTrue(validator.validate(entity).isEmpty(),
                () -> entity.getClass().getSimpleName() + " should be valid"));
    }

    @Test
    void enforcesDatabaseFieldLengthsAndNonNegativePointValues() {
        var now = OffsetDateTime.now();

        assertFalse(validator.validate(new Lesson(null, null, "x".repeat(31), "")).isEmpty());
        assertFalse(validator.validate(new Achievement(null, "x".repeat(31), "", "{}")).isEmpty());
        assertFalse(validator.validate(new User(null, Map.of(), List.of(), "learner", "x".repeat(129),
                0, now, false)).isEmpty());
        assertFalse(validator.validate(new Challenge(null, 1L, "x", "y", 1, -1)).isEmpty());
        assertFalse(validator.validate(new Hint(null, 1L, "hint", -1)).isEmpty());
    }
}
