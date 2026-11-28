package smithed.unjank.recipes;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import smithed.unjank.UnjankRegistries;

import java.util.HashMap;

public class RecipeManager {
    private static ClientboundRecipesPayload lastPacket;

    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(ClientboundContainerCategoryPayload.TYPE, ClientboundContainerCategoryPayload.STREAM_CODEC);

        PayloadTypeRegistry.clientboundPlay().register(ClientboundRecipesPayload.TYPE, ClientboundRecipesPayload.STREAM_CODEC);

        ServerLifecycleEvents.SERVER_STOPPED.register((_) -> lastPacket = null);

        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register(((server, _) -> {
            lastPacket = null;
        }));

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(((player, joined) -> {
            if (lastPacket == null)
                buildPacket(player.level().getServer());

            sendLastSyncPacket(player);
        }));
    }

    private static void buildPacket(MinecraftServer server) {
        var categories = new HashMap<Identifier, ResolvedRecipeCategory>();
        var recipes = new HashMap<Identifier, ResolvedRecipe>();

        var registries = server.reloadableRegistries().lookup();

        registries.lookup(UnjankRegistries.RECIPE_CATEGORY_REGISTRY_KEY)
                .orElseThrow()
                .listElements()
                .forEach(category -> {
                    var identifier = category.key().identifier();
                    var resolved = category.value().resolve(server, identifier.getNamespace());
                    categories.put(identifier, resolved);
                });

        registries.lookup(UnjankRegistries.RECIPE_REGISTRY_KEY)
                .orElseThrow()
                .listElements()
                .forEach(recipe -> {
                    var identifier = recipe.key().identifier();
                    var resolved = recipe.value().resolve(server, identifier);
                    recipes.put(identifier, resolved);
                });

        lastPacket = new ClientboundRecipesPayload(categories, recipes);
    }

    private static void sendLastSyncPacket(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, ClientboundRecipesPayload.TYPE) && lastPacket != null)
            ServerPlayNetworking.send(player, lastPacket);
    }
}
