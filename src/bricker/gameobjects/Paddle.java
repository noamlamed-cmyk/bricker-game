package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

/**
 * Represents a player-controlled paddle that can move horizontally
 * within the game window using keyboard input.
 */
public class Paddle extends GameObject {

    private static final float MOVEMENT_SPEED = 300;

    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;

    /**
     * Constructs a new Paddle object.
     *
     * @param topLeftCorner     The position of the paddle (top-left corner).
     * @param dimensions        The size of the paddle.
     * @param renderable        The image or visual to render for the paddle.
     * @param inputListener     Listener used to detect left/right input.
     * @param windowDimensions  The dimensions of the game window.
     */
    public Paddle(Vector2 topLeftCorner,
                  Vector2 dimensions,
                  Renderable renderable,
                  UserInputListener inputListener,
                  Vector2 windowDimensions) {
        super(topLeftCorner, dimensions, renderable);
        this.inputListener = inputListener;
        this.windowDimensions = windowDimensions;
    }

    /**
     * Updates the paddle's position based on user input.
     * Ensures the paddle stays within the horizontal bounds of the screen.
     *
     * @param deltaTime Time elapsed since last update.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        Vector2 movementDir = Vector2.ZERO;

        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            movementDir = movementDir.add(Vector2.LEFT.mult(MOVEMENT_SPEED));
        }
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            movementDir = movementDir.add(Vector2.RIGHT.mult(MOVEMENT_SPEED));
        }

        setVelocity(movementDir);

        float x = getTopLeftCorner().x();
        float width = getDimensions().x();
        float y = getTopLeftCorner().y();

        if (x <= 0) {
            setTopLeftCorner(new Vector2(0, y));
        } else if (x + width >= windowDimensions.x()) {
            setTopLeftCorner(new Vector2(windowDimensions.x() - width, y));
        }
    }
}
