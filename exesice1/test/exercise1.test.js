 

const test = require('node:test');
const assert = require('node:assert/strict');

const { AdjacencyMatrixGraph } = require('../src/AdjacencyMatrixGraph');
const { AdjacencyListGraph } = require('../src/AdjacencyListGraph');
const { SocialGraph } = require('../src/SocialGraph');
const { matrix_to_list, list_to_matrix } = require('../src/conversions');
const { is_complete_graph, graph_density, degree_distribution } = require('../src/graphProperties');

const REPRESENTATIONS = [
  ['matrix', AdjacencyMatrixGraph],
  ['list', AdjacencyListGraph],
];

// ---------- core operations, run on both representations ----------
for (const [name, Graph] of REPRESENTATIONS) {
  test(`[${name}] empty graph (0 users)`, () => {
    const g = new Graph(0);
    assert.equal(g.get_num_users(), 0);
    assert.equal(g.get_num_edges(), 0);
    assert.throws(() => g.get_friends(0), RangeError);
  });

  test(`[${name}] single user has degree 0 and no friends`, () => {
    const g = new Graph(1);
    assert.equal(g.get_degree(0), 0);
    assert.deepEqual(g.get_friends(0), []);
  });

  test(`[${name}] add_friendship is symmetric`, () => {
    const g = new Graph(3);
    assert.equal(g.add_friendship(0, 2), true);
    assert.equal(g.are_friends(0, 2), true);
    assert.equal(g.are_friends(2, 0), true);
    assert.equal(g.are_friends(0, 1), false);
    assert.equal(g.get_num_edges(), 1);
  });

  test(`[${name}] self-friendship is rejected`, () => {
    const g = new Graph(2);
    assert.equal(g.add_friendship(1, 1), false);
    assert.equal(g.are_friends(1, 1), false);
    assert.equal(g.get_num_edges(), 0);
  });

  test(`[${name}] duplicate friendship is not counted twice (both orders)`, () => {
    const g = new Graph(2);
    g.add_friendship(0, 1);
    assert.equal(g.add_friendship(0, 1), false);
    assert.equal(g.add_friendship(1, 0), false);
    assert.equal(g.get_num_edges(), 1);
    assert.equal(g.get_degree(0), 1);
  });

  test(`[${name}] removing an existing / a missing friendship`, () => {
    const g = new Graph(3);
    g.add_friendship(0, 1);
    assert.equal(g.remove_friendship(1, 0), true);
    assert.equal(g.are_friends(0, 1), false);
    assert.equal(g.get_num_edges(), 0);
    assert.equal(g.remove_friendship(0, 1), false);
    assert.equal(g.remove_friendship(2, 2), false);
    assert.equal(g.get_num_edges(), 0);
  });

  test(`[${name}] invalid user ids throw RangeError`, () => {
    const g = new Graph(3);
    for (const bad of [-1, 3, 1.5, NaN, '1', undefined]) {
      assert.throws(() => g.add_friendship(0, bad), RangeError);
      assert.throws(() => g.are_friends(bad, 0), RangeError);
      assert.throws(() => g.get_degree(bad), RangeError);
    }
  });

  test(`[${name}] invalid number of users throws`, () => {
    assert.throws(() => new Graph(-1), RangeError);
    assert.throws(() => new Graph(2.5), RangeError);
  });

  test(`[${name}] get_friends returns friends sorted, get_degree matches`, () => {
    const g = new Graph(6);
    [[0, 5], [0, 2], [0, 4], [0, 1]].forEach(([u, v]) => g.add_friendship(u, v));
    assert.deepEqual(g.get_friends(0), [1, 2, 4, 5]);
    assert.equal(g.get_degree(0), 4);
    assert.equal(g.get_degree(3), 0); // isolated user
  });

  test(`[${name}] removing first, middle and last friend of a list`, () => {
    const g = new Graph(5);
    [1, 2, 3, 4].forEach((v) => g.add_friendship(0, v));
    g.remove_friendship(0, 1); // head
    g.remove_friendship(0, 3); // middle
    g.remove_friendship(0, 4); // tail
    assert.deepEqual(g.get_friends(0), [2]);
    assert.equal(g.get_num_edges(), 1);
  });
}

// ---------- graph properties ----------
test('is_complete_graph: K4, missing edge, 0 and 1 user', () => {
  for (const [, Graph] of REPRESENTATIONS) {
    const g = new Graph(4);
    for (let u = 0; u < 4; u++) for (let v = u + 1; v < 4; v++) g.add_friendship(u, v);
    assert.equal(is_complete_graph(g), true);
    g.remove_friendship(0, 3);
    assert.equal(is_complete_graph(g), false);
    assert.equal(is_complete_graph(new Graph(0)), true);
    assert.equal(is_complete_graph(new Graph(1)), true);
  }
});

