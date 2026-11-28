package smithed.unjank.recipes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import smithed.unjank.Unjank;

import java.util.HashMap;

public record ClientboundRecipesPayload(HashMap<Identifier, ResolvedRecipeCategory> categories,
                                        HashMap<Identifier, ResolvedRecipe> recipes) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundRecipesPayload> TYPE = new CustomPacketPayload.Type<>(Unjank.id("recipes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRecipesPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ResolvedRecipeCategory.STREAM_CODEC), ClientboundRecipesPayload::categories,
            ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ResolvedRecipe.STREAM_CODEC), ClientboundRecipesPayload::recipes,
            ClientboundRecipesPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
