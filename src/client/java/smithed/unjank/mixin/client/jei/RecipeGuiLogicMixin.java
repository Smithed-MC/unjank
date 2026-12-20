package smithed.unjank.mixin.client.jei;

import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IRecipesGui;
import mezz.jei.gui.recipes.lookups.ILookupState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import smithed.unjank.client.jei.DynamicRecipeCategory;

@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.RecipeGuiLogic", remap = false)
public abstract class RecipeGuiLogicMixin {
    @Shadow
    public abstract IRecipeCategory<?> getSelectedRecipeCategory();

    @ModifyArg(method = "showFocus", index = 0, require = 0, at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/gui/recipes/RecipeGuiLogic;setState(Lmezz/jei/gui/recipes/lookups/ILookupState;Z)Z"
    ))
    private ILookupState unjank$selectCategory(ILookupState next) {
        var preferred = next.getRecipeCategories().stream()
                .filter(DynamicRecipeCategory.class::isInstance)
                .findFirst();
        if (preferred.isEmpty()) {
            return next;
        }

        var client = Minecraft.getInstance();
        if (client.gui.screen() instanceof IRecipesGui && next.moveToRecipeCategory(getSelectedRecipeCategory())) {
            return next;
        }
        if (client.player != null && client.player.containerMenu == client.player.inventoryMenu) {
            next.moveToRecipeCategory(preferred.get());
        }
        return next;
    }
}
