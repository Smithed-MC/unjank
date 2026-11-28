package smithed.unjank.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.inventory.MenuType;
import smithed.unjank.UnjankRegistries;
import smithed.unjank.creativeTabs.sources.ItemSource;
import smithed.unjank.creativeTabs.sources.ItemSourceTypes;

import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;

public record RecipeCategory(
        Optional<MenuType<?>> menuType,
        Component title,
        Holder<ItemSource> icon,
        HolderSet<ItemSource> workstations,
        Background background,
        Map<String, Slot> slots
) {
    public static final Codec<RecipeCategory> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.MENU.byNameCodec().optionalFieldOf("menu_type").forGetter(RecipeCategory::menuType),
            ComponentSerialization.CODEC.fieldOf("title").forGetter(RecipeCategory::title),
            RegistryCodecs.holder(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY, ItemSourceTypes.CODEC).fieldOf("icon").forGetter(RecipeCategory::icon),
            RegistryCodecs.holderSet(UnjankRegistries.ITEM_SOURCE_REGISTRY_KEY, ItemSourceTypes.CODEC).fieldOf("workstations").forGetter(RecipeCategory::workstations),
            Background.CODEC.fieldOf("background").forGetter(RecipeCategory::background),
            Codec.unboundedMap(Codec.STRING, Slot.CODEC).fieldOf("slots").forGetter(RecipeCategory::slots)
    ).apply(instance, RecipeCategory::new));


    public ResolvedRecipeCategory resolve(MinecraftServer server, String originNamespace) {
        return new ResolvedRecipeCategory(
                this.menuType,
                this.title,
                this.icon.value().resolve(server, originNamespace).get(0),
                this.workstations()
                        .stream().flatMap(i -> i.value().resolve(server, originNamespace).stream()).toList(),
                this.background,
                this.slots
        );
    }

    public record Background(ClientAsset.ResourceTexture texture, int textureWidth, int textureHeight, int u, int v, int width, int height) {


        public static final Codec<Background> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ClientAsset.ResourceTexture.CODEC.fieldOf("texture").forGetter(Background::texture),
                Codec.INT.fieldOf("texture_width").forGetter(Background::textureWidth),
                Codec.INT.fieldOf("texture_height").forGetter(Background::textureHeight),
                Codec.INT.fieldOf("u").forGetter(Background::u),
                Codec.INT.fieldOf("v").forGetter(Background::v),
                Codec.INT.fieldOf("width").forGetter(Background::width),
                Codec.INT.fieldOf("height").forGetter(Background::height)
        ).apply(instance, Background::new));

        public static final StreamCodec<ByteBuf, Background> STREAM_CODEC = StreamCodec.composite(
                ClientAsset.ResourceTexture.STREAM_CODEC, Background::texture,
                ByteBufCodecs.INT, Background::textureWidth,
                ByteBufCodecs.INT, Background::textureHeight,
                ByteBufCodecs.INT, Background::u,
                ByteBufCodecs.INT, Background::v,
                ByteBufCodecs.INT, Background::width,
                ByteBufCodecs.INT, Background::height,
                Background::new
        );
    }

    public enum SlotRole implements StringRepresentable {
        Input(0, "input"),
        Output(1, "output"),
        CraftingStation(2, "crafting_station");

        public static final Codec<SlotRole> CODEC = StringRepresentable.fromEnum(SlotRole::values);

        public static final IntFunction<SlotRole> BY_ID = ByIdMap.continuous(
                SlotRole::getId,
                values(),
                ByIdMap.OutOfBoundsStrategy.ZERO
        );

        public static final StreamCodec<ByteBuf, SlotRole> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

        private final int id;
        private final String name;

        SlotRole(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() {
            return this.id;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public record Slot(SlotRole role, int x, int y, int slot) {
        public static final Codec<Slot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                SlotRole.CODEC.fieldOf("role").forGetter(Slot::role),
                Codec.INT.fieldOf("x").forGetter(Slot::x),
                Codec.INT.fieldOf("y").forGetter(Slot::y),
                Codec.INT.optionalFieldOf("slot", -1).forGetter(Slot::slot)
        ).apply(instance, Slot::new));

        public static final StreamCodec<ByteBuf, Slot> STREAM_CODEC = StreamCodec.composite(
                SlotRole.STREAM_CODEC, Slot::role,
                ByteBufCodecs.INT, Slot::x,
                ByteBufCodecs.INT, Slot::y,
                ByteBufCodecs.INT, Slot::slot,
                Slot::new
        );
    }
}