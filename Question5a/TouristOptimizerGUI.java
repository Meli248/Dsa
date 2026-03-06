

// Algorithm Description (Algorithm Design)

// To plan the itinerary, we use a Greedy Heuristic based on "Score per Cost/Time."

// Step 1: Data Modeling: Each TouristSpot is modeled with name, coordinates, entry fee,
//         visit duration (hours), and category tags.

// Step 2: Heuristic Scoring: For every available spot, we calculate a score:
//         Score = (Interest Match Count + 1) / (fee * 0.01 + visitHours + 1)
//         This ensures spots that match user interests while being cheap and quick are prioritized.

// Step 3: Greedy Iteration: Starting from an empty itinerary, the algorithm repeatedly picks
//         the highest-scoring spot that still fits within the remaining budget AND remaining time.

// Step 4: Map Visualization: A coordinate plot is drawn using Graphics2D showing all spots
//         and the visit sequence. Green dots = visited, Red dots = skipped.

// Step 5: Brute-Force Comparison (Task 5): For the 5-spot dataset, every permutation (5! = 120)
//         is generated. The best result is compared against Greedy to discuss the
//         Accuracy vs. Performance trade-off.

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

class TouristSpot {
    String name;
    double lat, lon;
    int fee;
    int visitHours;
    List<String> tags;

    TouristSpot(String name, double lat, double lon, int fee, int visitHours, String... tags) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
        this.fee = fee;
        this.visitHours = visitHours;
        this.tags = Arrays.asList(tags);
    }
}

public class TouristOptimizerGUI extends JFrame {

    private final List<TouristSpot> spots = new ArrayList<>();
    private JTextArea resultArea;
    private JPanel mapPanel;
    private List<TouristSpot> greedyResult = new ArrayList<>();

