package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents an extra paddle that disappears after being hit a fixed number of times
 * by either a regular ball or puck.
 */
public class ExtraPaddle extends Paddle {

    private static final String EXTRA_PADDLE_TAG = "extra_paddle";
    private static final String PUCK_TAG = "puck";
    private static final String BALL_TAG = "ball";
    private static final int MAX_HITS = 4;

    private final GameObjectCollection gameObjects;
    private int hitCount = 0;

    /**
     * Constructs a new ExtraPaddle instance.
     *
     * @param topLeftCorner     Position of the object.
     * @param dimensions        Size of the paddle.
     * @param renderable        Visual representation.
     * @param inputListener     Input source.
     * @param windowDimensions  Dimensions of the game window.
     * @param gameObjects       Reference to game object collection (for removal).
     */
    public ExtraPaddle(Vector2 topLeftCorner,
                       Vector2 dimensions,
                       Renderable renderable,
                       UserInputListener inputListener,
                       Vector2 windowDimensions,
                       GameObjectCollection gameObjects) {
        super(topLeftCorner, dimensions, renderable, inputListener, windowDimensions);
        this.setTag(EXTRA_PADDLE_TAG);
        this.gameObjects = gameObjects;
    }

    /**
     * Handles collisions with balls or pucks and removes the paddle after MAX_HITS.
     *
     * @param other     The other object involved in the collision.
     * @param collision Collision details.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        String tag = other.getTag();
        if (BALL_TAG.equals(tag) || PUCK_TAG.equals(tag)) {
            hitCount++;
            if (hitCount >= MAX_HITS) {
                gameObjects.removeGameObject(this);
            }
        }
    }
}
