package smithed.unjank;

import net.fabricmc.api.ClientModInitializer;

import smithed.unjank.client.creativeTabs.ClientTabManager;
import smithed.unjank.client.recipes.ClientRecipeManager;

public class UnjankClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientTabManager.initialize();
		ClientRecipeManager.initialize();
	}
}