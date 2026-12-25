package smithed.unjank.gameRules;

import smithed.unjank.Unjank;

/**
 * A container for the state of the Unjank game rules. Used in the client-side game rule menu to keep track of the
 * user's modifications.
 */
public class UnjankGameRulesSet {
    private boolean broadcastMacroFailure;
    private boolean logMacroFailure;
    private Unjank.TriggerFeedback sendTriggerFeedback;

    public UnjankGameRulesSet(boolean broadcastMacroFailure, boolean logMacroFailure, Unjank.TriggerFeedback sendTriggerFeedback) {
        Unjank.LOGGER.info("receiving UnjankGameRulesSet from ClientboundUnjankGameRulesPacket; broadcastMacroFailure = {}, logMacroFailure = {}, sendTriggerFeedback = {}", broadcastMacroFailure, logMacroFailure, sendTriggerFeedback.name());
        this.broadcastMacroFailure = broadcastMacroFailure;
        this.logMacroFailure = logMacroFailure;
        this.sendTriggerFeedback = sendTriggerFeedback;
    }

    public boolean broadcastMacroFailure() {
        return broadcastMacroFailure;
    }

    public void setBroadcastMacroFailure(boolean newValue) {
        broadcastMacroFailure = newValue;
    }

    public boolean logMacroFailure() {
        return logMacroFailure;
    }

    public void setLogMacroFailure(boolean newValue) {
        logMacroFailure = newValue;
    }

    public Unjank.TriggerFeedback sendTriggerFeedback() {
        return sendTriggerFeedback;
    }

    public void setSendTriggerFeedback(Unjank.TriggerFeedback newValue) {
        sendTriggerFeedback = newValue;
    }

    /**
     * Converts this UnjankGameRulesSet into a ServerboundSetUnjankGameRulesPayload, to be sent to the server.
     * 
     * @return A ServerboundSetUnjankGameRulesPayload, containing the rules as they are currently set.
     */
    public ServerboundSetUnjankGameRulesPayload toSetPayload() {
        return new ServerboundSetUnjankGameRulesPayload(broadcastMacroFailure, logMacroFailure, sendTriggerFeedback);
    }

    /**
     * Determines whether this UnjankGameRulesSet is equivalent to a ClientboundUnjankGameRulesPayload.
     * 
     * @param payload The ClientboundUnjankGameRulesPayload which was obtained by the client modifying the game rules.
     * @return Whether or not the rule set is equivalent to the payload.
     */
    public boolean equalsGameRulesPayload(ClientboundUnjankGameRulesPayload payload) {
        return payload.broadcastMacroFailure() == broadcastMacroFailure()
                && payload.logMacroFailure() == logMacroFailure()
                && payload.sendTriggerFeedback() == sendTriggerFeedback();
    }
}
