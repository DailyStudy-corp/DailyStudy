package com.dailystudy.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ImagemSeguraValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ImagemSegura {

    String message() default "URL de imagem inválida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
