package smithed.unjank.gameRules;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import smithed.unjank.Unjank;

/**
 * The state of the Unjank game rules. Sent in response to a ServerboundSetUnjankGameRulesPacket.
 */
public record ClientboundUnjankGameRulesPayload(
    boolean broadcastMacroFailure,
    boolean logMacroFailure,
    Unjank.TriggerFeedback sendTriggerFeedback
) implements CustomPacketPayload {
    public static final Type<ClientboundUnjankGameRulesPayload> TYPE = new Type<>(Unjank.id("game_rules"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundUnjankGameRulesPayload> STREAM_CODEC = CustomPacketPayload.codec(ClientboundUnjankGameRulesPayload::write, ClientboundUnjankGameRulesPayload::read);
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeBoolean(broadcastMacroFailure);
        buf.writeBoolean(logMacroFailure);
        buf.writeByte(sendTriggerFeedback.ordinal());
    }

    private static ClientboundUnjankGameRulesPayload read(FriendlyByteBuf buf) {
        return new ClientboundUnjankGameRulesPayload(buf.readBoolean(), buf.readBoolean(), Unjank.TriggerFeedback.values()[buf.readByte()]);
    }

    public UnjankGameRulesSet toSet() {
        Unjank.LOGGER.info("transferring ClientboundUnjankGameRulesPayload to UnjankGameRulesSet; broadcastMacroFailure = {}, logMacroFailure = {}, sendTriggerFeedback = {}", broadcastMacroFailure(), logMacroFailure(), sendTriggerFeedback().name());
        return new UnjankGameRulesSet(broadcastMacroFailure(), logMacroFailure(), sendTriggerFeedback());
    }
}
