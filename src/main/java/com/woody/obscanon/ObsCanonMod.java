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

		ObsCanonConfig.load();
		ObsCanonCreativeTab.register();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			ObsCanonCommand.register(dispatcher);
		});

		RodUseHandler.register();
		PlayerKillSoundHandler.register();

		LOGGER.info("Obs Canon loaded! Use /obs give <orbital|stab|withercannon|wolfrod|minecartregen|bosscannon|withernuke|arrowcannon|portalstorm|stasisrod>");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
