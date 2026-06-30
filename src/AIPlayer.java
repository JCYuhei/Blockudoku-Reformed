package blocks;

import javax.swing.*;
import java.util.List;
import java.util.Random;

import blocks.BlockShapes.Sprite;
import blocks.BlockShapes.Piece;

public class AIPlayer implements Runnable {

    // To first implement AIMode we first need to have access to the model, palette, view and frame and all that stuff like the controller
    private final ModelInterface model;
    private final Palette palette;
    private final GameView view;
    private final JFrame frame;
    private boolean gameOver = false;
    private final Random rand = new Random();
    private final int moveDelayMs;

    public AIPlayer(ModelInterface model, Palette palette, GameView view, JFrame frame, int moveDelayMs) {
        this.model = model;
        this.palette = palette;
        this.view = view;
        this.frame = frame;
        this.moveDelayMs = moveDelayMs;
    }

    //
    @Override
    public void run() {
        while (!gameOver) {
            List<Sprite> sprites = palette.getSprites().stream()
                .filter(s -> s.state == blocks.BlockShapes.SpriteState.IN_PALETTE)
                .toList();

            if (sprites.isEmpty()) {
                SwingUtilities.invokeLater(() -> {
                    palette.replenish();
                    palette.doLayout(view.margin, view.margin + ModelInterface.height * view.cellSize, view.paletteCellSize);
                    view.repaint();
                });
                sleep(moveDelayMs);
                continue;
            }

            Sprite candidate = sprites.get(rand.nextInt(sprites.size()));

            boolean placed = false;
            for (int gx = 0; gx < ModelInterface.width && !placed; gx++) {
                for (int gy = 0; gy < ModelInterface.height && !placed; gy++) {
                    Piece piece = new Piece(candidate.shape, new blocks.BlockShapes.Cell(gx, gy));
                    if (model.canPlace(piece)) {
                        final Piece toPlace = piece;
                        SwingUtilities.invokeLater(() -> {
                            model.place(toPlace);
                            candidate.state = blocks.BlockShapes.SpriteState.PLACED;
                            palette.getSprites().remove(candidate);
                            palette.replenish();
                            palette.doLayout(view.margin, view.margin + ModelInterface.height * view.cellSize, view.paletteCellSize);
                            view.ghostShape = null;
                            view.repaint();
                            gameOver = model.isGameOver(palette.getShapesToPlace());
                            frame.setTitle("Blocks Puzzle Score: " + model.getScore() + (gameOver ? " Game Over!" : ""));
                        });
                        placed = true;
                    }
                }
            }
            sleep(moveDelayMs);
        }
    }

    // Before we implement the run method, we need a helper method otherwise actions taken will happen instantly and look very weird
    // So we need a sleep method to slow down the actions of the bot.
    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {}
    }
}
