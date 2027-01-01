# Hydraulic Test Mod
In this module contains the mod used the test Hydraulic's conversions. It is not designed for actual use on servers, since it contains some silly items.

## Building
Building the test mod is rather straight forward:
1. Complete project setup, see the main README for more details.
2. Run `./gradlew test:build` to compile a jar file.

## The puppet: a character the server moves live
The puppet is a GeckoLib entity with no animations. The server works out the angle of its orange arm and of its jaw every tick, and Hydraulic sends both to Bedrock players.

1. Put Hydraulic, Geyser, Fabric API, [GeckoLib](https://modrinth.com/mod/geckolib) 5.6 or newer for 26.4.1, and the test mod in the `mods` folder of a Minecraft 26.4.1 Fabric server. Java players need GeckoLib and the test mod too. Bedrock players only need to accept the resource pack.
2. Place a puppet where you are standing: `/summon hydraulic_test_mod:puppet`. Its arm swings 45 degrees each way and its jaw opens up to 25 degrees.
3. Change how far each part moves, in degrees, while everyone stays connected:

   ```
   /data merge entity @e[type=hydraulic_test_mod:puppet,limit=1,sort=nearest] {ArmSwing:90f}
   /data merge entity @e[type=hydraulic_test_mod:puppet,limit=1,sort=nearest] {JawOpen:0f}
   ```

   The first makes the arm swing twice as far and leaves the jaw alone. The second closes the jaw and leaves the arm moving.
