package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("unused")
@RestController
@RequestMapping("/api/v1/recipe-gen/generate")
public class GenerateRecipeController {
    public final GenerateRecipeService recipeService;

    public GenerateRecipeController
            (GenerateRecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @Operation(summary = "Generate recipe",
               description = "Generate a recipe in accordance with user allergies, " +
                       "dietary restrictions, desired culinary tradition and available ingredients.")
    @ApiResponse(responseCode = "200",
                description = "A valid cooking recipe, " +
                        "taking into account the eventual constraints.")
    @PostMapping
    public ResponseEntity<?> generateRecipe(
            @RequestBody GenerateRecipeRequest req) {
        RecipeDTO recipe = this.recipeService.generateRecipe(
                req.userName(), req.culinaryTradition(), req.ingredients()
        );
        if (recipe == null) {
            Map<String, Object> res = new LinkedHashMap<>();
            res.put("error", "Could not generate recipe: insufficient data!");
            res.put("timestamp", Instant.now());
            return ResponseEntity.badRequest().body(res);
        }
        return ResponseEntity.ok(new GenerateRecipeApiResponse(
                recipe, Instant.now()
        ));
    }

}
