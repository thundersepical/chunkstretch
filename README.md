# ChunkStretch

Fabric mod for Minecraft 26.4 (server side only). Sets the server's view distance and
simulation distance to whatever you put in `config/chunkstretch.properties`.

## Build the jar (no install needed, free)

1. Make a free account on github.com and create a new empty repository.
2. Upload every file and folder from this project into it (including the hidden `.github` folder).
3. Open the **Actions** tab, click the **build** workflow, then **Run workflow**.
4. When it finishes (a few minutes), open the run and download the **chunkstretch-jar** artifact.
   Unzip it. The jar inside is your mod.

Or on your PC with Java 25 and Gradle 9.8: run `gradle build`. The jar is in `build/libs/`.

## Put it on Aternos

1. Set the server software to **Fabric** and the version to **26.4**.
2. In the **Mods** tab, install **Fabric API**.
3. Upload `chunkstretch-1.0.0.jar` to the `mods` folder (Files tab or Mods tab upload).
4. Start the server once. It creates `config/chunkstretch.properties`.
5. Stop the server, edit that file (Files tab), set your numbers, start again.

Players do not need the mod. They do need to raise their own render distance in video settings
to see far chunks, because the game uses the smaller of the two numbers.

## Config

```
view-distance=24        # 2-32
simulation-distance=12  # 3-32
```

32 is vanilla's maximum for both. Big numbers cost a lot of RAM and CPU on Aternos' free servers.
If it lags or crashes, lower them.
