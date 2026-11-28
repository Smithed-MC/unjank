package smithed.unjank.recipes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.MenuType;
import smithed.unjank.creativeTabs.sources.ResolvedItemSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record ResolvedRecipeCategory(
        Optional<MenuType<?>> menuType,
        Component title,
        ResolvedItemSource icon,
        List<ResolvedItemSource> workstations,
        RecipeCategory.Background background,
        Map<String, RecipeCategory.Slot> slots
) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ResolvedRecipeCategory> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.MENU).apply(ByteBufCodecs::optional), ResolvedRecipeCategory::menuType,
            ComponentSerialization.STREAM_CODEC, ResolvedRecipeCategory::title,
            ResolvedItemSource.STREAM_CODEC, ResolvedRecipeCategory::icon,
            ResolvedItemSource.LIST_STREAM_CODEC, ResolvedRecipeCategory::workstations,
            RecipeCategory.Background.STREAM_CODEC, ResolvedRecipeCategory::background,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, RecipeCategory.Slot.STREAM_CODEC), ResolvedRecipeCategory::slots,
            ResolvedRecipeCategory::new
    );
}
