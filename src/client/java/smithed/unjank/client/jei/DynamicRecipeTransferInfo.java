package smithed.unjank.client.jei;

import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import org.jspecify.annotations.NonNull;
import smithed.unjank.client.recipes.ClientContainerContext;
import smithed.unjank.recipes.RecipeCategory;
import smithed.unjank.recipes.ResolvedRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DynamicRecipeTransferInfo<C extends AbstractContainerMenu> implements IRecipeTransferInfo<C, ResolvedRecipe> {
    private final Identifier id;
    private final DynamicRecipeCategory category;
    private final MenuType<C> menuType;
    private final Class<C> containerClass;

    @SuppressWarnings("unchecked")
    public DynamicRecipeTransferInfo(Identifier id, DynamicRecipeCategory category, MenuType<?> type) {
        this.id = id;
        this.category = category;
        this.menuType = (MenuType<C>) type;
        this.containerClass = (Class<C>) menuClassFor(type);
    }

    public static Class<? extends AbstractContainerMenu> menuClassFor(MenuType<?> type) {
        if (type == MenuType.HOPPER) return HopperMenu.class;
        if (type == MenuType.GENERIC_9x1 || type == MenuType.GENERIC_9x2
                || type == MenuType.GENERIC_9x3 || type == MenuType.GENERIC_9x4
                || type == MenuType.GENERIC_9x5 || type == MenuType.GENERIC_9x6) {
            return ChestMenu.class;
        }
        if (type == MenuType.GENERIC_3x3) return DispenserMenu.class;
        if (type == MenuType.SHULKER_BOX) return ShulkerBoxMenu.class;
        if (type == MenuType.CRAFTING) return CraftingMenu.class;
        if (type == MenuType.FURNACE) return FurnaceMenu.class;
        if (type == MenuType.BLAST_FURNACE) return BlastFurnaceMenu.class;
        if (type == MenuType.SMOKER) return SmokerMenu.class;
        return AbstractContainerMenu.class;
    }

    @Override
    public @NonNull Class<? extends C> getContainerClass() {
        return this.containerClass;
    }

    @Override
    public @NonNull Optional<MenuType<C>> getMenuType() {
        return Optional.of(this.menuType);
    }

    @Override
    public @NonNull IRecipeType<ResolvedRecipe> getRecipeType() {
        return this.category.getRecipeType();
    }

    @Override
    public boolean canHandle(@NonNull AbstractContainerMenu container, @NonNull ResolvedRecipe recipe) {
        if (!ClientContainerContext.matches(container.containerId, this.id))
            return false;

        for (var entry : this.category.getDefinition().slots().entrySet()) {
            if (entry.getValue().role() != RecipeCategory.SlotRole.Input)
                continue;

            var idx = entry.getValue().slot();
            if (idx < 0 || idx >= container.slots.size()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public @NonNull List<Slot> getRecipeSlots(@NonNull AbstractContainerMenu container, @NonNull ResolvedRecipe recipe) {
        List<Slot> slots = new ArrayList<>();

        for (var entry : this.category.getDefinition().slots().entrySet()) {
            var slot = entry.getValue();

            if (slot.role() != RecipeCategory.SlotRole.Input)
                continue;

            slots.add(container.getSlot(slot.slot()));
        }
        return slots;
    }

    @Override
    public @NonNull List<Slot> getInventorySlots(@NonNull AbstractContainerMenu container, @NonNull ResolvedRecipe recipe) {
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : container.slots) {
            if (slot.container instanceof Inventory) {
                slots.add(slot);
            }
        }
        return slots;
    }
}