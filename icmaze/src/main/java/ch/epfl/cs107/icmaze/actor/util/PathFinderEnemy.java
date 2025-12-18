package ch.epfl.cs107.icmaze.actor.util;

import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract enemy class implementing perception-based path finding.
 * <p>
 * A PathFinderEnemy is an enemy capable of "seeing" the environment
 * around itself within a given perception radius and deciding its
 * next movement direction accordingly.
 * <p>
 * Concrete subclasses must define the path-finding strategy by
 * implementing {@link #getNextOrientation()}.
 */
public abstract class PathFinderEnemy extends Enemy {

    /** Radius (in number of cells) defining the perception area of the enemy */
    private final int perceptionRadius;

    /**
     * Constructs a PathFinderEnemy.
     *
     * @param area the area in which the enemy is placed
     * @param orientation the initial orientation of the enemy
     * @param position the initial position of the enemy
     * @param initialLife the initial life points of the enemy
     * @param perceptionRadius the radius of perception used to detect surroundings
     */
    protected PathFinderEnemy(ICMazeArea area,
                              Orientation orientation,
                              DiscreteCoordinates position,
                              int initialLife,
                              int perceptionRadius) {
        super(area, orientation, position, initialLife);
        this.perceptionRadius = perceptionRadius;
    }

    // ------------ INTERACTIONS ------------

    /**
     * Computes the next orientation of the enemy based on its
     * path-finding strategy.
     *
     * @return the orientation the enemy should face next
     */
    public abstract Orientation getNextOrientation();

    /**
     * {@inheritDoc}
     * <p>
     * The field of view is a square centered on the enemy, whose
     * size depends on the perception radius.
     */
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        List<DiscreteCoordinates> cells = new ArrayList<>();

        DiscreteCoordinates center = getCurrentMainCellCoordinates();
        int cx = center.x;
        int cy = center.y;

        for (int dx = -perceptionRadius; dx <= perceptionRadius; ++dx) {
            for (int dy = -perceptionRadius; dy <= perceptionRadius; ++dy) {
                cells.add(new DiscreteCoordinates(cx + dx, cy + dy));
            }
        }
        return cells;
    }

    /**
     * {@inheritDoc}
     * <p>
     * PathFinder enemies do not perform cell interactions.
     */
    @Override
    public boolean wantsCellInteraction() {
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The enemy can perform view interactions as long as it is alive.
     */
    @Override
    public boolean wantsViewInteraction() {
        return health.getHealth() > 0;
    }

    /**
     * {@inheritDoc}
     * <p>
     * PathFinder enemies can always be interacted with through view interactions.
     */
    @Override
    public boolean isViewInteractable() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * PathFinder enemies cannot be interacted with through cell interactions.
     */
    @Override
    public boolean isCellInteractable() {
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * PathFinder enemies occupy their cell space.
     */
    @Override
    public boolean takeCellSpace() {
        return true;
    }
}