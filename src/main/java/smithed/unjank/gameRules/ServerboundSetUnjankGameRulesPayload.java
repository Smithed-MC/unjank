package smithed.unjank.gameRules;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import smithed.unjank.Unjank;

/**
 * New values for the Unjank game rules.
 */
public record ServerboundSetUnjankGameRulesPayload(
    boolean broadcastMacroFailure,
    boolean logMacroFailure,
    Unjank.TriggerFeedback sendTriggerFeedback
) implements CustomPacketPayload {
    public static final Type<ServerboundSetUnjankGameRulesPayload> TYPE = new Type<>(Unjank.id("game_rules/set"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetUnjankGameRulesPayload> STREAM_CODEC = CustomPacketPayload.codec(ServerboundSetUnjankGameRulesPayload::write, ServerboundSetUnjankGameRulesPayload::read);
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(broadcastMacroFailure);
        buf.writeBoolean(logMacroFailure);
        buf.writeByte(sendTriggerFeedback.ordinal());
    }

    private static ServerboundSetUnjankGameRulesPayload read(FriendlyByteBuf buf) {
        return new ServerboundSetUnjankGameRulesPayload(buf.readBoolean(), buf.readBoolean(), Unjank.TriggerFeedback.values()[buf.readByte()]);
    }
}
