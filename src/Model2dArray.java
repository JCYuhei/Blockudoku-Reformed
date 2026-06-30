package blocks;

/**
 * Logical model for the Blocks Puzzle
 * This handles the game logic, such as the grid, the pieces, and the rules for
 * placing pieces and removing lines and subgrids.
 * <p>
 * Note this has no dependencies on the UI or the game view, and no
 * concept of pixel-space or screen coordinates.
 * <p>
 * The standard block puzzle is on a 9x9 grid, so all placeable shapes will have
 * cells in that range.
 */

import blocks.BlockShapes.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Model2dArray extends State2dArray implements ModelInterface {
    List<Shape> regions = new RegionHelper().allRegions();
    // implementing streak
    int streak = 0;
    boolean poppedLastTurn = false;

    public Model2dArray() {
        grid = new boolean[width][height];
        // initially all cells are empty (false) - they would be by default anyway
        // but this makes it explicit
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < 9; j++) {
                grid[i][j] = false;
            }
        }
    }

    public int getScore() {
        return score;
    }

    // interestingly, for canPlace we could also use sets to store the occupied cells
    // and then check if the shape's cells intersect with the occupied cells

    public boolean canPlace(Piece piece) {
        // todo: implement, done
        // check if the shape can be placed at this loc
        for (Cell cell : piece.cells()) {
            // check bounds
            if (cell.x() < 0 || cell.x() >= width || cell.y() < 0 || cell.y() >= height) {
                return false;
            }
            // check if occupied
            if (getOccupiedCells().contains(cell)) {
                return false;
            }
        }
        return true;
    }

    // Learning from modelset, before we implement place we need to do isComplete
    // to do iscomplete we need to finish getoccupiedcells
    // We also need to complete getPoppapleRegions
    @Override
    public void place(Piece piece) {
        // todo: implement, done
        // Step 1, we need to change the grid to mark the piece's cells as true
        for (Cell cell : piece.cells()) {
            grid[cell.x()][cell.y()] = true;
        }
        //next we need to check for poppable regions and remove them
        List<Shape> poppableRegions = getPoppableRegions(piece);
        for (Shape region : poppableRegions) {
            remove(region);
        }

        // implementing streak
        int popped = poppableRegions.size();
        if (popped > 0) {
            if (poppedLastTurn) {
                streak++;
            } else {
                streak = 1;
            }
            poppedLastTurn = true;

            int base = popped * 9;
            int bonus = base * streak;
            score += bonus;
        } else {
            poppedLastTurn = false;
            streak = 0;
        }
    }

    @Override
    public void remove(Shape region) {
        // todo: implement, done
        for (Cell cell : region) {
            grid[cell.x()][cell.y()] = false;
        }
    }

    public boolean isComplete(Shape region) {
        // todo: implement, done
        // check if the shape is complete, i.e. all cells are occupied
        return region.stream().allMatch(cell -> getOccupiedCells().contains(cell));
    }

    private boolean wouldBeComplete(Shape region, List<Cell> toAdd) {
        // todo: implement, done
        // check if the shape is complete, i.e. all cells are occupied

        // Check if all cells in the region are either occupied or in the toAdd list
        return region.stream().allMatch(cell ->
                getOccupiedCells().contains(cell) ||
                        toAdd.contains(cell)
        );
    }

    // To implement this we need canPlaceAnywhere
    // Returns true if game is over otherwise false if it isn't
    // Its backwards to model2Dset
    @Override
    public boolean isGameOver(List<Shape> palettePieces) {
        // todo: implement, done
        // if any shape in the palette can be placed, the game is not over
        for (Shape shape : palettePieces) {
            if (canPlaceAnywhere(shape)) {
                return false;
            }
        }
        return true;
    }

    // needs to loop through every grid location
    // Skip if grid location is false, which is done in canPlace
    // return true if canPlace returns true for any location
    public boolean canPlaceAnywhere(Shape shape) {
        // todo: implement, done
        // check if the shape can be placed anywhere on the grid
        // by checking if it can be placed at any loc
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Piece piece = new Piece(shape, new Cell(x, y));
                if (canPlace(piece)) {
                    return true;
                }
            }
        }
        return false;
    }

    // To implement this we need isComplete and wouldBeComplete (?)
    @Override
    public List<Shape> getPoppableRegions(Piece piece) {
        // todo: implement, done
        // iterate over the regions
        List<Shape> poppable = new ArrayList<>();
        for (Shape region : regions) {
            if (isComplete(region) || wouldBeComplete(region, piece.cells())) {
                poppable.add(region);
            }
        }
        return poppable;
    }

    // Loop through the grid and see which ones are true
    @Override
    public Set<Cell> getOccupiedCells() {
        // todo: implement, done
        Set<Cell> occupiedCells = new HashSet<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y]) {
                    occupiedCells.add(new Cell(x, y));
                }
            }
        }
        return occupiedCells;
    }
}

