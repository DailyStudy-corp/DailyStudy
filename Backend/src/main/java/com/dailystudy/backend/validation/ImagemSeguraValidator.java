package com.dailystudy.backend.validation;

import com.dailystudy.backend.util.ImageUrlValidator;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ImagemSeguraValidator implements ConstraintValidator<ImagemSegura, String> {

    private final ImageUrlValidator imageUrlValidator;

    public ImagemSeguraValidator(ImageUrlValidator imageUrlValidator) {
        this.imageUrlValidator = imageUrlValidator;
    }

    public boolean isValid(String value, ConstraintValidatorContext context) {
        return imageUrlValidator.isSafeImage(value);
    }
}
