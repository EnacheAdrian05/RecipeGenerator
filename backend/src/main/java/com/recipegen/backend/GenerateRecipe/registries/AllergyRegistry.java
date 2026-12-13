package com.recipegen.backend.GenerateRecipe.registries;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class AllergyRegistry {

    private static final Map<String, Set<String>> SOURCES = Map.ofEntries(
            Map.entry("peanuts", Set.of("peanut", "groundnut", "arachis")),
            Map.entry("tree nuts", Set.of("almond", "walnut", "cashew", "pistachio",
                    "hazelnut", "pecan", "macadamia", "brazil nut")),
            Map.entry("cereals containing gluten",
                    Set.of("wheat", "barley", "rye", "oats", "spelt", "flour",
                            "bread", "pasta", "semolina", "couscous")),
            Map.entry("milk", Set.of("milk", "butter", "cheese", "cream", "yogurt",
                    "whey", "casein", "ghee")),
            Map.entry("egg", Set.of("egg", "albumen", "mayonnaise")),
            Map.entry("fish", Set.of("fish", "cod", "salmon", "tuna", "anchovy", "sardine")),
            Map.entry("crustaceans", Set.of("shrimp", "prawn", "crab", "lobster", "crayfish")),
            Map.entry("molluscs", Set.of("squid", "octopus", "oyster", "mussel", "clam", "scallop")),
            Map.entry("soy bean", Set.of("soy", "soya", "tofu", "edamame", "tempeh")),
            Map.entry("sesame seeds", Set.of("sesame", "tahini")),
            Map.entry("mustard", Set.of("mustard")),
            Map.entry("celery", Set.of("celery", "celeriac")),
            Map.entry("lupin", Set.of("lupin", "lupin flour")),
            Map.entry("sulphur dioxide & sulphites",
                    Set.of("sulphite", "sulfite", "sulphur dioxide", "so2", "e220"))
    );

    public Set<String> sourcesFor(String allergen) {
        return SOURCES.getOrDefault(allergen.toLowerCase(), Set.of());
    }
}