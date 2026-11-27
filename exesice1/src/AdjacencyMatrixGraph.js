 

/**
 * Node of an adjacency linked list (course: Vertex record { val, next }).
 */
class FriendNode {
  constructor(val, next = null) {
    this.val = val;   // id of the friend
    this.next = next; // next friend in the list
  }
}

/**
 * Undirected, unweighted social graph stored as adjacency linked lists.
 *
 * heads[u] points to the head of a singly linked list containing every friend
 * of u, kept in ascending order of ids (as in the lecture). Each friendship
 * u-v is stored twice: v in the list of u and u in the list of v.
 */
class AdjacencyListGraph {
  /**
   * @param {number} n number of users (non-negative integer)
   */
  constructor(n) {
    if (!Number.isInteger(n) || n < 0) {
      throw new RangeError(`Number of users must be a non-negative integer, got ${n}`);
    }
    this.n = n;
    this.heads = new Array(n).fill(null);
    this.num_edges = 0;
  }

  _checkUser(u) {
    if (!Number.isInteger(u) || u < 0 || u >= this.n) {
      throw new RangeError(`Invalid user id ${u} (valid ids: 0..${this.n - 1})`);
    }
  }

  /**
   * Inserts v in the sorted list of u. O(deg(u)).
   * @returns {boolean} false if v was already present
   */
  _insertSorted(u, v) {
    let prev = null;
    let cur = this.heads[u];
    while (cur !== null && cur.val < v) {
      prev = cur;
      cur = cur.next;
    }
    if (cur !== null && cur.val === v) return false; // duplicate
    const node = new FriendNode(v, cur);
    if (prev === null) this.heads[u] = node;
    else prev.next = node;
    return true;
  }

  /**
   * Unlinks v from the sorted list of u. O(deg(u)).
   * @returns {boolean} false if v was not in the list
   */
  _removeFromList(u, v) {
    let prev = null;
    let cur = this.heads[u];
    while (cur !== null && cur.val < v) {
      prev = cur;
      cur = cur.next;
    }
    if (cur === null || cur.val !== v) return false;
    if (prev === null) this.heads[u] = cur.next;
    else prev.next = cur.next;
    return true;
  }

  /** O(deg(u) + deg(v)) because of the sorted insertion / duplicate check. */
  add_friendship(u, v) {
    this._checkUser(u);
    this._checkUser(v);
    if (u === v) return false;
    if (!this._insertSorted(u, v)) return false; // already friends
    this._insertSorted(v, u);
    this.num_edges += 1;
    return true;
  }

  /** O(deg(u) + deg(v)) */
  remove_friendship(u, v) {
    this._checkUser(u);
    this._checkUser(v);
    if (u === v) return false;
    if (!this._removeFromList(u, v)) return false;
    this._removeFromList(v, u);
    this.num_edges -= 1;
    return true;
  }

  /** O(deg(u)): walks the sorted list of u, stops as soon as val >= v. */
  are_friends(u, v) {
    this._checkUser(u);
    this._checkUser(v);
    let cur = this.heads[u];
    while (cur !== null && cur.val < v) {
      cur = cur.next;
    }
    return cur !== null && cur.val === v;
  }

  /** O(deg(u)) */
  get_friends(u) {
    this._checkUser(u);
    const friends = [];
    let cur = this.heads[u];
    while (cur !== null) {
      friends.push(cur.val);
      cur = cur.next;
    }
    return friends;
  }

  /** O(deg(u)) */
  get_degree(u) {
    this._checkUser(u);
    let degree = 0;
    let cur = this.heads[u];
    while (cur !== null) {
      degree += 1;
      cur = cur.next;
    }
    return degree;
  }

  get_num_users() {
    return this.n;
  }

  get_num_edges() {
    return this.num_edges;
  }
}

module.exports = { AdjacencyListGraph, FriendNode };
