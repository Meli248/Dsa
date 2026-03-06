// 
//  Question 3: Agricultural Commodity Trading
//  
//  Problem Approach:
//    Dynamic programming where dp[t][i] represents the maximum profit using
//    at most t transactions through day i. The recurrence tracks the best
//    "buy low" opportunity (maxSoFar = dp[t-1][j] - price[j]) as a running
//    variable, collapsing the naive O(n) inner loop to O(1). When the trade
//    limit is large enough to capture every upward swing (k >= n/2), a simple
//    greedy pass sums all positive daily differences instead.
//  
//  Time Complexity:  O(k * n) — k trade levels × n days
//  Space Complexity: O(k * n) — DP table; reducible to O(n) with rolling arrays
//  
public class CommodityTrader {

    public int maxProfit(int maxTrades, int[] dailyPrices) {
        int n = dailyPrices.length;
        if (n == 0 || maxTrades == 0) return 0;

        if (maxTrades >= n / 2) {
            int profit = 0;
            for (int i = 1; i < n; i++) {
                if (dailyPrices[i] > dailyPrices[i - 1]) {
                    profit += dailyPrices[i] - dailyPrices[i - 1];
                }
            }
            return profit;
        }

        int[][] dp = new int[maxTrades + 1][n];

        for (int t = 1; t <= maxTrades; t++) {
            int maxSoFar = -dailyPrices[0];
            for (int i = 1; i < n; i++) {
                dp[t][i] = Math.max(dp[t][i - 1], dailyPrices[i] + maxSoFar);
                maxSoFar = Math.max(maxSoFar, dp[t - 1][i] - dailyPrices[i]);
            }
        }

        return dp[maxTrades][n - 1];
    }

    public static void main(String[] args) {
        CommodityTrader trader = new CommodityTrader();

        int[] prices1 = {2000, 4000, 1000};
        System.out.println("Test Case 1 - Max Profit (k=2): Rs. " + trader.maxProfit(2, prices1));
        // Expected: 2000

        int[] prices2 = {3000, 2000, 5000, 1500, 6000};
        System.out.println("Test Case 2 - Max Profit (k=2): Rs. " + trader.maxProfit(2, prices2));
        // Expected: 7500

        int[] prices3 = {5000, 4000, 3000, 2000};
        System.out.println("Test Case 3 - Max Profit (k=2): Rs. " + trader.maxProfit(2, prices3));
        // Expected: 0

        int[] prices4 = {1000, 3000, 2000, 5000, 4000};
        System.out.println("Test Case 4 - Max Profit (k=1): Rs. " + trader.maxProfit(1, prices4));
        // Expected: 4000
    }
}