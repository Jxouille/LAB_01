### Repartion of exercise 

- exercice 1 : Maéva Roncey
- exercice 2 : Axel Steinhart
- exercice 3 : Charles Rauséo
- final integration : Charles Rauséo

## Exercise 1 – Graph Representations for Social Networks

A social network is modelled as an **undirected, unweighted simple graph**:
users are vertices (ids `0 .. n-1`) and friendships are edges.
The `SocialGraph` structure keeps **two internal representations** in sync:

| Representation | File | Storage |
| --- | --- | --- |
| Adjacency matrix | `Exercise1/src/AdjacencyMatrixGraph.js` | `n × n` array of 0/1, symmetric, diagonal = 0 |
| Adjacency linked lists | `Exercise1/src/AdjacencyListGraph.js` | array of `n` heads, each pointing to a linked list of friends sorted in ascending order |

### Implemented operations

| Operation | Matrix | List |
| --- | --- | --- |
| `add_friendship(u, v)` | O(1) | O(deg(u) + deg(v)) (sorted insert + duplicate check) |
| `remove_friendship(u, v)` | O(1) | O(deg(u) + deg(v)) |
| `are_friends(u, v)` | O(1) | O(deg(u)) |
| `get_friends(u)` | O(V) | O(deg(u)) |
| `get_degree(u)` | O(V) | O(deg(u)) |
| `get_num_users()` | O(1) | O(1) |
| `get_num_edges()` | O(1) (counter) | O(1) (counter) |

**Graph properties** (`Exercise1/src/graphProperties.js`, work on both representations):

- `is_complete_graph()` – true if `|E| = n(n-1)/2` – O(1)
- `graph_density()` – `2|E| / (|V|(|V|-1))`, returns 0 when `|V| < 2` – O(1)
- `degree_distribution()` – `{ degree: number of users }` – O(V²) matrix / O(V + E) list

**Conversions** (`Exercise1/src/conversions.js`):

- `matrix_to_list()` – O(V²), rows read right-to-left with head insertion so lists are sorted for free
- `list_to_matrix()` – O(V²) allocation + O(V + E) traversal

### Design choices

- Self-friendship (`u = v`) and duplicate friendships are rejected (`return false`), so the graph stays simple.
- Invalid user ids (negative, `≥ n`, non-integer) throw a `RangeError`.
- The number of edges is stored in a counter updated by add/remove, so `get_num_edges()` is O(1).
- In `SocialGraph`, every write goes to both representations; reads take an optional `rep` argument (`'matrix'` or `'list'`, default `'list'`).
- exercice 3 : Charles Rauséo 

## Exercise 1 – Graph Representations for Social Networks

A social network is modelled as an **undirected, unweighted simple graph**:
users are vertices (ids `0 .. n-1`) and friendships are edges.
The `SocialGraph` structure keeps **two internal representations** in sync:

| Representation | File | Storage |
| --- | --- | --- |
| Adjacency matrix | `Exercise1/src/AdjacencyMatrixGraph.js` | `n × n` array of 0/1, symmetric, diagonal = 0 |
| Adjacency linked lists | `Exercise1/src/AdjacencyListGraph.js` | array of `n` heads, each pointing to a linked list of friends sorted in ascending order |

### Implemented operations

| Operation | Matrix | List |
| --- | --- | --- |
| `add_friendship(u, v)` | O(1) | O(deg(u) + deg(v)) (sorted insert + duplicate check) |
| `remove_friendship(u, v)` | O(1) | O(deg(u) + deg(v)) |
| `are_friends(u, v)` | O(1) | O(deg(u)) |
| `get_friends(u)` | O(V) | O(deg(u)) |
| `get_degree(u)` | O(V) | O(deg(u)) |
| `get_num_users()` | O(1) | O(1) |
| `get_num_edges()` | O(1) (counter) | O(1) (counter) |

**Graph properties** (`Exercise1/src/graphProperties.js`, work on both representations):

- `is_complete_graph()` – true if `|E| = n(n-1)/2` – O(1)
- `graph_density()` – `2|E| / (|V|(|V|-1))`, returns 0 when `|V| < 2` – O(1)
- `degree_distribution()` – `{ degree: number of users }` – O(V²) matrix / O(V + E) list

