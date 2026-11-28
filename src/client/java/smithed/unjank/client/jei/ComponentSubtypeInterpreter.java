package smithed.unjank.client.jei;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ComponentSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    public static final ComponentSubtypeInterpreter INSTANCE = new ComponentSubtypeInterpreter();

    @Override
    public @Nullable Object getSubtypeData(@NonNull ItemStack stack, @NonNull UidContext context) {
        DataComponentPatch patch = stack.getComponentsPatch();
        if (patch.isEmpty()) {
            return null;
        }
        return patch;
    }
}