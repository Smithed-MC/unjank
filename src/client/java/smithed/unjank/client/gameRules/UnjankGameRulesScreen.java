package smithed.unjank.client.gameRules;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.LoadingDotsWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.HasGamemasterPermissionReaction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import smithed.unjank.Unjank;
import smithed.unjank.UnjankConfig;
import smithed.unjank.gameRules.ClientboundUnjankGameRulesPayload;
import smithed.unjank.gameRules.ServerboundRequestUnjankGameRulesPayload;
import smithed.unjank.gameRules.UnjankGameRulesSet;

/**
 * A screen for editing the Unjank game rules (cf. the vanilla Edit Game Rules screen).
 */
public class UnjankGameRulesScreen extends Screen implements HasGamemasterPermissionReaction {
    protected static final Component TITLE = Component.translatable("unjank.gamerule.title");

    private Screen lastScreen;
    private HeaderAndFooterLayout layout;
    
    private ClientboundUnjankGameRulesPayload receivedConfig;
    private UnjankGameRulesSet setConfig;

    private LoadingDotsWidget loadingDotsWidget;

    public static boolean isUnjankServer() {
        return ClientPlayNetworking.canSend(ServerboundRequestUnjankGameRulesPayload.TYPE);
    }

    public UnjankGameRulesScreen(Screen lastScreen) {
        super(TITLE);
        this.lastScreen = lastScreen;
        layout = new HeaderAndFooterLayout(this);
        receivedConfig = null;
    }

    private String translationKey(String name) {
        return "gamerule.unjank."+name;
    }

    private Pair<TooltipStringWidget, String> gameruleLabel(String name, String translationKey, String defaultValueString) {
        TooltipStringWidget label = new TooltipStringWidget(Component.translatable(translationKey), font);
        label.setWidth(150);
        ImmutableList.Builder<FormattedCharSequence> lines = ImmutableList.builder();
        lines.add(
            Component.literal(name).withStyle(ChatFormatting.YELLOW).getVisualOrderText()
        );
        Optional<MutableComponent> optionalDescription = Optional.of(Component.translatable(translationKey+".description"))
            .filter(ComponentUtils::isTranslationResolvable);
        String narration;
        Component defaultValueComponent = Component.translatable("editGamerule.default", defaultValueString).withStyle(ChatFormatting.GRAY);
        if (optionalDescription.isPresent()) {
            font.split((FormattedText)optionalDescription.get(), 150).forEach(lines::add);
            narration = optionalDescription.get().getString() + "\n" + defaultValueComponent.getString();
        } else {
            narration = defaultValueComponent.getString();
        }
        lines.add(defaultValueComponent.getVisualOrderText());
        label.setTooltip(lines.build());
        return Pair.of(label, narration);
    }

    private void addGamerule(GridLayout.RowHelper rowHelper, String name, boolean defaultValue, boolean currentValue, BooleanConsumer setValue) {
        String translationKey = translationKey(name);
        Pair<TooltipStringWidget, String> gameruleLabel = gameruleLabel(name, translationKey, Boolean.toString(defaultValue));
        TooltipStringWidget label = gameruleLabel.getFirst();
        String narration = gameruleLabel.getSecond();
        rowHelper.addChild(label, 1);
        CycleButton<Boolean> button = CycleButton.onOffBuilder(currentValue)
            .displayOnlyValue()
            .withCustomNarration(btn -> btn.createDefaultNarrationMessage().append("\n").append(narration))
            .create(Component.translatable(translationKey), (btn, value) -> setValue.accept(value.booleanValue()));
        rowHelper.addChild(button, 1);
    }

    private void addGamerule(GridLayout.RowHelper rowHelper, String name, Unjank.TriggerFeedback defaultValue, Unjank.TriggerFeedback currentValue, Consumer<Unjank.TriggerFeedback> setValue) {
        String translationKey = translationKey(name);
        Pair<TooltipStringWidget, String> gameruleLabel = gameruleLabel(name, translationKey, defaultValue.name());
        TooltipStringWidget label = gameruleLabel.getFirst();
        String narration = gameruleLabel.getSecond();
        rowHelper.addChild(label, 1);
        // The button itself.
        CycleButton<Unjank.TriggerFeedback> button = CycleButton.builder(value -> Component.literal(value.name()), currentValue)
            .withValues(Unjank.TriggerFeedback.values())
            .displayOnlyValue()
            .withCustomNarration(btn -> btn.createDefaultNarrationMessage().append("\n").append(narration))
            .create(Component.translatable(translationKey), (btn, value) -> setValue.accept(value));
        rowHelper.addChild(button, 1);
    }