    public TouristOptimizerGUI() {
        // Task 1: GUI Design
        setTitle("Kathmandu Tourist Spot Optimizer");
        setSize(900, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        loadSpotData();

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("User Preferences"));

        JTextField budgetField   = new JTextField("1000");
        JTextField timeField     = new JTextField("8");
        JTextField interestField = new JTextField("culture, heritage");
        JButton btnGreedy = new JButton("Generate Itinerary (Greedy)");
        JButton btnBrute  = new JButton("Compare with Brute-Force");

        inputPanel.add(new JLabel("  Max Budget (Rs):"));      inputPanel.add(budgetField);
        inputPanel.add(new JLabel("  Time Available (hrs):")); inputPanel.add(timeField);
        inputPanel.add(new JLabel("  Interests (comma sep):")); inputPanel.add(interestField);
        inputPanel.add(btnGreedy); inputPanel.add(btnBrute);

        resultArea = new JTextArea();
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setEditable(false);

        // Task 4: Coordinate map panel
        mapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCoordinateMap(g);
            }
        };
        mapPanel.setPreferredSize(new Dimension(360, 300));
        mapPanel.setBackground(new Color(240, 248, 255));
        mapPanel.setBorder(BorderFactory.createTitledBorder("Visit Path (Coordinate Map)"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(resultArea), mapPanel);
        split.setDividerLocation(500);

        add(inputPanel, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        btnGreedy.addActionListener(e -> {
            try {
                int budget = Integer.parseInt(budgetField.getText().trim());
                int time   = Integer.parseInt(timeField.getText().trim());
                List<String> interests = Arrays.asList(interestField.getText().trim().split(",\\s*"));
                runGreedyOptimization(budget, time, interests);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for budget and time.");
            }
        });

        btnBrute.addActionListener(e -> {
            try {
                int budget = Integer.parseInt(budgetField.getText().trim());
                int time   = Integer.parseInt(timeField.getText().trim());
                List<String> interests = Arrays.asList(interestField.getText().trim().split(",\\s*"));
                runBruteForceComparison(budget, time, interests);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for budget and time.");
            }
        });
    }

    // Task 2: Load tourist spot dataset
    private void loadSpotData() {
        spots.add(new TouristSpot("Pashupatinath",    27.7104, 85.3488, 100, 2, "culture", "religious"));
        spots.add(new TouristSpot("Swayambhunath",    27.7149, 85.2906, 200, 2, "culture", "heritage"));
        spots.add(new TouristSpot("Garden of Dreams", 27.7125, 85.3170, 150, 1, "nature",  "relaxation"));
        spots.add(new TouristSpot("Chandragiri Hills",27.6616, 85.2458, 700, 3, "nature",  "adventure"));
        spots.add(new TouristSpot("Durbar Square",    27.7048, 85.3076, 100, 2, "culture", "heritage"));
    }

    // Task 3: Heuristic score formula
    private double calcScore(TouristSpot s, List<String> interests) {
        long matchCount = s.tags.stream().filter(interests::contains).count();
        return (matchCount + 1.0) / (s.fee * 0.01 + s.visitHours + 1);
    }

    // Task 3 & 4: Greedy optimization
    private void runGreedyOptimization(int budget, int time, List<String> interests) {
        greedyResult = new ArrayList<>();
        int remBudget = budget;
        int remTime   = time;
        List<TouristSpot> available = new ArrayList<>(spots);

        resultArea.setText("--- GREEDY HEURISTIC ITINERARY ---\n\n");
        resultArea.append(String.format("%-22s %6s %5s %8s\n", "Spot", "Fee", "Hrs", "Score"));
        resultArea.append("-".repeat(45) + "\n");

        while (!available.isEmpty()) {
            TouristSpot best = null;
            double bestScore = -1;

            for (TouristSpot s : available) {
                if (s.fee <= remBudget && s.visitHours <= remTime) {
                    double score = calcScore(s, interests);
                    if (score > bestScore) { bestScore = score; best = s; }
                }
            }

            if (best == null) break;

            greedyResult.add(best);
            remBudget -= best.fee;
            remTime   -= best.visitHours;
            available.remove(best);
            resultArea.append(String.format("%-22s %6d %5d %8.3f\n",
                    best.name, best.fee, best.visitHours, bestScore));
        }

        resultArea.append("\n" + "-".repeat(45) + "\n");
        resultArea.append("Spots Visited : " + greedyResult.size() + "\n");
        resultArea.append("Total Cost    : Rs. " + (budget - remBudget) + "\n");
        resultArea.append("Total Time    : " + (time - remTime) + " hrs\n");
        resultArea.append("\nReasoning: Score = (interest_matches + 1) / (fee*0.01 + hrs + 1)\n");
        resultArea.append("Spots with high interest match + low cost + low time score highest.\n");

        mapPanel.repaint();
    }

    // Task 5: Brute-force comparison on full dataset
    private void runBruteForceComparison(int budget, int time, List<String> interests) {
        if (greedyResult.isEmpty()) runGreedyOptimization(budget, time, interests);

        List<TouristSpot> bestBrute = new ArrayList<>();
        int[] idx = {0, 1, 2, 3, 4};
        List<int[]> perms = new ArrayList<>();
        generatePermutations(idx, 0, perms);

        for (int[] perm : perms) {
            List<TouristSpot> candidate = new ArrayList<>();
            int remB = budget, remT = time;
            for (int i : perm) {
                TouristSpot s = spots.get(i);
                if (s.fee <= remB && s.visitHours <= remT) {
                    candidate.add(s);
                    remB -= s.fee;
                    remT -= s.visitHours;
                }
            }
            if (candidate.size() > bestBrute.size()) bestBrute = new ArrayList<>(candidate);
        }

        int greedyCost = greedyResult.stream().mapToInt(s -> s.fee).sum();
        int bruteCost  = bestBrute.stream().mapToInt(s -> s.fee).sum();

        resultArea.setText("--- TASK 5: BRUTE-FORCE vs GREEDY COMPARISON ---\n");
        resultArea.append("Permutations checked: " + perms.size() + "  (5! = 120)\n\n");
        resultArea.append(String.format("%-22s %-14s %-14s\n", "Metric", "Greedy", "Brute-Force"));
        resultArea.append("-".repeat(50) + "\n");
        resultArea.append(String.format("%-22s %-14d %-14d\n",
                "Spots Visited", greedyResult.size(), bestBrute.size()));
        resultArea.append(String.format("%-22s Rs.%-11d Rs.%-11d\n",
                "Total Cost", greedyCost, bruteCost));
        resultArea.append(String.format("%-22s %-14s %-14s\n",
                "Time Complexity", "O(N^2)", "O(N!)"));

        resultArea.append("\nGreedy Itinerary:\n");
        greedyResult.forEach(s -> resultArea.append("  - " + s.name + " (Rs." + s.fee + ")\n"));

        resultArea.append("\nBrute-Force Best:\n");
        bestBrute.forEach(s -> resultArea.append("  - " + s.name + " (Rs." + s.fee + ")\n"));

        resultArea.append("\nDiscussion:\n");
        resultArea.append("Greedy runs in O(N^2) — fast, near-optimal for large N.\n");
        resultArea.append("Brute-force checks all N! permutations — exact but exponential.\n");
        resultArea.append("For 20 spots, brute-force checks 2.4 quintillion combos — impossible.\n");
        resultArea.append("Greedy is the practical choice for real-world travel applications.\n");

        mapPanel.repaint();
    }

    private void generatePermutations(int[] arr, int start, List<int[]> result) {
        if (start == arr.length) { result.add(arr.clone()); return; }
        for (int i = start; i < arr.length; i++) {
            int tmp = arr[start]; arr[start] = arr[i]; arr[i] = tmp;
            generatePermutations(arr, start + 1, result);
            tmp = arr[start]; arr[start] = arr[i]; arr[i] = tmp;
        }
    }

    // Task 4: Coordinate map with visit path
    private void drawCoordinateMap(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = mapPanel.getWidth() - 50;
        int h = mapPanel.getHeight() - 55;

        double minLat = spots.stream().mapToDouble(s -> s.lat).min().orElse(0) - 0.01;
        double maxLat = spots.stream().mapToDouble(s -> s.lat).max().orElse(1) + 0.01;
        double minLon = spots.stream().mapToDouble(s -> s.lon).min().orElse(0) - 0.01;
        double maxLon = spots.stream().mapToDouble(s -> s.lon).max().orElse(1) + 0.01;

        Map<TouristSpot, Point> pointMap = new LinkedHashMap<>();
        for (TouristSpot s : spots) {
            int x = 20 + (int) ((s.lon - minLon) / (maxLon - minLon) * w);
            int y = 20 + (int) ((maxLat - s.lat) / (maxLat - minLat) * h);
            pointMap.put(s, new Point(x, y));
        }

        if (greedyResult.size() > 1) {
            g2.setColor(new Color(70, 130, 180));
            g2.setStroke(new BasicStroke(2));
            for (int i = 0; i < greedyResult.size() - 1; i++) {
                Point a = pointMap.get(greedyResult.get(i));
                Point b = pointMap.get(greedyResult.get(i + 1));
                if (a != null && b != null) g2.drawLine(a.x, a.y, b.x, b.y);
            }
        }

        for (Map.Entry<TouristSpot, Point> entry : pointMap.entrySet()) {
            TouristSpot s = entry.getKey();
            Point p = entry.getValue();
            boolean visited = greedyResult.contains(s);
            g2.setColor(visited ? new Color(34, 139, 34) : new Color(200, 60, 60));
            g2.fillOval(p.x - 7, p.y - 7, 14, 14);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(s.name, p.x + 9, p.y + 4);
        }

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.setColor(new Color(34, 139, 34));  g2.fillOval(12, h + 28, 10, 10);
        g2.setColor(Color.BLACK);             g2.drawString("Visited", 26, h + 37);
        g2.setColor(new Color(200, 60, 60));  g2.fillOval(82, h + 28, 10, 10);
        g2.setColor(Color.BLACK);             g2.drawString("Skipped", 96, h + 37);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TouristOptimizerGUI().setVisible(true));
    }
}
