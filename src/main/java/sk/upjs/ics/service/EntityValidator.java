package sk.upjs.ics.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import sk.upjs.ics.exception.BadRequestException;

import java.util.Set;
import java.util.stream.Collectors;

/** Bean Validation (Hibernate Validator) of the entity records. ParameterMessageInterpolator needs no Jakarta EL. */
public final class EntityValidator {

    private static final ValidatorFactory FACTORY = Validation.byDefaultProvider()
            .configure()
            .messageInterpolator(new ParameterMessageInterpolator())
            .buildValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    private EntityValidator() {
    }

    /** @throws BadRequestException (messageKey admin.error.required) listing every violated constraint */
    public static <T> void validate(T entity) {
        if (entity == null) {
            throw new BadRequestException("Entity cannot be null", "admin.error.required");
        }
        Set<ConstraintViolation<T>> violations = VALIDATOR.validate(entity);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new BadRequestException(message, "admin.error.required");
        }
    }
}
