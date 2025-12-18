package ch.epfl.cs107.icmaze.actor.util;

import ch.epfl.cs107.icmaze.actor.Health;
import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.RandomGenerator;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.area.MazeArea;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.engine.actor.Path;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Transform;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract enemy representing a log-shaped monster.
 * <p>
 * A LogMonster is a {@link PathFinderEnemy} with three behavioral states:
 * sleeping, wandering, and chasing. It can detect the player within a
 * perception radius, follow the shortest path toward them, and inflict
 * damage upon contact.
 */
public abstract class LogMonster extends PathFinderEnemy implements Interactor {

    /** Maximum life points of the monster */
    private static final int MAX_LIFE = 2;

    /** Radius used to detect the player */
    private static final int PERCEPTION_RADIUS = 5;

    /** Damage inflicted to the player on interaction */
    private static final int DAMAGE_TO_PLAYER = 1;

    // Orientation sets for animations
    final Orientation[] targetedMovingOrders = {
            Orientation.DOWN, Orientation.UP, Orientation.RIGHT, Orientation.LEFT
    };
    final Orientation[] movingOrders = {
            Orientation.DOWN, Orientation.UP, Orientation.RIGHT, Orientation.LEFT
    };
    final Orientation[] sleepingOrders = {
            Orientation.DOWN, Orientation.LEFT, Orientation.UP, Orientation.RIGHT
    };

    /** Time interval between reorientations */
    private static final float REORIENT_TIME = 0.75f;

    /** Time interval between state transitions */
    private static final float STATE_TRANSITION_TIME = 3f;

    /** Animation duration */
    private final int ANIMATION_DURATION = 30;

    /**
     * Enumeration of the possible states of the LogMonster.
     */
    public enum State {
        /** Monster is inactive and slowly rotating */
        SLEEPING,
        /** Monster moves randomly */
        WANDERING,
        /** Monster actively follows the player */
        CHASING
    }

    private State state;
    private ICMazePlayer memorizedTarget;
    private boolean destroyed = false;

    private float reorientTimer;
    private float stateTimer;

    // Animations
    private OrientedAnimation targetedMoveAnim;
    private OrientedAnimation moveAnim;
    private OrientedAnimation sleepAnim;
    private Animation poof;
    private Path graphicPath;

    private LogMonsterInteractionHandler interactionHandler;
    private Queue<Orientation> currentPath;

    /**
     * Constructs a LogMonster.
     *
     * @param area the area in which the monster is spawned
     * @param orientation the initial orientation
     * @param position the initial position
     * @param initialState the initial behavior state
     */
    public LogMonster(ICMazeArea area,
                      Orientation orientation,
                      DiscreteCoordinates position,
                      State initialState) {
        super(area, orientation, position, MAX_LIFE, PERCEPTION_RADIUS);
        health = new Health(this, Transform.I.translated(0, 1.25f), MAX_LIFE, false);
        setCd();
        this.state = initialState;
        interactionHandler = new LogMonsterInteractionHandler();

        targetedMoveAnim = new OrientedAnimation(
                "icmaze/logMonster",
                ANIMATION_DURATION / 3,
                this,
                new Vector(-0.5f, 0.25f),
                targetedMovingOrders,
                4, 2, 2, 32, 32, true
        );

        moveAnim = new OrientedAnimation(
                "icmaze/logMonster_random",
                ANIMATION_DURATION / 3,
                this,
                new Vector(-0.5f, 0.25f),
                movingOrders,
                4, 2, 2, 32, 32, true
        );

        sleepAnim = new OrientedAnimation(
                "icmaze/logMonster.sleeping",
                ANIMATION_DURATION / 3,
                this,
                new Vector(-0.5f, 0.25f),
                sleepingOrders,
                1, 2, 2, 32, 32, true
        );

        poof = new Animation(
                "icmaze/vanish",
                7, 2, 2,
                this,
                32, 32,
                new Vector(-0.5f, 0.0f),
                ANIMATION_DURATION / 7,
                false
        );

        memorizedTarget = null;
        reorientTimer = 0f;
        stateTimer = STATE_TRANSITION_TIME;

        ((MazeArea) getOwnerArea()).occupyCell(
                getCurrentMainCellCoordinates(),
                getCurrentMainCellCoordinates()
        );
    }

