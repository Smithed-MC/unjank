package smithed.unjank.mixin;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import smithed.unjank.recipes.ClientboundContainerCategoryPayload;

import java.util.OptionalInt;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;", at = @At("RETURN"))
    private void unjank$syncContainerCategory(
            @Nullable MenuProvider provider,
            CallbackInfoReturnable<OptionalInt> cir
    ) {
        OptionalInt containerIdOpt = cir.getReturnValue();
        if (containerIdOpt.isEmpty() || !(provider instanceof BlockEntity be)) {
            return;
        }

        CustomData customData = be.components().get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return;
        }

        customData.copyTag()
                .getCompound("unjank")
                .flatMap(unjank -> unjank.getString("container_id"))
                .map(Identifier::tryParse)
                .ifPresent(categoryId -> {
                    var player = (ServerPlayer) (Object) this;
                    if (!ServerPlayNetworking.canSend(player, ClientboundContainerCategoryPayload.TYPE))
                        return;

                    ServerPlayNetworking.send(
                            player,
                            new ClientboundContainerCategoryPayload(containerIdOpt.getAsInt(), categoryId)
                    );
                });
    }
}