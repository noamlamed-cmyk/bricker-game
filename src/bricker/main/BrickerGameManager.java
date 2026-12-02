package bricker.main;

import bricker.brick_strategies.*;
import bricker.gameobjects.Ball;
import bricker.gameobjects.Brick;
import bricker.gameobjects.Lives;
import bricker.gameobjects.Paddle;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.*;
import danogl.gui.rendering.Renderable;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Vector2;
import danogl.util.Counter;

import java.awt.event.KeyEvent;
import java.util.Random;

/**
 * BrickerGameManager is the main game manager class responsible for initializing
 * and running the Bricker-style game. It creates all game elements including the ball,
 * paddle, bricks, life indicators, background, and borders, and handles the game logic
 * such as win/loss conditions and collision behavior through various strategies.
 *
 * The class supports several collision strategies: heart, puck, turbo, extra paddle,
 * and double strategy (a combination of two). Life display includes both numeric and
 * graphical indicators managed via a Lives object.
 *
 * The game board dimensions and configuration can be adjusted via constructor arguments.
 */
public class BrickerGameManager extends GameManager {

    private static final float BALL_SIZE_X = 50;
    private static final float BALL_SIZE_Y = 50;
    private static final Vector2 BALL_SIZE = new Vector2(BALL_SIZE_X, BALL_SIZE_Y);
    private static final float BALL_SPEED = 250;
    private static final int DEFAULT_NUM_ROWS = 7;
    private static final int DEFAULT_NUM_COLS = 8;
    private static final float PADDLE_WIDTH = 200;
    private static final float PADDLE_HIGH = 20;
    private static final Vector2 PADDLE_SIZE = new Vector2(PADDLE_WIDTH, PADDLE_HIGH);
    private static final float BOARD_WIDTH = 700;
    private static final float BOARD_HIGH = 500;
    private static final int NUM_ARGS = 2;
    private static final int LIVES_IMAGE_SIZE = 30;
    private static final int SPACING_SIZE = 35;
    private static final String COLLISION_SOUND = "assets/blop.wav";
    private static final String TURBO_BALL_IMAGE = "assets/redball.png";
    private static final String BRICK_IMAGE = "assets/brick.png";
    private static final String HEART_IMAGE = "assets/heart.png";
    private static final float BRICK_HEIGHT = 15f;
    private static final float SPACING5 = 5f;
    private static final float TOP_OFFSET = 5f;
    private static final int SAFE_SPACE = 30;
    private static final int WALL_SAFE_SPACE = 4;
    private static final String BACK_GROUND_IMAGE = "assets/DARK_BG2_small.jpeg";
    private static final String WINDOW_TITLE = "Bouncing Ball";
    private static int LIVES_COUNTER;
    private static final int INITIAL_LIVES = 3;
    private static final int MAX_LIVES = 4;

    private final String[] userArgs;
    private Ball ball;
    private Paddle paddle;
    private WindowController windowController;
    private UserInputListener inputListener;
    private Vector2 windowDimensions;
    private SoundReader soundReader;
    private ImageReader imageReader;
    private Lives lifesDisplay;
    private Counter bricksCounter;

    /**
     * Construct a new game manager instance.
     *
     * @param windowTitle The title of the game window.
     * @param windowDimensions Dimensions of the window.
     * @param args Optional arguments for the game.
     */
    public BrickerGameManager(String windowTitle, Vector2 windowDimensions, String[] args) {
        super(windowTitle, windowDimensions);
        this.userArgs = args;
    }


