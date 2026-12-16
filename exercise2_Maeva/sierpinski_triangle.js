const { Canvas } = require('./canvas');
const { draw_sierpinski } = require('./sierpinski');

const canvas = new Canvas(512, 512);      
draw_sierpinski(canvas, 0, 512, 512, 5);  

function sierpinskiTriangle(canvas, x, y, size, depth) {
    const height = size * Math.sqrt(3) / 2; //height of a equilateral triangle

    if (depth === 0 || size < 1) { 
        canvas.fill_triangle(x, y, size, height);
        return; // Draw the triangle
    }

    //Récursive case: draw three smaller triangles
    const half = size / 2;
    const heightHalf = height / 2;
    draw_sierpinski(canvas, x, y, half, depth - 1); // Bottom-left triangle
    draw_sierpinski(canvas, x + half, y, half, depth - 1); // Bottom-right triangle
    draw_sierpinski(canvas, x + half / 2, y - heightHalf, half, depth - 1); // Top triangle

    return canvas;
}

module.exports = { sierpinskiTriangle };

console.log(sierpinskiTriangle(canvas, 0, 512, 512, 5));

/* COMPLEXITY ANALYSIS:
For the Sierpinski triangle, with a depth of 5, the number of triangles drawn is 3^depth = 3^5 = 243. 
Each triangle requires a constant amount of work to draw, so the overall time complexity is O(3^depth). 
The space complexity is O(depth) due to the recursive call stack.
*/