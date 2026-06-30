package blocks;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

import blocks.BlockShapes.Shape;
import blocks.BlockShapes.ShapeSet;
import blocks.BlockShapes.SpriteState;
import blocks.BlockShapes.Sprite;
import blocks.BlockShapes.PixelLoc;

// Explaining how the pallet class works
/*
pallette implements the shapes which players must drag and drop
nShapes is a bit unclear, its number of shapes (that are currently in the pallette?)
because then shapes is an arraylist of shapes, and sprites is a list of sprites
so maybe you use nShapes to limit the number of shapes in the pallette at any one time?
 */

/*
First we need to understand sprites and shapes
Shapes are the actual block shapes that can be placed on the board
Sprites are the visual representations of these shapes in the palette
So, the Palette class manages a collection of shapes and their corresponding sprites
Sprites have states
IN_PALETTE means the sprite is in the palette and available to be clicked on
IN_PLAY means its being dragged
PLACED means placed

So to clarify, the SHAPES are the actual block shapes
the SPRITES are like the instantiations of these SHAPES INTO the palette
so we cannot "use" the SHAPES unless they are "turned" into SPRITES

Sprites contain shape, state and pixel location x and y
 */

public class Palette {
    ArrayList<Shape> shapes = new ArrayList<>(); // I am assuming this is all the possible shapes that can be used, that we randomly select nShapes from
    List<Sprite> sprites; // And therefore by logic, this is the list of sprites that the user can SELECT from (which in this case is only 3 at a time)
    int nShapes = 3;

    public Palette() {
        shapes.addAll(new ShapeSet().getShapes());
        sprites = new ArrayList<>();
        replenish();
    }

    public ArrayList<Shape> getShapes() {
        return shapes;
    }

    // return the shapes that are currently in the palette to be placed
    // So should check if sprites are inpallete or inplay
    public ArrayList<Shape> getShapesToPlace() {
        // todo: implement, done
        // return a list of shapes that are in the palette - could use streams to filter this
        return sprites.stream().filter(sprite -> sprite.state == SpriteState.IN_PALETTE || sprite.state == SpriteState.IN_PLAY)
                .map(sprite -> sprite.shape)//gets shape object from each sprite
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));//conv to arraylist
    }

    public List<Sprite> getSprites() {
        return sprites;
    }

    // if we have a sprite that contains the point (px, py), return it
    // and the size of the cells - the sprite location is already in pixel coordinates
    public Sprite getSprite(PixelLoc mousePoint, int cellSize) {
        // todo: implement, done
        for (Sprite sprite : sprites) {
            if (sprite.contains(mousePoint, cellSize)) {
                return sprite;
            }
        }
        return null;
    }

    private int nReadyPieces() {
        int count = 0;
        for (Sprite sprite : sprites) {
            if (sprite.state == SpriteState.IN_PALETTE || sprite.state == SpriteState.IN_PLAY) {
                count++;
            }
        }
        System.out.println("nReadyPieces: " + count);
        return count;
    }

    // Assuming the sprites are displayed starting at coord x0 y0
    // and then u use cellsize to space them out
    public void doLayout(int x0, int y0, int cellSize) {
        // todo: implement, done
        // layout the sprites in the palette

        int currentX = x0;
        for (Sprite sprite : sprites) {
            sprite.px = currentX;
            sprite.py = y0;
            currentX += cellSize * 4; // increase the spacing of sprites
        }
    }

    public void replenish() {
        // todo: implement
        if (nReadyPieces() > 0) {
            return;
        }
        // clear the sprites and add new randomly selected shapes
        sprites.clear();

        for (int i = 0; i < nShapes; i++) {
            int randomIndex = (int) (Math.random() * shapes.size());// math.random gives a double between 0 and 1
            Shape shape = shapes.get(randomIndex);
            Sprite sprite = new Sprite(shape, 0, 0); // initial pixel location will be set in doLayout
            sprites.add(sprite);
        }

        System.out.println("Replenished: " + sprites);
    }

    public static void main(String[] args) {
        Palette palette = new Palette();
        System.out.println(palette.shapes);
        System.out.println(palette.sprites);
        palette.doLayout(0, 0, 20);
        System.out.println(palette.sprites);
    }
}
