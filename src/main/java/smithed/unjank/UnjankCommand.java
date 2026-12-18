package smithed.unjank;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class UnjankCommand {
    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(
                    Commands.literal("unjank")
                            .then(
                                    Commands.literal("gamerule")
                                            .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                                            .then(
                                                    Commands.literal("broadcast_macro_failure")
                                                            .executes((ctx) -> printValue(ctx, "broadcast_macro_failure", Unjank.CONFIG.broadcastMacroFailure))
                                                            .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> setBoolean(
                                                                    ctx,
                                                                    "broadcast_macro_failure",
                                                                    Unjank.CONFIG.broadcastMacroFailure,
                                                                    (v) -> Unjank.CONFIG.broadcastMacroFailure = v
                                                            )))
                                            )
                                            .then(
                                                    Commands.literal("log_macro_failure")
                                                            .executes((ctx) -> printValue(ctx, "log_macro_failure", Unjank.CONFIG.logMacroFailure))
                                                            .then(Commands.argument("value", BooleanArgument.bool()).executes(ctx -> setBoolean(
                                                                    ctx,
                                                                    "log_macro_failure",
                                                                    Unjank.CONFIG.logMacroFailure,
                                                                    (v) -> Unjank.CONFIG.logMacroFailure = v
                                                            )))
                                            )
                                            .then(
                                                    Commands.literal("send_trigger_feedback")
                                                            .executes((ctx) -> printValue(ctx, "send_trigger_feedback", Unjank.CONFIG.sendTriggerFeedback))
                                                            .then(Commands.literal("sourceAndOps").executes((ctx) -> setTriggerFeedback(ctx, Unjank.TriggerFeedback.sourceAndOps)))
                                                            .then(Commands.literal("sourceOnly").executes((ctx) -> setTriggerFeedback(ctx, Unjank.TriggerFeedback.sourceOnly)))
                                                            .then(Commands.literal("disabled").executes((ctx) -> setTriggerFeedback(ctx, Unjank.TriggerFeedback.disabled)))
                                            )
                            )
            );
        });
    }

    private static void messagePlayer(CommandContext<CommandSourceStack> ctx, Component message) {
        var player = ctx.getSource().getPlayer();

        if (player == null)
            return;

        player.sendSystemMessage(message);
    }

    private static int printValue(CommandContext<CommandSourceStack> ctx, String gameruleName, Object gameruleValue) {
        messagePlayer(ctx, Component.translatable("commands.gamerule.query", gameruleName, gameruleValue.toString()));
        return 1;
    }

    private static <T> int setValue(CommandContext<CommandSourceStack> ctx, String name, T currentValue, T newValue, Consumer<T> setter) {
        if (currentValue == newValue) {
            messagePlayer(ctx, Component.translatable("commands.gamerule.not_set", name, newValue.toString()).withColor(TextColor.RED));
            return 0;
        }
        setter.accept(newValue);
        Unjank.CONFIG.save();
        messagePlayer(ctx, Component.translatable("commands.gamerule.set", name, newValue.toString()));
        return 1;
    }

    private static int setBoolean(CommandContext<CommandSourceStack> ctx, String name, boolean currentValue, Consumer<Boolean> setter) {
        return setValue(
                ctx,
                name,
                currentValue,
                ctx.getArgument("value", Boolean.class),
                setter
        );
    }

    private static int setTriggerFeedback(CommandContext<CommandSourceStack> ctx, Unjank.TriggerFeedback value) {
        return setValue(ctx, "send_trigger_feedback", Unjank.CONFIG.sendTriggerFeedback, value, v -> Unjank.CONFIG.sendTriggerFeedback = v);
    }

}
