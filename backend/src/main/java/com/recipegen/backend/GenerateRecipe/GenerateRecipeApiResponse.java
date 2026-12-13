package com.recipegen.backend.GenerateRecipe;

import java.time.Instant;

public record GenerateRecipeApiResponse
        (RecipeDTO recipe, Instant timestamp) {
}