    /**
     * Checks whether the player is exactly in front of the monster.
     *
     * @param player the player to test
     * @return true if the player is directly in front of the monster
     */
    private boolean isJustInFrontOf(ICMazePlayer player) {
        DiscreteCoordinates myCell = getCurrentMainCellCoordinates();
        DiscreteCoordinates frontCell = myCell.jump(getOrientation().toVector());
        return frontCell.equals(player.getCurrentMainCellCoordinates());
    }

    // ---------------- PATH FINDING ----------------

    /**
     * {@inheritDoc}
     * <p>
     * Computes the next orientation toward the memorized target
     * using the shortest path provided by the MazeArea.
     */
    @Override
    public Orientation getNextOrientation() {
        if (memorizedTarget == null) {
            return getOrientation();
        }

        Queue<Orientation> path =
                ((MazeArea) getOwnerArea()).shortestPath(
                        getCurrentMainCellCoordinates(),
                        memorizedTarget.getCurrentMainCellCoordinates()
                );

        if (path != null && !path.isEmpty()) {
            currentPath = path;
            return path.poll();
        }

        if (currentPath != null && !currentPath.isEmpty()) {
            return currentPath.poll();
        }

        return getOrientation();
    }

    /**
     * Searches for a visible player within the perception radius.
     *
     * @return a visible player, or null if none is found
     */
    private ICMazePlayer findVisiblePlayer() {
        ICMazeArea area = (ICMazeArea) getOwnerArea();
        List<DiscreteCoordinates> fov = super.getFieldOfViewCells();

        if (fov.contains(area.getPlayer().getCurrentMainCellCoordinates())) {
            return area.getPlayer();
        }
        return null;
    }

    // ---------------- DRAWING ----------------

    /**
     * {@inheritDoc}
     * <p>
     * Draws the appropriate animation based on the current state.
     */
    @Override
    public void draw(Canvas canvas) {
        if (health.getHealth() > 0) {
            OrientedAnimation animToPlay = switch (state) {
                case SLEEPING -> sleepAnim;
                case WANDERING -> moveAnim;
                case CHASING -> targetedMoveAnim;
            };
            super.draw(canvas);
            handleAnim(animToPlay, canvas);
            if (graphicPath != null) {
                graphicPath.draw(canvas);
            }
        } else if (!destroyed) {
            poof.draw(canvas);
        }
    }

    // ---------------- UPDATE ----------------

    /**
     * {@inheritDoc}
     * <p>
     * Updates the monster behavior depending on its current state
     * and life status.
     */
    @Override
    public void update(float deltaTime) {
        if (health.getHealth() > 0) {
            handleRecovery(deltaTime);
            super.update(deltaTime);

            reorientTimer -= deltaTime;
            stateTimer -= deltaTime;

            switch (state) {
                case SLEEPING -> sleepAnim.update(deltaTime);
                case WANDERING -> moveAnim.update(deltaTime);
                case CHASING -> targetedMoveAnim.update(deltaTime);
            }
        } else if (!destroyed) {
            poof.update(deltaTime);
            if (poof.isCompleted()) {
                destroyed = true;
                ((ICMazeArea) getOwnerArea()).removeItem(this);
            }
        }
    }

    // ---------------- INTERACTIONS ----------------

    @Override
    public void beAttacked(int damage) {
        damageActor(damage);
    }

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(interactionHandler, isCellInteraction);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICMazeInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * Handles interactions between the LogMonster and other entities.
     */
    private class LogMonsterInteractionHandler implements ICMazeInteractionVisitor {

        /**
         * Damages the player upon interaction.
         *
         * @param player the player being attacked
         * @param isCellInteraction whether the interaction is cell-based
         */
        public void interactWith(ICMazePlayer player, boolean isCellInteraction) {
            player.damageActor(DAMAGE_TO_PLAYER);
        }
    }
}