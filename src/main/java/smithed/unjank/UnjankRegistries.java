package smithed.unjank;

import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import smithed.unjank.creativeTabs.CreativeTab;
import smithed.unjank.creativeTabs.sources.ItemSource;
import smithed.unjank.creativeTabs.sources.ItemSourceTypes;
import smithed.unjank.recipes.Recipe;
import smithed.unjank.recipes.RecipeCategory;

public class UnjankRegistries {
    public static final ResourceKey<Registry<CreativeTab>> CREATIVE_TABS_REGISTRY_KEY =
            ResourceKey.createRegistryKey(Unjank.id("creative_tab"));

    public static final ResourceKey<Registry<ItemSource>> ITEM_SOURCE_REGISTRY_KEY =
            ResourceKey.createRegistryKey(Unjank.id("item_source"));

    public static final ResourceKey<Registry<RecipeCategory>> RECIPE_CATEGORY_REGISTRY_KEY = ResourceKey.createRegistryKey(Unjank.id("recipe_category"));
    public static final ResourceKey<Registry<Recipe>> RECIPE_REGISTRY_KEY = ResourceKey.createRegistryKey(Unjank.id("recipe"));

    public static void initialize() {
        DynamicRegistries.registerReloadable(CREATIVE_TABS_REGISTRY_KEY, CreativeTab.CODEC);
        DynamicRegistries.registerReloadable(ITEM_SOURCE_REGISTRY_KEY, ItemSourceTypes.CODEC);
        DynamicRegistries.registerReloadable(RECIPE_CATEGORY_REGISTRY_KEY, RecipeCategory.CODEC);
        DynamicRegistries.registerReloadable(RECIPE_REGISTRY_KEY, Recipe.CODEC);
    }
}
