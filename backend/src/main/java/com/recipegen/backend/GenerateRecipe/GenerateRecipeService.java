package com.recipegen.backend.GenerateRecipe;

import com.recipegen.backend.domain.interfaces.IUser;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class GenerateRecipeService {
    private static final String
            request = """
            Write a simple and easy to follow cooking recipe.\
            
            Include total cooking time, temperatures and explanations\
            for cooking term which may be difficult for beginner home cooks.""";
    private static final String
            clarifications = """
            
            Aside from complementary seasoning and cooking oil,\
            do not add more than two additional ingredients\
            
            Refer to steps by their action, not by number.\
            
            For ingredients which need prior heating \
            give visual and sensory cues for doneness""";
    private final IUser userPort;
    private final ChatClient chatClient;

    public GenerateRecipeService
            (IUser userPort, ChatClient.Builder chatClientBuilder) {
        this.userPort = userPort;
        this.chatClient = chatClientBuilder.build();
    }

    public String generateRecipe(
            String userName, String culinaryTradition,
            List<IngredientDTO> ingredients) {
        if (ingredients.isEmpty()) {
            return null;
        }

        if (culinaryTradition.isBlank()) {
            return null;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\nHere are the ingredients: ");

        for (IngredientDTO ingredient: ingredients) {
            String s = ingredient.quantity() +
                    " of " + ingredient.name() + "; ";
            sb.append(s);
        }

        String ingredientsList = sb.toString();
        String culinaryTraditionSpec
                = "\nThe dish should be inspired by " + culinaryTradition + "cuisine.";
        String prompt;
        prompt = request + ingredientsList + culinaryTraditionSpec;

        if (userName != null && !userName.isBlank()) {
            Set<String> allergies = this.userPort
                    .getAllergies(userName);
            String allergySection = "";

            if (!allergies.isEmpty()) {
                sb.setLength(0);
                sb.append("\nI have allergies to the following: ");

                for (String allergy: allergies) {
                    String s = allergy + "; ";
                    sb.append(s);
                }

                sb.append("\nDo not suggest ingredients which can trigger my allergies.");
                allergySection = sb.toString();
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

            prompt += allergySection + dietaryRestrictionsList;
        }

        prompt += clarifications;
        return this.chatClient
                .prompt()
                .user(prompt)
                .call().content();
    }
}
