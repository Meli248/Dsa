import java.util.HashMap;
import java.util.Map;

// 
//  Question 1(a): Ideal Repeater Placement
//  
//  Problem Approach:
//    For each point acting as an anchor, compute the normalized slope to every
//    other point using GCD reduction to avoid floating-point precision issues.
//    A HashMap counts how many points share the same slope from the anchor.
//    The global maximum across all anchors gives the longest collinear set.
//  
//  Time Complexity:  O(n²) — two nested loops over n points
//  Space Complexity: O(n)  — slope map rebuilt for each anchor
//  
public class Repeaterplacement {

    public int maxPointsOnLine(int[][] points) {
        int n = points.length;
        if (n <= 2) return n;

        int maxPointsAcrossAllLines = 0;

        for (int i = 0; i < n; i++) {
            Map<String, Integer> slopeMap = new HashMap<>();
            int localMax = 0;

            for (int j = i + 1; j < n; j++) {
                int dy = points[j][1] - points[i][1];
                int dx = points[j][0] - points[i][0];

                int commonDivisor = gcd(Math.abs(dy), Math.abs(dx));
                if (commonDivisor != 0) {
                    dy /= commonDivisor;
                    dx /= commonDivisor;
                }
                if (dx < 0) { dy = -dy; dx = -dx; }

                String normalizedSlope = dy + "/" + dx;
                slopeMap.put(normalizedSlope, slopeMap.getOrDefault(normalizedSlope, 0) + 1);
                localMax = Math.max(localMax, slopeMap.get(normalizedSlope));
            }

            maxPointsAcrossAllLines = Math.max(maxPointsAcrossAllLines, localMax + 1);
        }

        return maxPointsAcrossAllLines;
    }

    private int gcd(int a, int b) {
        if (b == 0) return a;
        return gcd(b, a % b);
    }

    public static void main(String[] args) {
        Repeaterplacement optimizer = new Repeaterplacement();

        int[][] locations1 = {{1, 1}, {2, 2}, {3, 3}};
        System.out.println("Test Case 1 Output: " + optimizer.maxPointsOnLine(locations1)); // Expected: 3

        int[][] locations2 = {{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}};
        System.out.println("Test Case 2 Output: " + optimizer.maxPointsOnLine(locations2)); // Expected: 4

        int[][] locations3 = {{1, 1}, {1, 2}, {1, 3}, {2, 1}, {3, 1}};
        System.out.println("Test Case 3 Output: " + optimizer.maxPointsOnLine(locations3)); // Expected: 3
    }
}