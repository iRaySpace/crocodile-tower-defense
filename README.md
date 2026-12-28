# Crocodile Tower Defense

A baby is about to be born in a hut by the swamp, and the crocodiles are coming. Put people in towers along the
trail and the river, and hold the crocs off for 15 waves. Then the baby is born and you win.

Written in Java 25 with LWJGL 3 (GLFW, OpenGL and NanoVG). All art is drawn in code.

## Run

You need JDK 25 and a graphics driver with OpenGL 3.3. Maven is included.

```
./mvnw compile exec:exec    # play
./mvnw clean test           # run the tests
```

On Windows, type `mvnw.cmd` instead of `./mvnw`. To start `crocodile.Main` from an IDE on macOS, add
`-XstartOnFirstThread` to its VM options.

So far the game has only been run on macOS with Apple silicon. The build is also set up for Windows, Linux and
Intel Macs, but nobody has tried it there yet.

## Play

| To                       | Do this                                       |
|--------------------------|-----------------------------------------------|
| Start a game             | Click Play, or press Enter                    |
| Pick a tower             | Click its card, or press 1 to 5               |
| Build it                 | Click a free patch of grass or water          |
| Upgrade or sell a tower  | Click it, then use the buttons, or U and S    |
| Start the next wave      | Click the green button, or press Space        |
| Change the speed         | F, for 1x, 2x and 3x                          |
| Pause                    | P; you can still build                        |
| Cancel                   | Esc, or right click                           |

Good to know:

- Towers in water stand on stilts and reach 20% further.
- Gharials swim down the river and skip the whole trail. Archers, nets and harpoons can hit them; spears and fire
  cannot.
- Armour takes a fixed amount off every hit, so a few hard hits beat many small ones. Harpoons ignore it.
- Selling a tower pays back 70% of what you spent on it, upgrades included.

## Change

The code is in `src/main/java/crocodile`:

| Folder        | What it holds                                                                       |
|---------------|-------------------------------------------------------------------------------------|
| `engine`      | The window, mouse, keyboard, drawing and timed effects. Nothing about this game.    |
| `game`        | The rules (`Game`), the screen (`GameScene`) and the game's effects (`GameEffects`) |
| `game/sprite` | The towers, crocs, swamp, hut and projectiles                                       |
| `game/ui`     | The map, the status bar, the shop, and the title and end screens                    |
| `game/utils`  | The waves, routes and tiles, and what the player is doing (`Session`)               |

In `game`, only `GameScene`, `GameEffects`, `ui` and the classes ending in `Art` draw anything. The rest is rules
and knows nothing about graphics.

To tune the game, start with the tables in `TowerType`, `CrocType` and `Wave`. The map is the grid of text in
`Swamp`. [SPEC.md](SPEC.md) lists the rules and decisions.

The engine can run other games too: write a `Scene` and start it the way `Main` does.

The tests are in `src/test/java` and run without opening a window.

## Fonts

Lilita One and Varela Round, both under the SIL Open Font License. The licences are next to the fonts in
`src/main/resources/fonts`.
