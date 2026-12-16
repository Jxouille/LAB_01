import math
import sys

import numpy as np
import matplotlib 
from matplotlib import pyplot as plt  


def draw_sierpinski(canvas, x, y, size, depth):
    height = size * math.sqrt(3) / 2

    if depth == 0:
        triangle = np.array([[x, y],
                             [x + size / 2, y + height],
                             [x - size / 2, y + height]])
        canvas.fill(triangle[:, 0], triangle[:, 1], color='black')
        return 1
    count = 0
    count += draw_sierpinski(canvas, x, y, size / 2, depth - 1)                         
    count += draw_sierpinski(canvas, x - size / 4, y + height / 2, size / 2, depth - 1) 
    count += draw_sierpinski(canvas, x + size / 4, y + height / 2, size / 2, depth - 1)  
    return count


# draw_sierpinski(plt, 0, 0, 1, 5) 243 triangles  3^5
'''
n = draw_sierpinski(plt, 0, 0, 1, 5)
print("Nombre de triangles :", n)
plt.gca().set_aspect('equal')
plt.show()
'''

def draw_tree(canvas, x, y, length, angle, depth):
    if depth == 0:
        return 1
    x_end = x - length * math.cos(angle)
    y_end = y - length * math.sin(angle)
    canvas.plot([x, x_end], [y, y_end], color='black')
    count = 1
    count += draw_tree(canvas, x_end, y_end, length * 0.7, angle + math.pi / 6, depth - 1)
    count += draw_tree(canvas, x_end, y_end, length * 0.7, angle - math.pi / 6, depth - 1)
    return count


 # draw_tree(plt, 0, 0, 1, math.pi / 2, 8)  2^8 - 1 = 255 branches
'''
m = draw_tree(plt, 0, 0, 1, math.pi / 2, 8)
print("Nombre de branches :", m)
plt.gca().set_aspect('equal')
plt.show()
'''

def fractal