package blocks;

import blocks.BlockShapes.Piece;
import blocks.BlockShapes.Shape;
import blocks.BlockShapes.Cell;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/*
First of the implementations using Sets
So, the occupied cells are found in the superClass StateSet

Blokudoku works if you complete a row or column, or a 3x3 region
So needs to check for these regions when placing a piece
 */

public class ModelSet extends StateSet implements ModelInterface {
    // implementing streak
    int streak = 0;
    boolean poppedLastTurn = false;

    Set<Cell> locations = new HashSet<>();
    List<Shape> regions = new RegionHelper().allRegions(); // Regions is a list of all the regions that would signify a "pop", a completed row, column or subsquare

    // we need a constructor to initialise the regions
    public ModelSet() {
        super();
        initialiseLocations();
    }
    // method implementations below ...

    public int getScore() {
        return score;
    }

    private void initialiseLocations() {
        // having all grid locations in a set is in line with the set based approach
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                locations.add(new Cell(i, j));
            }
        }
    }

    @Override
    public boolean canPlace(Piece piece) {
        // can be placed if the cells are not occupied i.e. not in the occupiedCells set
        // though each one must be within the bounds of the grid
        // use a stream to check if all the cells are not occupied
        // todo: implement, done
        List<Cell> pieceCells = piece.cells();
        return pieceCells.stream().allMatch(cell ->
                cell.x() >= 0 && cell.x() < width && // width and height in modelinterface
                    cell.y() >= 0 && cell.y() < height && // If cell is within bounds of grid
                    !getOccupiedCells().contains(cell) // and not in occupiedcells list
        );
    }

    @Override
    public void place(Piece piece) { // piece is a shape and its location, and a shape is a set of cells
        // todo: implement, done
        // add the cells in the Piece to the occupiedCells set
        // then remove all the poppable regions
        // increment the score as function of the regions popped

        // part 1
        for (Cell cell : piece.cells()) {
            getOccupiedCells().add(cell);
        }


        //part 2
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
    // region is a shape that is a set of cells, removes cells from occupiedCells set
    public void remove(Shape region) {
        // todo: implement, done
        // remove the cells from the occupiedCells set
        for (Cell cell : region) {
            getOccupiedCells().remove(cell);
        }
    }

    // Check if a row, column or subsquare is complete, if occupiedCells contains all the cells in those set of regions
    @Override
    public boolean isComplete(Shape region) {
        // todo: implement, done
        // use a stream to check if all the cells in the region are occupied
        return region.stream().allMatch(getOccupiedCells()::contains);
    }

    @Override
    public boolean isGameOver(List<Shape> palettePieces) {
        // todo: implement, done
        // if any shape in the palette can be placed, the game is not over
        // use a helper function to check whether an indiviual shape can be placed anywhere
        // and

        for (Shape shape : palettePieces) {
            if (!canPlaceAnywhere(shape)) {
                return true;
            }
        }

        return false;
    }

    // So there needs to be a list of cells that aren't occupied
    // And it compares if the cells of the shape can fit in any of these locations
    // So we need to loop through every grid cell, and create a piece object with that location and shape
    // Then run canPlace on that piece and see if it returns true
    // However, if the cell is in the occupiedCells set, we can skip it
    // canPlace already checks for out of bounds and occupied cells so no need to do it again here
    public boolean canPlaceAnywhere(Shape shape) {
        // todo: implement, done
        // check if the shape can be placed anywhere on the grid
        // by checking if it can be placed at any loc

        //loop through every grid cell
        for (Cell loc : locations) {
            Piece piece = new Piece(shape, loc);
            if (canPlace(piece)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<Shape> getPoppableRegions(Piece piece) {
        // todo: implement, done

        // return the regions that would be popped if the piece is placed
        // to do this we need to iterate over the regions and check if the piece overlaps enough to complete it
        // i.e. we can make a new set of occupied cells and check if the region is complete
        // if it is complete, we add it to the list of regions to be popped

        //Create new set of occupied cells
        Set<Cell> newOccupiedCells = new HashSet<>(getOccupiedCells());
        newOccupiedCells.addAll(piece.cells());

        // Create list of regions to be popped
        List<Shape> completedList = new ArrayList<>();
        for (Shape region : regions) {
            if (region.stream().allMatch(newOccupiedCells::contains)) {
                completedList.add(region);
            }
        }

        return completedList;

    }

    @Override
    public Set<Cell> getOccupiedCells() {
        // todo: implement, done
        return occupiedCells;
    }
}
