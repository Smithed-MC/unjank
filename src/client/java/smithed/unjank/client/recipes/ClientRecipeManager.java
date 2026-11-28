package smithed.unjank.client.recipes;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import smithed.unjank.client.creativeTabs.ClientTabManager;
import smithed.unjank.client.jei.UnjankPlugin;
import smithed.unjank.recipes.ClientboundContainerCategoryPayload;
import smithed.unjank.recipes.ClientboundRecipesPayload;

public class ClientRecipeManager {
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(ClientboundRecipesPayload.TYPE, (payload, context) -> {
            updateRecipes(payload);
        });

        ClientPlayNetworking.registerGlobalReceiver(ClientboundContainerCategoryPayload.TYPE, (payload, context) -> {
            ClientContainerContext.set(payload.containerId(), payload.categoryId());
        });
    }

    private static void updateRecipes(ClientboundRecipesPayload payload) {
        if (!FabricLoader.getInstance().isModLoaded("jei"))
            return;

        UnjankPlugin.updateRecipes(payload);
    }
}
