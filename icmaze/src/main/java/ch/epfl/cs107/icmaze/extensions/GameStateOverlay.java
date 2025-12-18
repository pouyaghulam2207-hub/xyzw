package ch.epfl.cs107.icmaze.actor;

import ch.epfl.cs107.icmaze.ICMaze;
import ch.epfl.cs107.play.engine.actor.Actor;
import ch.epfl.cs107.play.engine.actor.TextGraphics;
import ch.epfl.cs107.play.math.Transform;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

import java.awt.Color;

public class GameStateOverlay implements Actor {

    private final ICMaze game;
    private final TextGraphics text;

    public GameStateOverlay(ICMaze game) {
        this.game = game;
        text = new TextGraphics("", 1.5f, Color.WHITE);
        text.setAnchor(new Vector(0.5f, 0.5f));
    }

    @Override
    public void draw(Canvas canvas) {
        ICMaze.GameState s = game.getState();
        if (s == ICMaze.GameState.RUNNING) return;

        String msg = switch (s) {
            case PAUSED -> "PAUSED (P to resume) - R to restart";
            case WON -> "YOU WIN! (R to restart)";
            case LOST -> "YOU LOST! (R to restart)";
            default -> "";
        };

        text.setText(msg);
        // place au centre (valeurs à ajuster selon ton canvas)
        text.setRelativeTransform(canvas.getTransform().translated(0, 0));
        text.draw(canvas);
    }

    @Override
    public Transform getTransform() {
        return null;
    }

    @Override
    public Vector getVelocity() {
        return null;
    }
}