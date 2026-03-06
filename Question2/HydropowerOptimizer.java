
//  Question 2: Hydropower Plant Cascade Efficiency
//  
//  Problem Approach:
//    Post-order DFS on the binary tree. At each node, the maximum positive
//    contribution from each child subtree is computed recursively (negative
//    subtrees are clamped to 0 since they reduce total power). The path sum
//    passing through the current node using both children is evaluated and
//    compared against a global maximum. The method returns only the best
//    single-arm extension upward, since a path continuing to a parent can
//    only extend through one child branch.
//  
//  Time Complexity:  O(n) — each node is visited exactly once
//  Space Complexity: O(h) — recursion stack depth equals tree height h

public class HydropowerOptimizer {

    public static class TreeNode {
        int val;
        TreeNode left, right;
        TreeNode(int v) { this.val = v; }
        TreeNode(int v, TreeNode left, TreeNode right) {
            this.val = v; this.left = left; this.right = right;
        }
    }

    private int globalMaxSum;

    public int maxPathSum(TreeNode root) {
        globalMaxSum = Integer.MIN_VALUE;
        maxContribution(root);
        return globalMaxSum;
    }

    private int maxContribution(TreeNode node) {
        if (node == null) return 0;

        int leftGain  = Math.max(maxContribution(node.left),  0);
        int rightGain = Math.max(maxContribution(node.right), 0);

        int throughNodeSum = node.val + leftGain + rightGain;
        globalMaxSum = Math.max(globalMaxSum, throughNodeSum);

        return node.val + Math.max(leftGain, rightGain);
    }

    public static void main(String[] args) {
        HydropowerOptimizer optimizer = new HydropowerOptimizer();

        TreeNode root1 = new TreeNode(1, new TreeNode(2), new TreeNode(3));
        System.out.println("Test Case 1 - Max Power Generation: " + optimizer.maxPathSum(root1));
        // Expected: 6

        TreeNode root2 = new TreeNode(-10,
            new TreeNode(9),
            new TreeNode(20, new TreeNode(15), new TreeNode(7))
        );
        System.out.println("Test Case 2 - Max Power Generation: " + optimizer.maxPathSum(root2));
        // Expected: 42

        TreeNode root3 = new TreeNode(-3, new TreeNode(-1), new TreeNode(-5));
        System.out.println("Test Case 3 - Max Power Generation (all costs): " + optimizer.maxPathSum(root3));
        // Expected: -1
    }
}