package smithed.unjank.mixin.client.jei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import smithed.unjank.client.jei.UnjankPlugin;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper", remap = false)
public class ItemStackHelperMixin {

    @WrapMethod(method = "getDisplayModId")
    private String unjank$getCustomPackModId(ItemStack ingredient, Operation<String> original) {
        String customNamespace = UnjankPlugin.getCustomNamespace(ingredient);
        if (customNamespace != null) {
            return customNamespace;
        }
        return original.call(ingredient);
    }

    @WrapMethod(method = "getUid")
    private Object unjank$getExactComponentUid(
            ItemStack ingredient,
            UidContext context,
            Operation<Object> original
    ) {
        Object baseUid = original.call(ingredient, context);
        return List.of(baseUid, ingredient.getComponentsPatch());
    }
}