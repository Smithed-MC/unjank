package smithed.unjank.gameRules;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.permissions.Permissions;
import smithed.unjank.Unjank;

/**
 * The receivers for the Serverbound game rule packets.
 */
public class GameRuleManager {
    public static void initialize() {
        PayloadTypeRegistry.clientboundPlay().register(ClientboundUnjankGameRulesPayload.TYPE, ClientboundUnjankGameRulesPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ServerboundRequestUnjankGameRulesPayload.TYPE, ServerboundRequestUnjankGameRulesPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ServerboundSetUnjankGameRulesPayload.TYPE, ServerboundSetUnjankGameRulesPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ServerboundRequestUnjankGameRulesPayload.TYPE, (payload, ctx)->{
            if (!ctx.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return;
            if (ServerPlayNetworking.canSend(ctx.player(), ClientboundUnjankGameRulesPayload.TYPE)) {
                ServerPlayNetworking.send(ctx.player(), new ClientboundUnjankGameRulesPayload(Unjank.CONFIG.broadcastMacroFailure, Unjank.CONFIG.logMacroFailure, Unjank.CONFIG.sendTriggerFeedback));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ServerboundSetUnjankGameRulesPayload.TYPE, (payload, ctx)->{
            if (!ctx.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) return;
            Unjank.CONFIG.broadcastMacroFailure = payload.broadcastMacroFailure();
            Unjank.CONFIG.logMacroFailure = payload.logMacroFailure();
            Unjank.CONFIG.sendTriggerFeedback = payload.sendTriggerFeedback();
            Unjank.CONFIG.save();
        });
    }
}
