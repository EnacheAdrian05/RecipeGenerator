package com.recipegen.backend.GenerateRecipe.validators;

import com.recipegen.backend.GenerateRecipe.dtos.IngredientDTO;
import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;
import com.recipegen.backend.GenerateRecipe.dtos.ViolationDTO;
import com.recipegen.backend.GenerateRecipe.registries.AllergyRegistry;
import com.recipegen.backend.GenerateRecipe.registries.DietaryRestrictionRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;


@Component
public class GenerateRecipeValidator {

    private static final Logger log =
            LoggerFactory.getLogger(GenerateRecipeValidator.class);

    private final AllergyRegistry allergenRegistry;
    private final DietaryRestrictionRegistry dietaryRegistry;

    public GenerateRecipeValidator
            (AllergyRegistry allergenRegistry,
             DietaryRestrictionRegistry dietaryRegistry) {
        this.allergenRegistry = allergenRegistry;
        this.dietaryRegistry = dietaryRegistry;
    }

    public List<ViolationDTO> validate
            (RecipeDTO recipe, Set<String> allergies,
             Set<String> dietaryRestrictions) {
        List<ViolationDTO> violations = new ArrayList<>();

        for (IngredientDTO ingredient : recipe.ingredients()) {
            String name = ingredient.name().toLowerCase(Locale.ROOT).trim();
            for (String allergy : allergies) {
                Set<String> sources = allergenRegistry.sourcesFor(allergy);
                if (sources.isEmpty()) {
                    log.warn("Unknown allergen '{}' — cannot validate deterministically",
                            allergy);
                    continue;
                }
                if (sources.stream().anyMatch(name::contains)) {
                    violations.add(new ViolationDTO(ingredient.name(), "ALLERGY",
                            allergy));
                }
            }

            for (String restriction : dietaryRestrictions) {
                if (!dietaryRegistry.isSupported(restriction)) {
                    log.warn("Restriction '{}' has no deterministic rule; relying on model",
                            restriction);
                    continue;
                }
                if (dietaryRegistry.isSimplified(restriction)) {
                    log.debug("Restriction '{}' validated against simplified rule set",
                            restriction);
                }
                Set<String> forbidden = dietaryRegistry.forbiddenFor(restriction);
                if (forbidden.stream().anyMatch(name::contains)) {
                    violations.add(new ViolationDTO(ingredient.name(), "DIETARY",
                            restriction));
                }
            }
        }
        return violations;
    }
}