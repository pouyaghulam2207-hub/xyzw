package ch.epfl.cs107.icmaze.actor;

import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

public abstract class PathFinderEnemy {
    public PathFinderEnemy(ICMazeArea area, Orientation orientation, DiscreteCoordinates position, int maxLife, int perceptionRadius) {
    }

    public abstract int getMaxLife();

    protected void update(float deltaTime) {
        
    }

    // ---------------- INTERACTIONS ----------------
    public abstract void interactWith(Interactable other, boolean isCellInteraction);
}
