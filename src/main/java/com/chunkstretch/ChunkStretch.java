package com.chunkstretch;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Forces the server's view distance and simulation distance to the values in
 * config/chunkstretch.properties. It applies them when the server starts and
 * re-checks every 10 seconds in case something (like the host's panel) changes them back.
 */
public class ChunkStretch implements ModInitializer {
	public static final String MOD_ID = "chunkstretch";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private ChunkStretchConfig config;
	private int tickCounter = 0;

	@Override
	public void onInitialize() {
		config = ChunkStretchConfig.load();
		LOGGER.info("ChunkStretch loaded: view-distance={}, simulation-distance={}",
				config.viewDistance, config.simulationDistance);

		ServerLifecycleEvents.SERVER_STARTED.register(this::apply);

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			tickCounter++;
			if (tickCounter >= 200) {
				tickCounter = 0;
				apply(server);
			}
		});
	}

	private void apply(MinecraftServer server) {
		PlayerList players = server.getPlayerList();

		if (players.getViewDistance() != config.viewDistance) {
			players.setViewDistance(config.viewDistance);
			LOGGER.info("View distance set to {}", config.viewDistance);
		}

		if (players.getSimulationDistance() != config.simulationDistance) {
			players.setSimulationDistance(config.simulationDistance);
			LOGGER.info("Simulation distance set to {}", config.simulationDistance);
		}
	}
}