test('graph_density: 0, 1, intermediate and n < 2', () => {
  for (const [, Graph] of REPRESENTATIONS) {
    const g = new Graph(4);
    assert.equal(graph_density(g), 0);
    g.add_friendship(0, 1);
    g.add_friendship(1, 2);
    g.add_friendship(2, 3);
    assert.equal(graph_density(g), 0.5); // 2*3 / (4*3)
    for (let u = 0; u < 4; u++) for (let v = u + 1; v < 4; v++) g.add_friendship(u, v);
    assert.equal(graph_density(g), 1);
    assert.equal(graph_density(new Graph(1)), 0); // no division by zero
    assert.equal(graph_density(new Graph(0)), 0);
  }
});

test('degree_distribution and handshaking lemma', () => {
  for (const [, Graph] of REPRESENTATIONS) {
    const g = new Graph(6);
    [[0, 1], [0, 2], [1, 2], [1, 3], [3, 4]].forEach(([u, v]) => g.add_friendship(u, v));
    assert.deepEqual(degree_distribution(g), { 0: 1, 1: 1, 2: 3, 3: 1 });
    let sum = 0;
    for (let u = 0; u < 6; u++) sum += g.get_degree(u);
    assert.equal(sum, 2 * g.get_num_edges());
  }
  assert.deepEqual(degree_distribution(new AdjacencyListGraph(0)), {});
});

// ---------- conversions ----------
test('matrix_to_list / list_to_matrix round trip', () => {
  const m = new AdjacencyMatrixGraph(5);
  [[0, 4], [0, 1], [2, 3], [1, 4]].forEach(([u, v]) => m.add_friendship(u, v));
  const l = matrix_to_list(m);
  assert.equal(l.get_num_edges(), 4);
  assert.deepEqual(l.get_friends(0), [1, 4]);
  assert.deepEqual(l.get_friends(4), [0, 1]);
  const back = list_to_matrix(l);
  assert.deepEqual(back.matrix, m.matrix);
  assert.equal(back.get_num_edges(), m.get_num_edges());
});

test('conversions of an empty graph and a graph without edges', () => {
  assert.equal(matrix_to_list(new AdjacencyMatrixGraph(0)).get_num_users(), 0);
  const l = matrix_to_list(new AdjacencyMatrixGraph(3));
  assert.deepEqual([0, 1, 2].map((u) => l.get_friends(u)), [[], [], []]);
  assert.deepEqual(list_to_matrix(new AdjacencyListGraph(2)).matrix, [[0, 0], [0, 0]]);
});

test('a converted list still supports add/remove correctly', () => {
  const m = new AdjacencyMatrixGraph(4);
  m.add_friendship(0, 2);
  const l = matrix_to_list(m);
  assert.equal(l.add_friendship(0, 1), true);
  assert.equal(l.add_friendship(2, 0), false);
  assert.deepEqual(l.get_friends(0), [1, 2]);
});

// ---------- SocialGraph: both representations stay consistent ----------
test('SocialGraph keeps matrix and list in sync (random operations)', () => {
  let seed = 42; // small deterministic pseudo-random generator
  const rand = (k) => { seed = (seed * 1103515245 + 12345) % 2147483648; return seed % k; };
  const n = 30;
  const g = new SocialGraph(n);
  for (let i = 0; i < 2000; i++) {
    const u = rand(n);
    const v = rand(n);
    if (rand(3) === 0) g.remove_friendship(u, v);
    else g.add_friendship(u, v);
  }
  for (let u = 0; u < n; u++) {
    assert.deepEqual(g.get_friends(u, 'matrix'), g.get_friends(u, 'list'));
    assert.equal(g.get_degree(u, 'matrix'), g.get_degree(u, 'list'));
    for (let v = 0; v < n; v++) {
      assert.equal(g.are_friends(u, v, 'matrix'), g.are_friends(u, v, 'list'));
    }
  }
  assert.equal(g.graph_density('matrix'), g.graph_density('list'));
  assert.deepEqual(g.degree_distribution('matrix'), g.degree_distribution('list'));
  assert.equal(g.matrixGraph.get_num_edges(), g.listGraph.get_num_edges());
});

test('SocialGraph rejects an unknown representation', () => {
  const g = new SocialGraph(2);
  assert.throws(() => g.are_friends(0, 1, 'hash'), Error);
});
