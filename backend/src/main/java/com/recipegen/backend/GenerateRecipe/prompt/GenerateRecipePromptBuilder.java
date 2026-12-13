package com.recipegen.backend.GenerateRecipe.prompt;

import com.recipegen.backend.GenerateRecipe.dtos.IngredientDTO;
import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;
import com.recipegen.backend.GenerateRecipe.dtos.ViolationDTO;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Set;

@Component
public class GenerateRecipePromptBuilder {

    private static final String REQUEST = """
        Write a simple and easy to follow cooking recipe.
        Include total cooking time, temperatures and explanations
        for cooking terms which may be difficult for beginner home cooks.
        """;

    private static final String CLARIFICATIONS = """
        Aside from complementary seasoning and cooking oil,
        do not add more than two additional ingredients.
        List every ingredient used in the steps in the ingredients list,
        including complementary seasoning and cooking oil, with its amount.
        In the ingredients list, the "name" field must contain ONLY the
        ingredient name (e.g. "spaghetti"), and the "quantity" field must
        contain ONLY the amount (e.g. "100 grams"). Do not put quantities
        in the "name" field.
        Refer to steps by their action, not by number.
        For ingredients which need prior heating
        give visual and sensory cues for doneness.
        """;

    public String buildInitial(String culinaryTradition,
                               List<IngredientDTO> ingredients,
                               Set<String> allergies,
                               Set<String> dietaryRestrictions) {
        StringBuilder sb = new StringBuilder(REQUEST);

        // Structured, unambiguous: name then quantity, no "of" glue.
        sb.append("\nHere are the ingredients the user already has:");
        for (IngredientDTO i : ingredients) {
            sb.append("\n- name: \"").append(i.name())
                    .append("\", quantity: \"").append(i.quantity()).append("\"");
        }

        sb.append("\nThe dish should be inspired by ")
                .append(culinaryTradition).append(" cuisine.");

        if (!allergies.isEmpty()) {
            sb.append("\nI have allergies to the following: ");
            allergies.forEach(a -> sb.append(a).append("; "));
            sb.append("\nDo not suggest ingredients which can trigger my allergies.");
        }
        if (!dietaryRestrictions.isEmpty()) {
            sb.append("\nTake into account the following dietary restrictions: ");
            dietaryRestrictions.forEach(r -> sb.append(r).append("; "));
        }

        sb.append(CLARIFICATIONS);
        return sb.toString();
    }

    public String buildRepair(RecipeDTO recipe, List<ViolationDTO> violations) {
        StringBuilder sb = new StringBuilder();

        sb.append("Your previous recipe was:\n");
        sb.append("Title: ").append(recipe.title()).append("\n");
        sb.append("Ingredients:\n");
        for (IngredientDTO i : recipe.ingredients()) {
            sb.append("  - ").append(i.name())
                    .append(" (").append(i.quantity()).append(")\n");
        }
        sb.append("Steps:\n");
        for (String step : recipe.steps()) {
            sb.append("  - ").append(step).append("\n");
        }

        sb.append("\nIt violated the user's restrictions:\n");
        for (ViolationDTO v : violations) {
            sb.append("- ").append(v).append("\n");
        }
        sb.append("\nRewrite the recipe, replacing or removing only the offending ")
                .append("ingredients while keeping the rest of the dish intact.")
                .append("Keep the steps in a valid, chronological cooking order, and do not ")
                .append("contradict the steps with their explanations.");
        return sb.toString();
    }
}