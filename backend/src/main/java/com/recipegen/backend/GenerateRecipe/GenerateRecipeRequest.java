package com.recipegen.backend.GenerateRecipe;

import java.util.List;

public record GenerateRecipeRequest
        (String userName, String culinaryTradition,
         List<IngredientDTO> ingredients) {
}
