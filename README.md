### Repartion of exercise 

- exercice 1 : 
- exercice 2 : Axel Steinhart
- exercice 3 : 

### Exercise 1: Graph Representations for Social Networks

### Exercise 2: Graph Traversals - DFS for Social Network Analysis

- **Description**: This module uses depth-first search (DFS) on the `SocialGraph` (users = vertices, friendships = undirected edges) to explore the network:
  - Traversals: recursive DFS and iterative DFS with an explicit stack.
  - Connectivity: connected components (friendship circles), connectivity check, path existence and path finding between two users.
  - Analytics: sizes of the components, largest friendship circle, isolated users.

---

## Complexity Analysis

**Core Algorithms Summary:**
- **DFSRecursive**: Marks the current user as visited, adds it to the result, then calls itself on every friend not yet visited ($O(V + E)$).
- **DFSIterative**: Pushes the start user on a stack; pops a user, skips it if already visited, otherwise visits it and pushes its unvisited friends. Because the stack is LIFO, the last friend is explored first, so the order can differ from the recursive version (both are valid DFS orders) ($O(V + E)$).
- **FindConnectedComponents**: Loops over all users and starts a new recursive DFS from each user not yet visited; the users it reaches are added to the global `visited` set, so every DFS gives one component ($O(V + E)$).
- **IsConnected**: Returns `true` only if there is exactly one connected component, i.e. a DFS from any user reaches all $V$ users ($O(V + E)$).
- **HasPath**: DFS from `start_user` that stops as soon as `target_user` is reached; `start_user = target_user` gives `true` ($O(V + E)$ in the worst case).
- **FindPath**: DFS that stores the `parent` of each discovered user, then rebuilds the path by following the parents from `target_user` back to `start_user` and reversing it. Returns an empty list if there is no path. The path is valid but not necessarily the shortest one (that is the role of BFS in Exercise 3) ($O(V + E)$).
- **GetConnectedComponentsSizes**: Size of each list returned by `FindConnectedComponents` ($O(V + E)$).
- **FindLargestComponent**: Component with the maximum size ($O(V + E)$).
- **FindIsolatedUsers**: Users whose degree is 0; no traversal is needed ($O(V)$ with the adjacency list, $O(V^2)$ with the matrix because each degree costs a full row).

**Complexity:**
- **Time Complexity:** $O(V + E)$ with the adjacency list, $O(V^2)$ with the adjacency matrix, for every traversal-based function.
- **Space Complexity:** $O(V)$ for the `visited` set, the `parent` map and the result list, plus the recursion stack ($O(V)$ in the worst case) or the explicit stack (up to $O(E)$ entries, because a user can be pushed once per friend before being visited).


### Exercise 3: Graph Traversals - BFS for Shortest Path Analysis
