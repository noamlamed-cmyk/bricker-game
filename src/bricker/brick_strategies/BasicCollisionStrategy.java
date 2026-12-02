package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;

/**
 * A basic collision strategy that removes a game object upon collision.
 * This is the simplest strategy and acts as the default behavior for bricks.
 */
public class BasicCollisionStrategy implements CollisionStrategy {

    /** The collection from which game objects can be removed. */
    private final GameObjectCollection gameObjectCollection;

    /**
     * Constructs a basic collision strategy with the specified game object collection.
     *
     * @param gameObjectCollection The collection to manage game objects.
     */
    public BasicCollisionStrategy(GameObjectCollection gameObjectCollection) {
        this.gameObjectCollection = gameObjectCollection;
    }

    /**
     * Handles the collision by removing the first object from the static layer.
     *
     * @param object1 The object to be removed (typically a brick).
     * @param object2 The object that collided with object1 (e.g., the ball).
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        gameObjectCollection.removeGameObject(object1, Layer.STATIC_OBJECTS);
    }
}
