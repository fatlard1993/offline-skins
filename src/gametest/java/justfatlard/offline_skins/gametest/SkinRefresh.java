package justfatlard.offline_skins.gametest;

import com.sun.net.httpserver.HttpServer;
import justfatlard.offline_skins.SkinConfig;
import justfatlard.offline_skins.SkinSource;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.entity.player.PlayerModelType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * An account that changes its skin, from a wide one to a slim one: {@code /skin refresh} has the
 * player in the new one and leaves one kept skin, not two; asked again at once it asks nobody; and
 * when nothing comes back, what they wear stays.
 *
 * <p>A stand-in on this machine answers as Mojang does, so nothing here asks the real one.
 */
public final class SkinRefresh implements FabricClientGameTest {
	private static volatile boolean slim;
	private static volatile boolean down;
	private static final AtomicInteger ASKED = new AtomicInteger();

	@Override
	public void runTest(ClientGameTestContext context) {
		HttpServer mojang = standIn();
		String at = "http://127.0.0.1:" + mojang.getAddress().getPort();
		SkinSource.askInstead(at + "/names/", at + "/profiles/");
		String name = context.computeOnClient(client -> client.getUser().getName());
		clearKept(name);
		try {
			Smoke.run(context, "offline-skins-justfatlard", session -> {
				session.waitTicks(40);
				check(kept(name).equals(List.of(name + ".png")), "joining kept " + kept(name));
				check(model(context) == PlayerModelType.WIDE, "joined in a " + model(context) + " skin");

				slim = true;
				session.command("/skin refresh");
				session.waitTicks(40);
				check(model(context) == PlayerModelType.SLIM, "after a refresh they still wear the " + model(context) + " one");
				check(kept(name).equals(List.of(name + ".slim.png")), "a refresh left these kept: " + kept(name));
			});

			Smoke.run(context, "offline-skins-justfatlard", session -> {
				slim = false;
				session.waitTicks(60);
				session.command("/skin refresh");
				session.waitTicks(40);
				check(model(context) == PlayerModelType.WIDE, "the wait from the world before was kept to in the next one");
				check(kept(name).equals(List.of(name + ".png")), "a refresh back to wide left these kept: " + kept(name));

				int asked = ASKED.get();
				session.command("/skin refresh");
				session.waitTicks(40);
				check(ASKED.get() == asked, "asked Mojang twice within a minute");

				// A minute on, and Mojang has gone quiet.
				down = true;
				session.waitTicks(1200);
				session.command("/skin refresh");
				session.waitTicks(40);
				check(ASKED.get() > asked, "a minute later it still would not ask");
				check(kept(name).equals(List.of(name + ".png")) && model(context) == PlayerModelType.WIDE,
					"with nothing from Mojang they wear a " + model(context) + " skin, and kept is " + kept(name));
			});
		} finally {
			SkinSource.askInstead("https://api.mojang.com/users/profiles/minecraft/", "https://sessionserver.mojang.com/session/minecraft/profile/");
			mojang.stop(0);
			clearKept(name);
			slim = down = false;
		}
		System.out.println("[offline-skins test] PASSED SkinRefresh");
	}

	private static HttpServer standIn() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/", exchange -> {
				String path = exchange.getRequestURI().getPath();
				byte[] answer;
				if (path.startsWith("/names/")) {
					ASKED.incrementAndGet();
					answer = "{\"id\":\"00000000000000000000000000000001\"}".getBytes(StandardCharsets.UTF_8);
				} else if (path.startsWith("/profiles/")) {
					String textures = "{\"textures\":{\"SKIN\":{\"url\":\"http://127.0.0.1:" + server.getAddress().getPort() + "/skin.png\""
						+ (slim ? ",\"metadata\":{\"model\":\"slim\"}" : "") + "}}}";
					answer = ("{\"properties\":[{\"name\":\"textures\",\"value\":\""
						+ Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8)) + "\"}]}").getBytes(StandardCharsets.UTF_8);
				} else {
					BufferedImage skin = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
					for (int x = 0; x < 64; x++) for (int y = 0; y < 64; y++) skin.setRGB(x, y, slim ? 0xFF3060C0 : 0xFFC06030);
					ByteArrayOutputStream png = new ByteArrayOutputStream();
					ImageIO.write(skin, "png", png);
					answer = png.toByteArray();
				}
				exchange.sendResponseHeaders(down ? 503 : 200, answer.length);
				exchange.getResponseBody().write(answer);
				exchange.close();
			});
			server.start();
			return server;
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private static PlayerModelType model(ClientGameTestContext context) {
		return context.computeOnClient(client -> client.player.getSkin().model());
	}

	private static List<String> kept(String name) {
		Path dir = SkinConfig.cacheDir();
		if (!Files.isDirectory(dir)) return List.of();
		try (Stream<Path> files = Files.list(dir)) {
			return files.map(file -> file.getFileName().toString()).filter(file -> file.startsWith(name + ".")).sorted().toList();
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private static void clearKept(String name) {
		for (String file : kept(name)) {
			try {
				Files.delete(SkinConfig.cacheDir().resolve(file));
			} catch (IOException e) {
				throw new AssertionError(e);
			}
		}
	}

	private static void check(boolean holds, String otherwise) {
		if (!holds) throw new AssertionError(otherwise);
	}
}
