package bricker.gameobjects;

import bricker.brick_strategies.CollisionStrategy;
import bricker.brick_strategies.*;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.collisions.GameObjectCollection;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import danogl.util.Counter;

/**
 * A brick object that applies a collision strategy and decrements a shared brick counter.
 */
public class Brick extends GameObject {

    private final CollisionStrategy collisionStrategy;
    private final GameObjectCollection gameObj;
    private final Counter brickCounter;
    private boolean alreadyRemoved = false;

    /**
     * Constructs a new Brick instance.
     *
     * @param topLeftCorner     Position of the brick in window coordinates.
     * @param dimensions        Width and height in window coordinates.
     * @param renderable        Image or animation to render.
     * @param collisionStrategy Logic to apply on collision.
     * @param gameObj           Game object collection to enable removal.
     * @param brickCounter      Shared counter to track remaining bricks.
     */
    public Brick(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable,
                 CollisionStrategy collisionStrategy,
                 GameObjectCollection gameObj,
                 Counter brickCounter) {
        super(topLeftCorner, dimensions, renderable);
        this.collisionStrategy = collisionStrategy;
        this.gameObj = gameObj;
        this.brickCounter = brickCounter;
    }

    /**
     * Handles collision with another object by invoking the collision strategy.
     * Removes the brick and updates the brick counter if it hasn't already been removed.
     *
     * @param other     The other game object involved in the collision.
     * @param collision Collision details.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        collisionStrategy.onCollision(this, other);

        if (!alreadyRemoved) {
            gameObj.removeGameObject(this);
            brickCounter.decrement();
            alreadyRemoved = true;
        }
    }
}
