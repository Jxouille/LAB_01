import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Exercise 3 - Test set for SocialGraphBFS (normal cases + edge cases).
 *
 * Self-contained test runner (no external library needed):
 *     javac SocialGraphBFS.java SocialGraphBFSTest.java
 *     java SocialGraphBFSTest
 */
public class SocialGraphBFSTest {

    private static int passed = 0;
    private static int failed = 0;

    // ---------------------------------------------------------------
    // Mini test framework
    // ---------------------------------------------------------------
    private static void check(boolean condition, String name) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }

    private static void checkThrows(Runnable code, String name) {
        try {
            code.run();
            check(false, name + " (no exception thrown)");
        } catch (IllegalArgumentException e) {
            check(true, name);
        }
    }

    /**
     * Sample network used by most tests:
     *
     *   0 --- 1 --- 3 --- 5 --- 6
     *   |     |     |
     *   2 --- 4 ----+          7 --- 8   (separate component)
     */
    private static SocialGraphBFS sampleGraph() {
        SocialGraphBFS g = new SocialGraphBFS(9);
        int[][] edges = {{0, 1}, {0, 2}, {1, 3}, {1, 4}, {2, 4}, {3, 4}, {3, 5}, {5, 6}, {7, 8}};
        for (int[] e : edges) {
            g.addFriendship(e[0], e[1]);
        }
        return g;
    }

    // ---------------------------------------------------------------
    // Part A - bfs
    // ---------------------------------------------------------------
    static void testBfs() {
        System.out.println("Part A - bfs");
        SocialGraphBFS g = sampleGraph();
        check(g.bfs(0).equals(List.of(0, 1, 2, 3, 4, 5, 6)), "BFS order from 0 (level by level)");
        check(g.bfs(7).equals(List.of(7, 8)), "BFS stays inside its component");

        SocialGraphBFS single = new SocialGraphBFS(1);
        check(single.bfs(0).equals(List.of(0)), "Edge: single user -> [user]");

        SocialGraphBFS isolated = new SocialGraphBFS(3);
        isolated.addFriendship(0, 1);
        check(isolated.bfs(2).equals(List.of(2)), "Edge: isolated user -> only itself");

        // Cycle 0-1-2-3-0: BFS must not loop forever and visits each user once
        SocialGraphBFS cycle = new SocialGraphBFS(4);
        cycle.addFriendship(0, 1);
        cycle.addFriendship(1, 2);
        cycle.addFriendship(2, 3);
        cycle.addFriendship(3, 0);
        check(cycle.bfs(0).equals(List.of(0, 1, 3, 2)), "Edge: cycle -> each user visited once");

        checkThrows(() -> g.bfs(-1), "Edge: negative user id rejected");
        checkThrows(() -> g.bfs(9), "Edge: user id >= n rejected");
    }

    // ---------------------------------------------------------------
    // Part B - bfsDistances
    // ---------------------------------------------------------------
    static void testBfsDistances() {
        System.out.println("Part B - bfsDistances");
        SocialGraphBFS g = sampleGraph();
        int[] d = g.bfsDistances(0);
        check(Arrays.equals(d, new int[]{0, 1, 1, 2, 2, 3, 4, -1, -1}), "Distances from 0");
        check(d[0] == 0, "Distance to itself is 0");
        check(d[7] == -1 && d[8] == -1, "Edge: other component -> -1");

        // Returned array must be a copy: a second BFS must not change it
        g.bfsDistances(7);
        check(d[1] == 1, "Edge: result is not overwritten by a later BFS");

        SocialGraphBFS complete = new SocialGraphBFS(5);
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                complete.addFriendship(i, j);
            }
        }
        check(Arrays.equals(complete.bfsDistances(2), new int[]{1, 1, 0, 1, 1}),
              "Edge: complete graph -> everyone at distance 1");
    }

    // ---------------------------------------------------------------
    // Part C - shortestPath
    // ---------------------------------------------------------------
    static void testShortestPath() {
        System.out.println("Part C - shortestPath");
        SocialGraphBFS g = sampleGraph();
        check(g.shortestPath(0, 6).equals(List.of(0, 1, 3, 5, 6)), "Path 0 -> 6");
        check(g.shortestPath(6, 0).size() == 5, "Path 6 -> 0 has same length (undirected)");
        check(g.shortestPath(0, 1).equals(List.of(0, 1)), "Direct friends -> 2-user path");
        check(g.shortestPath(0, 0).equals(List.of(0)), "Edge: start == target -> [start]");
        check(g.shortestPath(0, 8).isEmpty(), "Edge: no path -> empty list");

        // Short path vs long path: 0-1-2-3-4 and shortcut 0-4
        SocialGraphBFS shortcut = new SocialGraphBFS(5);
        shortcut.addFriendship(0, 1);
        shortcut.addFriendship(1, 2);
        shortcut.addFriendship(2, 3);
        shortcut.addFriendship(3, 4);
        shortcut.addFriendship(0, 4);
        check(shortcut.shortestPath(0, 3).equals(List.of(0, 4, 3)), "Edge: shortcut is preferred over long chain");
    }

    // ---------------------------------------------------------------
    // Part D - degreesOfSeparation
    // ---------------------------------------------------------------
    static void testDegrees() {
        System.out.println("Part D - degreesOfSeparation");
        SocialGraphBFS g = sampleGraph();
        check(g.degreesOfSeparation(0, 6) == 4, "0 -> 6 = 4");
        check(g.degreesOfSeparation(2, 3) == 2, "2 -> 3 = 2");
        check(g.degreesOfSeparation(0, 0) == 0, "Edge: same user = 0");
        check(g.degreesOfSeparation(0, 7) == -1, "Edge: no path = -1");
        check(g.degreesOfSeparation(4, 6) == g.degreesOfSeparation(6, 4), "Symmetric (undirected)");

        // Long chain 0-1-2-...-9
        SocialGraphBFS chain = new SocialGraphBFS(10);
        for (int i = 0; i < 9; i++) {
            chain.addFriendship(i, i + 1);
        }
        check(chain.degreesOfSeparation(0, 9) == 9, "Edge: long chain = n - 1");
    }

    // ---------------------------------------------------------------
    // Part E - friendsWithinKHops
    // ---------------------------------------------------------------
    static void testWithinK() {
        System.out.println("Part E - friendsWithinKHops");
        SocialGraphBFS g = sampleGraph();
        check(g.friendsWithinKHops(0, 1).equals(Set.of(1, 2)), "k = 1 -> direct friends");
        check(g.friendsWithinKHops(0, 2).equals(Set.of(1, 2, 3, 4)), "k = 2");
        check(g.friendsWithinKHops(0, 0).isEmpty(), "Edge: k = 0 -> empty set");
        check(g.friendsWithinKHops(0, -3).isEmpty(), "Edge: negative k -> empty set");
        check(g.friendsWithinKHops(0, 100).equals(Set.of(1, 2, 3, 4, 5, 6)),
              "Edge: k > diameter -> whole component (start excluded)");
        check(!g.friendsWithinKHops(0, 100).contains(0), "Start user is never included");

        SocialGraphBFS isolated = new SocialGraphBFS(2);
        check(isolated.friendsWithinKHops(0, 3).isEmpty(), "Edge: isolated user -> empty set");
    }

    // ---------------------------------------------------------------
    // Analytics
    // ---------------------------------------------------------------
    static void testAverage() {
        System.out.println("Analytics - averageDegreesOfSeparation");
        SocialGraphBFS g = sampleGraph();
        // Component {0..6}: 21 pairs, distance sum 42. Component {7,8}: 1 pair, distance 1.
        check(Math.abs(g.averageDegreesOfSeparation() - 43.0 / 22.0) < 1e-9, "Average = 43/22");

        check(new SocialGraphBFS(0).averageDegreesOfSeparation() == 0, "Edge: empty graph -> 0");
        check(new SocialGraphBFS(1).averageDegreesOfSeparation() == 0, "Edge: single user -> 0");
        check(new SocialGraphBFS(4).averageDegreesOfSeparation() == 0, "Edge: no friendships -> 0");

        SocialGraphBFS pair = new SocialGraphBFS(2);
        pair.addFriendship(0, 1);
        check(pair.averageDegreesOfSeparation() == 1.0, "Edge: two friends -> 1");
    }

    static void testDistribution() {
        System.out.println("Analytics - distanceDistribution");
        SocialGraphBFS g = sampleGraph();
        SocialGraphBFS.DistanceDistribution dd = g.distanceDistribution(0);
        check(dd.count[0] == 0, "Start user not counted at distance 0");
        check(dd.count[1] == 2 && dd.count[2] == 2 && dd.count[3] == 1 && dd.count[4] == 1,
              "Counts per distance");
        check(dd.unreachable == 2, "Unreachable users counted (7 and 8)");

        int total = dd.unreachable;
        for (int c : dd.count) {
            total += c;
        }
        check(total == g.getNumUsers() - 1, "Every other user counted exactly once");

        SocialGraphBFS lonely = new SocialGraphBFS(3);
        SocialGraphBFS.DistanceDistribution d2 = lonely.distanceDistribution(0);
        check(d2.unreachable == 2, "Edge: isolated user -> all others unreachable");
    }

    static void testRecommend() {
        System.out.println("Analytics - recommendFriends");
        SocialGraphBFS g = sampleGraph();
        // Friends of 4: 1, 2, 3. Candidate 0 shares 1 and 2 (2 mutual), 5 shares 3 (1 mutual).
        check(g.recommendFriends(4, 5).equals(List.of(0, 5)), "Ranked by mutual friends");
        check(g.recommendFriends(4, 1).equals(List.of(0)), "maxRec limits the result");
        check(g.recommendFriends(4, 0).isEmpty(), "Edge: maxRec = 0 -> empty list");
        check(g.recommendFriends(4, -2).isEmpty(), "Edge: negative maxRec -> empty list");
        check(!g.recommendFriends(0, 10).contains(1), "Existing friends are never recommended");
        check(!g.recommendFriends(0, 10).contains(0), "User never recommended to itself");

        SocialGraphBFS lonely = new SocialGraphBFS(3);
        check(lonely.recommendFriends(0, 5).isEmpty(), "Edge: user with no friends -> empty list");

        // Complete graph: everyone is already a friend -> nothing to recommend
        SocialGraphBFS complete = new SocialGraphBFS(4);
        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                complete.addFriendship(i, j);
            }
        }
        check(complete.recommendFriends(0, 5).isEmpty(), "Edge: complete graph -> empty list");

        // Tie on mutual friends -> smaller id first
        SocialGraphBFS star = new SocialGraphBFS(4);
        star.addFriendship(0, 1);
        star.addFriendship(1, 3);
        star.addFriendship(1, 2);
        check(star.recommendFriends(0, 5).equals(List.of(2, 3)), "Edge: ties broken by smaller id");
    }

    static void testConstruction() {
        System.out.println("Graph construction");
        SocialGraphBFS g = new SocialGraphBFS(3);
        g.addFriendship(0, 1);
        g.addFriendship(0, 1);           // duplicate
        g.addFriendship(1, 0);           // same friendship, other direction
        check(g.recommendFriends(2, 5).isEmpty() && g.bfs(0).equals(List.of(0, 1)),
              "Edge: duplicate friendship stored once");
        g.addFriendship(2, 2);           // self-loop
        check(g.bfs(2).equals(List.of(2)), "Edge: self-loop ignored");
        checkThrows(() -> g.addFriendship(0, 5), "Edge: friendship with unknown user rejected");
        checkThrows(() -> new SocialGraphBFS(-1), "Edge: negative number of users rejected");
    }

    public static void main(String[] args) {
        testConstruction();
        testBfs();
        testBfsDistances();
        testShortestPath();
        testDegrees();
        testWithinK();
        testAverage();
        testDistribution();
        testRecommend();

        System.out.println();
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
