package smithed.unjank.recipes;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import smithed.unjank.creativeTabs.sources.ResolvedItemSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record ResolvedRecipe(
        Identifier id,
        Identifier categoryId,
        Map<String, SlotEntry> slots
) {
    public static final StreamCodec<RegistryFriendlyByteBuf, ResolvedRecipe> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ResolvedRecipe::id,
            Identifier.STREAM_CODEC, ResolvedRecipe::categoryId,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, SlotEntry.STREAM_CODEC), ResolvedRecipe::slots,
            ResolvedRecipe::new
    );


    public record SlotEntry(List<ResolvedItemSource> sources, Optional<ItemPredicate> match, int count) {
        public static final StreamCodec<RegistryFriendlyByteBuf, SlotEntry> STREAM_CODEC = StreamCodec.composite(
                ResolvedItemSource.LIST_STREAM_CODEC, SlotEntry::sources,
                ByteBufCodecs.fromCodecWithRegistries(ItemPredicate.CODEC).apply(ByteBufCodecs::optional), SlotEntry::match,
                ByteBufCodecs.INT, SlotEntry::count,
                SlotEntry::new
        );

        public boolean matchesForTransfer(ItemStack candidate) {
            if (candidate.isEmpty()) return false;

            if (this.match.isPresent()) {
                return this.match.get().test(candidate);
            }

            for (var items : this.sources()) {
                for (var valid : items.items()) {
                    if (ItemStack.isSameItemSameComponents(candidate, valid)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }
}
