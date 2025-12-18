package ch.epfl.cs107.icmaze.actor.util;

import ch.epfl.cs107.icmaze.Size;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.handler.ICMazeInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;

/**
 * Represents a portal connecting two areas of the ICMaze game.
 * <p>
 * A portal can be in different states (INVISIBLE, LOCKED, OPEN) and may require
 * a specific key to be opened. When open, stepping on the portal teleports the
 * player to another area at predefined coordinates.
 */
public class Portal extends AreaEntity {

    /** Name of the area this portal belongs to */
    private String parentArea;

    /** Current state of the portal (INVISIBLE, LOCKED, OPEN) */
    private PortalState state;

    /** Destination area name */
    private String destinationArea;

    /** Destination coordinates in the target area */
    private DiscreteCoordinates destinationCoordinates;

    /** Identifier of the key required to open this portal */
    private int keyId;

    /** Sprites associated with the portal depending on its state */
    private final Sprite[] sprites;

    /** Constant used when no key is required to open the portal */
    public static final int NO_KEY_ID = Integer.MIN_VALUE;

    /**
     * Constructs a new Portal.
     *
     * @param area the area in which the portal is placed
     * @param orientation the orientation of the portal
     * @param mainCell the main cell coordinates of the portal
     * @param destinationArea the name of the destination area
     * @param destinationCoordinates the spawn coordinates in the destination area
     * @param keyId the identifier of the key required to open the portal
     */
    public Portal(Area area,
                  Orientation orientation,
                  DiscreteCoordinates mainCell,
                  String destinationArea,
                  DiscreteCoordinates destinationCoordinates,
                  int keyId) {

        super(area, orientation, mainCell);
        parentArea = area.getTitle();
        this.state = PortalState.INVISIBLE;
        this.destinationArea = destinationArea;
        this.destinationCoordinates = destinationCoordinates;
        this.keyId = keyId;

        Sprite invisible = new Sprite(
                "icmaze/invisibleDoor_" + orientation.ordinal(),
                (orientation.ordinal() + 1) % 2 + 1,
                orientation.ordinal() % 2 + 1,
                this
        );

        Sprite locked = new Sprite(
                "icmaze/chained_wood_" + orientation.ordinal(),
                (orientation.ordinal() + 1) % 2 + 1,
                orientation.ordinal() % 2 + 1,
                this
        );

        sprites = new Sprite[]{invisible, locked};
    }

    /**
     * @return the name of the area this portal belongs to
     */
    public String getParentArea() {
        return parentArea;
    }

    /**
     * @return the destination area name
     */
    public String getDestinationArea() {
        return destinationArea;
    }

    /**
     * @return the destination coordinates in the target area
     */
    public DiscreteCoordinates getDestinationCoordinates() {
        return destinationCoordinates;
    }

    /**
     * @return the identifier of the key required to open this portal
     */
    public int getKeyId() {
        return keyId;
    }

    /**
     * @return the current state of the portal
     */
    public PortalState getState() {
        return state;
    }

    /**
     * Sets the current state of the portal.
     *
     * @param newState the new portal state
     */
    public void setState(PortalState newState) {
        this.state = newState;
    }

    /**
     * Sets the destination area name.
     *
     * @param destinationArea the name of the destination area
     */
    public void setDestinationArea(String destinationArea) {
        this.destinationArea = destinationArea;
    }

    /**
     * Computes and sets the destination coordinates in the target area,
     * based on the portal orientation and the size of the destination area.
     *
     * @param direction the orientation of the destination portal
     * @param nextAreaSize the size identifier of the destination area
     */
    public void setDestinationCoordinates(ICMazeArea.AreaPortals direction, String nextAreaSize) {
        DiscreteCoordinates arrival;
        int size = Size.getSize(nextAreaSize);
        switch (direction) {
            case N -> arrival = new DiscreteCoordinates(size / 2 + 1, 1);
            case S -> arrival = new DiscreteCoordinates(size / 2 + 1, size);
            case W -> arrival = new DiscreteCoordinates(size, size / 2 + 1);
            case E -> arrival = new DiscreteCoordinates(1, size / 2 + 1);
            default -> throw new IllegalStateException();
        }
        destinationCoordinates = arrival;
    }

    /**
     * Sets the key identifier required to open this portal.
     *
     * @param keyId the new key identifier
     */
    public void setKeyId(int keyId) {
        this.keyId = keyId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        DiscreteCoordinates c = getCurrentMainCellCoordinates();
        if (getOrientation() == Orientation.DOWN || getOrientation() == Orientation.UP) {
            return List.of(c, new DiscreteCoordinates(c.x + 1, c.y));
        }
        return List.of(c, new DiscreteCoordinates(c.x, c.y + 1));
    }

    /**
     * {@inheritDoc}
     * <p>
     * The portal blocks the cell unless it is open.
     */
    @Override
    public boolean takeCellSpace() {
        return state != PortalState.OPEN;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The portal is always cell-interactable to allow detection by the player.
     */
    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The portal can only be interacted with through view interaction when locked.
     */
    @Override
    public boolean isViewInteractable() {
        return state == PortalState.LOCKED;
    }

    /**
     * Accepts an interaction visitor.
     *
     * @param v the interaction visitor
     * @param isCellInteraction true if the interaction is cell-based
     */
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICMazeInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * Draws the portal depending on its current state.
     *
     * @param canvas the canvas on which to draw the portal
     */
    @Override
    public void draw(Canvas canvas) {
        if (state != PortalState.OPEN) {
            Sprite s = switch (state) {
                case INVISIBLE -> sprites[0];
                case LOCKED -> sprites[1];
                case OPEN -> null;
            };
            if (s != null) {
                s.draw(canvas);
            }
        }
    }
}