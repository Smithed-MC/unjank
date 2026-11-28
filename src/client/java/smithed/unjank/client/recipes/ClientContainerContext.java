package smithed.unjank.client.recipes;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class ClientContainerContext {
    private static int activeContainerId = -1;
    @Nullable
    private static Identifier activeCategoryId = null;

    public static void set(int containerId, Identifier categoryId) {
        activeContainerId = containerId;
        activeCategoryId = categoryId;
    }

    public static void clear() {
        activeContainerId = -1;
        activeCategoryId = null;
    }

    public static boolean matches(int containerId, Identifier categoryId) {
        return activeContainerId == containerId && activeCategoryId.equals(categoryId);
    }
}
