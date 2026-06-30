package blocks;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import blocks.BlockShapes.Sprite;
import blocks.BlockShapes.PixelLoc;
import blocks.BlockShapes.SpriteState;
import blocks.BlockShapes.Piece;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
/*
Controller class handles mouse inputs and updates the graphics of the game
Detects when the user clicks via palette.getSprite and sets selectedSprite
Drags it around with mouseDragged
and with mousereleased, you place it on the board using model.place if model.canPlace is true
then u update the title and repaint the view
 */


public class Controller extends MouseAdapter {
    GameView view;
    ModelInterface model;
    Palette palette;
    JFrame frame;
    Sprite selectedSprite = null;
    Piece ghostShape = null;
    String title = "Blocks Puzzle";
    boolean gameOver = false;

    // implementing the AI mode
    AIPlayer aiPlayer;

    //Implementing Special Feature: Time Mode
    boolean timedMode = false; // true if this mode is selected
    int timerSeconds = 40;     // starting time
    Timer gameTimer;           // Swing timer

    public Controller(GameView view, ModelInterface model, Palette palette, JFrame frame, boolean aiMode, boolean timedMode) {
        this.view = view;
        this.model = model;
        this.palette = palette;
        this.frame = frame;
        frame.setTitle(title);
        this.timedMode = timedMode;
        // force palette to do a layout
        palette.doLayout(view.margin, view.margin + ModelInterface.height * view.cellSize, view.paletteCellSize);
        System.out.println("Palette layout done: " + palette.sprites);

        // AI Mode setup
        if (aiMode) {
            view.removeMouseListener(this);
            view.removeMouseMotionListener(this);

            aiPlayer = new AIPlayer(model, palette, view, frame, 500);
            Thread aiThread = new Thread(aiPlayer);
            aiThread.setDaemon(true);
            aiThread.start();
        }


    }

    public void mousePressed(MouseEvent e) {
        // just call the model to try a piece selection given
        // this coordinate, and any other details such as margin and cell size
        // implementation of this method is provided, but you need to make the other controller methods work
        // see todos below
        System.out.println("Mouse pressed: " + e);
        PixelLoc loc = new PixelLoc(e.getX(), e.getY());
        selectedSprite = palette.getSprite(loc, view.paletteCellSize);
        if (selectedSprite == null) {
            return;
        }
        selectedSprite.state = SpriteState.IN_PLAY;
        System.out.println("Selected sprite: " + selectedSprite);
        view.repaint();
    }

    // Similar to mousePressed, but now you have to drag the block
    // So it needs the if selectedSprit is null check
    // and then update the sprite location to follow the mouse
    //mouse dragged happens after mousePresed so selectedSprite should already be set

    //need to set ghostPiece to show where the piece would be placed
    public void mouseDragged(MouseEvent e) {
        // todo: implement, done
        if (selectedSprite == null) {
            return;
        }

        // The selectedsprites px, py identifies the top left of the sprite
        // We need to update it to follow the mouse using e, but doing simply e would make the cursor attach to the top left of the sprite
        // So we offset it to try and center the sprite on the cursor, but to do that we need to know the size of the sprite in pixels
        // To calculate it, you need to use stream to get a stream of cells, then with those cells, collect the distinct x and y coordinates and count them then multiple them by the paletteCellSize and then divide by 2
        selectedSprite.px = (int) (e.getX() - (selectedSprite.shape.stream().map(cell -> cell.x()).distinct().count() * view.paletteCellSize) / 2);
        selectedSprite.py = (int) (e.getY() - (selectedSprite.shape.stream().map(cell -> cell.y()).distinct().count() * view.paletteCellSize) / 2);
        System.out.println("Dragging sprite to: " + selectedSprite.px + ", " +
                selectedSprite.py);

        // implement ghostshape and update its visuals in the view
        ghostShape = selectedSprite.snapToGrid(view.margin, view.cellSize);
        view.ghostShape = ghostShape;
        System.out.println("Updated ghost shape: " + ghostShape);

        view.repaint(); // Repains updates the visuals

    }


