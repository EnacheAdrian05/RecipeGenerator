package com.recipegen.backend.GenerateRecipe.dtos;

public record ViolationDTO(
        String ingredient, String ruleType, String ruleName
) {
    @Override
    public String toString() {
        return "'" + this.ingredient +
                "' violates " + this.ruleType +
                " restriction: " + this.ruleName;
    }
}
