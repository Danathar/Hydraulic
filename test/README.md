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

### What smooth movement looks like
Watch from a few blocks away on a Bedrock device, first with the default settings and then with `ArmSwing` at 90.

- The arm glides from one end of its swing to the other, slows down at each end and turns back. One swing forward and back takes about three seconds. You should not see it tick from one angle to the next like the second hand of a clock.
- With `ArmSwing` at 90 the arm swings until it is level, both in front of the puppet and behind it.
- The jaw opens downward at the front, and opens and closes about three times in two seconds, at its own speed. It turns around quickly when it closes, which is how it is meant to move.
- On a bad connection a part may pause or slow down for a moment. It should then carry on from where it stopped, without jumping or spinning all the way around.
- When you join or walk up to the puppet, its parts may start in their resting position. They should turn to the right angle almost at once and then move as above.

Bedrock players see each angle about a tenth of a second after the server works it out. Changing `ArmSwing` or `JawOpen` in the middle of a swing moves the part quickly to its new place, because the server's own angle jumps.

If it looks wrong, say which part it was, what it did, and which device you used. A screen recording helps most.
