import java.util.*;

// 
//  Question 1(b): Keyword Segmenter
//  
//  Problem Approach:
//    DFS with memoization (top-down dynamic programming). Starting at index 0,
//    all substrings from that index are tried; if a substring exists in the
//    dictionary HashSet (O(1) lookup), the algorithm recurses on the remainder.
//    Results for each starting index are cached so overlapping subproblems are
//    never recomputed, preventing exponential blowup.
//  
//  Time Complexity:  O(n³) — O(n²) substrings × O(n) string operations, with memoization
//  Space Complexity: O(n²) — memoization map stores up to n lists of strings
//  
public class Keywordsegmenter {

    private Map<Integer, List<String>> memo = new HashMap<>();
    private Set<String> dictSet;
    private String query;

    public List<String> wordBreak(String userQuery, List<String> marketingDict) {
        this.query = userQuery;
        this.dictSet = new HashSet<>(marketingDict);
        this.memo = new HashMap<>();
        return dfs(0);
    }

    private List<String> dfs(int start) {
        if (memo.containsKey(start)) return memo.get(start);

        List<String> results = new ArrayList<>();

        if (start == query.length()) {
            results.add("");
            return results;
        }

        for (int end = start + 1; end <= query.length(); end++) {
            String word = query.substring(start, end);

            if (dictSet.contains(word)) {
                List<String> subSentences = dfs(end);
                for (String sub : subSentences) {
                    if (sub.isEmpty()) {
                        results.add(word);
                    } else {
                        results.add(word + " " + sub);
                    }
                }
            }
        }

        memo.put(start, results);
        return results;
    }

    public static void main(String[] args) {
        Keywordsegmenter segmenter = new Keywordsegmenter();

        String query1 = "nepaltrekkingguide";
        List<String> dict1 = Arrays.asList("nepal", "trekking", "guide", "nepaltrekking");
        System.out.println("Test Case 1 - Query: \"" + query1 + "\"");
        System.out.println("Output: " + segmenter.wordBreak(query1, dict1));
        // Expected: [nepal trekking guide, nepaltrekking guide]

        segmenter = new Keywordsegmenter();
        String query2 = "visitkathmandunepal";
        List<String> dict2 = Arrays.asList("visit", "kathmandu", "nepal", "visitkathmandu", "kathmandunepal");
        System.out.println("\nTest Case 2 - Query: \"" + query2 + "\"");
        System.out.println("Output: " + segmenter.wordBreak(query2, dict2));
        // Expected: [visit kathmandu nepal, visitkathmandu nepal, visit kathmandunepal]

        segmenter = new Keywordsegmenter();
        String query3 = "everesthikingtrail";
        List<String> dict3 = Arrays.asList("everest", "hiking", "trek");
        System.out.println("\nTest Case 3 - Query: \"" + query3 + "\"");
        System.out.println("Output: " + segmenter.wordBreak(query3, dict3));
        // Expected: []
    }
}