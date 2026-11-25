package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.domain.interfaces.IUser;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class GenerateRecipeService {
    private static final String
            request = "Write a simple and easy to follow cooking recipe.";
    private final IUser userPort;

    public GenerateRecipeService
            (IUser userPort) {
        this.userPort = userPort;
    }

    public String generateRecipe(
            String userName, String culinaryTradition,
            Map<String, Object> ingredients) {
        if (ingredients.isEmpty()) {
            return null;
        }

        if (culinaryTradition.isBlank()) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\nHere are the ingredients: ");

        for (String name: ingredients.keySet()) {
            String s = ingredients.get(name).toString() +
                    " of " + name + "; ";
            sb.append(s);
        }

        String ingredientsList = sb.toString();
        String culinaryTraditionSpec
                = "\nThe dish should be inspired by " + culinaryTradition + "cuisine.";
        String prompt;

        prompt = request + ingredientsList + culinaryTraditionSpec;

        if (!userName.isBlank()) {
            Set<String> allergies = this.userPort
                    .getAllergies(userName);
            String allergyList = "";

            if (!allergies.isEmpty()) {
                sb.setLength(0);
                sb.append("\nI have the following allergies: ");

                for (String allergy: allergies) {
                    String s = allergy + "; ";
                    sb.append(s);
                }

                allergyList = sb.toString();
            }

            Set<String> dietaryRestrictions = this
                    .userPort.getRestrictions(userName);
            String dietaryRestrictionsList = "";

            if (!dietaryRestrictions.isEmpty()) {
                sb.setLength(0);
                sb.append("\nTake into account the following dietary restrictions: ");

                for (String restriction: dietaryRestrictions) {
                    String s = restriction + "; ";
                    sb.append(s);
                }

                dietaryRestrictionsList = sb.toString();
            }

            prompt += allergyList + dietaryRestrictionsList;
        }

        // TODO: Find a suitable model. For now we return `null`
        return null;
    }
}
