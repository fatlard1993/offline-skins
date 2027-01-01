# Offline Skins

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/offline-skins"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

Wear the skin you want: one you pick with `/skin`, a PNG on the server named after you, or the skin your name really owns, fetched from Mojang.

![The skin picker /skin opens: a search box over a grid of skins shown as faces, each named, with a My own button at the top](screenshots/skin-picker.jpg)

## What this mod does

An offline server mints its own UUIDs, so nobody's profile carries textures and everybody is Steve. When a player joins, this looks for a skin for their name and dresses them in it.

**By default, the real one.** With no file on the server for their name, the player is looked up by name at Mojang and the skin that account actually owns is fetched and used, slim or wide as the account says. A name with no account keeps the default skin.

**Players can pick their own.** `/skin` opens a picker: every skin the server's folders hold, as faces, searched by typing part of a name and worn with a click. A link to any skin PNG works too. "My own" goes back to the skin their name owns, whenever they like.

**A skin changed at Mojang is a command away.** `/skin refresh`, or **Refresh skin** on the action menu, fetches it again.

**A pick wins over a file named after the player.** It is the player's own decision about their own face.

## Learn more

- [Picking a skin](docs/picking.md): the picker, the `/skin` commands, searching MineSkin's gallery, and wearing a skin from a link.
- [Skin files](docs/skin-files.md): skins dropped in the folder by name, uploads, the picker's folders, and how a skin reaches a client.
- [Configuration](docs/configuration.md): `config/offline-skins.properties`, each key and its default, and the skin cache.
- [How a skin is found](docs/finding.md): the order the folder, the cache and Mojang are tried in, and what the log records.

## For server owners

### Pandorical

Offline Skins delivers the skin as an image through Pandorical's skin API, which is the only route that reaches a client's renderer with a server-supplied picture. [Pandorical](https://github.com/fatlard1993/pandorical) is required on the server, beside [Fabric API](https://modrinth.com/mod/fabric-api): the server will not load this mod without them.

Players need Pandorical on their own game as well: a server running it turns away a Java game without it. It is how the skins reach them.

### Skin files

**A file wins, always.** Drop a 64x64 skin PNG into the skins folder named after the player, as in `Steve.png`, and that is what they wear. The settings are in `config/offline-skins.properties`, written with its defaults and its own explanation the first time it is missing, and all but `skins_directory` are on the Offline Skins page of the mod menu, for ops.

### Mods that do the same job

SkinRestorer sets skins on the server too, with its own `/skin`. It is listed as a conflict in this mod's manifest, so the loader says so at startup.

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
