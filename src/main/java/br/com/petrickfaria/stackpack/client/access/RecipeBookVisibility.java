package br.com.petrickfaria.stackpack.client.access;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

public interface RecipeBookVisibility {
    RecipeBookComponent<?> stackpack$recipeBook();

    boolean stackpack$isNarrow();
}
