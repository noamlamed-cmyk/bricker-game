package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;


/**
 * Represents a falling heart object that restores a life if caught by the paddle.
 * It disappears either when collected or if it falls below the screen.
 */
public class FallingHearts extends GameObject {

    private static final String PADDLE_TAG = "paddle";
    private final GameObjectCollection gameObjects;
    private final Lives lifeDisplay;
    private final float windowHeight;
    private final int lifeCount;

    /**
     * Constructs a FallingHearts object.
     *
     * @param brickCenter   Position to spawn the heart (center of broken brick).
     * @param dimensions    Size of the heart (same as life icon).
     * @param renderable    Renderable image of the heart.
     * @param gameObjects   Collection to remove the heart from.
     * @param lifeDisplay   Object to update the life count.
     * @param windowHeight  Height of the screen, used for boundary removal.
     * @param lifeCount     Current number of lives in play.
     */
    public FallingHearts(Vector2 brickCenter, Vector2 dimensions,
                         Renderable renderable, GameObjectCollection gameObjects,
                         Lives lifeDisplay, float windowHeight, int lifeCount) {
        super(brickCenter, dimensions, renderable);
        this.gameObjects = gameObjects;
        this.lifeDisplay = lifeDisplay;
        this.windowHeight = windowHeight;
        this.lifeCount = lifeCount;
        setVelocity(new Vector2(0, 100));
    }

    /**
     * Only allow collision with the paddle.
     *
     * @param other The other game object.
     * @return true if the object is the paddle.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other.getTag().equals(PADDLE_TAG);
    }

    /**
     * Handles collision with paddle: adds life if possible and removes the heart.
     *
     * @param other     The object that caught the heart.
     * @param collision Collision information.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        if (other.getTag().equals(PADDLE_TAG) && lifeCount < 4) {
            lifeDisplay.addLives();
            lifeDisplay.updateLivesDisplay();
        }

        gameObjects.removeGameObject(this);
    }

    /**
     * Updates the object's position and removes it if it goes out of screen bounds.
     *
     * @param deltaTime Time elapsed since last update.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (getTopLeftCorner().y() > windowHeight) {
            gameObjects.removeGameObject(this);
        }
    }
}
