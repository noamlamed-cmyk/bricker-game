package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.components.ScheduledTask;
import danogl.gui.ImageReader;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import bricker.gameobjects.Ball;

import java.util.Random;

/**
 * A collision strategy that spawns two puck balls when a brick is destroyed.
 * Each puck behaves like a smaller, faster ball that disappears when it exits the screen.
 */
public class PuckStrategy implements CollisionStrategy {

    private static final String PUCK_TAG = "puck";
    private static final String MOCK_IMAGE = "assets/mockBall.png";
    private final GameObjectCollection gameObjects;
    private final ImageReader imageReader;
    private final Sound sound;
    private final float ballSpeed;
    private final Vector2 puckSize;
    private final float screenHeight;
    private static final float FAFTOR_BALL_SIZE = 0.75f;
    private static final float WAIT_TIME = 0.1f;
    /**
     * Constructs a PuckStrategy which creates pucks on brick collision.
     *
     * @param gameObjects     The game object collection to add new pucks to.
     * @param imageReader     Used to read the puck image.
     * @param sound           Sound played upon puck creation.
     * @param ballSpeed       Speed at which the pucks are launched.
     * @param originalBallSize Size of the original ball to scale puck size.
     * @param screenHeight    Height of the screen (used to remove fallen pucks).
     */
    public PuckStrategy(GameObjectCollection gameObjects,
                        ImageReader imageReader,
                        Sound sound,
                        float ballSpeed,
                        Vector2 originalBallSize,
                        float screenHeight) {
        this.gameObjects = gameObjects;
        this.imageReader = imageReader;
        this.sound = sound;
        this.ballSpeed = ballSpeed;
        this.puckSize = originalBallSize.mult(FAFTOR_BALL_SIZE);
        this.screenHeight = screenHeight;
    }

    /**
     * Spawns two puck balls and removes the collided brick.
     *
     * @param object1 The brick being destroyed.
     * @param object2 The object that collided with the brick.
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        createPuck(object1.getCenter());
        createPuck(object1.getCenter());
        gameObjects.removeGameObject(object1, Layer.STATIC_OBJECTS);
    }

    /**
     * Creates a puck at the given position with random upward velocity.
     * A scheduled task ensures the puck is removed when falling below screen.
     *
     * @param centerPos The center position at which to spawn the puck.
     */
    private void createPuck(Vector2 centerPos) {
        Renderable puckImage = imageReader.readImage(MOCK_IMAGE, true);
        Ball puck = new Ball(centerPos, puckSize, puckImage, sound);

        Random random = new Random();
        double angle = random.nextDouble() * Math.PI;
        float velX = (float) (Math.cos(angle) * ballSpeed);
        float velY = (float) (-Math.abs(Math.sin(angle) * ballSpeed));
        puck.setVelocity(new Vector2(velX, velY));

        puck.setTag(PUCK_TAG);
        gameObjects.addGameObject(puck);

        new ScheduledTask(puck, WAIT_TIME, true, () -> {
            if (puck.getCenter().y() > screenHeight) {
                gameObjects.removeGameObject(puck);
            }
        });
    }
}
