package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.Renderable;
import bricker.gameobjects.Ball;

/**
 * A collision strategy that activates turbo mode on the ball upon collision.
 * The ball's appearance changes, and it gains turbo behavior.
 */
public class TurboStrategy implements CollisionStrategy {

    private static final String BALL_TAG = "ball";
    private final Renderable turboImage;
    private final GameObjectCollection gameObjectCollection;

    /**
     * Constructs a TurboStrategy that applies a turbo effect to the ball.
     *
     * @param turboImage  Image to set on the ball during turbo mode.
     * @param gameObjects Game object collection to remove the collided brick.
     */
    public TurboStrategy(Renderable turboImage, GameObjectCollection gameObjects) {
        this.turboImage = turboImage;
        this.gameObjectCollection = gameObjects;
    }

    /**
     * Activates turbo mode on the ball if it's a regular ball, and removes the brick.
     *
     * @param object1 The brick being destroyed.
     * @param object2 The object that hit the brick (should be a ball).
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        if (object2.getTag().equals(BALL_TAG) && object2 instanceof Ball ball) {
            if (ball.isRegular()) {
                ball.activateTurbo(turboImage);
            }
        }
        gameObjectCollection.removeGameObject(object1, Layer.STATIC_OBJECTS);
    }
}
