package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;

import java.time.Instant;

public record GenerateRecipeApiResponse
        (RecipeDTO recipe, Instant timestamp) {
}
