package com.dlos.auth_service.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PasswordConstraintValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {
    String message() default "password must be 8-128 chars, contain upper & lower case, digit and special char";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
