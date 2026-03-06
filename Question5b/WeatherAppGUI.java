// Algorithm Description (Algorithm Design)

// This application compares two execution models for fetching live weather data:

// Sequential Fetching: The program calls the OpenWeatherMap API for City 1, waits for a
//   response, then moves to City 2. Total time = sum of all individual request latencies.

// Parallel Fetching (Multithreading): The program spawns 5 threads simultaneously, one per city.
//   Each thread handles its own API call. Total time = only as long as the slowest single request.

// Thread Safety: Swing is not thread-safe. We use SwingUtilities.invokeLater() so that when a
//   background thread finishes, it safely hands the result back to the EDT (Event Dispatch Thread)
//   to update the table — preventing race conditions and GUI freezes.

// Latency Measurement: System.currentTimeMillis() is recorded before and after each batch.
//   A bar chart is drawn directly in the GUI to visualize the speedup.

// CountDownLatch: Used to block the timing thread until all 5 parallel threads have finished,
//   giving us the accurate total parallel elapsed time.

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.CountDownLatch;

public class WeatherAppGUI extends JFrame {

    // Replace with your free API key from https://openweathermap.org/api
    private static final String API_KEY  = "YOUR_API_KEY_HERE";
    private static final String BASE_URL =
            "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric";

    private final String[] cities = {"Kathmandu", "Pokhara", "Biratnagar", "Nepalgunj", "Dhangadhi"};

    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JButton fetchBtn;
    private JPanel chartPanel;
    private long seqTime = 0;
    private long parTime = 0;

    public WeatherAppGUI() {
        // Task 1: GUI Design
        setTitle("Multi-threaded Weather Data Collector");
        setSize(850, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        fetchBtn = new JButton("Fetch Weather (Sequential then Parallel)");
        fetchBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        add(fetchBtn, BorderLayout.NORTH);

        // Task 1: Tabular layout for weather results
        String[] columns = {"City", "Temp (°C)", "Humidity (%)", "Pressure (hPa)", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Click the button to fetch weather data.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        // Task 5: Bar chart for latency comparison
        chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawLatencyChart(g);
            }
        };
        chartPanel.setPreferredSize(new Dimension(850, 130));
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("Latency Comparison (ms)"));

        southPanel.add(statusLabel, BorderLayout.NORTH);
        southPanel.add(chartPanel, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);

        fetchBtn.addActionListener(e -> {
            fetchBtn.setEnabled(false);
            statusLabel.setText("Running sequential fetch...");
            new Thread(this::runComparison).start();
        });
    }

    // Task 5: Run sequential then parallel, measure both
    private void runComparison() {
        // 1. Sequential fetch
        SwingUtilities.invokeLater(() -> { tableModel.setRowCount(0); statusLabel.setText("Sequential fetch in progress..."); });
        long startSeq = System.currentTimeMillis();
        for (String city : cities) fetchWeather(city);
        seqTime = System.currentTimeMillis() - startSeq;

        // 2. Parallel fetch - Task 3: Multithreading
        SwingUtilities.invokeLater(() -> { tableModel.setRowCount(0); statusLabel.setText("Parallel fetch in progress..."); });
        CountDownLatch latch = new CountDownLatch(cities.length);
        long startPar = System.currentTimeMillis();

        for (String city : cities) {
            new Thread(() -> {
                fetchWeather(city);
                latch.countDown();
            }).start();
        }

        try { latch.await(); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
        parTime = System.currentTimeMillis() - startPar;

        double speedup = parTime > 0 ? (double) seqTime / parTime : 0;
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText(String.format(
                    "Sequential: %d ms  |  Parallel: %d ms  |  Speedup: %.2fx",
                    seqTime, parTime, speedup));
            fetchBtn.setEnabled(true);
            chartPanel.repaint();
        });
    }

    // Task 2: Fetch weather for one city via OpenWeatherMap API
    private void fetchWeather(String city) {
        String temp = "N/A", humidity = "N/A", pressure = "N/A", status = "Error";
        try {
            URL url = new URL(String.format(BASE_URL, city, API_KEY));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) response.append(line);
                in.close();
                String json = response.toString();
                temp     = extractValue(json, "\"temp\":");
                humidity = extractValue(json, "\"humidity\":");
                pressure = extractValue(json, "\"pressure\":");
                status   = "Success";
            } else {
                status = "HTTP " + conn.getResponseCode();
            }
        } catch (Exception e) {
            status = "Timeout/Error";
        }

        // Task 4: Thread-safe GUI update
        final String t = temp, h = humidity, p = pressure, s = status;
        SwingUtilities.invokeLater(() -> tableModel.addRow(new Object[]{city, t, h, p, s}));
    }

    private String extractValue(String json, String key) {
        int idx = json.indexOf(key);
        if (idx == -1) return "N/A";
        int start = idx + key.length();
        int end = start;
        while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
        return json.substring(start, end).trim();
    }

    // Task 5: Draw bar chart comparing sequential vs parallel latency
    private void drawLatencyChart(Graphics g) {
        if (seqTime == 0 && parTime == 0) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int chartH  = chartPanel.getHeight() - 40;
        long maxVal = Math.max(seqTime, parTime);
        int barW    = 80;
        int baseY   = chartH + 5;

        int seqH = maxVal > 0 ? (int) ((double) seqTime / maxVal * (chartH - 20)) : 0;
        int parH = maxVal > 0 ? (int) ((double) parTime / maxVal * (chartH - 20)) : 0;

        g2.setColor(new Color(220, 80, 80));
        g2.fillRect(50, baseY - seqH, barW, seqH);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("Sequential", 50, baseY + 15);
        g2.drawString(seqTime + " ms", 50, baseY - seqH - 4);

        g2.setColor(new Color(60, 160, 80));
        g2.fillRect(200, baseY - parH, barW, parH);
        g2.setColor(Color.BLACK);
        g2.drawString("Parallel", 200, baseY + 15);
        g2.drawString(parTime + " ms", 200, baseY - parH - 4);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WeatherAppGUI().setVisible(true));
    }
}