package justfatlard.offline_skins.gametest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import justfatlard.offline_skins.SkinConfig;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Pictures;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * The picture for the readme: the skin picker {@code /skin} opens, with the server's folder holding
 * the game's own nine default skins.
 */
public final class Showcase implements FabricClientGameTest {
	private static final long SEED = 20261218L;
	private static final String[] SKINS = {"alex", "ari", "efe", "kai", "makena", "noor", "steve", "sunny", "zuri"};

	@Override
	public void runTest(ClientGameTestContext context) {
		// Only a picture comes of this, so without -Ppictures its world is not built at all.
		if (!Pictures.wanted()) return;
		try (TestSingleplayerContext world = Pictures.world(context, SEED)) {
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			server.waitFor(s -> PandoricalApi.isAvailable(connection.getServerPlayer()));
			Pictures.stage(context, server, Pictures.MORNING);
			server.runCommand("gamemode survival @a");
			Vec3 spawn = server.computeOnServer(s -> connection.getServerPlayer().position());
			Pictures.look(server, spawn, spawn.add(0, 1.62, 6));
			Pictures.settle(context, connection);

			context.runOnClient(client -> {
				try {
					Path folder = SkinConfig.skinsDir();
					Files.createDirectories(folder);
					for (int i = 0; i < SKINS.length; i++) {
						String build = i % 2 == 0 ? "wide" : "slim";
						Identifier texture = Identifier.withDefaultNamespace("textures/entity/player/" + build + "/" + SKINS[i] + ".png");
						String name = Character.toUpperCase(SKINS[i].charAt(0)) + SKINS[i].substring(1);
						try (InputStream in = client.getResourceManager().open(texture)) {
							Files.copy(in, folder.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
						}
					}
				} catch (IOException e) {
					throw new AssertionError("could not lay out the skins", e);
				}
			});
			server.runOnServer(s -> s.getCommands().performPrefixedCommand(connection.getServerPlayer().createCommandSourceStack(), "skin"));
			context.waitFor(client -> client.gui.screen() != null);
			context.waitTicks(40);
			Pictures.shootScreen(context, connection, "skin-picker");
		}
	}
}
