package bricker.brick_strategies;

import danogl.GameObject;

/**
 * A collision strategy that combines two strategies.
 * When a collision occurs, both strategies are applied sequentially.
 */
public class DoubleStrategy implements CollisionStrategy {

    /** The first collision strategy to apply. */
    private final CollisionStrategy baseStrategy;

    /** The second collision strategy to apply. */
    private final CollisionStrategy secondaryStrategy;

    /**
     * Constructs a DoubleStrategy with the given base and secondary strategies.
     *
     * @param baseStrategy      The first strategy to apply on collision.
     * @param secondaryStrategy The second strategy to apply on collision.
     */
    public DoubleStrategy(CollisionStrategy baseStrategy,
                          CollisionStrategy secondaryStrategy) {
        this.baseStrategy = baseStrategy;
        this.secondaryStrategy = secondaryStrategy;
    }

    /**
     * Applies both base and secondary strategies upon collision.
     *
     * @param object1 The first object involved in the collision.
     * @param object2 The second object involved in the collision.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        baseStrategy.onCollision(object1, object2);
        secondaryStrategy.onCollision(object1, object2);
    }
}
