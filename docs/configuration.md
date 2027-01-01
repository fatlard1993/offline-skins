# Configuration

`config/offline-skins.properties` is written with these defaults and its own explanation the first time it is missing. All but `skins_directory` are also on the Offline Skins page of the mod menu, for ops, as "Fetch skins from Mojang", "Keep fetched skins", "Players pick their skin", "Players bring their own skin" and "Search skins online".

| Key | Default | What it does |
|-----|---------|--------------|
| `mojang_fallback` | `true` | When no file matches, look the player up by name and use the skin they own. Set to `false` to use files only. |
| `skins_directory` | `offline-skins` | Where the PNGs live, relative to the config directory. Created if absent. |
| `skin_cache` | `forever` | How long a skin fetched from Mojang is remembered. See below. |
| `player_choice` | `true` | Let players pick their skin with `/skin`. Set to `false` and everyone wears what the folders say; picks already made are kept, unused, for if it is turned back on. |
| `online_search` | `true` | Let the picker find skins by a word in their name in MineSkin's public gallery. Needs `player_choice`. Set to `false` and it searches only the folders. |
| `player_uploads` | `true` | Let players wear any skin PNG by a link, with `/skin link`. Needs `player_choice`. Set to `false` and the server fetches no player's links; uploads already kept stay on disk, unused. |

`skin_cache` takes one of three values:

- **`forever`**: written to disk and not fetched again, across restarts too, until the player asks with `/skin refresh`. Costs a few KB per player, kept indefinitely. Also the only setting under which a player's head keeps their face after they leave: every cached skin is handed out at startup, owner present or not.
- **`session`**: kept in memory only while the player is connected, and dropped when they leave. Costs one fetch per join.
- **`off`**: fetched every time. For testing.

An unrecognised value logs a warning and behaves as `forever`.

Cached skins are written beside the skins folder, not inside it, in a folder named `<skins_directory>-cache`. A cached copy is not something anybody chose, and mixing the two would fill the admin's folder with faces nobody put there.
