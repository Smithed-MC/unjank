package smithed.unjank.client.jei;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenCustomHashMap;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import smithed.unjank.Unjank;
import smithed.unjank.creativeTabs.sources.ResolvedItemSource;
import smithed.unjank.recipes.ClientboundRecipesPayload;
import smithed.unjank.recipes.ResolvedRecipe;
import smithed.unjank.recipes.ResolvedRecipeCategory;

import java.util.*;
import java.util.stream.Collectors;

@JeiPlugin
public class UnjankPlugin implements IModPlugin {
    // A custom hashing algorithm is needed here because item stacks don't override hashCode (idk why)
    private static final Hash.Strategy<ItemStack> ITEM_AND_COMPONENTS = new Hash.Strategy<>() {
        @Override
        public int hashCode(@Nullable ItemStack stack) {
            return stack == null || stack.isEmpty() ? 0 : ItemStack.hashItemAndComponents(stack);
        }

        @Override
        public boolean equals(@Nullable ItemStack a, @Nullable ItemStack b) {
            return a == b || (a != null && b != null && ItemStack.isSameItemSameComponents(a, b));
        }
    };

    // Used to lookup what pack namespace the item stack originates from
    private static final Map<ItemStack, String> STACK_TO_NAMESPACE =
            new Object2ObjectLinkedOpenCustomHashMap<>(ITEM_AND_COMPONENTS);

    private static final Map<Identifier, DynamicRecipeCategory> ACTIVE_CATEGORIES = new HashMap<>();
    private static Collection<ResolvedItemSource> syncedItemSources = new ArrayList<>();
    private static HashMap<Identifier, ResolvedRecipeCategory> syncedCategories = new HashMap<>();
    private static HashMap<Identifier, ResolvedRecipe> syncedRecipes = new HashMap<>();


    @Nullable
    private static IJeiRuntime jeiRuntime;

    public static @Nullable String getCustomNamespace(ItemStack stack) {
        if (stack.isEmpty() || stack.getComponentsPatch().isEmpty()) {
            return null;
        }
        return STACK_TO_NAMESPACE.get(stack);
    }

    @Override
    public @NonNull Identifier getPluginUid() {
        return Unjank.id("jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(@NonNull IJeiRuntime runtime) {
        jeiRuntime = runtime;

        var manager = jeiRuntime.getIngredientManager();

        List<ItemStack> toAdd = List.copyOf(STACK_TO_NAMESPACE.keySet());
        if (!toAdd.isEmpty()) {
            manager.addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, toAdd);
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        jeiRuntime = null;
    }


    public static void updateItems(Collection<ResolvedItemSource> sources) {
        if (syncedItemSources.equals(sources)) {
            return;
        }
        syncedItemSources = sources;
        STACK_TO_NAMESPACE.clear();

        for (ResolvedItemSource source : sources) {
            for (ItemStack stack : source.items()) {
                if (stack.isEmpty() || stack.getComponentsPatch().isEmpty()) continue;
                STACK_TO_NAMESPACE.putIfAbsent(stack.copyWithCount(1), source.originNamespace());
            }
        }

        if (jeiRuntime != null)
            JeiLifecycleHolder.restartJei();
    }

    public static void updateRecipes(ClientboundRecipesPayload payload) {
        if (syncedCategories.equals(payload.categories()) && syncedRecipes.equals(payload.recipes())) {
            return;
        }

        syncedCategories = payload.categories();
        syncedRecipes = payload.recipes();

        if (jeiRuntime != null)
            JeiLifecycleHolder.restartJei();
    }

    @Override
    public void registerRecipeTransferHandlers(@NonNull IRecipeTransferRegistration registration) {
        for (var entry : ACTIVE_CATEGORIES.entrySet()) {
            var id = entry.getKey();
            var category = entry.getValue();

            category
                    .getDefinition()
                    .menuType()
                    .ifPresent(mt -> registration.addRecipeTransferHandler(new DynamicRecipeTransferInfo<>(id, category, mt)));
        }
    }

    @Override
    public void registerItemSubtypes(@NonNull ISubtypeRegistration registration) {
        var baseItems = new HashSet<Item>();
        for (var source : STACK_TO_NAMESPACE.keySet()) {
            if (baseItems.contains(source.getItem())) {
               continue;
            }

            baseItems.add(source.getItem());

            registration.registerSubtypeInterpreter(
                    VanillaTypes.ITEM_STACK,
                    source.getItem(),
                    ComponentSubtypeInterpreter.INSTANCE
            );
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        ACTIVE_CATEGORIES.clear();
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        for (var entry : syncedCategories.entrySet()) {
            var id = entry.getKey();
            var definition = entry.getValue();

            var category = new DynamicRecipeCategory(guiHelper, id, definition);
            ACTIVE_CATEGORIES.put(id, category);
            registration.addRecipeCategories(category);
        }
    }

    @Override
    public void registerRecipes(@NonNull IRecipeRegistration registration) {
        Map<Identifier, List<ResolvedRecipe>> byCategory = syncedRecipes.values().stream().collect(Collectors.groupingBy(ResolvedRecipe::categoryId));

        for (var entry : byCategory.entrySet()) {
            var categoryKey = entry.getKey();
            var recipes = entry.getValue();

            var category = ACTIVE_CATEGORIES.get(categoryKey);

            if (category == null)
                continue;

            registration.addRecipes(category.getRecipeType(), recipes);
        }
    }

    @Override
    public void registerRecipeCatalysts(@NonNull IRecipeCatalystRegistration registration) {
        for (var entry : syncedCategories.entrySet()) {
            var id = entry.getKey();
            var definition = entry.getValue();

            var category = ACTIVE_CATEGORIES.get(id);

            if (category == null || definition.workstations().isEmpty())
                continue;

            definition
                    .workstations()
                    .stream()
                    .flatMap(sources -> sources.items().stream()).forEach(i ->
                            registration.addCraftingStation(
                                    category.getRecipeType(),
                                    VanillaTypes.ITEM_STACK,
                                    i
                            )
                    );
        }
    }
}