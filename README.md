# Bricker — Brick Breaker Game in Java

A brick-breaker arcade game written in Java, with special bricks that trigger power-ups. The design focuses on clean object-oriented structure and the **Strategy design pattern**.

## Gameplay

Move the paddle with the ← / → arrow keys, keep the ball in play, and break all the bricks. You start with a limited number of lives, shown as hearts and a number.

Each brick is randomly assigned a collision behavior:

| Brick | What happens when it breaks |
|---|---|
| Basic | The brick disappears |
| Puck | Two extra balls are released |
| Extra paddle | A second paddle appears in the middle of the screen and disappears after a few hits |
| Turbo | The main ball turns red and speeds up for a few hits |
| Heart | A heart falls; catch it with the paddle for an extra life |
| Double | Combines two of the behaviors above (up to 3 at once) |

## Design

```
bricker/
├── main/             BrickerGameManager – game loop, setup, win/lose logic
├── gameobjects/      Ball, Paddle, ExtraPaddle, Brick, Lives, FallingHearts
└── brick_strategies/ CollisionStrategy (interface) + 6 implementations
```

- **Strategy pattern** – a `Brick` holds a `CollisionStrategy` and delegates its on-collision behavior to it, so new brick types can be added without changing `Brick` or the game manager.
- **Decorator-style composition** – `DoubleStrategy` wraps other strategies to combine their effects.
- **Encapsulation** – each game object manages its own state (for example, the turbo hit counter and the extra paddle's hit limit).

The reasoning behind the design choices, including the trade-offs considered, is in [DESIGN.md](DESIGN.md).

## Running

The game is built on the **DanoGameLab** engine by Dan Nirel. Under the engine's license its code can't be redistributed, so it is not included in this repository.

1. Get `DanoGameLab.jar` (provided in the Hebrew University OOP course).
2. Compile and run from the project root (so that `assets/` is found):

```bash
javac -cp DanoGameLab.jar -d out $(find src -name "*.java")
java  -cp "out:DanoGameLab.jar" bricker.main.BrickerGameManager    # use ; instead of : on Windows
```

## Credits

This work was made using the DanoGameLab library by Dan Nirel. Asset credits are listed in [assets/Attribution.txt](assets/Attribution.txt).

Built for the Object-Oriented Programming course at the Hebrew University of Jerusalem.
