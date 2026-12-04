package sk.upjs.ics.service;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import sk.upjs.ics.exception.BadRequestException;

public final class EntityValidator {

    private static final Validator VALIDATOR = Validation.byDefaultProvider()
            .configure()
            .messageInterpolator(new ParameterMessageInterpolator())
            .buildValidatorFactory()
            .getValidator();

    private EntityValidator() {
    }

    public static <T> void validate(T entity) {
        var violations = VALIDATOR.validate(entity);
        if (!violations.isEmpty()) {
            throw new BadRequestException(violations.iterator().next().getMessage());
        }
    }
}
