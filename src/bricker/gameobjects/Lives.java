package bricker.gameobjects;

import danogl.GameObject;
import danogl.gui.WindowController;
import danogl.gui.rendering.TextRenderable;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Vector2;

import java.awt.Color;

/**
 * Represents the life system of the game, including numeric and graphical display.
 * Allows adding, subtracting, and updating the life display visually.
 */
public class Lives extends GameObject {

    private static final int TEXT_SIZE = 30;
    private static final int NUMERIC_POS = 20;
    private static final int BASE_POS = 35;
    private static final int GREEN_LIVES = 3;
    private static final int ORANGE_LIVES = 2;
    private final GameObject[] hearts;
    private final GameObject numericDisplay;
    private final TextRenderable textRenderable;
    private final int maxLives;
    private final Vector2 heartSize;
    private int lives;

    /**
     * Constructs a Lives object that manages both numeric and heart icon life displays.
     *
     * @param initialLives     The initial number of lives.
     * @param heartImage       The image to use for each heart.
     * @param heartSize        The size of each heart icon.
     * @param spacing          The spacing between hearts.
     * @param windowController Used to obtain screen dimensions for placement.
     * @param maxLives         The maximum number of lives supported.
     */
    public Lives(int initialLives,
                 ImageRenderable heartImage,
                 Vector2 heartSize,
                 Vector2 spacing,
                 WindowController windowController,
                 int maxLives) {
        super(Vector2.ZERO, Vector2.ZERO, null);
        this.maxLives = maxLives;
        this.heartSize = heartSize;
        this.hearts = new GameObject[maxLives];
        this.lives = initialLives;

        Vector2 windowDimensions = windowController.getWindowDimensions();

        Vector2 numericPos = new Vector2(NUMERIC_POS, windowDimensions.y() - heartSize.y() - NUMERIC_POS);
        Vector2 basePosition = numericPos.add(new Vector2(BASE_POS, 0)); // Slight spacing between
        // text and hearts

        // Create numeric display
        textRenderable = new TextRenderable("");
        textRenderable.setColor(Color.GREEN);
        numericDisplay = new GameObject(numericPos, new Vector2(TEXT_SIZE, TEXT_SIZE), textRenderable);

        // Create and position heart icons
        for (int i = 0; i < maxLives; i++) {
            Vector2 pos = basePosition.add(spacing.mult(i));
            hearts[i] = new GameObject(pos, heartSize, heartImage);
        }
    }

    /**
     * Increases the life count by one, up to the maximum.
     */
    public void addLives() {
        if (lives < maxLives) {
            lives++;
        }
    }

    /**
     * Updates the graphical and numeric display of lives.
     * Also updates text color based on current number of lives.
     */
    public void updateLivesDisplay() {
        for (int i = 0; i < maxLives; i++) {
            hearts[i].setDimensions(Vector2.ZERO);
        }

        for (int i = 0; i < lives && i < maxLives; i++) {
            hearts[i].setDimensions(heartSize);
        }

        textRenderable.setString(String.valueOf(lives));

        if (lives >= GREEN_LIVES) {
            textRenderable.setColor(Color.GREEN);
        } else if (lives == ORANGE_LIVES) {
            textRenderable.setColor(Color.YELLOW);
        } else {
            textRenderable.setColor(Color.RED);
        }
    }

    /**
     * Returns the array of heart GameObjects used for visual display.
     *
     * @return Array of heart icons.
     */
    public GameObject[] getHeartObjects() {
        return hearts;
    }

    /**
     * Returns the numeric GameObject used to display the life count.
     *
     * @return The numeric life counter.
     */
    public GameObject getNumericObject() {
        return numericDisplay;
    }

    /**
     * Decreases the life count by one.
     */
    public void subLives() {
        lives--;
    }

    /**
     * Returns the current number of lives.
     *
     * @return Current life count.
     */
    public int getLives() {
        return lives;
    }
}
