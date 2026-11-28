package smithed.unjank.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import smithed.unjank.UnjankRegistries;
import smithed.unjank.creativeTabs.sources.ItemSource;
import smithed.unjank.creativeTabs.sources.ItemSourceTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Recipe(
        Holder<RecipeCategory> category,
        Map<String, SlotEntry> slots
) {
    public static final Codec<Recipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryCodecs.holder(UnjankRegistries.RECIPE_CATEGORY_REGISTRY_KEY).fieldOf("category").forGetter(Recipe::category),
            Codec.unboundedMap(Codec.STRING, SlotEntry.CODEC).fieldOf("slots").forGetter(Recipe::slots)
    ).apply(instance, Recipe::new));

    public ResolvedRecipe resolve(MinecraftServer server, Identifier id) {
        var slots = new HashMap<String, ResolvedRecipe.SlotEntry>();

        for (var entry : this.slots.entrySet()) {
            var name = entry.getKey();
            var slot = entry.getValue();

            slots.put(name, slot.resolve(server, id.getNamespace()));
        }

        return new ResolvedRecipe(
                id,
                this.category.unwrapKey().orElseThrow().identifier(),
                slots
        );
    }

    public record SlotEntry(Optional<HolderSet<ItemSource>> source, Optional<ItemPredicate> match, int count) {
        private static final Codec<HolderSet<ItemSource>> SOURCE_CODEC = RegistryCodecs.holderSet(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY, ItemSourceTypes.CODEC);

        private static final Codec<Recipe.SlotEntry> FULL_OBJECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                SOURCE_CODEC.optionalFieldOf("source").forGetter(SlotEntry::source),
                ItemPredicate.CODEC.optionalFieldOf("match").forGetter(SlotEntry::match),
                Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(SlotEntry::count)
        ).apply(instance, SlotEntry::new));

        public ResolvedRecipe.SlotEntry resolve(MinecraftServer server, String originNamespace) {
            return new ResolvedRecipe.SlotEntry(
                    this.source().map(set -> set.stream().flatMap(i -> i.value().resolve(server, originNamespace).stream()).toList()).orElse(new ArrayList<>()),
                    this.match,
                    this.count
            );
        }

        public static final Codec<Recipe.SlotEntry> CODEC = Codec.withAlternative(
                FULL_OBJECT_CODEC,
                SOURCE_CODEC.xmap(
                        sources -> new Recipe.SlotEntry(Optional.of(sources), Optional.empty(), 1),
                        entry -> entry.source().orElseThrow()
                )
        );
    }
}
