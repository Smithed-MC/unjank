package smithed.unjank.creativeTabs.sources;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.Optional;

public class TagSource extends ItemSource {
    public static final MapCodec<TagSource> CODEC = RecordCodecBuilder.mapCodec(i ->
            commonFields(i)
                    .and(
                        TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(TagSource::getTag)
                    )
                    .apply(i, TagSource::new)
    );

    private final TagKey<Item> tag;

    public TagSource(Optional<Boolean> operator, Optional<ItemPredicate> after, TagKey<Item> tag) {
        super(operator, after);
        this.tag = tag;
    }

    public TagKey<Item> getTag() {
        return this.tag;
    }

    @Override
    public MapCodec<? extends ItemSource> codec() {
        return CODEC;
    }

    @Override
    public Collection<ItemStack> getResult(MinecraftServer server) {
        return BuiltInRegistries.ITEM.get(this.tag)
                .stream()
                .flatMap(HolderSet::stream)
                .map(ItemStack::new)
                .toList();
    }

    @Override
    public ItemSourceType<?> getType() {
        return ItemSourceTypes.TAG_SOURCE;
    }
}
