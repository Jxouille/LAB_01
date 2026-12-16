const { Canvas } = require('./canvas');
const { draw_tree } = require('./tree');

const canvas = new Canvas(512, 512);         
draw_tree(canvas, 256, 511, 140, 90, 10);

const branch_angle = 30; // Angle between branches in degrees
const ratio = 0.7; // Ratio of branch length reduction

function draw_tree(canvas, x, y, length, angle, depth) {
    const radians = angle * (Math.PI / 180); // Convert angle to radians
    const x_end = x + length * Math.cos(radians); // Calculate the end x-coordinate of the branch
    const y_end = y - length * Math.sin(radians); // Calculate the end y-coordinate of the branch
    canvas.draw_line(x, y, x_end, y_end); // Draw the branch

    if (depth > 0) {
        // Draw left branch
        draw_tree(canvas, x_end, y_end, length * ratio, angle - branch_angle, depth - 1);
        // Draw right branch
        draw_tree(canvas, x_end, y_end, length * ratio, angle + branch_angle, depth - 1);
    }
    return canvas; // Return the canvas buffer after drawing the tree
}

module.exports = { draw_tree };

