# Design Notes


1. We chose to pass the GameObjectCollection (via gameObjects()) directly to the constructor of  
BasicCollisionStrategy.  
Advantages:  
Encapsulation: The strategy manages its own object removal logic.  
Low coupling: No need to expose internal methods in BrickerGameManager.  
Modularity: Clear separation between game flow and collision logic.  
Extensibility: Easier to implement new strategies without modifying the game manager.  
Disadvantages:  
Direct dependency: BasicCollisionStrategy becomes tightly coupled to GameObjectCollection, reducing  
flexibility if the internal game object handling changes.  
Testing difficulty: Strategies that modify the game object collection directly may be harder to isolate and  
test independently.  
Potential for duplication: If multiple strategies manage game objects similarly, logic might be duplicated  
instead of centralized.  

2. Life Display Implementation  
We used a custom Lives class to show both numeric and graphical life displays.  
It manages heart icons and a number rendered on screen, updating both when lives change.  
The text color changes based on the number of lives (green/yellow/red).  
Hearts are hidden or shown by resizing them.  
The CreateLifeDisplay() method in BrickerGameManager initializes and displays these components.  

3. We implemented each behavior using a dedicated class that extends CollisionStrategy:  

HeartStrategy:  
Drops a heart object when a brick is destroyed. If collected by the paddle, it increases the player's lives  
(up to a maximum). Uses the Lives object to update the display.  

PuckStrategy:  
Spawns two small balls (pucks) with different velocities upon brick destruction. These pucks behave like  
regular balls but are faster or lighter.  

TurboStrategy:  
Changes the main ball's image to red and increases its speed temporarily after hitting a brick. The ball's  
velocity is updated directly.  

ExtraPaddleStrategy:  
Adds an additional paddle to the game for a limited time. A timer or condition removes it later. It uses  
the existing input system but appears in a different position.  

Each class encapsulates its own behavior logic and interacts with the game object collection passed in the  
constructor.  

4. Double Strategy Implementation  
The DoubleStrategy class wraps two other CollisionStrategy objects and activates both when a brick is  
destroyed.  
To avoid nesting too deeply, we designed the code to limit the number of active behaviors to 3 at most.  

This is achieved by:  

- Randomly generating two different non-double strategies using generateDual().  
- If one of them is null, we create a DoubleStrategy that wraps a regular strategy and another  
  DoubleStrategy, keeping the total at 3.  
- Strategies are selected randomly using randStrategy() inside createBricks().  

This design keeps the code modular and ensures we never exceed three simultaneous effects for any brick.  

5.
