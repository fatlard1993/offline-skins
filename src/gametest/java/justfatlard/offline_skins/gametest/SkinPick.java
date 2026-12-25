package justfatlard.offline_skins.gametest;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import justfatlard.offline_skins.SkinChoices;
import justfatlard.offline_skins.SkinConfig;
import justfatlard.offline_skins.SkinSource;
import justfatlard.offline_skins.SkinUploads;
import justfatlard.pandorical.api.PandoricalApi;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * A player opens the picker, wears a skin from the folder by name, wears their own upload, and
 * goes back to their own skin with the upload still kept.
 *
 * <p>A file rather than an account, so the test never waits on Mojang.
 */
public final class SkinPick implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "offline-skins-justfatlard", session -> {
			try {
				Path file = SkinConfig.skinsDir().resolve("Tester.png");
				Files.createDirectories(file.getParent());
				ImageIO.write(new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB), "png", file.toFile());
			} catch (java.io.IOException e) {
				throw new AssertionError("could not write the test skin", e);
			}

			session.command("/skin");
			session.waitTicks(20);
			AtomicReference<String> screen = new AtomicReference<>();
			session.onServer(server -> screen.set(PandoricalApi.getOpenScreenId(session.player().getUUID())));
			if (screen.get() == null) throw new AssertionError("/skin opened no screen");
			if (session.full()) context.takeScreenshot("skin-picker");
			context.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE);
			session.waitTicks(5);

			session.command("/skin wear Tester");
			session.waitTicks(20);
			String worn = choice(session);
			if (!"Tester".equals(worn)) throw new AssertionError("wearing Tester left the choice at " + worn);

			// A second name for the file as it was keeps what it held: writing into it instead would
			// empty it first, and a full disk then leaves nobody's choice in it.
			session.onServer(server -> {
				Path choices = FabricLoader.getInstance().getConfigDir().resolve("offline-skins-choices.properties");
				Path before = choices.resolveSibling("offline-skins-choices.before");
				java.util.UUID someone = new java.util.UUID(1, 2);
				try {
					Files.deleteIfExists(before);
					Files.createLink(before, choices);
					String held = Files.readString(before);
					SkinChoices.set(someone, "J\u00f8rgen \u6f22");
					if (Files.readString(choices).equals(held)) throw new AssertionError("nothing was saved, so nothing here is tested");
					if (!Files.readString(before).equals(held)) throw new AssertionError("the choices were saved by writing into the only copy of them");
					Files.delete(before);
				} catch (java.io.IOException e) {
					throw new AssertionError(e);
				}
				SkinChoices.load();
				String read = SkinChoices.of(someone);
				if (!"J\u00f8rgen \u6f22".equals(read)) throw new AssertionError("a name with other letters was read back as " + read);
				SkinChoices.set(someone, null);
			});

			session.command("/skin wear no_such_file_here");
			session.waitTicks(20);
			worn = choice(session);
			if (!"Tester".equals(worn)) throw new AssertionError("a name with no skin replaced the choice with " + worn);

			session.command("/skin reset");
			session.waitTicks(20);
			worn = choice(session);
			if (worn != null) throw new AssertionError("reset left the choice at " + worn);

			// An upload is kept by hand: a link the test could serve would be on this machine, and
			// the server rightly refuses to fetch from its own network.
			session.onServer(server -> {
				try {
					java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
					ImageIO.write(new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB), "png", png);
					SkinUploads.keep(session.player().getUUID(), new SkinSource.Skin(png.toByteArray(), false));
				} catch (java.io.IOException e) {
					throw new AssertionError("could not keep the test upload", e);
				}
			});
			session.command("/skin upload");
			session.waitTicks(20);
			worn = choice(session);
			if (!SkinUploads.CHOICE.equals(worn)) throw new AssertionError("/skin upload left the choice at " + worn);

			session.command("/skin link http://127.0.0.1/skin.png");
			session.waitTicks(40);
			worn = choice(session);
			if (!SkinUploads.CHOICE.equals(worn)) throw new AssertionError("a refused link replaced the choice with " + worn);

			session.command("/skin reset");
			session.waitTicks(20);
			worn = choice(session);
			if (worn != null) throw new AssertionError("reset after an upload left the choice at " + worn);
			AtomicReference<SkinSource.Skin> kept = new AtomicReference<>();
			session.onServer(server -> kept.set(SkinUploads.of(session.player().getUUID())));
			if (kept.get() == null) throw new AssertionError("reset threw the upload away");
		});
	}

	/** The player's pick, read on the server thread, which is the only one that may ask for the player. */
	private static String choice(Smoke.Session session) {
		AtomicReference<String> chosen = new AtomicReference<>();
		session.onServer(server -> chosen.set(SkinChoices.of(session.player().getUUID())));
		return chosen.get();
	}
}
