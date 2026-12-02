package bricker.brick_strategies;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import bricker.gameobjects.ExtraPaddle;

/**
 * A collision strategy that creates an additional paddle upon collision.
 * The paddle appears only if one does not already exist.
 */
public class ExtraPaddleStrategy implements CollisionStrategy {

    private final GameObjectCollection gameObjects;
    private final ImageReader imageReader;
    private final UserInputListener inputListener;
    private final WindowController windowController;
    private final Vector2 paddleSize;
    private static final String EXTRA_PADDLE_TAG = "extra_paddle";
    private static final String REND_PADDLE = "assets/paddle.png";


    /**
     * Constructs an ExtraPaddleStrategy with all dependencies.
     *
     * @param gameObjects       Collection to which the extra paddle will be added.
     * @param imageReader       For reading the paddle image.
     * @param inputListener     To register input for paddle control.
     * @param windowController  To retrieve the window dimensions.
     * @param paddleSize        The dimensions of the extra paddle.
     */
    public ExtraPaddleStrategy(GameObjectCollection gameObjects,
                               ImageReader imageReader,
                               UserInputListener inputListener,
                               WindowController windowController,
                               Vector2 paddleSize) {
        this.gameObjects = gameObjects;
        this.imageReader = imageReader;
        this.inputListener = inputListener;
        this.windowController = windowController;
        this.paddleSize = paddleSize;
    }

    /**
     * Handles collision by removing the brick and adding an extra paddle if not already present.
     *
     * @param object1 The object to be removed (e.g., a brick).
     * @param object2 The object that hit the brick (e.g., a ball).
     */
    @Override
    public void onCollision(GameObject object1, GameObject object2) {
        gameObjects.removeGameObject(object1, Layer.STATIC_OBJECTS);

        for (GameObject obj : gameObjects) {
            if (EXTRA_PADDLE_TAG.equals(obj.getTag())) {
                return;
            }
        }

        Renderable paddleImage = imageReader.readImage(REND_PADDLE, false);

        Vector2 windowDims = windowController.getWindowDimensions();
        Vector2 paddlePos = new Vector2(
                (windowDims.x() - paddleSize.x()) / 2,
                windowDims.y() / 2f
        );

        ExtraPaddle extraPaddle = new ExtraPaddle(
                paddlePos,
                paddleSize,
                paddleImage,
                inputListener,
                windowDims,
                gameObjects
        );

        gameObjects.addGameObject(extraPaddle);
    }
}
