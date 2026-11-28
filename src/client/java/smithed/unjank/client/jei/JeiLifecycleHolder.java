package smithed.unjank.client.jei;

import org.jspecify.annotations.Nullable;

public final class JeiLifecycleHolder {
    public interface Bridge {
        void restart();
    }

    @Nullable
    private static Bridge instance;

    public static void set(Bridge bridge) {
        instance = bridge;
    }

    public static void restartJei() {
        if (instance != null)
            instance.restart();
    }

}

