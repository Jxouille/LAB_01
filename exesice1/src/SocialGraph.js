 

const { AdjacencyMatrixGraph } = require('./AdjacencyMatrixGraph');
const { AdjacencyListGraph } = require('./AdjacencyListGraph');
const properties = require('./graphProperties');
const { matrix_to_list, list_to_matrix } = require('./conversions');

/**
 * SocialGraph: users are vertices, friendships are undirected edges.
 * It keeps the two internal representations (adjacency matrix and adjacency
 * linked lists) in sync. Every write goes to both; reads use the
 * representation passed as `rep` ('matrix' or 'list', default 'list').
 */
class SocialGraph {
  constructor(n) {
    this.matrixGraph = new AdjacencyMatrixGraph(n);
    this.listGraph = new AdjacencyListGraph(n);
  }

  _pick(rep) {
    if (rep === 'matrix') return this.matrixGraph;
    if (rep === 'list') return this.listGraph;
    throw new Error(`Unknown representation "${rep}" (use 'matrix' or 'list')`);
  }

  add_friendship(u, v) {
    const added = this.matrixGraph.add_friendship(u, v);
    if (added) this.listGraph.add_friendship(u, v);
    return added;
  }

  remove_friendship(u, v) {
    const removed = this.matrixGraph.remove_friendship(u, v);
    if (removed) this.listGraph.remove_friendship(u, v);
    return removed;
  }

  are_friends(u, v, rep = 'list') { return this._pick(rep).are_friends(u, v); }
  get_friends(u, rep = 'list') { return this._pick(rep).get_friends(u); }
  get_degree(u, rep = 'list') { return this._pick(rep).get_degree(u); }
  get_num_users() { return this.listGraph.get_num_users(); }
  get_num_edges() { return this.listGraph.get_num_edges(); }

  is_complete_graph(rep = 'list') { return properties.is_complete_graph(this._pick(rep)); }
  graph_density(rep = 'list') { return properties.graph_density(this._pick(rep)); }
  degree_distribution(rep = 'list') { return properties.degree_distribution(this._pick(rep)); }

  /** Rebuilds the list representation from the matrix one. */
  matrix_to_list() {
    this.listGraph = matrix_to_list(this.matrixGraph);
    return this.listGraph;
  }

  /** Rebuilds the matrix representation from the list one. */
  list_to_matrix() {
    this.matrixGraph = list_to_matrix(this.listGraph);
    return this.matrixGraph;
  }
}

module.exports = { SocialGraph };