    public void initContent() {
        this.layout.visitWidgets(widget -> {
            if (widget instanceof LoadingDotsWidget) {
                this.removeWidget(widget);
            }
        });
        UnjankConfig defaultConfig = new UnjankConfig();
        GridLayout gridLayout = new GridLayout();
        GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(2);
        rowHelper.defaultCellSetting().align(0.5f, 0.5f).padding(4);
        addGamerule(rowHelper, "broadcast_macro_failure", defaultConfig.broadcastMacroFailure, setConfig.broadcastMacroFailure(), setConfig::setBroadcastMacroFailure);
        addGamerule(rowHelper, "log_macro_failure", defaultConfig.logMacroFailure, setConfig.logMacroFailure(), setConfig::setLogMacroFailure);
        addGamerule(rowHelper, "send_trigger_feedback", defaultConfig.sendTriggerFeedback, setConfig.sendTriggerFeedback(), setConfig::setSendTriggerFeedback);
        gridLayout.visitWidgets(widget -> {
            if (!this.children().contains(widget)) {
                this.addRenderableWidget(widget);
            }
        });
        layout.addToContents(gridLayout);
        layout.arrangeElements();
    }

    public void receivePacket(ClientboundUnjankGameRulesPayload payload) {
        receivedConfig = payload;
        setConfig = payload.toSet();
        ClientPlayNetworking.unregisterReceiver(ClientboundUnjankGameRulesPayload.TYPE.id());
        initContent();
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.layout.removeChildren();
        this.layout.addTitleHeader(TITLE, font);
        if (isUnjankServer()) {
            if (receivedConfig != null) { // coming back from ConfirmScreen
                initContent();
            } else {
                setConfig = null;
                ClientPlayNetworking.registerReceiver(ClientboundUnjankGameRulesPayload.TYPE, (packet, ctx) -> this.receivePacket(packet));
                ClientPlayNetworking.send(ServerboundRequestUnjankGameRulesPayload.INSTANCE);
                loadingDotsWidget = new LoadingDotsWidget(font, Component.translatable("editGamerule.inGame.downloadingGamerules"));
                this.layout.addToContents(loadingDotsWidget);
            }
        } else {
            this.layout.addToContents(new StringWidget(Component.translatable("advancements.nether.all_effects.title"), font));
        }
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, btn -> {
            if (hasPendingChanges()) {
                ClientPlayNetworking.send(setConfig.toSetPayload());
            }
            this.closeNow();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, btn -> {
            this.onClose();
        }).build());
        this.layout.visitWidgets(widget -> {
            if (!this.children().contains(widget)) {
                this.addRenderableWidget(widget);
            }
        });
        this.layout.arrangeElements();
    }

    public void closeNow() {
        this.minecraft.gui.setScreen(lastScreen);
        if (isUnjankServer()) {
            ClientPlayNetworking.unregisterReceiver(ClientboundUnjankGameRulesPayload.TYPE.id());
        }
    }

    private boolean hasPendingChanges() {
        return !setConfig.equalsGameRulesPayload(receivedConfig);
    }

    @Override
    public void onClose() {
        if (hasPendingChanges()) {
            this.minecraft.gui.setScreen(new ConfirmScreen(confirmed -> {
                if (confirmed) {
                    this.closeNow();
                } else {
                    this.minecraft.gui.setScreen(this);
                }
            }, Component.translatable("editGamerule.inGame.discardChanges.title"), Component.translatable("editGamerule.inGame.discardChanges.message")));
        } else {
            this.closeNow();
        }
    }

    @Override
    public void onGamemasterPermissionChanged(boolean hasGamemasterPermission) {
        if (!hasGamemasterPermission) {
            this.closeNow();
            if (this.lastScreen instanceof HasGamemasterPermissionReaction hasGamemasterPermissionReaction) {
                hasGamemasterPermissionReaction.onGamemasterPermissionChanged(hasGamemasterPermission);
            }
        }
    }

    private class TooltipStringWidget extends StringWidget {
        private List<FormattedCharSequence> tooltip;

        protected TooltipStringWidget(Component component, Font font) {
            super(component, font);
            tooltip = null;
        }

        public void setTooltip(List<FormattedCharSequence> tooltip) {
            this.tooltip = tooltip;
        }

        @Override
        protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
            if (tooltip == null) return;
            Minecraft minecraft = Minecraft.getInstance();
            boolean shouldDisplay = this.isHovered() || this.isFocused() && minecraft.getLastInputType().isKeyboard();
            if (shouldDisplay) {
                graphics.setTooltipForNextFrame(tooltip, graphics.mouseX(), graphics.mouseY());
            }
        }
    }
}