    // Check if a sprite is selected, so no value return
    // use model.canPlace to see if the piece can be placed
    // if it can, use model.place to place it
    // update the sprite state to PLACED
    // if it cannot be placed, return the sprite to the palette
    // finally, check if the game is over using model.isGameOver
    // update the title with the score and whether the game is over
    public void mouseReleased(MouseEvent e) {
        // todo: implement
        // update the title with the score and whether the game is over

        if (selectedSprite == null) {return;}

        // a piece is a shape located at a grid location
        Piece piece = selectedSprite.snapToGrid(view.margin, view.cellSize);
        if (model.canPlace(piece)) {
            model.place(piece);
            selectedSprite.state = SpriteState.PLACED;
            System.out.println("Placed piece: " + piece);

            if (timedMode) {
                timerSeconds += 1; // only 2 seconds to encourage fast decision making for max benefits
            }

            palette.getSprites().remove(selectedSprite); // remove placed sprite from palette
            // First replenish pallette if needed then check gameover because if we don't have any pieces isGameOver won't work as intended
            palette.replenish();
            palette.doLayout(view.margin, view.margin + ModelInterface.height * view.cellSize, view.paletteCellSize);
            gameOver = model.isGameOver(palette.getShapesToPlace());
            System.out.println("Game over status: " + gameOver);

        } else {
            // return to palette
            selectedSprite.state = SpriteState.IN_PALETTE;
            // View margin is "starting from the left margin(side)" in terms of x coord in pixels, or starting from top for y
            // modelInterface is hte number of grid rows (height of grid) x by cellsize which is the total pixel of a height of thr grid cell
            // view margin is the space above the grid
            palette.doLayout(view.margin, view.margin + ModelInterface.height * view.cellSize, view.paletteCellSize);
            System.out.println("Cannot place piece, returning to palette: " + selectedSprite);
        }
        selectedSprite = null; // clear selected sprite
        ghostShape = null; // clear ghost shape
        view.ghostShape = null;
        frame.setTitle(getTitle());
        view.repaint();
    }

    // Timer feature method
    private void startTimer() {
        gameTimer = new Timer(1000, e -> {
            timerSeconds--;
            frame.setTitle(getTitle());
            view.repaint();
            if (timerSeconds <= 0) {
                gameOver = true;
                gameTimer.stop();
                JOptionPane.showMessageDialog(frame, "Time's up! Final Score: " + model.getScore());
            }
        });

        gameTimer.start();
    }

    private String getTitle() {
        // make the title from the base title, score, and add GameOver if the game is over
        String title = this.title + " Score: " + model.getScore();
        if (timedMode) {
            title += " | Time: " + timerSeconds + "s";
        }
        if (gameOver) {
            timerSeconds = 0;
            title += " | Game Over!";
        }
        return title;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        int mode = JOptionPane.showOptionDialog(null, "Select game mode:", "Blocks Puzzle",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
            new String[]{"Human Mode", "AI Mode", "Timed Mode"}, "Human Mode"
        );

        if (mode == JOptionPane.CLOSED_OPTION) {
            System.exit(0);   // or simply return; if appropriate
        }

        boolean aiMode = false;
        boolean timedMode = false;
        switch(mode) {
            case 1 -> aiMode = true;
            case 2 -> timedMode = true;
        }

        ModelInterface model = new ModelSet();
    //    ModelInterface model = new Model2dArray();
        Palette palette = new Palette();
        GameView view = new GameView(model, palette);
        Controller controller = new Controller(view, model, palette, frame, aiMode, timedMode);

        if (!aiMode) {
            view.addMouseListener(controller);
            view.addMouseMotionListener(controller);
        }

        frame.add(view);
        frame.pack();
        frame.setVisible(true);

        if (timedMode) {
            controller.startTimer();
        }

    }
}
