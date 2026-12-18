package com.chunkstretch;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads config/chunkstretch.properties. Creates it with defaults if it is missing.
 */
public class ChunkStretchConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("chunkstretch");

	// Vanilla's hard limits. Values outside these are clamped.
	public static final int MIN_VIEW = 2;
	public static final int MAX_VIEW = 32;
	public static final int MIN_SIM = 3;
	public static final int MAX_SIM = 32;

	public static final int DEFAULT_VIEW = 24;
	public static final int DEFAULT_SIM = 12;

	public final int viewDistance;
	public final int simulationDistance;

	private ChunkStretchConfig(int viewDistance, int simulationDistance) {
		this.viewDistance = viewDistance;
		this.simulationDistance = simulationDistance;
	}

	public static ChunkStretchConfig load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("chunkstretch.properties");
		Properties props = new Properties();

		if (Files.exists(file)) {
			try (InputStream in = Files.newInputStream(file)) {
				props.load(in);
			} catch (IOException e) {
				LOGGER.error("Could not read {}, using defaults", file, e);
			}
		} else {
			props.setProperty("view-distance", String.valueOf(DEFAULT_VIEW));
			props.setProperty("simulation-distance", String.valueOf(DEFAULT_SIM));
			try (OutputStream out = Files.newOutputStream(file)) {
				props.store(out,
						"ChunkStretch settings. Restart the server after changing.\n"
								+ "view-distance: how many chunks around each player the server sends (2-32)\n"
								+ "simulation-distance: how many chunks around each player mobs, crops and redstone run (3-32)\n"
								+ "Higher numbers use more RAM and CPU. If the server lags or crashes, lower them.");
			} catch (IOException e) {
				LOGGER.error("Could not create {}", file, e);
			}
		}

		int view = clamp(readInt(props, "view-distance", DEFAULT_VIEW), MIN_VIEW, MAX_VIEW);
		int sim = clamp(readInt(props, "simulation-distance", DEFAULT_SIM), MIN_SIM, MAX_SIM);
		return new ChunkStretchConfig(view, sim);
	}

	private static int readInt(Properties props, String key, int fallback) {
		String raw = props.getProperty(key);
		if (raw == null) {
			return fallback;
		}
		try {
			return Integer.parseInt(raw.trim());
		} catch (NumberFormatException e) {
			LOGGER.warn("'{}' is not a number for {}, using {}", raw, key, fallback);
			return fallback;
		}
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
