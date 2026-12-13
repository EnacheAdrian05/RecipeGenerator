package com.recipegen.backend.GenerateRecipe.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties
public record RecipeDTO
        (String title, List<IngredientDTO> ingredients, List<String> steps) {
}
