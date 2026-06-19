import java.util.*;

//0-1 Knapsack Problem [Project 3] - Sebastian Martinez (12/4/2025)

//Once user runs the app, they will be prompted with four choices: 1-3 will be premade item data (1 being the example from the book assignment), and option 4 will allow the user to input their own integers, choosing number of items, weight limit, and each item's profit and weight.
//After data is input or an example dataset is selected by inputting a number 1-4, the app will display the data re-ordered by profit/weight ratio.
//Then it will map the sequence in which combination nodes are visited, noting level, profit, weight, bound, included combination, and comments on if it's the new best solution, and if/why the node is pruned.
//It will then reprint the best set, along with the final combined value, final weight, and a list of the items to take.
//Then a short efficiency summary noting how many nodes were not visited due to pruning. It will then quit & exit.

public class Martinez01KnapsackApp {        // Main class
    static class SebastianItemType {        // Item class
        int profit;
        int weight;
        double ratio;
        SebastianItemType(int profit, int weight) {
            this.profit = profit;
            this.weight = weight;
            this.ratio = (double) profit / weight;
        }
    }

    static List<SebastianItemType> items;
    static int n;
    static int W;

    // Globals
    static int maxprofit;
    static int bestweight;
    static String[] bestset;
    static String[] include;
    static List<String> visitedNodes;
    static int prunedCount;
    static int expandedCount;

    public static void main(String[] args) {        // Main method
        Scanner sc = new Scanner(System.in);

        System.out.println("Choose dataset:");   // User input for dataset selection
        System.out.println("1. Example 1 (profits={20,30,35,12,3}, weights={2,5,7,3,1}, W=9) *Main Book Assignment*");
        System.out.println("2. Example 2 (profits={40,100,30,50,20}, weights={2,10,5,10,5}, W=21)");
        System.out.println("3. Example 3 (profits={14,64,51,52,32,32,5,25}, weights={13,24,18,15,58,17,4,11}, W=55)");
        System.out.println("4. Custom input");
        System.out.println("\nEnter choice (1-4): ");

        int choice = sc.nextInt();

        int[] profits, weights;                     // Initialize item profits, weights, and capacity based on user choice
        if (choice == 1) {
            profits = new int[]{20, 30, 35, 12, 3};
            weights = new int[]{2, 5, 7, 3, 1};
            W = 9;
        } else if (choice == 2) {
            profits = new int[]{40, 100, 30, 50, 20};
            weights = new int[]{2, 10, 5, 10, 5};
            W = 21;
        } else if (choice == 3) {
            profits = new int[]{14, 64, 51, 52, 32, 32, 5, 25};
            weights = new int[]{13, 24, 18, 15, 58, 17, 4, 11};
            W = 55;
        } else {
            System.out.print("====== Entering Custom Data ======\nEnter number of items: ");    // Custom input
            n = sc.nextInt();
            profits = new int[n];
            weights = new int[n];
            System.out.print("Enter knapsack capacity W: ");
            W = sc.nextInt();
            for (int i = 0; i < n; i++) {
                System.out.print("Enter profit for item " + (i+1) + ": ");
                profits[i] = sc.nextInt();
                System.out.print("Enter weight for item " + (i+1) + ": ");
                weights[i] = sc.nextInt();
            }
        }

        items = new ArrayList<>();          // Order items by profit/weight ratio
        for (int i = 0; i < profits.length; i++) {
            items.add(new SebastianItemType(profits[i], weights[i]));
        }
        items.sort((a, b) -> Double.compare(b.ratio, a.ratio));

        n = items.size();
        bestset = new String[n];
        include = new String[n];
        Arrays.fill(include, "no");
        visitedNodes = new ArrayList<>();
        maxprofit = 0;
        prunedCount = 0;
        expandedCount = 0;

        // Run algorithm
        knapsack(0, 0, 0);

        // Output results
        System.out.println("\nItems sorted by profit/weight ratio:");       // Display sorted items
        for (int i = 0; i < n; i++) {
            SebastianItemType it = items.get(i);
            System.out.println("Item " + (i+1) + " (profit=" + it.profit + ", weight=" + it.weight + ")");
        }
        System.out.println("====== Max Weight: " + W + " ======");

        System.out.println("\nVisited nodes:");
        for (String node : visitedNodes) {
            System.out.println(node);
        }

        System.out.println("\nBest Set: " + Arrays.toString(bestset));
        System.out.println("Best Profit: " + maxprofit);
        System.out.println("Final Weight: " + bestweight);
        System.out.println("\nItems to Take:");
        for (int i = 0; i < n; i++) {                       // Display items in best set
            if ("yes".equals(bestset[i])) {
                SebastianItemType it = items.get(i);
                System.out.println("Item " + (i+1) + " (profit=" + it.profit + ", weight=" + it.weight + ")");
            }
        }

        // Efficiency summary
        System.out.println("\nEfficiency Summary:");
        //System.out.println("Expanded nodes: " + expandedCount);
        //System.out.println("Pruned nodes: " + prunedCount);
        int totalPossible = (int) Math.pow(2, n);
        int notVisited = totalPossible - expandedCount;
        System.out.println("Total possible subsets: " + totalPossible);
        System.out.println("Nodes not visited due to pruning: " + notVisited);
        double percentPruned = 100.0 * notVisited / totalPossible;
        System.out.printf("Efficiency: %.2f%% of nodes pruned\n", percentPruned);
        sc.close();
    }

    static void knapsack(int i, int profit, int weight) {   // Branch and Bound Knapsack method
        double bound = calculateBound(i, profit, weight);

        String log = "Level " + i + ", Profit " + profit + ", Weight " + weight        //Current node log
                + ", Bound " + String.format("%.2f", bound)
                + ", Include " + Arrays.toString(include);

        //boolean currentbest = false;
        if (weight <= W && profit > maxprofit) {
            maxprofit = profit;
            bestweight = weight;
            bestset = include.clone();
            log += " --> NEW BEST SOLUTION FOUND (profit " + profit + ")";
            //currentbest = true;
        }

        boolean pruned = false;
        if (weight >= W) {             // Pruning conditions
            log += " --> PRUNED: current weight (" + weight 
                    + ") \u2265 max allowed weight (" + W + ")";
            pruned = true;
        } else if (bound <= maxprofit) {
            log += " --> PRUNED: bound (" + String.format("%.2f", bound)
                    + ") \u2264 current maxprofit (" + maxprofit + ")";
            pruned = true;
        }

        visitedNodes.add(log);

        if (pruned) {
            prunedCount++;
        } else {
            expandedCount++;
        }

        if (!pruned && i < n) {             // Explore further nodes
            include[i] = "yes";
            knapsack(i + 1, profit + items.get(i).profit, weight + items.get(i).weight);

            include[i] = "no";
            knapsack(i + 1, profit, weight);
        }
    }

    static double calculateBound(int i, int profit, int weight) { // Bound calculation
        if (weight >= W) return 0;

        double bound = profit;
        int totweight = weight;
        int j = i;

        while (j < n && totweight + items.get(j).weight <= W) {
            totweight += items.get(j).weight;
            bound += items.get(j).profit;
            j++;
        }

        if (j < n) {
            bound += (double)(W - totweight) * items.get(j).ratio;
        }

        return bound;
    }
}
