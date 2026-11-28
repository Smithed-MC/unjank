package smithed.unjank.client;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class UnjankClientMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".jei.")) {
            return FabricLoader.getInstance().isModLoaded("jei");
        }
        return true;
    }
}