package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.GenerateRecipe.dtos.IngredientDTO;
import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;
import com.recipegen.backend.GenerateRecipe.dtos.ViolationDTO;
import com.recipegen.backend.GenerateRecipe.exceptions.RecipeGenerationException;
import com.recipegen.backend.GenerateRecipe.prompt.GenerateRecipeModelClient;
import com.recipegen.backend.GenerateRecipe.prompt.GenerateRecipePromptBuilder;
import com.recipegen.backend.GenerateRecipe.validators.GenerateRecipeValidator;
import com.recipegen.backend.domain.interfaces.IUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class GenerateRecipeService {

    private static final int MAX_RETRIES = 2;

    private final IUser userPort;
    private final GenerateRecipeModelClient modelClient;
    private final GenerateRecipeValidator validator;
    private final GenerateRecipePromptBuilder promptBuilder;

    public GenerateRecipeService(
            IUser userPort, GenerateRecipeModelClient modelClient,
            GenerateRecipeValidator validator,
            GenerateRecipePromptBuilder promptBuilder) {
        this.userPort = userPort;
        this.modelClient = modelClient;
        this.validator = validator;
        this.promptBuilder = promptBuilder;
    }

    public RecipeDTO generateRecipe
            (String userName, String culinaryTradition,
             List<IngredientDTO> ingredients) {
        if (ingredients.isEmpty() || culinaryTradition.isBlank()) {
            return null;
        }

        Set<String> allergies = Set.of();
        Set<String> restrictions = Set.of();
        if (userName != null && !userName.isBlank()) {
            allergies = userPort.getAllergies(userName);
            restrictions = userPort.getRestrictions(userName);
        }

        String prompt = promptBuilder.buildInitial(
                culinaryTradition, ingredients, allergies, restrictions);
        RecipeDTO recipe = modelClient.generate(prompt);

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            List<ViolationDTO> violations = validator.validate(recipe, allergies, restrictions);
            if (violations.isEmpty()) {
                return recipe;
            }
            prompt = promptBuilder.buildRepair(recipe, violations);
            recipe = modelClient.generate(prompt);
        }

        throw new RecipeGenerationException(
                "Could not generate a compliant recipe after " + MAX_RETRIES + " retries");
    }
}