package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.GenerateRecipe.dtos.IngredientDTO;

import java.util.List;

public record GenerateRecipeRequest
        (String userName, String culinaryTradition,
         List<IngredientDTO> ingredients) {
}
