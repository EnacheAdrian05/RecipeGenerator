package com.recipegen.backend.GenerateRecipe.registries;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class DietaryRestrictionRegistry {

    /**
     * Personal dietary restrictions -> ingredient terms that violate them.
     * Keys must match dietary_restrictions.name (case-insensitive).
     */
    private static final Map<String, Set<String>> PERSONAL = Map.ofEntries(
            Map.entry("dairy-free", Set.of(
                    "milk", "butter", "cheese", "cream", "yogurt", "yoghurt",
                    "whey", "casein", "ghee", "lactose")),

            Map.entry("lacto-ovo-vegetarian", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "bacon", "ham",
                    "sausage", "fish", "salmon", "tuna", "cod", "anchovy",
                    "shrimp", "prawn", "crab", "lobster", "gelatin")),

            Map.entry("lacto-vegetarian", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "bacon", "ham",
                    "sausage", "fish", "salmon", "tuna", "cod", "anchovy",
                    "shrimp", "prawn", "crab", "lobster", "gelatin",
                    "egg", "albumen", "mayonnaise")),

            Map.entry("ovo-vegetarian", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "bacon", "ham",
                    "sausage", "fish", "salmon", "tuna", "cod", "anchovy",
                    "shrimp", "prawn", "crab", "lobster", "gelatin",
                    "milk", "butter", "cheese", "cream", "yogurt", "whey", "casein")),

            Map.entry("pescatarian", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "bacon", "ham", "sausage")),

            Map.entry("vegan", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "bacon", "ham",
                    "sausage", "fish", "salmon", "tuna", "cod", "anchovy",
                    "shrimp", "prawn", "crab", "lobster", "gelatin",
                    "milk", "butter", "cheese", "cream", "yogurt", "whey",
                    "casein", "ghee", "egg", "albumen", "mayonnaise", "honey")),

            Map.entry("paleo", Set.of(
                    "wheat", "flour", "bread", "rice", "barley", "oats",
                    "rye", "corn", "bean", "lentil", "chickpea", "soy", "tofu",
                    "milk", "butter", "cheese", "cream", "yogurt", "sugar",
                    "potato", "pasta", "noodle")),

            Map.entry("keto", Set.of(
                    "sugar", "flour", "bread", "pasta", "rice", "potato", "corn",
                    "banana", "honey", "syrup", "juice", "bean", "lentil",
                    "chickpea", "oats", "barley", "wheat"))
    );

    /**
     * Religious restrictions -> common ingredient-level rules.
     * These are SIMPLIFICATIONS: religious dietary laws are interpreted
     * by individuals and denominations. We validate the most common
     * ingredient-level prohibitions only. Everything else is passed to
     * the model via the prompt (best-effort), not hard-validated.
     */
    private static final Map<String, Set<String>> RELIGIOUS = Map.ofEntries(
            Map.entry("halal", Set.of(
                    "pork", "bacon", "ham", "lard", "alcohol", "wine", "beer",
                    "rum", "vodka", "gelatin")),

            Map.entry("kosher", Set.of(
                    "pork", "bacon", "ham", "lard", "shellfish", "shrimp",
                    "prawn", "crab", "lobster", "eel", "gelatin",
                    "rabbit")),

            Map.entry("hinduism", Set.of(
                    "beef", "cow", "veal", "gelatin")),

            Map.entry("buddhism", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "fish",
                    "shrimp", "prawn", "crab", "lobster")),

            Map.entry("jainism", Set.of(
                    "meat", "chicken", "beef", "pork", "lamb", "fish",
                    "shrimp", "prawn", "crab", "lobster", "egg", "albumen",
                    "honey", "potato", "onion", "garlic", "carrot", "radish")),

            Map.entry("sikhism", Set.of(
                    "alcohol", "wine", "beer", "rum", "vodka",
                    "halal", "kosher")),

            Map.entry("seventh day adventism", Set.of(
                    "pork", "bacon", "ham", "lard", "shellfish", "shrimp",
                    "prawn", "crab", "lobster", "coffee", "alcohol", "wine", "beer"))
    );

    public Set<String> forbiddenFor(String restriction) {
        if (restriction == null) return Set.of();
        String key = restriction.toLowerCase(Locale.ROOT).trim();
        Set<String> personal = PERSONAL.get(key);
        if (personal != null) return personal;
        return RELIGIOUS.getOrDefault(key, Set.of());
    }

    public boolean isSupported(String restriction) {
        if (restriction == null) return false;
        String key = restriction.toLowerCase(Locale.ROOT).trim();
        return PERSONAL.containsKey(key) || RELIGIOUS.containsKey(key);
    }

    public boolean isSimplified(String restriction) {
        if (restriction == null) return false;
        return RELIGIOUS.containsKey(restriction.toLowerCase(Locale.ROOT).trim());
    }
}