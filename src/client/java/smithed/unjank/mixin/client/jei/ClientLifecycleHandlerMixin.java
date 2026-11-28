package smithed.unjank.mixin.client.jei;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import smithed.unjank.client.jei.JeiLifecycleHolder;

@Pseudo
@Mixin(targets = "mezz.jei.fabric.startup.ClientLifecycleHandler", remap = false)
public abstract class ClientLifecycleHandlerMixin implements JeiLifecycleHolder.Bridge {

    @Unique
    private boolean unjank$restartQueued = false;
    @Unique
    private boolean unjank$restarting = false;

    @Shadow
    protected abstract void startJei();

    @Shadow
    protected abstract void stopJei();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void unjank$capture(CallbackInfo ci) {
        JeiLifecycleHolder.set(this);
    }

    @Override
    public void restart() {
        if (this.unjank$restarting || this.unjank$restartQueued) {
            return;
        }
        this.unjank$restartQueued = true;

        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            this.unjank$restartQueued = false;
            if (mc.level == null || mc.getConnection() == null) {
                return;
            }
            this.unjank$restarting = true;
            try {
                this.stopJei();
                this.startJei();
            } finally {
                this.unjank$restarting = false;
            }
        });
    }
}
