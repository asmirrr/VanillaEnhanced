# VanillaEnhanced

Fabric mod for Minecraft Java 26.3. Install Fabric Loader 0.19.5 or newer and Fabric API 0.160.5+26.3 (or a compatible 26.3 release) on both the client and server.

## Build and run

Use a JDK 25 or newer. On Windows, run `./gradlew.bat build` and find the mod in `build/libs/vanilla-enhanced-1.0.0.jar`. On macOS/Linux use `./gradlew build`. Run `./gradlew.bat runClient` to launch a development client.

## Features and crafting

* **Building Wand:** Craft two sticks diagonally with an amethyst shard in the upper-right slot (`  A` / ` S ` / `S  `). Right-click in the air or sneak-right-click to open the menu; choose a hut, shack or tower and oak, spruce or birch. Hover over the book to see the exact material cost. Close it, stand outside the footprint, and right-click the top of a flat site. The building starts just beyond the clicked block in the direction you face; the entrance faces toward you. Towers include a ladder, an upper floor and roof access. In survival, all blocks must be in your inventory; creative players build without materials. The wand checks the full volume for air, entities, a solid level foundation, world bounds and normal build permissions first. The action bar reports the first missing material. Selections last for the server session. The models use vanilla item textures.

* **Trash Bag:** Arrange five string around a leather in the center (pattern `S S` / `SLS` / ` S `). Hold the bag in either hand, then shift-click a stack in your own inventory. The entire stack is permanently deleted. The bag itself, crafting outputs, and container inventories are protected. Move the bag out of your hands to restore normal shift-click behavior.
* **Scout's Compass:** Place copper ingots above, left and right of a compass, and redstone below it. Use the result to locate the nearest living hostile-class mob within a 32-block sphere, measured in three dimensions. The horizontal compass direction and rounded distance appear in the action bar. Targets at least three blocks higher or lower are also marked above or below you. If directly above or below, the direction says nearby. Only currently loaded mobs are scanned.
* **Enhanced Copper Tools:** Combine any vanilla copper sword, pickaxe, axe, shovel or hoe with a copper ingot in a crafting grid. The new tool has 192 durability, copper harvest level, and 5.0 base mining speed. Its final mining speed is multiplied by 1.5 when the player's eyes are in water; vanilla's underwater penalty still applies. Crafting consumes the original tool and does not preserve its enchantments, name, damage, or other components. Normal vanilla copper tool recipes remain available.

The tools use vanilla item component helpers for durability, tool rules, attributes, and block transformers; tooltips use the lore component. Player and menu mixins implement behavior that depends on the player or inventory action. The mod does not use removed fuel, composting, or strippable-block registries. The JSON recipes use 26.3's namespaced item IDs; no vanilla Java lookup is needed for them. Both sides must have the mod installed.
