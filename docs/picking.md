# Picking a skin

**Players can pick their own.** `/skin` opens a picker: every skin the server's folders hold, as faces, searched by typing part of a name and worn with a click. Type an account's name and, with Mojang lookups on, a button wears the skin that account owns. Paste a link to any skin PNG and a button wears that: it is kept as the player's upload, and stays in the picker as their own "Upload" tile after they try on others. Type a word of three letters or more, and skins whose name holds it are found online too, after the server's own. "My own" goes back to the skin their name owns, whenever they like. The pick is kept across joins, and a player head wears it too, wherever its skin is kept on disk.

| Command | What it does |
|---------|--------------|
| `/skin` | Open the picker. Also on the server's action menu, as "Skin". |
| `/skin wear <name>` | Wear the skin of that name: a file in the folders, or that account's. |
| `/skin link <url>` | Wear the skin PNG at that link. It is kept as your upload, replacing any earlier one. |
| `/skin upload` | Wear your upload again. |
| `/skin refresh` | Fetch your skin from Mojang again, after changing it at minecraft.net or in the launcher. Also on the server's action menu, as "Refresh skin". Once a minute at most. |
| `/skin reset` | Go back to your own skin. Your upload is kept. |

## Searching online

A word typed in the picker is looked up in [MineSkin](https://mineskin.org)'s public gallery once typing pauses, and what it finds is shown after the server's own skins. Only skins somebody named are shown, and only those whose name holds the word: most of the gallery is unnamed, made by plugins. A search usually finds a handful, not hundreds.

A skin is shown once however many times it was uploaded, and not at all when the server already has it: skins are compared by how they look, not by their file. Searches are remembered for ten minutes and their skins for longer, so typing the same word again asks nobody.

## Bringing your own skin

A link to any 64x64 skin PNG works: a skin site's download link, a Discord attachment, an image host. Old 64x32 skins work too, converted the way the game converts them. Slim or wide is read off the picture.

The server fetches the link, so it will only fetch from the public internet: a link into the server's own machine or network is refused, and so is every redirect that leads there. The picture is redrawn before it is kept, so what is stored is a plain PNG and nothing else the file carried. Files over 256 KB are refused.
