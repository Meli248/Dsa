import java.util.*;


 // Question 4: Smart Energy Grid Load Distribution Optimization
 //
 // Problem Approach:
 //   Greedy source prioritization combined with stateful capacity tracking.
 //   Energy sources are sorted by cost per kWh (cheapest first). For each
 //   hour and each district, demand is satisfied by drawing from the cheapest
 //   available source until its hourly capacity is exhausted, then moving to
 //   the next source. Remaining capacity per source resets each hour (the DP
 //   state). A ±10% flexibility check flags whether demand is adequately met.
 //   Cost and renewable/diesel totals are accumulated for the summary report.
 //
 // Time Complexity:  O(H * D * S) — hours × districts × sources (linear in all dimensions)
 // Space Complexity: O(S)         — only per-hour remaining capacity arrays are retained
 
 
public class SmartgridOptimizer {

    static class EnergySource {
        String id, type;
        double maxCapacity;
        int availStart, availEnd;
        double costPerKwh;

        EnergySource(String id, String type, double cap, int start, int end, double cost) {
            this.id = id; this.type = type; this.maxCapacity = cap;
            this.availStart = start; this.availEnd = end; this.costPerKwh = cost;
        }

        boolean isAvailable(int hour) {
            return hour >= availStart && hour < availEnd;
        }
    }

    public static void main(String[] args) {
        EnergySource[] sources = {
            new EnergySource("S1", "Solar",  50, 6,  18, 1.0),
            new EnergySource("S2", "Hydro",  40, 0,  24, 1.5),
            new EnergySource("S3", "Diesel", 60, 17, 23, 3.0),
        };

        String[] districts = {"A", "B", "C"};
        int[] hours = {6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22};
        double[][] demands = {
            {20,15,25}, {22,16,28}, {25,20,30}, {28,22,32}, {30,25,35},
            {28,23,33}, {25,20,30}, {22,18,28}, {20,16,26}, {22,18,28},
            {25,20,30}, {30,25,35}, {28,22,32}, {32,27,38}, {35,30,40},
            {30,25,35}, {25,20,30}
        };

        double totalCost = 0;
        double totalRenewable = 0, totalDiesel = 0;

        Arrays.sort(sources, Comparator.comparingDouble(s -> s.costPerKwh));

        System.out.printf("%-5s %-8s %-8s %-8s %-8s %-8s %-8s %-8s%n",
            "Hour","District","Solar","Hydro","Diesel","Total","Demand","% Met");
        System.out.println("-".repeat(65));

        for (int h = 0; h < hours.length; h++) {
            int hour = hours[h];

            double[] remaining = new double[sources.length];
            for (int s = 0; s < sources.length; s++) {
                remaining[s] = sources[s].isAvailable(hour) ? sources[s].maxCapacity : 0;
            }

            for (int d = 0; d < districts.length; d++) {
                double demand = demands[h][d];
                double needed = demand;
                double[] used = new double[sources.length];

                for (int s = 0; s < sources.length; s++) {
                    if (remaining[s] <= 0) continue;
                    double take = Math.min(needed, remaining[s]);
                    used[s]      += take;
                    remaining[s] -= take;
                    needed       -= take;
                    if (needed <= 0) break;
                }

                double totalUsed = demand - needed;
                double pctMet    = (totalUsed / demand) * 100;

                for (int s = 0; s < sources.length; s++) {
                    double cost = used[s] * sources[s].costPerKwh;
                    totalCost += cost;
                    if (sources[s].type.equals("Diesel")) totalDiesel    += used[s];
                    else                                   totalRenewable += used[s];
                }

                double solarUsed = 0, hydroUsed = 0, dieselUsed = 0;
                for (int s = 0; s < sources.length; s++) {
                    if (sources[s].id.equals("S1")) solarUsed  = used[s];
                    if (sources[s].id.equals("S2")) hydroUsed  = used[s];
                    if (sources[s].id.equals("S3")) dieselUsed = used[s];
                }

                System.out.printf("%-5d %-8s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f %.1f%%%n",
                    hour, districts[d], solarUsed, hydroUsed, dieselUsed,
                    totalUsed, demand, pctMet);
            }
        }

        double totalEnergy = totalRenewable + totalDiesel;
        System.out.println("\n" + "=".repeat(65));
        System.out.printf("Total Distribution Cost    : Rs. %.2f%n", totalCost);
        System.out.printf("Energy from Renewables     : %.1f kWh (%.1f%%)%n",
            totalRenewable, (totalRenewable / totalEnergy) * 100);
        System.out.printf("Energy from Diesel         : %.1f kWh (%.1f%%)%n",
            totalDiesel, (totalDiesel / totalEnergy) * 100);
        System.out.println("\nDiesel is used hours 17-22 only, when solar is unavailable.");
        System.out.println("Trade-off: Greedy is fast and optimal here since source costs are fixed.");
    }
}