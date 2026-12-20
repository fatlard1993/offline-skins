# Skin files

**A file wins, always.** Drop a 64x64 skin PNG into the skins folder named after the player, as in `Steve.png`, and that is what they wear. Names are matched without regard to case. For the three-pixel-arm model, name the file `Steve.slim.png` instead. Files are re-read on every join and never cached, so a skin you put in the folder takes effect the next time that player connects, whatever the cache setting says.

Uploads are kept by UUID in `<skins_directory>-uploads`, beside the skins folder and never in it: a file there named after somebody would dress that somebody. A player's upload shows in their picker only, and dresses only them. Deleting a player's file there removes their upload.

An admin who wants the folder to decide turns `player_choice` off.

The picker shows the skins folder and, under `skin_cache=forever`, the cache folder: everyone fetched so far, plus every account a player has looked up. A pick is kept only once a skin has been found for it, so a name with no skin anywhere changes nothing. Picks are stored by UUID in `config/offline-skins-choices.properties`.

A found skin's face is sent to the player searching and nobody else, and goes when the picker closes. A client whose Pandorical is too old to draw a face from a picture shows the name on a blank tile instead. A skin worn from a search is kept in `<skins_directory>-online` under its texture hash, so it survives restarts and dresses the player's head.

Each skin shown in the picker is handed to every client once, under a UUID of its own, so its face can be drawn on the tile. Like a skin kept for a player head, that is a few KB per skin sent to each player as they join, for the life of the server.

**A join never waits.** The file read and both Mojang round trips happen on one background thread. The player is in the world immediately and is dressed a moment later, when the answer comes back. If they have already left by then, nothing happens.

**The picture travels, not a link.** A client resolves a profile's skin through authlib, which checks the texture URL against a list of domains it fetches from Mojang, so a server cannot point that mechanism at its own file no matter how it phrases the answer. This hands the client the PNG itself through Pandorical, and it does so for the Mojang case too: one route, one set of failures.

**On the web map too.** With [Web Map](https://github.com/fatlard1993/web-map) on the server, each player on its page is shown by the face of the skin they wear here: the one they picked, or the one named after them, from the folder or the kept copy of their own.
