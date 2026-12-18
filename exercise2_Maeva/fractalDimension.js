const fs = require('fs');

function box_contains_fractal(image, left, top, size) {
    const right = Math.min(left + size, image.width);
    const bottom = Math.min(top + size, image.height);
    for (let y = top; y < bottom; y++) {
        for (let x = left; x < right; x++) {
            if (image.get_pixel(x, y) === 1) { // Assuming 1 represents a non-empty pixel
                return true; // Found a non-empty pixel in the box
            }
        }
    }
    return false;
}

function count_boxes(image, size) {
    let count = 0;
    for (let top = 0; top < image.height; top += size) {
        for (let left = 0; left < image.width; left += size) {
            if (box_contains_fractal(image, left, top, size)) {
                count++;
            }
        }
    }
    return count;
}

function linear_regression(points) { 
    const n = points.length;
    let sum_x = 0, sum_y = 0, sum_xy = 0, sum_xx = 0;
    for (const [x, y] of points) {
        sum_x += x;
        sum_y += y;
        sum_xy += x * y;
        sum_xx += x * x;
    }
    const slope = (n * sum_xy - sum_x * sum_y) / (n * sum_xx - sum_x * sum_x);
    const intercept = (sum_y - slope * sum_x) / n;
    return { slope, intercept };
}

function fractal_dimension(fractal_image, box_sizes) {
    const sizes = [...new Set(box_sizes)];
    if (sizes.length < 2) {
        throw new Error("At least two unique box sizes are required");
    }
    if (sizes.some((s) => !Number.isInteger(s) || s < 1)) {
        throw new Error("All box sizes must be positive integers");
    }

    const points = [];
    for (const size of sizes) {
        const count = count_boxes(fractal_image, size);
        if (count === 0) {return {dimension: null, intercept: null, points: []};}
        points.push({size, count, x: Math.log(1/size), y: Math.log(count)});
    }
    const { slope, intercept } = linear_regression(points);
    return { dimension: slope, intercept, points };
}

function save_fractal_dimension_results(path, curves) {
    const W = 640, H = 420, left = 60, right = 20, top = 20, bottom = 50;
    const all = curves.flatMap((c) => c.results.points);
    const x_min = Math.min(...all.map((p) => p.x));
    const x_max = Math.max(...all.map((p) => p.x));
    const y_max = Math.max(...all.map((p) => p.y));
    const px = (x) => left + (x - x_min) / (x_max - x_min) * (W - left - right);
    const py = (y) => H - bottom - (y / y_max) * (H - top - bottom);
    const text = (x, y, s, extra = '') => `<text x="${x}" y="${y}" font-size="12" fill="black">${s}${extra}</text>`;

    const out = [`<svg width="${W}" height="${H}" xmlns="http://www.w3.org/2000/svg"> font-family="Arial" font-size="13">`,
        `<rect width="${W}" height="${H}" fill="white"/>`];
    for (let x = x_min; x <= x_max; x ++) {
        out.push(`<line x1="${px(x)}" y1="${top}" x2="${px(x)}" y2="${H - bottom}" stroke="#e3e3e3"/>`);
        out.push(text(px(x), H - bottom + 18, x, 'text-anchor="middle"'));
    }
    for (let y = 0; y <= y_max; y += 2) {
        out.push(`<line x1="${left}" y1="${py(y)}" x2="${W - right}" y2="${py(y)}" stroke="#e3e3e3"/>`);
        out.push(text(left - 8, py(y) + 4, y, 'text-anchor="end"'));
    }
    out.push(text((left + W - right) / 2, H - 10, 'log(1 / size)', 'text-anchor="middle"'));
    out.push(text(0, 0, 'log(count)', `text-anchor="middle" transform="translate(18 ${(H - bottom + top) / 2}) rotate(-90)"`));
    curves.forEach(({ name, color, result }, i) => {
        const xs = result.points.map((p) => p.x);
        const a = Math.min(...xs), b = Math.max(...xs);
        const line = (x) => result.dimension * x + result.intercept;
        out.push(`<line x1="${px(a)}" y1="${py(line(a))}" x2="${px(b)}" y2="${py(line(b))}" stroke="${color}" stroke-width="2"/>`);
        for (const p of result.points) out.push(`<circle cx="${px(p.x)}" cy="${py(p.y)}" r="4" fill="${color}"/>`);
        out.push(`<circle cx="${left + 16}" cy="${top + 16 + i * 20}" r="5" fill="${color}"/>`);
        out.push(text(left + 28, top + 21 + i * 20, `${name}: slope = ${result.dimension.toFixed(3)}`));
    });
    out.push('</svg>');
    fs.writeFileSync(path, out.join('\n'));
}

module.exports = { count_boxes, linear_regression, fractal_dimension, save_loglog_plot };

/* COMPLEXITY ANALYSIS:
The fractal dimension of a straight line is 1, 
and the fractal dimension of a filled square is 2.
Because log(N)/log(2) = D so, for a straight line, N = 2^1 = 2, 
and for a filled square, N = 2^2 = 4.
*/