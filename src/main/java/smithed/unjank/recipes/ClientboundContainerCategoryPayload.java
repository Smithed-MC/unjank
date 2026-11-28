package smithed.unjank.recipes;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import smithed.unjank.Unjank;

public record ClientboundContainerCategoryPayload(int containerId, Identifier categoryId) implements CustomPacketPayload {
    public static final Type<ClientboundContainerCategoryPayload> TYPE = new Type<>(Unjank.id("container_category"));

    public static final StreamCodec<ByteBuf, ClientboundContainerCategoryPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ClientboundContainerCategoryPayload::containerId,
                    Identifier.STREAM_CODEC, ClientboundContainerCategoryPayload::categoryId,
                    ClientboundContainerCategoryPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
