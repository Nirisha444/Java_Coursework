package backend;

import java.sql.*;
import java.util.HashMap;

/**
 * Manager class connects to CompetitionDB, loads competitors, 
 * prints reports including top performer, statistics, 
 * score frequencies, and allows user interaction.
 * 
 * Author: Nirisha
 * Version: 2.0
 */
public class Manager {

    /**
     * Main method to run Manager report.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/CompetitionDB";
        String user = "root";
        String password = ""; // Adjust if necessary

        try (Connection conn = DriverManager.getConnection(url,user,password)) {

            CompetitorList competitorList = new CompetitorList();
            competitorList.loadFromDatabase(conn);

            // Competitor table
            System.out.println("Competitor Table:");
            System.out.printf("%-5s %-15s %-12s %-20s %-6s%n","ID","Name","Level","Scores","Overall");
            for (NYCompetitor c : competitorList.getCompetitors()) {
                System.out.printf("%-5d %-15s %-12s %-20s %-6.1f%n",
                        c.getCompetitorID(), c.getName().getFullName(), c.getLevel(),
                        java.util.Arrays.toString(c.getScoreArray()), c.getOverallScore());
            }

            // Top performer
            NYCompetitor top = competitorList.getTopPerformer();
            if (top != null) {
                System.out.println("\n--- Top Performer ---");
                System.out.println(top.getFullDetails());
            }

            // Statistical summary
            System.out.println("\n--- Statistical Summary ---");
            System.out.println("Total competitors: " + competitorList.getCompetitors().size());
            if (top != null)
                System.out.println("Highest scorer: " + top.getName().getFullName() + " (" + top.getOverallScore() + ")");

            // Frequency of scores
            HashMap<Integer,Integer> freq = competitorList.getScoreFrequency();
            System.out.print("Score freq: ");
            for (int i=1;i<=5;i++) System.out.print(i + ":" + freq.getOrDefault(i,0)+" ");
            System.out.println();

            // User interaction
            java.util.Scanner sc = new java.util.Scanner(System.in);
            System.out.print("Enter Competitor ID: ");
            int id = sc.nextInt();
            NYCompetitor c = competitorList.findCompetitorByID(id);
            if (c != null) System.out.println(c.getShortDetails());
            else System.out.println("Invalid Competitor ID!");

        } catch (SQLException e) {
            System.out.println("Database error: "+e.getMessage());
        }
    }
}
