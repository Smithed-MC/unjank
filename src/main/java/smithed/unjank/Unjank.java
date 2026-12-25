package smithed.unjank;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import smithed.unjank.creativeTabs.TabManager;
import smithed.unjank.gameRules.GameRuleManager;
import smithed.unjank.recipes.RecipeManager;

public class Unjank implements ModInitializer {
    public static final String MOD_ID = "unjank";
    public static final smithed.unjank.UnjankConfig CONFIG = smithed.unjank.UnjankConfig.createAndLoad();

    // This logger is used to write text to the console and the log file.
    // It is considered best practice to use your mod id as the logger's name.
    // That way, it's clear which mod wrote info, warnings, and errors.
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        UnjankRegistries.initialize();
        UnjankCommand.initialize();
        TabManager.initialize();
        RecipeManager.initialize();
        GameRuleManager.initialize();
    }

    public enum TriggerFeedback {
        disabled, sourceOnly, sourceAndOps
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}