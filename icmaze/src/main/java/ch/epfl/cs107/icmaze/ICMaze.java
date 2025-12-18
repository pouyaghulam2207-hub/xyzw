package ch.epfl.cs107.icmaze;

import ch.epfl.cs107.icmaze.actor.ICMazePlayer;
import ch.epfl.cs107.icmaze.actor.Portal;
import ch.epfl.cs107.icmaze.area.ICMazeArea;
import ch.epfl.cs107.icmaze.area.maps.*;
import ch.epfl.cs107.play.areagame.AreaGame;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Keyboard;
import ch.epfl.cs107.play.window.Window;

public class ICMaze extends AreaGame {

    public enum GameState { RUNNING, PAUSED, WON, LOST }

    private GameState state = GameState.RUNNING;

    private ICMazePlayer player;

    private static final DiscreteCoordinates SPAWN_POS = new DiscreteCoordinates(5, 5);
    private static final Orientation SPAWN_ORIENTATION = Orientation.DOWN;

    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (!super.begin(window, fileSystem)) return false;

        createAreas();
        reset(); // démarre une partie
        return true;
    }

    private void createAreas() {
        super.addArea(new BossArea());
        super.addArea(new Spawn());
        super.addArea(new SmallArea(Integer.MAX_VALUE, Difficulty.HARDEST));
        super.addArea(new MediumArea(Integer.MAX_VALUE - 1, Difficulty.HARDEST));
        super.addArea(new LargeArea(Integer.MAX_VALUE - 2, Difficulty.HARDEST));
    }

    @Override
    public void update(float deltaTime) {
        Keyboard keyboard = getCurrentArea().getKeyboard();

        // ✅ Restart (R) si WIN/LOSE
        if ((state == GameState.WON || state == GameState.LOST)
                && keyboard.get(Keyboard.R).isPressed()) {
            reset();
            return;
        }

        // Pause toggle (si Keyboard.P existe bien dans ton framework)
        if (keyboard.get(Keyboard.P).isPressed()) {
            togglePause();
        }

        // Si pause ou fin de jeu -> gameplay gelé
        if (state == GameState.PAUSED || state == GameState.WON || state == GameState.LOST) {
            super.update(0f);
            return;
        }

        super.update(deltaTime);

        // Portails
        Portal receivedPortal = player.getCurrentPortal();
        if (receivedPortal != null) {
            switchArea(receivedPortal);
            player.clearCurrentPortal();
        }
    }

    public void switchArea(Portal receivedPortal) {
        ((ICMazeArea) getCurrentArea()).clearList();
        getCurrentArea().unregisterActor(player);

        String dest = receivedPortal.getDestinationArea();
        setCurrentArea(dest, false);

        // ✅ Victoire = entrer dans Boss
        if ("ICMaze/Boss".equals(dest)) {
            onVictory();
            return;
        }

        ((ICMazeArea) getCurrentArea()).renewList();
        player.enterArea(getCurrentArea(), receivedPortal.getDestinationCoordinates());
        getCurrentArea().setViewCandidate(player);
    }

    // ------------------- EXTENSIONS API -------------------

    public void togglePause() {
        if (state == GameState.RUNNING) state = GameState.PAUSED;
        else if (state == GameState.PAUSED) state = GameState.RUNNING;
    }

    public void onPlayerDeath() {
        state = GameState.LOST;
    }

    public void onVictory() {
        state = GameState.WON;
    }

    public GameState getState() {
        return state;
    }

    /** Recommence une partie proprement */
    public void reset() {
        state = GameState.RUNNING;

        setCurrentArea("ICMaze/Spawn", true);

        if (player == null) {
            player = new ICMazePlayer(getCurrentArea(), SPAWN_ORIENTATION, SPAWN_POS);
        }

        player.enterArea(getCurrentArea(), SPAWN_POS);
        getCurrentArea().setViewCandidate(player);
    }

    @Override
    public String getTitle() {
        return "ICMaze";
    }
}