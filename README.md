# BarrelBurst Battleground - Minecraft Gunpowder Warfare Plugin

BarrelBurst Battleground is a Minecraft plugin for Paper 1.21 that adds gunpowder-era warfare to your server: two soldier teams (cheri = friendly, dusman = enemy) that automatically spot and attack each other with rifles, a player-wielded rifle, a savaş topu (battle cannon) that explodes where it lands, and a soldier armor kit. Soldiers are spawned with the /asker command and fight on their own using line-of-sight targeting, while players can grab weapons and armor with the /silah command and join the battle themselves.

## Install

1. Build the plugin with Maven (`mvn package`) or download the prebuilt JAR (`plugin.jar`).
2. Copy the JAR into your server's `plugins` folder.
3. Restart the server. The plugin requires Paper (or a compatible fork) for Minecraft 1.21+ running Java 21.
4. Confirm in the console that you see "Soldiers plugin enabled".

## Use

1. Stand where you want soldiers to appear and run `/asker spawn cheri 5` to spawn 5 friendly soldiers, or `/asker spawn dusman 5` to spawn 5 enemy soldiers.
2. Give yourself weapons and gear:
   - `/silah tufek` - receive the Tüfek (rifle). Right-click to shoot the entity you are looking at (6 damage, 30 block range, 0.8s cooldown).
   - `/silah top` - receive the Savaş Topu (cannon). Right-click to launch an explosive ball that detonates where it hits (power 4, non-incendiary).
   - `/silah zirh` - receive the unbreakable soldier armor kit (helmet, chestplate, leggings, boots).
3. Watch the battle: enemy soldiers attack cheri soldiers and all players; cheri soldiers only attack enemy soldiers. Soldiers shoot automatically at targets between 5 and 22 blocks with line of sight.
4. Friendly fire between soldiers of the same team is automatically cancelled.
5. Remove soldiers by killing them; dead soldiers are cleaned up from the internal tracker automatically.

---

More Minecraft plugin projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/10ee3add-503c-45f7-a89b-d525086781ef?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=10ee3add-503c-45f7-a89b-d525086781ef
