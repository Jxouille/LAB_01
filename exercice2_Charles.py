import math

import numpy as np
from matplotlib import pyplot as plt


# (x, y) = middle of the base, size = side length, y goes down
# Returns the number of small triangles drawn
def draw_sierpinski(canvas, x, y, size, depth):
    if size <= 0 or depth < 0:
        return 0
    height = size * math.sqrt(3) / 2

    # Base case: last level, or triangle too small to see
    if depth == 0 or size < 2:
        canvas.fill([x - size / 2, x + size / 2, x], [y, y, y - height],
                    color='black', linewidth=0)
        return 1

    # Recursive case: 3 triangles, half the size
    left = draw_sierpinski(canvas, x - size / 4, y, size / 2, depth - 1)
    right = draw_sierpinski(canvas, x + size / 4, y, size / 2, depth - 1)
    top = draw_sierpinski(canvas, x, y - height / 2, size / 2, depth - 1)
    return left + right + top


# angle in degrees (90 = up)
# Returns the number of lines drawn
def draw_tree(canvas, x, y, length, angle, depth):
    if length <= 0 or depth < 0:
        return 0
    x_end = x + length * math.cos(math.radians(angle))
    y_end = y - length * math.sin(math.radians(angle))
    canvas.plot([x, x_end], [y, y_end], color='black', linewidth=1)

    if depth == 0:  # leaf
        return 1

    count = 1
    for turn in (30, -30):
        count += draw_tree(canvas, x_end, y_end, length * 0.7, angle + turn, depth - 1)
    return count


# Returns the points (log(1/s), log(number of boxes)), one per box size
def count_boxes(fractal_image, box_sizes):
    rows, cols = np.nonzero(fractal_image)
    pixels = list(zip(cols.tolist(), rows.tolist()))
    if not pixels:
        return []
    points = []
    for s in sorted(set(box_sizes)):
        boxes = set()  # a set ignores duplicates
        for px, py in pixels:
            boxes.add((px // s, py // s))
        points.append((math.log(1 / s), math.log(len(boxes))))
    return points


# fractal_image = 2D array of booleans (True = drawn pixel)
# canvas (optional) = where to plot log(count) against log(1/size)
# Returns the slope of the least squares line, or None if it cannot be computed
def fractal_dimension(fractal_image, box_sizes, canvas=None):
    points = count_boxes(fractal_image, box_sizes)
    if len(points) < 2:
        return None

    mean_x = sum(x for x, _ in points) / len(points)
    mean_y = sum(y for _, y in points) / len(points)
    num = sum((x - mean_x) * (y - mean_y) for x, y in points)
    den = sum((x - mean_x) ** 2 for x, _ in points)
    slope = num / den

    if canvas is not None:
        xs = [x for x, _ in points]
        canvas.plot(xs, [y for _, y in points], 'o', color='black')
        canvas.plot(xs, [mean_y + slope * (x - mean_x) for x in xs], color='red')
        canvas.set_xlabel('log(1/size)')
        canvas.set_ylabel('log(count)')
        canvas.set_title(f'Slope = {slope:.3f}')
    return slope


# Empty 512 x 512 drawing, (0, 0) = top-left corner
def new_canvas():
    fig = plt.figure(figsize=(5.12, 5.12), dpi=100)
    ax = fig.add_axes([0, 0, 1, 1])
    ax.set_xlim(0, 512)
    ax.set_ylim(512, 0)
    ax.axis('off')
    return fig, ax


# Converts a drawing into a 2D array of booleans
def to_image(fig):
    fig.canvas.draw()
    return np.asarray(fig.canvas.buffer_rgba())[:, :, :3].mean(axis=2) < 128


def run_tests():
    sizes = [2, 4, 8, 16, 32, 64]
    fig, ax = new_canvas()

    assert draw_sierpinski(ax, 256, 500, 512, 0) == 1
    assert draw_sierpinski(ax, 256, 500, 512, 1) == 3
    assert draw_sierpinski(ax, 256, 500, 512, 5) == 243
    assert draw_sierpinski(ax, 256, 500, 0, 3) == 0        # size 0
    assert draw_sierpinski(ax, 256, 500, 512, -1) == 0     # negative depth
    assert draw_sierpinski(ax, 256, 500, 64, 100) == 729   # huge depth, no crash

    assert draw_tree(ax, 256, 500, 140, 90, 0) == 1
    assert draw_tree(ax, 256, 500, 140, 90, 1) == 3
    assert draw_tree(ax, 256, 500, 140, 90, 5) == 63
    assert draw_tree(ax, 256, 500, 0, 90, 5) == 0          # length 0
    assert draw_tree(ax, 256, 500, 140, 90, -1) == 0       # negative depth
    plt.close(fig)

    empty = np.zeros((512, 512), dtype=bool)
    line = empty.copy()
    line[0] = True
    square = np.ones((512, 512), dtype=bool)
    assert math.isclose(fractal_dimension(line, sizes), 1)
    assert math.isclose(fractal_dimension(square, sizes), 2)
    assert fractal_dimension(empty, sizes) is None         # empty image
    assert fractal_dimension(line, [4]) is None            # only one box size
    assert fractal_dimension(line, [4, 4]) is None         # same size twice
    print("All 16 tests passed")


if __name__ == "__main__":
    run_tests()

    fig, ax = new_canvas()
    print("Sierpinski, depth 6:", draw_sierpinski(ax, 256, 480, 512, 6), "triangles")
    image = to_image(fig)

    fig, ax = plt.subplots()
    print("Fractal dimension:", round(fractal_dimension(image, [2, 4, 8, 16, 32, 64], ax), 3))

    fig, ax = new_canvas()
    print("Tree, depth 8:", draw_tree(ax, 256, 500, 140, 90, 8), "lines")

    plt.show()