    /**
     * Initialize all game objects and game state.
     *
     * @param imageReader Reads image assets.
     * @param soundReader Reads sound assets.
     * @param inputListener Listens to user inputs.
     * @param windowController Controls the game window.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader,
                               UserInputListener inputListener, WindowController windowController) {
        this.windowController = windowController;
        this.soundReader = soundReader;
        this.imageReader = imageReader;
        this.inputListener = inputListener;
        super.initializeGame(this.imageReader, this.soundReader, inputListener, this.windowController);

        LIVES_COUNTER = INITIAL_LIVES;
        windowDimensions = windowController.getWindowDimensions();
        bricksCounter = new Counter();

        //create basic game objects
        createPaddle(imageReader, windowDimensions, inputListener);
        ball = createBall(windowDimensions, imageReader, soundReader);
        createBorders(windowDimensions);
        createBackground(windowDimensions, imageReader);

        int numCols = DEFAULT_NUM_COLS;
        int numRows = DEFAULT_NUM_ROWS;
        if (userArgs.length == NUM_ARGS) {
            numCols = Integer.parseInt(userArgs[0]);
            numRows = Integer.parseInt(userArgs[1]);
        }

        lifesDisplay = CreateLifeDisplay();
        createBricks(imageReader, windowDimensions, numCols, numRows);
    }

    /**
     * Called every frame. Updates the game logic.
     *
     * @param deltaTime Time since last frame.
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkGameEnd();

        if (bricksCounter.value() == 0 || inputListener.isKeyPressed(KeyEvent.VK_W)) {
            if (windowController.openYesNoDialog("You win! Play again?")) {
                LIVES_COUNTER = INITIAL_LIVES;
                windowController.resetGame();
            } else {
                windowController.closeWindow();
            }
        }
    }


    /**
     * Check if the game should end (win or loss condition).
     */
    private void checkGameEnd() {
        String prompt = "";
        double ballHeight = ball.getCenter().y();
        if (ballHeight > BOARD_HIGH) {
            lifesDisplay.subLives();
            lifesDisplay.updateLivesDisplay();

            if (lifesDisplay.getLives() == 0) {
                prompt = "You lose! Play again?";
            } else {
                ball = createBall(windowDimensions, imageReader, soundReader); // fix: update the field
            }

            if (!prompt.isEmpty()) {
                if (windowController.openYesNoDialog(prompt)) {
                    LIVES_COUNTER = INITIAL_LIVES;
                    windowController.resetGame();
                } else {
                    windowController.closeWindow();
                }
            }
        }
    }

    /**
     * Create and display the life indicators.
     *
     * @return The Lives object managing the life display.
     */
    private Lives CreateLifeDisplay() {
        ImageRenderable heartImage = imageReader.readImage("assets/heart.png",
                true);
        lifesDisplay = new Lives(INITIAL_LIVES, heartImage,
                new Vector2(LIVES_IMAGE_SIZE, LIVES_IMAGE_SIZE),
                new Vector2(SPACING_SIZE, 0),
                windowController,
                MAX_LIVES);
        for (GameObject heart : lifesDisplay.getHeartObjects()) {
            gameObjects().addGameObject(heart, Layer.UI);
        }
        gameObjects().addGameObject(lifesDisplay.getNumericObject(), Layer.UI);
        lifesDisplay.updateLivesDisplay();
        return lifesDisplay;
    }


