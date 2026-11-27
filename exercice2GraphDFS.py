"""Parcours en profondeur (DFS) sur un graphe social non orienté."""

import sys


class SocialGraphDFS:
    def __init__(self, num_users):
        self.num_users = num_users
        self.adj = [[] for _ in range(num_users)]

    # --- Utilitaires du graphe (supposés par le pseudo-code) ---

    def add_friendship(self, u, v):
        """Ajoute une amitié (arête non orientée) entre u et v."""
        if v not in self.adj[u]:
            self.adj[u].append(v)
        if u not in self.adj[v]:
            self.adj[v].append(u)

    def get_friends(self, user):
        return self.adj[user]

    def get_degree(self, user):
        return len(self.adj[user])

    # --- DFS ---

    def dfs_recursive(self, start_user, visited=None, order=None):
        if visited is None:
            visited = set()
        if order is None:
            order = []
        visited.add(start_user)
        order.append(start_user)
        for neighbor in self.get_friends(start_user):
            if neighbor not in visited:
                self.dfs_recursive(neighbor, visited, order)
        return order

    def dfs_iterative(self, start_user):
        visited = set()
        order = []
        stack = [start_user]

        while stack:
            curr = stack.pop()
            if curr not in visited:
                visited.add(curr)
                order.append(curr)
                for neighbor in self.get_friends(curr):
                    if neighbor not in visited:
                        stack.append(neighbor)
        return order

    # --- Composantes connexes ---

    def find_connected_components(self):
        visited = set()
        components = []

        for u in range(self.num_users):
            if u not in visited:
                comp_visited = set()
                comp_order = []
                self.dfs_recursive(u, comp_visited, comp_order)
                visited.update(comp_visited)
                components.append(comp_order)
        return components

    def is_connected(self):
        return len(self.find_connected_components()) == 1

    # --- Chemins ---

    def has_path(self, start_user, target_user):
        visited = set()
        stack = [start_user]

        while stack:
            curr = stack.pop()
            if curr == target_user:
                return True
            if curr not in visited:
                visited.add(curr)
                for neighbor in self.get_friends(curr):
                    if neighbor not in visited:
                        stack.append(neighbor)
        return False

    def find_path(self, start_user, target_user):
        visited = {start_user}
        parent = {}
        stack = [start_user]
        found = False

        while stack and not found:
            curr = stack.pop()
            if curr == target_user:
                found = True
                break
            for neighbor in self.get_friends(curr):
                if neighbor not in visited:
                    visited.add(neighbor)
                    parent[neighbor] = curr
                    stack.append(neighbor)

        if not found:
            return []

        path = []
        curr = target_user
        while curr is not None:
            path.append(curr)
            curr = parent.get(curr)  # None pour start_user
        path.reverse()
        return path

    # --- Statistiques ---

    def get_connected_components_sizes(self):
        return [len(comp) for comp in self.find_connected_components()]

    def find_largest_component(self):
        components = self.find_connected_components()
        if not components:
            return []
        largest = components[0]
        for comp in components:
            if len(comp) > len(largest):
                largest = comp
        return largest

    def find_isolated_users(self):
        return [u for u in range(self.num_users) if self.get_degree(u) == 0]


if __name__ == "__main__":
    sys.setrecursionlimit(10_000)  # dfs_recursive sur de grands graphes

    g = SocialGraphDFS(8)
    for u, v in [(0, 1), (0, 2), (1, 3), (2, 3), (3, 4), (5, 6)]:
        g.add_friendship(u, v)

    print("DFS récursif depuis 0 :", g.dfs_recursive(0))
    print("DFS itératif depuis 0 :", g.dfs_iterative(0))
    print("Composantes :", g.find_connected_components())
    print("Connexe ?", g.is_connected())
    print("Chemin 0 -> 4 existe ?", g.has_path(0, 4))
    print("Chemin 0 -> 4 :", g.find_path(0, 4))
    print("Chemin 0 -> 6 :", g.find_path(0, 6))
    print("Tailles :", g.get_connected_components_sizes())
    print("Plus grande composante :", g.find_largest_component())
    print("Isolés :", g.find_isolated_users())