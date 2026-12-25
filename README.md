# Orelode

Twice the ore, in much bigger veins. Fabric, Minecraft 26.3 and 26.4.

- `amount`: total ore compared to vanilla (2 = twice). `veinSize`: how big each vein is. When veins grow, the number of veins drops so the total stays right.
- Works on every ore feature that is loaded: vanilla, 26.4 ice cave ores, other mods, data packs.
- Copper keeps its vanilla amount, just in bigger veins.
- Diamonds and Ancient Debris show a little more in caves (`hideFromCaves`).
- Settings: `config/orelode.json`, per ore if you like. Reload the world after a change. Only new chunks are affected.
- Nothing runs while you play: numbers are adjusted once, when the world opens.
