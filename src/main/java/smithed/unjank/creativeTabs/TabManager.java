package smithed.unjank.creativeTabs;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import smithed.unjank.Unjank;
import smithed.unjank.UnjankRegistries;
import smithed.unjank.creativeTabs.sources.ItemSource;
import smithed.unjank.creativeTabs.sources.ResolvedItemSource;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class TabManager {
    private static ClientboundTabsPayload lastSyncPacket;

    private static HashMap<ItemSource, ResourceKey<ItemSource>> ITEM_SOURCE_TO_KEY = new HashMap<>();

    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(ClientboundTabsPayload.TYPE, ClientboundTabsPayload.STREAM_CODEC);

        ServerLifecycleEvents.SERVER_STOPPED.register((_) -> lastSyncPacket = null);

        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((_, _) -> {
            lastSyncPacket = null;
        });

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(((player, _) -> {
            if (lastSyncPacket == null)
                buildPacket(player.level().getServer());

            sendLastSyncPacket(player);
        }));
    }

    private static Set<Identifier> getRegisteredTabs() {
        return BuiltInRegistries.CREATIVE_MODE_TAB.keySet();
    }

    private static HashMap<Identifier, ResolvedCreativeTab> getDynamicTabs(MinecraftServer server) {
        var registry = server.reloadableRegistries().lookup().lookup(UnjankRegistries.CREATIVE_TABS_REGISTRY_KEY);

        if (registry.isEmpty()) return new HashMap<>();

        var tabs = new HashMap<Identifier, ResolvedCreativeTab>();
        registry.get().listElementIds().forEach(id -> {
            tabs.put(
                    id.identifier(),
                    registry
                            .get()
                            .get(id)
                            .get()
                            .value()
                            .resolve(server, id.identifier().getNamespace())
            );
        });

        return tabs;
    }

    private static void buildPacket(MinecraftServer server) {
        ITEM_SOURCE_TO_KEY.clear();
        server.reloadableRegistries()
                .lookup()
                .lookup(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY)
                .get()
                .listElements()
                .forEach(e -> ITEM_SOURCE_TO_KEY.put(e.value(), e.key()));

        var itemSourceRegistry = server.reloadableRegistries().lookup().lookup(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY);

        var tabAdditions = new HashMap<Identifier, List<ResolvedItemSource>>();

        // For every registered tab on the server
        // Find the matching ItemSource tag `<originNamespace>:tags/unjank/item_source/<id>`
        // and compile the results
        for (var tab : getRegisteredTabs()) {
            var additions = itemSourceRegistry.get().get(TagKey.create(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY, tab));

            additions.ifPresent(items ->
                    tabAdditions.put(
                            tab,
                            items
                                    .stream()
                                    .flatMap(i -> i.value()
                                            .resolve(server, i
                                                    .unwrapKey()
                                                    .map(k -> k.identifier().getNamespace())
                                                    .orElse("minecraft")
                                            )
                                            .stream()
                                    )
                                    .toList()
                    )
            );
        }


        var dynamicTabs = getDynamicTabs(server);

        Unjank.LOGGER.info("Loaded {} creative dynamicTabs", dynamicTabs.size());

        lastSyncPacket = new ClientboundTabsPayload(tabAdditions, dynamicTabs);
    }

    private static void sendLastSyncPacket(ServerPlayer player) {
        if (lastSyncPacket == null) {
            Unjank.LOGGER.warn("Attempted to send the creative dynamicTabs before they were loaded");
            return;
        }

        if (ServerPlayNetworking.canSend(player, ClientboundTabsPayload.TYPE))
            ServerPlayNetworking.send(player, lastSyncPacket);
    }

    public static Optional<ResourceKey<ItemSource>> getItemSourceKey(ItemSource source) {
        if (ITEM_SOURCE_TO_KEY.containsKey(source)) {
            var key = ITEM_SOURCE_TO_KEY.get(source);
            return key != null ? Optional.of(key) : Optional.empty();
        }
        return Optional.empty();
    }
}
