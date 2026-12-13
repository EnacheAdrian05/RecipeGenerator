package com.recipegen.backend.GenerateRecipe;

public class ModelResponseException extends RuntimeException {
    public ModelResponseException(String message) {
        super(message);
    }

    public ModelResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}