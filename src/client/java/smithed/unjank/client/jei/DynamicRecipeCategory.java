package smithed.unjank.client.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import smithed.unjank.recipes.RecipeCategory;
import smithed.unjank.recipes.ResolvedRecipe;
import smithed.unjank.recipes.ResolvedRecipeCategory;

public class DynamicRecipeCategory implements IRecipeCategory<ResolvedRecipe> {
    private final IRecipeType<ResolvedRecipe> recipeType;
    private final ResolvedRecipeCategory definition;
    private final IDrawable icon;
    private final int width;
    private final int height;

    public DynamicRecipeCategory(IGuiHelper guiHelper, Identifier id, ResolvedRecipeCategory definition) {
        this.recipeType = IRecipeType.create(id, ResolvedRecipe.class);
        this.definition = definition;
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, definition.icon().items().getFirst());
        this.width = definition.background().width();
        this.height = definition.background().height();
    }

    @Override
    public @NonNull IRecipeType<ResolvedRecipe> getRecipeType() {
        return this.recipeType;
    }

    @Override
    public @NonNull Identifier getIdentifier(@NonNull ResolvedRecipe recipe) {
        return recipe.id();
    }

    @Override
    public @NonNull Component getTitle() {
        return this.definition.title();
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void draw(
            @NonNull ResolvedRecipe recipe,
            @NonNull IRecipeSlotsView recipeSlotsView,
            @NonNull GuiGraphicsExtractor guiGraphics,
            double mouseX,
            double mouseY
    ) {
        var bg = this.definition.background();

        guiGraphics.blit(GuiPipeline.TEXTURED,
                bg.texture().id(),
                0, 0, bg.u(), bg.v(), bg.width(), bg.height(), bg.textureWidth(), bg.textureHeight());


    }

    @Override
    public void setRecipe(@NonNull IRecipeLayoutBuilder builder, @NonNull ResolvedRecipe recipe, @NonNull IFocusGroup focuses) {
        for (var entry : definition.slots().entrySet()) {
            var name = entry.getKey();
            var slot = entry.getValue();

            var role = switch (slot.role()) {
                case RecipeCategory.SlotRole.Input -> RecipeIngredientRole.INPUT;
                case RecipeCategory.SlotRole.Output -> RecipeIngredientRole.OUTPUT;
                case RecipeCategory.SlotRole.CraftingStation -> RecipeIngredientRole.CRAFTING_STATION;
            };

            var slotBuilder = builder.addSlot(role, slot.x(), slot.y())
                    .setSlotName(name);

            var items = recipe.slots().get(name);
            if (items == null || items.sources().isEmpty())
                continue;

            slotBuilder.addItemStacks(items.sources().stream()
                    .flatMap(source -> source.items().stream())
                    .map(stack -> stack.copyWithCount(items.count()))
                    .toList());
        }
    }

    public ResolvedRecipeCategory getDefinition() {
        return this.definition;
    }
}
