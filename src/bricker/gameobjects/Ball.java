package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A ball object used in the game. Supports turbo mode and responds to collisions with velocity flips.
 */
public class Ball extends GameObject {

    private static final float VELOCITY_FACTOR = 1.4f;
    private static final int COLLISION_NUMBER = 7;
    private static final String BALL_TAG = "ball";
    private static final String PADDLE_TAG = "paddle";
    private static final String EXTRA_PADDLE_TAG = "extra_paddle";
    private static final String BRICK_TAG = "brick";
    private static final String PUCK_TAG = "puck";

    private int collisionCounter;
    private final Sound collisionSound;
    private boolean isTurbo = false;
    private int turboHitCounter = 0;
    private Vector2 originalVelocity;
    private boolean originalVelocitySaved = false;
    private final Renderable originalRenderable;

    /**
     * Constructs a new Ball instance.
     *
     * @param topLeftCorner   Position of the object, in window coordinates (pixels).
     * @param dimensions      Width and height in window coordinates.
     * @param renderable      The renderable representing the object.
     * @param collisionSound  Sound to play upon collision.
     */
    public Ball(Vector2 topLeftCorner, Vector2 dimensions,
                Renderable renderable, Sound collisionSound) {
        super(topLeftCorner, dimensions, renderable);
        this.collisionSound = collisionSound;
        setTag(BALL_TAG);
        this.originalRenderable = renderable;
        this.collisionCounter = 0;
    }

    /**
     * Handles collision logic: flips velocity, plays sound, and manages turbo logic.
     *
     * @param other     The other game object involved in the collision.
     * @param collision Collision details.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        Vector2 newVal = getVelocity().flipped(collision.getNormal());
        setVelocity(newVal);

        if (collisionSound != null) {
            collisionSound.play();
        }

        if (isTurbo && (other.getTag().equals(PADDLE_TAG)
                || other.getTag().equals(EXTRA_PADDLE_TAG)
                || other.getTag().equals(BRICK_TAG))) {
            turboHitCounter++;
            collisionCounter++;
            if (turboHitCounter >= COLLISION_NUMBER) {
                setVelocity(getVelocity().mult(1 / VELOCITY_FACTOR));
                renderer().setRenderable(originalRenderable);
                isTurbo = false;
            }
        }
    }

    /**
     * Activates turbo mode: changes appearance and increases velocity.
     *
     * @param turboImage The image to use while in turbo mode.
     */
    public void activateTurbo(Renderable turboImage) {
        if (isTurbo || getTag().equals(PUCK_TAG)) {
            return;
        }

        isTurbo = true;
        turboHitCounter = 0;

        if (!originalVelocitySaved) {
            originalVelocity = getVelocity();
            originalVelocitySaved = true;
        }

        setVelocity(originalVelocity.mult(VELOCITY_FACTOR));
        renderer().setRenderable(turboImage);
    }

    /**
     * Checks whether the ball is in regular (non-turbo) mode.
     *
     * @return true if not in turbo mode, false otherwise.
     */
    public boolean isRegular() {
        return !isTurbo;
    }

    /**
     * @return collisionCounter
     */
    public int getCollisionCounter() {
        return collisionCounter;
    }


}
