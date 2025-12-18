package ch.epfl.cs107.icmaze.actor;

import ch.epfl.cs107.icmaze.RandomGenerator;
import ch.epfl.cs107.icmaze.actor.collectable.Heart;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.play.engine.actor.Actor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Transform;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.window.Canvas;

public class RandomEvents implements Actor {

    private final ICMazeArea area;
    private float timer = 0f;

    public RandomEvents(ICMazeArea area) {
        this.area = area;
    }

    @Override
    public void update(float deltaTime) {
        timer -= deltaTime;
        if (timer > 0f) return;
        timer = 6f; // toutes les 6 secondes

        // 25% de chance d’événement
        if (RandomGenerator.rng.nextDouble() > 0.25) return;

        DiscreteCoordinates pos = area.randomGraphCell(); // si tu ne l’as pas → je te donne la méthode
        area.addItem(new Heart(area, pos, 24)); // ou Heart(area, pos, ...)
    }

    @Override
    public void draw(Canvas canvas) { }

    @Override
    public Transform getTransform() {
        return null;
    }

    @Override
    public Vector getVelocity() {
        return null;
    }
}