**Conversions** (`Exercise1/src/conversions.js`):

- `matrix_to_list()` – O(V²), rows read right-to-left with head insertion so lists are sorted for free
- `list_to_matrix()` – O(V²) allocation + O(V + E) traversal

### Design choices

- Self-friendship (`u = v`) and duplicate friendships are rejected (`return false`), so the graph stays simple.
- Invalid user ids (negative, `≥ n`, non-integer) throw a `RangeError`.
- The number of edges is stored in a counter updated by add/remove, so `get_num_edges()` is O(1).
- In `SocialGraph`, every write goes to both representations; reads take an optional `rep` argument (`'matrix'` or `'list'`, default `'list'`).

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

- **Description**: This module uses breadth-first search (BFS) on the social network (users = vertices `0 .. n-1`, friendships = undirected edges, stored as adjacency linked lists sorted in ascending order) to measure distances between users:
  - Traversals: basic BFS with a queue, and BFS with distance tracking.
  - Shortest paths: shortest friendship chain, degrees of separation, users within k hops.
  - Analytics: average degrees of separation, distance distribution, friend recommendations based on friends-of-friends.
- **Files**: `Exercise3_BFS/SocialGraphBFS.java` (implementation), `Exercise3_BFS/SocialGraphBFSTest.java` (test set, 54 tests).

---

## Complexity Analysis

**Core Algorithms Summary:**
- **BFS**: Marks the start user as visited and enqueues it; dequeues a user, adds it to the result, then enqueues every friend not yet visited. A user is marked when it is **enqueued**, so it never enters the queue twice. Because the queue is FIFO, users come out level by level ($O(V + E)$).
- **BFSWithDistances**: Same traversal, but `dist[v] = -1` replaces `visited[v]`; each newly discovered friend gets `dist[w] = dist[v] + 1`. Returns a copy of the array, so a later BFS cannot overwrite it ($O(V + E)$).
- **ShortestPath**: BFS that stores the `parent` of each discovered user and stops as soon as `target_user` is dequeued, then rebuilds the path by following the parents back to `start_user`. Returns `[start_user]` if both users are the same and an empty list if there is no path. Unlike `FindPath` (Exercise 2), the path is always a **shortest** one ($O(V + E)$).
- **DegreesOfSeparation**: `dist[target_user]` from `BFSWithDistances`, i.e. the number of friendships on the shortest chain; `-1` if there is no path, `0` if both users are the same ($O(V + E)$).
- **FriendsWithinKHops**: BFS that does not expand users at depth `k`, so it never goes further than needed. `start_user` is not included; `k ≤ 0` gives an empty set ($O(V + E)$ in the worst case, less when `k` is small).
- **AverageDegreesOfSeparation**: One BFS from every user; sums the distances to all reachable users and divides by the number of connected pairs. Pairs in different components are ignored; returns 0 if no two users are connected ($O(V \times (V + E))$).
- **DistanceDistribution**: One BFS, then counts how many users are at each distance; users that cannot be reached are counted separately as `unreachable` ($O(V + E)$).
- **RecommendFriends**: Marks the friends of `start_user`, then reads the friends of each friend (level 2) and counts, for every user who is neither `start_user` nor already a friend, the number of **mutual friends**. Candidates are sorted by mutual friends (descending, ties: smaller id first) and the first `max_recommendations` are returned ($O(V + \sum deg(friends) + C \log C)$, $C$ = number of candidates).

**Complexity:**
- **Time Complexity:** $O(V + E)$ with the adjacency list, $O(V^2)$ with the adjacency matrix, for every single-source BFS function; $O(V \times (V + E))$ for the average over all pairs.
- **Space Complexity:** $O(V)$ for the `visited`/`dist`/`parent` arrays and the queue. In the worst case the queue holds a whole level at once (e.g. a user with many friends), so BFS needs memory proportional to the **width** of the graph, whereas DFS needs memory proportional to its **depth**.
- **Why BFS and not DFS here:** in an unweighted graph BFS finishes every user at distance $d$ before any user at distance $d + 1$, so the first time a user is reached is through a shortest path. DFS gives a valid path, but not necessarily the shortest.

