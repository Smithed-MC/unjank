package smithed.unjank.gameRules;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import smithed.unjank.Unjank;

/**
 * Requests the current state of the Unjank game rules from the server.
 */
public record ServerboundRequestUnjankGameRulesPayload() implements CustomPacketPayload {
    public static final Type<ServerboundRequestUnjankGameRulesPayload> TYPE = new Type<>(Unjank.id("game_rules/request"));
    public static ServerboundRequestUnjankGameRulesPayload INSTANCE = new ServerboundRequestUnjankGameRulesPayload();
    public static final StreamCodec<ByteBuf, ServerboundRequestUnjankGameRulesPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
