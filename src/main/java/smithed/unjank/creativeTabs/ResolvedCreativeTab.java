package smithed.unjank.creativeTabs;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import smithed.unjank.creativeTabs.sources.ResolvedItemSource;

import java.util.List;

public record ResolvedCreativeTab(ItemStackTemplate icon, Component title, List<ResolvedItemSource> items) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ResolvedCreativeTab> STREAM_CODEC = StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC,
            ResolvedCreativeTab::icon,
            ComponentSerialization.STREAM_CODEC,
            ResolvedCreativeTab::title,
            ResolvedItemSource.LIST_STREAM_CODEC,
            ResolvedCreativeTab::items,
            ResolvedCreativeTab::new
    );

}