    /**
     * Create all brick objects and place them in a grid layout.
     *
     * @param imageReader Image reader to load brick textures.
     * @param windowDimensions Size of the game window.
     * @param numCols Number of columns of bricks.
     * @param numRows Number of rows of bricks.
     */
    private void createBricks(ImageReader imageReader, Vector2 windowDimensions, int numCols, int numRows) {

        //rend sound and images
        GameObjectCollection gameObj = gameObjects();

        Sound collisionSound = soundReader.readSound(COLLISION_SOUND);
        Renderable redBallImage = imageReader.readImage(TURBO_BALL_IMAGE, true);
        Renderable brickImage = imageReader.readImage(BRICK_IMAGE, false);
        Renderable heartImage = imageReader.readImage(HEART_IMAGE, true);

        //create strategies
        BasicCollisionStrategy basicCollisionStrategy= new BasicCollisionStrategy(gameObj);
        HeartStrategy heartStrategy= new HeartStrategy(gameObj,heartImage,
                windowController,MAX_LIVES,lifesDisplay,LIVES_COUNTER);
        PuckStrategy puckStrategy= new PuckStrategy(gameObj,imageReader,collisionSound,
                BALL_SPEED,BALL_SIZE,windowDimensions.y());
        TurboStrategy turboStrategy= new TurboStrategy(redBallImage,gameObj);
        ExtraPaddleStrategy extraPaddleStrategy= new ExtraPaddleStrategy(gameObj,imageReader,
                inputListener,windowController,PADDLE_SIZE);


        //brick dimension.
        float brickHeight = BRICK_HEIGHT;
        float spacing = SPACING5;
        float topOffset = TOP_OFFSET;
        float brickWidth = (windowDimensions.x() - (numCols + 1) * spacing) / numCols;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                DoubleStrategy doubleStrategy = createDouble(heartStrategy, puckStrategy, turboStrategy,
                        extraPaddleStrategy, basicCollisionStrategy);
                CollisionStrategy strategy= randStrategy(basicCollisionStrategy,heartStrategy,puckStrategy,
                        turboStrategy,extraPaddleStrategy,doubleStrategy);
                createBrick(col, row, spacing, brickHeight, brickWidth, topOffset, brickImage, strategy);
            }
        }

    }


    /**
     * Create a nested or single double strategy based on availability.
     *
     * @param heartStrategy Heart strategy.
     * @param puckStrategy Puck strategy.
     * @param turboStrategy Turbo strategy.
     * @param extraPaddleStrategy Extra paddle strategy.
     * @param basicCollisionStrategy Basic strategy.
     * @return A composed double strategy.
     */
    private DoubleStrategy createDouble(HeartStrategy heartStrategy,
                                        PuckStrategy puckStrategy,TurboStrategy turboStrategy,
                                        ExtraPaddleStrategy extraPaddleStrategy,
                                        BasicCollisionStrategy basicCollisionStrategy) {
        DoubleStrategy doubleStrategy;
        CollisionStrategy firstCollisionStrategy;
        CollisionStrategy[] collisionStrategies = generateDual(heartStrategy,puckStrategy,
                turboStrategy, extraPaddleStrategy,false);

        if(collisionStrategies[0] == null || collisionStrategies[1] == null) {
            CollisionStrategy[] secondCollisionStrategies = generateDual(heartStrategy,
                    puckStrategy, turboStrategy, extraPaddleStrategy,true);
            DoubleStrategy secondDoubleStrategy = new DoubleStrategy(secondCollisionStrategies[0],
                    secondCollisionStrategies[1]);
            if(collisionStrategies[0]==null){
                firstCollisionStrategy = collisionStrategies[1];
            }
            else {
                firstCollisionStrategy = collisionStrategies[0];
            }
            doubleStrategy = new DoubleStrategy(firstCollisionStrategy,secondDoubleStrategy );
        }
        else {
            doubleStrategy = new DoubleStrategy(collisionStrategies[0], collisionStrategies[1]);
        }
        return doubleStrategy;
    }


    /**
     * Randomly generate two different strategies.
     *
     * @param heartStrategy Heart strategy.
     * @param puckStrategy Puck strategy.
     * @param turboStrategy Turbo strategy.
     * @param extraPaddleStrategy Extra paddle strategy.
     * @param dualTwice If true, ensures two different values.
     * @return Array of two collision strategies.
     */
    private CollisionStrategy[] generateDual(CollisionStrategy heartStrategy,
                                             CollisionStrategy puckStrategy,
                              CollisionStrategy turboStrategy,
                                             CollisionStrategy extraPaddleStrategy, Boolean dualTwice) {
        CollisionStrategy[] duable = new CollisionStrategy[2];
        Random rand = new Random();
        Random random = new Random();
        int collisionNumber;
        int secondColisionNumber;
        //first strategy
        if (dualTwice) {
           collisionNumber = rand.nextInt(4);
       }
       else {
           collisionNumber = rand.nextInt(5);
       }
        if (collisionNumber == 0){
            duable[0] = heartStrategy;
        } else if (collisionNumber == 1){
            duable[0] = puckStrategy;
        }else if (collisionNumber == 2){
            duable[0] = turboStrategy;
        }else if (collisionNumber == 3) {
            duable[0] = extraPaddleStrategy;
        }else {
            duable[0] = null;
        }
        //second strategy
        if (dualTwice) {
            do {
                secondColisionNumber = random.nextInt(4);
            } while (secondColisionNumber == collisionNumber);
        }
        else {
            do {
                secondColisionNumber = random.nextInt(5) ;
            } while (secondColisionNumber == collisionNumber);
        }
        if (secondColisionNumber == 0){
            duable[1] = heartStrategy;
        } else if (secondColisionNumber == 1){
            duable[1] = puckStrategy;
        }else if (secondColisionNumber == 2){
            duable[1] = turboStrategy;
        }else if (secondColisionNumber == 3){
            duable[1] = extraPaddleStrategy;
        }else {
            duable[1] = null;
        }
    return duable;
    }

    /**
     * Generate a randomized collision strategy from the given set.
     *
     * @param basicCollisionStrategy Basic strategy.
     * @param heartStrategy Heart strategy.
     * @param puckStrategy Puck strategy.
     * @param turboStrategy Turbo strategy.
     * @param extraPaddleStrategy Extra paddle strategy.
     * @param doubleStrategy Composite strategy.
     * @return A randomly selected collision strategy.
     */
    private CollisionStrategy randStrategy(CollisionStrategy basicCollisionStrategy,
                                           CollisionStrategy heartStrategy,
                                           CollisionStrategy puckStrategy,
                                           CollisionStrategy turboStrategy,
                                           CollisionStrategy extraPaddleStrategy,
                                           CollisionStrategy doubleStrategy) {
        Random rand = new Random();
        int collisoin_number = rand.nextInt(10);
        if (collisoin_number < 5) {
            return basicCollisionStrategy;
        } else if (collisoin_number == 5) {
            return heartStrategy;
        } else if (collisoin_number == 6) {
            return puckStrategy;
        } else if (collisoin_number == 7) {
            return turboStrategy;
        }else if (collisoin_number == 8) {
            return extraPaddleStrategy;
        } else {
            return doubleStrategy;
        }
    }

    /**
     * Create the paddle and add it to the game.
     *
     * @param imageReader Image asset reader.
     * @param windowDimensions Dimensions of the game window.
     * @param inputListener Listener for user input.
     */
    private void createPaddle(ImageReader imageReader,
                              Vector2 windowDimensions,
                              UserInputListener inputListener) {
        Renderable paddleImage = imageReader.readImage("assets/paddle.png",
                false);
        paddle = new Paddle(Vector2.ZERO, new Vector2(PADDLE_WIDTH, PADDLE_HIGH),
                paddleImage, inputListener, windowDimensions);
        paddle.setCenter(new Vector2(windowDimensions.x() / 2, windowDimensions.y() - SAFE_SPACE));
        gameObjects().addGameObject(paddle);
        paddle.setTag("paddle");
    }

    /**
     * Create a brick with given position and collision strategy.
     *
     * @param col Column index.
     * @param row Row index.
     * @param spacing Spacing between bricks.
     * @param brickHeight Height of the brick.
     * @param brickWidth Width of the brick.
     * @param topOffset Vertical offset from the top.
     * @param brickImage Brick visual representation.
     * @param collisionStrategy Strategy to apply on collision.
     */
    private void createBrick(int col, int row, float spacing, float brickHeight, float brickWidth,
                             float topOffset, Renderable brickImage, CollisionStrategy collisionStrategy) {
        float x = spacing + col * (brickWidth + spacing);
        float y = topOffset + row * (brickHeight + spacing);
        Vector2 brickPos = new Vector2(x, y);
        Vector2 brickSize = new Vector2(brickWidth, brickHeight);

        GameObject brick = new Brick(
                brickPos,
                brickSize,
                brickImage,
                collisionStrategy,
                gameObjects(),
                bricksCounter);
        bricksCounter.increment();
        brick.setTag("brick");
        gameObjects().addGameObject(brick, Layer.STATIC_OBJECTS);
    }

    /**
     * Create the ball and add it to the game.
     *
     * @param windowDimensions Dimensions of the window.
     * @param imageReader Reader for image assets.
     * @param soundReader Reader for sound assets.
     * @return The created Ball object.
     */
    private Ball createBall(Vector2 windowDimensions, ImageReader imageReader, SoundReader soundReader) {
        Renderable ballImage = imageReader.readImage("assets/ball.png", true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        Ball ball = new Ball(Vector2.ZERO, new Vector2(BALL_SIZE_X, BALL_SIZE_Y), ballImage, collisionSound);

        ball.setTag("ball");
        ball.setCenter(windowDimensions.mult(0.5F));

        float ballVelX = BALL_SPEED;
        float ballVelY = BALL_SPEED;
        Random rand = new Random();
        if (rand.nextBoolean()) {
            ballVelX *= -1;
        }
        if (rand.nextBoolean()) {
            ballVelY *= -1;
        }
        ball.setVelocity(new Vector2(ballVelX, ballVelY));
        gameObjects().addGameObject(ball);
        return ball;
    }


    /**
     * Create game borders to restrict ball movement.
     *
     * @param windowDimensions Dimensions of the window.
     */
    private void createBorders(Vector2 windowDimensions) {
        int[] wallsLoc = {(int) windowDimensions.x() - WALL_SAFE_SPACE, 0};
        for (int i = 0; i < wallsLoc.length; i++) {
            GameObject wall = new GameObject(Vector2.ZERO, new Vector2(WALL_SAFE_SPACE,
                    windowDimensions.y()), null);
            wall.setTopLeftCorner(new Vector2(wallsLoc[i], 0));
            gameObjects().addGameObject(wall);
        }

        GameObject ceiling = new GameObject(Vector2.ZERO, new Vector2(windowDimensions.x(),
                WALL_SAFE_SPACE), null);
        ceiling.setTopLeftCorner(new Vector2(0, 0));
        gameObjects().addGameObject(ceiling);
    }


    /**
     * Set a background image for the game window.
     *
     * @param windowDimensions Dimensions of the window.
     * @param imageReader Reader for image assets.
     */
    private void createBackground(Vector2 windowDimensions, ImageReader imageReader) {
        Renderable backgroundImage = imageReader.readImage(BACK_GROUND_IMAGE, false);
        GameObject background = new GameObject(Vector2.ZERO,
                new Vector2(windowDimensions.x(), windowDimensions.y()), backgroundImage);
        gameObjects().addGameObject(background, Layer.BACKGROUND);
    }



    /**
     * Main method. Starts the game.
     *
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        BrickerGameManager game = new BrickerGameManager(
                WINDOW_TITLE,
                new Vector2(BOARD_WIDTH, BOARD_HIGH),
                args
        );
        game.run();
    }
}
