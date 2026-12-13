package com.recipegen.backend.GenerateRecipe.prompt;

import com.recipegen.backend.GenerateRecipe.exceptions.ModelResponseException;
import com.recipegen.backend.GenerateRecipe.dtos.RecipeDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class GenerateRecipeModelClient {

    private final ChatClient chatClient;

    public GenerateRecipeModelClient(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public RecipeDTO generate(String prompt) {
        try {
            RecipeDTO recipe = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .entity(RecipeDTO.class, spec -> spec
                            .useProviderStructuredOutput()
                            .validateSchema());

            if (recipe == null || recipe.title() == null || recipe.title().isBlank()) {
                throw new ModelResponseException("Model returned a recipe without a title");
            }
            return recipe;
        }
        catch (ModelResponseException e) {
            throw e;
        }
        catch (Exception e) {
            throw new ModelResponseException("Model returned unparseable JSON", e);
        }
    }
}