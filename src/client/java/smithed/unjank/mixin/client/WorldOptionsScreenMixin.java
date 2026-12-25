package smithed.unjank.mixin.client;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import smithed.unjank.client.gameRules.UnjankGameRulesScreen;

@Mixin(WorldOptionsScreen.class)
public abstract class WorldOptionsScreenMixin extends Screen {

    protected WorldOptionsScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    private void updateButton(final @Nullable AbstractWidget widget, final @Nullable IntegratedServer singleplayerServer, final @Nullable Tooltip tooltip, final Tooltip disabledTooltip, final Tooltip hardcoreTooltip) {};

    @Shadow
    @Final
    private static Tooltip GAMERULES_DISABLED_TOOLTIP;
    
    @Shadow
    @Final
    private static Tooltip GAMERULES_DISABLED_HARDCORE_TOOLTIP;

    /**
     * Add the button for the Unjank Game Rules menu to the World Options screen when the user is connected to an Unjank server.
     */
    @WrapOperation(
        method="generalOptions",
        at=@At(
            value="INVOKE:LAST",
            target="Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
        )
    )
    private LayoutElement unjank$addUnjankMenuButton(RowHelper rowHelper, LayoutElement restrictionsButton, Operation<LayoutElement> original, @Local(argsOnly = true) IntegratedServer singleplayerServer) {
        if (UnjankGameRulesScreen.isUnjankServer()) {
            WorldOptionsScreen worldOptionsScreen = (WorldOptionsScreen) (Object) this;
            Button unjankGameRulesButton = Button.builder(Component.translatable("unjank.gamerule.button"),btn->{
                if (this.minecraft.player != null) {
                    this.minecraft.gui.setScreen(new UnjankGameRulesScreen(worldOptionsScreen));
                }
            }).build();
            this.updateButton(unjankGameRulesButton, singleplayerServer, null, GAMERULES_DISABLED_TOOLTIP, GAMERULES_DISABLED_HARDCORE_TOOLTIP);
            rowHelper.addChild(unjankGameRulesButton);
            return rowHelper.addChild(restrictionsButton, singleplayerServer != null ? 2 : 1);
        }

        return original.call(rowHelper, restrictionsButton);
    }

    /**
     * In a singleplayer world options menu, adding the Unjank Game Rules button pushes the restrictions button onto
     * its own line. In those cases, we make the button wider (it just looks nicer that way).
     */
    @WrapOperation(
        method="createRestrictionsButton",
        at=@At(
            value="INVOKE",
            target="Lnet/minecraft/client/gui/components/Button$Builder;build()Lnet/minecraft/client/gui/components/Button;"
        )
    )
    private Button unjank$makeRestrictionsButtonWiderSometimes(Button.Builder<?> builder, Operation<Button> original) {
        
        if (!UnjankGameRulesScreen.isUnjankServer() || this.minecraft.getSingleplayerServer() == null) return original.call(builder);
        return builder.width(308).build();
    }

}
