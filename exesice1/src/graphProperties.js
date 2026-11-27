 

/*
 * Graph property calculations. They only use the common interface
 * (get_num_users, get_num_edges, get_degree), so they work with both the
 * adjacency matrix and the adjacency list representation.
 */

/**
 * True if every user is friends with every other user (complete graph K_n).
 * In a simple undirected graph this is equivalent to |E| = n(n-1)/2. O(1).
 * Graphs with 0 or 1 user are complete by convention (no missing pair).
 */
function is_complete_graph(graph) {
  const n = graph.get_num_users();
  return graph.get_num_edges() === (n * (n - 1)) / 2;
}

/**
 * Edge density = 2|E| / (|V|(|V|-1)) for undirected graphs. O(1).
 * Returns 0 when |V| < 2 (formula undefined: no possible pair).
 */
function graph_density(graph) {
  const n = graph.get_num_users();
  if (n < 2) return 0;
  return (2 * graph.get_num_edges()) / (n * (n - 1));
}

/**
 * Returns an object { degree: number of users having that degree }.
 * O(V^2) on the matrix (get_degree is O(V)), O(V + E) on the list.
 */
function degree_distribution(graph) {
  const distribution = {};
  for (let u = 0; u < graph.get_num_users(); u++) {
    const d = graph.get_degree(u);
    distribution[d] = (distribution[d] || 0) + 1;
  }
  return distribution;
}

module.exports = { is_complete_graph, graph_density, degree_distribution };