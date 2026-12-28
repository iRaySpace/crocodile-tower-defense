# Spec: Crocodile Tower Defense

## Objective

A small, complete desktop tower defense game. In a hut by the swamp a baby is about to be born, and crocodiles
are coming up the trail. People defend the hut from towers until the baby is there. Someone who has never seen
the game should be able to launch it, understand it from the title screen, and play a full run to a win or a loss.

### Assumptions

- Crocodiles are the only enemies. People are the defenders, and every tower has a person in it.
- They protect a mother in the hut at the end of the trail. The baby is born when the last wave is beaten, and
  that wins the game.
- The game stays gentle. If the crocs break in, the family flees. No person is ever shown getting hurt.
- 2D top-down view; all art is drawn in code, so there are no image assets.
- One hand-made map and a fixed list of waves. Desktop, single player, mouse plus keyboard shortcuts.

### Out of scope

Sound, save games, a map editor, multiple maps, endless mode, installers.

## Rules

- **Lives are hearts.** The hut has 10. A croc that reaches it costs some. No hearts left is a loss; beating the
  last wave is a win.
- **Money is coins.** Earned by beating crocs and clearing waves, spent on towers and upgrades. Selling a tower
  refunds 70% of what was spent on it.
- **Towers** can be built on grass or water, one per tile, and have three levels. They attack the croc closest to
  the hut. In water they stand on stilts with a clear view: 20% more range.
- **Swimmers** take the river instead of the trail, a shortcut that runs right up to the hut. Spears and fire
  cannot reach them.
- **Waves** start when the player says so. Building is allowed at any time.

| Tower   | Attack                                         | Hits swimmers |
|---------|------------------------------------------------|---------------|
| Spear   | Stabs one croc next to it                      | no            |
| Archer  | Fast arrows, weak against armour               | yes           |
| Net     | Nets that hurt a little and slow a whole group | yes           |
| Harpoon | Slow, very long range, ignores armour          | yes           |
| Fire    | Burns every croc around it                     | no            |

| Croc     | Trait                                         |
|----------|-----------------------------------------------|
| Snapper  | None; the baseline                            |
| Dasher   | Small and fast, comes in packs                |
| Ironback | Armour takes a fixed amount off every hit     |
| Gharial  | Swims down the river, past the whole trail    |
| Saltie   | Boss: huge, slow, costs 5 hearts              |

## Tech stack

Java 25, LWJGL 3.4.3 (GLFW, OpenGL 3.3 core, NanoVG), JUnit 6, Maven through the wrapper.

## Commands

```
Run:   ./mvnw compile exec:exec
Test:  ./mvnw test
```

Maven passes the JVM flags the game needs, including `-XstartOnFirstThread` on macOS. LWJGL also has a macOS
build that works without that flag (`glfw_async`), but it handles window events on one thread while the game
draws on another, and repeated test runs with it crashed now and then inside the graphics driver.

## Project structure

```
src/main/java/crocodile/Main.java   entry point
src/main/java/crocodile/sim/        game rules; plain Java, no LWJGL imports
src/main/java/crocodile/engine/     window, input, drawing
src/main/resources/                 fonts (SIL Open Font License)
src/test/java/crocodile/sim/        rule and balance tests
src/test/java/crocodile/engine/     tests for the parts of the UI that need no window
```

The UI reads the simulation and calls its commands (`build`, `upgrade`, `sell`, `startWave`, `update`). The
simulation never calls the UI; it reports what happened as events that the UI turns into effects.

## Code style

Records for values, enums for the tower and croc tables, sealed interfaces with pattern matching for events.
Positions are in tiles, times in seconds. Comments explain why, not what.

```java
/// Moves up to `step` towards the target without overshooting it.
public Vec2 towards(Vec2 target, double step) {
    double distance = distanceTo(target);
    return distance <= step ? target : lerp(target, step / distance);
}
```

## Testing

- Every rule above has a JUnit test that runs the simulation headlessly on small maps.
- Balance is tested on the real map: doing nothing loses, and a sensible scripted defence wins.
- Drawing and input are checked by running the game and looking at captured frames.

## Boundaries

- Always: run `./mvnw test` before handing over; keep `sim` free of LWJGL.
- Ask first: new dependencies, new gameplay systems.
- Never: art, fonts or sounds without a licence that allows redistribution.

## Success criteria

1. `./mvnw compile exec:exec` opens the game on macOS and prints no warnings or errors.
2. A run can be played from the title screen to both the win and the loss screen, then restarted.
3. All five towers can be built, upgraded and sold with the mouse; all five crocs appear.
4. Doing nothing loses the game; a sensible defence wins it.
5. A late, crowded wave renders within a 60 fps frame budget (16.6 ms).
6. The window can be resized and stays sharp on high-density displays.
7. The screen never flashes more than three times a second.
