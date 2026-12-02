package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.WindowController;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import bricker.gameobjects.FallingHearts;
import bricker.gameobjects.Lives;

/**
 * A collision strategy that spawns a falling heart when a brick is destroyed.
 * The heart can be collected by the paddle to increase the player's lives.
 */
public class HeartStrategy implements CollisionStrategy {

    private final GameObjectCollection gameObjects;
    private final Renderable heartImage;
    private final WindowController windowController;
    private final int maxLives;
    private final Lives lifeDisplay;
    private final int lifeCount;
    private static final int LIFE_DIMENSION = 30;


    /**
     * Constructs a HeartStrategy that generates a falling heart upon brick collision.
     *
     * @param gameObjects       Collection of game objects in the game.
     * @param heartImage        Renderable image to display the heart.
     * @param windowController  Used to obtain window dimensions.
     * @param maxLives          The maximum number of lives allowed.
     * @param lifeDisplay       Reference to the graphical/numerical life display object.
     * @param lifeCount         The current number of lives to initialize the heart logic.
     */
    public HeartStrategy(GameObjectCollection gameObjects, Renderable heartImage,
                         WindowController windowController, int maxLives,
                         Lives lifeDisplay, int lifeCount) {
        this.gameObjects = gameObjects;
        this.heartImage = heartImage;
        this.windowController = windowController;
        this.maxLives = maxLives;
        this.lifeDisplay = lifeDisplay;
        this.lifeCount = lifeCount;
    }

    /**
     * Spawns a falling heart at the brick's center and removes the brick.
     *
     * @param object1 The brick being destroyed.
     * @param object2 The object that hit the brick (e.g., ball).
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        Vector2 heartPosition = object1.getCenter();
        FallingHearts heart = new FallingHearts(
                heartPosition,
                new Vector2(LIFE_DIMENSION, LIFE_DIMENSION), // same size as hearts display
                heartImage,
                gameObjects,
                lifeDisplay,
                windowController.getWindowDimensions().y(),
                lifeCount
        );
        gameObjects.addGameObject(heart);
        gameObjects.removeGameObject(object1, Layer.STATIC_OBJECTS);
    }
}
