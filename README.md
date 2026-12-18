# LAB 7 – More Recursive Algorithms and Structures

II.2415 – Advanced Algorithms and Programming, A2 S4 2025/2026

**Team T03:** Maéva Roncey, Charles Rauseo, Axel Steinhart

This branch contains **exercise 2 (Fractal Drawing)**. There are three versions, one per team member.

---

## Exercise 2: Fractal Drawing – Recursive Shapes

- **Description**: draws self-similar shapes with recursive functions, then measures their fractal dimension.
  - `draw_sierpinski(canvas, x, y, size, depth)`: at depth 0, draws a triangle; otherwise draws 3 Sierpinski triangles of half the size.
  - `draw_tree(canvas, x, y, length, angle, depth)`: draws a branch, then 2 branches at ±30° with a length multiplied by 0.7.
  - `fractal_dimension(fractal_image, box_sizes)`: counts the boxes that contain part of the fractal for each box size. The slope of log(count) against log(1/size) is the dimension.

### Maéva's version (JavaScript)

| File | Content |
| --- | --- |
| `exercise2_Maeva/sierpinski_triangle.js` | `sierpinskiTriangle`: starts from the bottom-left corner, stops at depth 0 or when `size < 1`. Demo: 512 × 512 canvas, depth 5 |
| `exercise2_Maeva/tree.js` | `draw_tree`: angle in degrees, draws the branch before testing the depth, so the leaves are drawn. Demo: first branch of 140 pixels, depth 10 |
| `exercise2_Maeva/fractalDimension.js` | Box counting, linear regression, and log-log plot saved as an SVG file |

`fractalDimension.js` is split into small functions:

- `box_contains_fractal`: checks one box and stops at the first drawn pixel.
- `count_boxes`: counts the boxes that contain part of the fractal.
- `linear_regression`: returns the slope and the intercept of the least squares line.
- `fractal_dimension`: removes duplicate box sizes and throws an error if fewer than 2 sizes remain or if a size is not a positive integer. Returns a `null` dimension for an empty image.
- `save_fractal_dimension_results`: draws the points and the regression lines of several fractals on the same plot.

Needs Node.js. `sierpinski_triangle.js` and `tree.js` also need `canvas.js`, and `sierpinski_triangle.js` needs `sierpinski.js`.

### Axel's version (Python)

File: `exercice2_Axel.py`

- `draw_sierpinski`: starts from the top vertex, stops at depth 0 and returns the number of triangles.
- `draw_tree`: angle in radians. At depth 0 it stops without drawing, so depth 8 draws 2^8 − 1 = 255 branches.
- `fractal_dimension`: goes through the NumPy image box by box, then computes the slope with the least squares formula.

```bash
pip install numpy matplotlib
python exercice2_Axel.py
```

The three demos are between `'''`. Remove the quotes around a demo to display its result.

### Charles's version (Python)

File: `exercice2_Charles.py`

- `draw_sierpinski`: starts from the middle of the base, stops at depth 0 or when `size < 2`, and returns the number of triangles. The size limit prevents a crash with a very large depth.
- `draw_tree`: angle in degrees, draws the leaves and returns the number of lines.
- `fractal_dimension`: for each drawn pixel, adds its box to a set. The number of boxes is the size of the set, so empty areas are never visited again. Returns `None` for an empty image or fewer than 2 different box sizes.

```bash
pip install numpy matplotlib
python exercice2_Charles.py
```

This runs the tests, then displays the Sierpinski triangle, the log-log plot and the tree.

### Comparison

| | Maéva | Axel | Charles |
| --- | --- | --- | --- |
| Language | JavaScript | Python | Python |
| Sierpinski: meaning of `(x, y)` | bottom-left corner | top vertex | middle of the base |
| Sierpinski: stops when | `depth = 0` or `size < 1` | `depth = 0` | `depth = 0` or `size < 2` |
| Tree: lines drawn for depth d | 2^(d+1) − 1 | 2^d − 1 | 2^(d+1) − 1 |
| Dimension: method | tests every box, stops at the first drawn pixel | tests every box | set of the boxes of the drawn pixels |

### Complexity analysis

`d` = depth, `W × H` = image size, `P` = number of drawn pixels, `k` = number of box sizes.

| Function | Time | Space |
| --- | --- | --- |
| `draw_sierpinski` | O(3^d) | O(d), recursion stack |
| `draw_tree` | O(2^d) | O(d), recursion stack |
| `fractal_dimension` (Maéva, Axel) | O(k × W × H) | O(k) |
| `fractal_dimension` (Charles) | O(W × H + k × P) | O(P + k) |

### Questions

1. **For Sierpinski depth 5, how many small triangles are drawn?** Each level multiplies the number of triangles by 3, so there are 3^5 = **243** triangles.
2. **What is the fractal dimension of a straight line? Of a filled square?** When the box size is divided by 2, a line needs 2 times more boxes (D = log 2 / log 2 = **1**) and a filled square needs 4 times more (D = log 4 / log 2 = **2**).

### Results

| Test | Axel | Charles | Theory |
| --- | --- | --- | --- |
| Sierpinski, depth 5 | 243 | 243 | 243 |
| Dimension of a straight line | 1.0 | 1.0 | 1 |
| Dimension of a filled square | 2.0 | 2.0 | 2 |
| Dimension of Sierpinski, depth 6, 512 × 512 image | 1.582 | 1.518 | log 3 / log 2 ≈ 1.585 |

The measured dimension of Sierpinski is an approximation: it depends on the box sizes and on the position of the triangle on the grid.

**Edge cases tested (Charles's version):** depth 0, negative depth, size 0, length 0, depth 100 with size 64 (729 triangles, no crash), empty image, only one box size, same box size twice.
