# How a skin is found

The name looked up is the one the player picked, or their own when they have not picked one. In this order, stopping at the first answer:

1. **The skins folder.** `<name>.png` or `<name>.slim.png`, matched without regard to case. Read every join.
2. **This session's memory**, when `skin_cache` is `session` and the player was fetched earlier in this session.
3. **The cache folder**, when `skin_cache` is `forever`.
4. **Mojang**, when `mojang_fallback` is on: the name is resolved to a profile, the profile's textures are read, and the skin is downloaded. The result is then cached according to `skin_cache`.

`/skin refresh` goes straight to Mojang and replaces what was cached, once there is a skin to replace it with. A file in the skins folder still wins.

A player wearing their upload skips all of this: their upload is read from its folder, and if it has gone, they wear the default skin. A skin worn from an online search skips it too: it is read from `<skins_directory>-online`, or fetched from MineSkin again if it has gone.

Every skin, wherever it came from, is readied the way the game readies one it downloads itself: an old 64x32 skin gets the arm and leg the 64x64 layout needs, mirrored from the ones it has. A file that is neither size is skipped, with a warning in the log.

A file is deliberately ahead of every cache: a cached face is what somebody once had, and a file an admin put there is what they should have now.

The log records each dressing and where the skin came from: `file`, `cache`, `mojang`, `upload` or `online`.
