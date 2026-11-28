import java.util.List;
import java.util.Random;

/**
 * Final Integration - Example Scenario on a large random social network.
 *
 * A user requests:
 *   1. 10 friend recommendations
 *   2. The shortest path to a user 3 degrees away
 *   3. Which connected component they belong to and its size
 * The demo also runs the network-wide features (isolated users, all circles, six degrees).
 *
 * Usage:
 *     javac FriendRecommendationEngine.java ScenarioDemo.java
 *     java ScenarioDemo                      (100,000 users, average degree 150)
 *     java -Xmx4g ScenarioDemo 1000000 150   (the 1M-user network of the question)
 */
public class ScenarioDemo {

    public static void main(String[] args) {
        int n = args.length > 0 ? Integer.parseInt(args[0]) : 100_000;
        int avgDegree = args.length > 1 ? Integer.parseInt(args[1]) : 150;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : 42L;

        System.out.println("=== Question 1 - Memory for 1,000,000 users, average degree 150 ===");
        System.out.printf("Adjacency matrix (1 bit/cell)        : %.1f GB%n",
                FriendRecommendationEngine.matrixBytes(1_000_000) / 1e9);
        System.out.printf("Adjacency linked list (16 B per node): %.2f GB%n",
                FriendRecommendationEngine.linkedListBytes(1_000_000, 150) / 1e9);
        System.out.println();

        // ---------------------------------------------------------------
        System.out.printf("Building random network: %,d users, target average degree %d ...%n", n, avgDegree);
        long t0 = System.nanoTime();
        FriendRecommendationEngine engine = new FriendRecommendationEngine(n);
        Random rnd = new Random(seed);
        long target = (long) n * avgDegree / 2;
        while (engine.getNumEdges() < target) {
            engine.addFriendship(rnd.nextInt(n), rnd.nextInt(n));
        }
        System.out.printf("Built in %.1f s: %,d friendships, average degree %.1f%n%n",
                seconds(t0), engine.getNumEdges(), 2.0 * engine.getNumEdges() / n);

        int user = 0;
        System.out.printf("=== Example scenario for user %d (degree %d) ===%n", user, engine.getDegree(user));

        // 1. Ten friend recommendations
        t0 = System.nanoTime();
        List<FriendRecommendationEngine.Recommendation> recs = engine.recommendFriends(user, 10);
        System.out.println("1. Ten friend recommendations");
        System.out.println("   Representation: adjacency list | Traversal: BFS limited to 2 levels");
        System.out.println("   Result: " + recs);
        System.out.printf("   Operations: %,d (expected about d + d x d_avg = %,d) | time %.2f ms%n%n",
                engine.getLastOperations(), engine.getDegree(user) * (1L + avgDegree), millis(t0));

        // 2. Shortest path to a user 3 degrees away
        int target3 = findUserAtDistance(engine, user, 3, rnd);
        System.out.println("2. Shortest path to a user 3 degrees away");
        System.out.println("   Representation: adjacency list | Traversal: bidirectional BFS");
        if (target3 == -1) {
            System.out.println("   No user at distance 3 found.");
        } else {
            t0 = System.nanoTime();
            List<Integer> path = engine.shortestPath(user, target3);
            System.out.println("   Path " + user + " -> " + target3 + ": " + path
                    + " (" + (path.size() - 1) + " degrees)");
            System.out.printf("   Operations: %,d | time %.2f ms%n", engine.getLastOperations(), millis(t0));
            long b = avgDegree;
            System.out.printf("   (A normal BFS would read about b + b^2 + b^3 = %,d adjacency entries)%n%n",
                    b + b * b + b * b * b);
        }

        // 3. Connected component and size
        t0 = System.nanoTime();
        int[] comp = engine.getComponentOf(user);
        System.out.println("3. Connected component of the user");
        System.out.println("   Representation: adjacency list | Traversal: iterative DFS");
        System.out.printf("   Component size: %,d users%n", comp.length);
        System.out.printf("   Operations: %,d (2|Ec| adjacency entries) | time %.0f ms%n%n", engine.getLastOperations(), millis(t0));

        // ---------------------------------------------------------------
        System.out.println("=== Network-wide features ===");
        t0 = System.nanoTime();
        List<Integer> isolated = engine.findIsolatedUsers();
        System.out.printf("Isolated users: %,d (operations %,d, %.1f ms)%n",
                isolated.size(), engine.getLastOperations(), millis(t0));

        t0 = System.nanoTime();
        int numComponents = engine.findConnectedComponents().size();
        System.out.printf("Friendship circles: %,d (operations %,d = |V| + 2|E|, %.0f ms)%n",
                numComponents, engine.getLastOperations(), millis(t0));

        t0 = System.nanoTime();
        FriendRecommendationEngine.DistanceDistribution dd = engine.distanceDistribution(user);
        System.out.printf("Six degrees from user %d (operations %,d, %.0f ms):%n",
                user, engine.getLastOperations(), millis(t0));
        for (int d = 1; d <= dd.maxDistance(); d++) {
            System.out.printf("   distance %d: %,d users%n", d, dd.count[d]);
        }
        System.out.printf("   unreachable: %,d%n", dd.unreachable);
        System.out.printf("   within 6 degrees: %.2f%% -> six degrees %s%n",
                100 * dd.fractionWithin(6), engine.sixDegreesHolds(user) ? "HOLDS" : "DOES NOT HOLD");
    }

    /** Picks random users until one is exactly d degrees away from s (or gives up). */
    private static int findUserAtDistance(FriendRecommendationEngine e, int s, int d, Random rnd) {
        for (int tries = 0; tries < 200; tries++) {
            int t = rnd.nextInt(e.getNumUsers());
            if (e.degreesOfSeparation(s, t) == d) {
                return t;
            }
        }
        return -1;
    }

    private static double seconds(long start) {
        return (System.nanoTime() - start) / 1e9;
    }

    private static double millis(long start) {
        return (System.nanoTime() - start) / 1e6;
    }
}
