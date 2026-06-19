Author: Sebastian Martinez
Date: 12/4/25

Description: This application is an implementation of the backtracking algorithm for the 0-1 Knapsack problem. It operates/interfaces via commandline, with user input via keyboard.
Once user runs the app, they will be prompted with four choices: 1-3 will be premade item data (1 being the example from the book assignment), and option 4 will allow the user to input their own integers, choosing number of items, weight limit, and each item's profit and weight.
After data is input or an example dataset is selected by inputting a number 1-4, the app will display the data re-ordered by profit/weight ratio.
Then it will map the sequence in which combination nodes are visited, noting level, profit, weight, bound, included combination, and comments on if it's the new best solution, and if/why the node is pruned.
It will then reprint the best set, along with the final combined value, final weight, and a list of the items to take.
Then a short efficiency summary noting how many nodes were not visited due to pruning. It will then quit & exit.

Files included:
                1.Martinez01KnapsackApp.java
                2.Martinez01KnapsackApp.class
                3.Martinez01KnapsackApp$SebastianItemType.class
To run, call: 
                java Martinez01KnapsackApp