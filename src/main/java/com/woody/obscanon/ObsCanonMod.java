package com.woody.obscanon;

import com.woody.obscanon.command.ObsCanonCommand;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ObsCanonMod implements ModInitializer {
	public static final String MOD_ID = "obs-canon";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Loading Obs Canon...");

		// Load or create config/obs-canon.json
		ObsCanonConfig.load();

		// Creative tab with all rods
		ObsCanonCreativeTab.register();

		// Register the /obs command
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			ObsCanonCommand.register(dispatcher);
		});

		// Register the fishing rod use handler
		RodUseHandler.register();

		// Unstable-style: Wither death sound on player kill
		PlayerKillSoundHandler.register();

		LOGGER.info("Obs Canon loaded! Use /obs give <nuke|stab|wither|wolf|minecart|boss|withernuke|arrow|stasis>");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
