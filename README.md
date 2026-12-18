# LAB 7 – More Recursive Algorithms and Structures

II.2415 – Advanced Algorithms and Programming, A2 S4 2025/2026

**Team T03:** Maéva Roncey, Charles Rauseo, Axel Steinhart

### Repartition of exercises

- exercise 1 (Divide & Conquer): TO COMPLETE
- exercise 2 (Fractal Drawing): Maéva Roncey, Charles Rauseo and Axel Steinhart (one version each)
- exercise 3 (Procedural Generation): TO COMPLETE
- final integration: TO COMPLETE

### Files

| File | Author | Content |
| --- | --- | --- |
| `exercice2_Axel.py` | Axel Steinhart | Sierpinski triangle, tree, fractal dimension (Python) |
| `exercise2_Maeva/sierpinski_triangle.js` | Maéva Roncey | Sierpinski triangle (JavaScript) |
| `exercise2_Maeva/tree.js` | Maéva Roncey | Recursive tree (JavaScript) |
| `exercise2_Maeva/fractalDimension.js` | Maéva Roncey | Box counting, linear regression, log-log plot (JavaScript) |
| TO COMPLETE | Charles Rauseo | Code not pushed yet |

### How to run

**Axel's version** needs Python 3, NumPy and Matplotlib:

```bash
pip install numpy matplotlib
python exercice2_Axel.py
```

The three demos are commented out between `'''`. Remove the quotes around a demo to display its result.

**Maéva's version** needs Node.js. Commands: TO COMPLETE

**Charles's version:** TO COMPLETE

---

## Exercise 2: Fractal Drawing – Recursive Shapes

- **Description**: draws self-similar shapes with recursive functions, then measures their fractal dimension.
  - `draw_sierpinski(canvas, x, y, size, depth)`: at depth 0, draws a triangle; otherwise draws 3 Sierpinski triangles of half the size.
  - `draw_tree(canvas, x, y, length, angle, depth)`: draws a branch, then 2 branches at ±30° with a length multiplied by 0.7.
  - `fractal_dimension(fractal_image, box_sizes)`: counts the boxes that contain part of the fractal for each box size. The slope of log(count) against log(1/size) is the dimension.

### Differences between the three versions

| | Axel | Maéva | Charles (pseudo-code) |
| --- | --- | --- | --- |
| Sierpinski: meaning of `(x, y)` | top vertex | bottom-left corner | middle of the base |
| Sierpinski: stops when | `depth = 0` | `depth = 0` or `size < 1` | `depth = 0` or `size < 2` |
| Tree: at `depth = 0` | draws nothing | draws the leaf | draws the leaf |
| Dimension: box counting | tests every box of the grid | tests every box, stops at the first drawn pixel | puts the box of each drawn pixel in a set |

### Complexity analysis

`d` = depth, `W × H` = image size, `P` = number of drawn pixels, `k` = number of box sizes.

| Function | Time | Space |
| --- | --- | --- |
| `draw_sierpinski` | O(3^d) | O(d), recursion stack |
| `draw_tree` | O(2^d) | O(d), recursion stack |
| `fractal_dimension` (Axel, Maéva) | O(k × W × H) | O(k) |
| `fractal_dimension` (Charles) | O(W × H + k × P) | O(P + k) |

### Questions

1. **For Sierpinski depth 5, how many small triangles are drawn?** Each level multiplies the number of triangles by 3, so there are 3^5 = **243** triangles.
2. **What is the fractal dimension of a straight line? Of a filled square?** When the box size is divided by 2, a line needs 2 times more boxes (D = log 2 / log 2 = **1**) and a filled square needs 4 times more (D = log 4 / log 2 = **2**).

### Results measured with Axel's version

| Test | Result | Theory |
| --- | --- | --- |
| Sierpinski, depth 5 | 243 triangles | 243 |
| Dimension of Sierpinski, depth 6, 512 × 512 image | 1.582 | log 3 / log 2 ≈ 1.585 |
| Dimension of a straight line | 1.0 | 1 |
| Dimension of a filled square | 2.0 | 2 |

---

## Exercise 1: Divide & Conquer – Spatial Splitting

TO COMPLETE

## Exercise 3: Procedural Generation – Recursive Patterns

TO COMPLETE

## Final Integration: Recursive Pattern Generator

TO COMPLETE
