package bricker.brick_strategies;

import danogl.GameObject;

/**
 * Represents a strategy for handling collisions between game objects.
 * Implementations define how to respond when two objects collide.
 */
public interface CollisionStrategy {

    /**
     * Defines the behavior that should occur when two game objects collide.
     *
     * @param object1 The first object involved in the collision.
     * @param object2 The second object involved in the collision.
     */
    void onCollision(GameObject object1, GameObject object2);
}