**Edge cases tested:** single user, empty graph, isolated user, disconnected components, cycles (no infinite loop), complete graph, long chain, `start_user = target_user`, unreachable target, shortcut preferred over a longer chain, `k = 0`, negative `k`, `k` larger than the diameter, `max_recommendations ≤ 0`, ties in recommendations, user with no friends, duplicate friendships, self-loops, invalid user ids.


### Final Integration: Social Network Friend Recommendation & Analysis Engine

- **Description**: An engine that combines the three exercises for a social network of 1,000,000 users with an average degree of 150:
  - Representation (Exercise 1): adjacency **list** (a growable array of friend ids per user).
  - DFS applications (Exercise 2): friendship circles with an **iterative** DFS, isolated users.
  - BFS applications (Exercise 3): degrees of separation with a **bidirectional** BFS, friend suggestions, six degrees verification.
- **Files**: `FinalIntegration/FriendRecommendationEngine.java` (engine), `FinalIntegration/FriendRecommendationEngineTest.java` (test set, 59 tests), `FinalIntegration/ScenarioDemo.java` (example scenario on a large random network).

---

## Complexity Analysis

**Representation choice (1M users, average degree 150, |E| = 7.5 × 10⁷):**

| Representation | Memory |
| --- | --- |
| Adjacency matrix (1 bit per cell) | 10¹² bits ≈ **125 GB** (≈ 1 TB with 1 byte per cell) |
| Adjacency linked list (8 B per head + 16 B per node) | 10⁶ × 8 B + 1.5 × 10⁸ × 16 B ≈ **2.41 GB** |

The matrix would be more than 99.98 % zeros, so the adjacency list is chosen.

**Core Algorithms Summary:**
- **RecommendFriends** (friend suggestion): Only levels 1 and 2 are explored. For each friend, reads its friends and counts the mutual friends of every candidate in a hash map; a min-heap of size `k` keeps the best `k` candidates. The cost does not depend on the size of the network ($O(d^2 + C \log k)$, $d$ = degree of the user).
- **FriendsWithinKHops**: BFS limited to depth `k`, used for suggestions within 3 degrees ($O(V + E)$ in the worst case).
- **ShortestPath / DegreesOfSeparation** (bidirectional BFS): One BFS from `start_user` and one from `target_user`; the smaller frontier is expanded one full level at a time, and the search stops as soon as a user is reached by both sides. This first meeting point is on a shortest path. Each side only goes about $d/2$ levels deep ($O(b^{d/2})$ instead of $O(b^d)$, $b$ = average degree).
- **FindIsolatedUsers**: Users with degree 0; no traversal is needed ($O(V)$).
- **FindConnectedComponents / GetComponentOf** (friendship circles): Iterative DFS with an explicit stack, so a chain of 1,000,000 users cannot overflow the call stack. A user is marked when it is pushed, so the stack never holds more than $V$ users ($O(V + E)$, about $|V| + 2|E|$ operations).
- **DistanceDistribution / SixDegreesHolds** (six degrees verification): Full BFS from a user, counts how many users are at each distance and checks that the maximum distance is at most 6 ($O(V + E)$).

**Measured on 1,000,000 users and 75,000,000 friendships** (`java -Xmx6g ScenarioDemo 1000000 150`):

| Task | Algorithm | Operations measured |
| --- | --- | --- |
| 10 friend recommendations | 2-level BFS + top-k heap | 23,620 |
| Shortest path to a user 3 degrees away | Bidirectional BFS | 2,475 (a normal BFS reads ≈ 3.4 × 10⁶ entries) |
| Connected component of the user | Iterative DFS | 1.5 × 10⁸ |
| All friendship circles | Iterative DFS | 1.51 × 10⁸ = $\|V\| + 2\|E\|$ |
| Isolated users | Degree check | 10⁶ |

From the tested user, every other user is within 4 degrees, so six degrees holds.

**Edge cases tested:** empty network, single user, isolated start or target, `start_user = target_user`, other component, odd and even distances on a chain, `k = 0`, `k` larger than the diameter, ties in recommendations, existing friends never recommended, duplicate friendships, self-loops, invalid ids, growth of a hub's friend list, a 200,000-user chain (no stack overflow), and 600 random queries where the bidirectional BFS is checked against a plain BFS.

