package br.com.petrickfaria.stackpack.mixin;

import br.com.petrickfaria.stackpack.client.access.RecipeBookVisibility;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractRecipeBookScreen.class)
interface RecipeBookScreenMixin extends RecipeBookVisibility {
    @Override
    @Accessor("recipeBookComponent")
    RecipeBookComponent<?> stackpack$recipeBook();

    @Override
    @Accessor("widthTooNarrow")
    boolean stackpack$isNarrow();
}
