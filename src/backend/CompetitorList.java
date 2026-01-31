package backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * CompetitorList manages a list of NYCompetitor objects.
 * Provides methods to load from database, find top performer,
 * calculate score frequency, and find competitors by ID.
 * 
 * Author: Nirisha
 * Version: 2.0
 */
public class CompetitorList {

    private ArrayList<NYCompetitor> competitors;

    /** Constructor initializes empty competitor list */
    public CompetitorList() {
        competitors = new ArrayList<>();
    }

    /**
     * Loads all competitors from the database.
     * @param conn JDBC connection
     * @throws SQLException if database error occurs
     */
    public void loadFromDatabase(Connection conn) throws SQLException {
        String sql = "SELECT * FROM Competitors";
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Name name = new Name(rs.getString("firstName"), rs.getString("lastName"));
                String level = rs.getString("level");
                int age = rs.getInt("age");
                int[] scores = new int[5];
                for (int i = 0; i < 5; i++) scores[i] = rs.getInt("score" + (i + 1));
                NYCompetitor c = new NYCompetitor(rs.getInt("competitorID"), name, level, age, scores);
                competitors.add(c);
            }
        }
    }

    /** Returns all competitors in the list */
    public ArrayList<NYCompetitor> getCompetitors() { return competitors; }

    /**
     * Finds the competitor with the highest overall score.
     * @return NYCompetitor with highest score, or null if list is empty
     */
    public NYCompetitor getTopPerformer() {
        NYCompetitor top = null;
        double maxScore = Double.MIN_VALUE;
        for (NYCompetitor c : competitors)
            if (c.getOverallScore() > maxScore) { maxScore = c.getOverallScore(); top = c; }
        return top;
    }

    /**
     * Generates frequency of individual scores (1-5) across all competitors.
     * @return HashMap mapping score to frequency
     */
    public HashMap<Integer,Integer> getScoreFrequency() {
        HashMap<Integer,Integer> freq = new HashMap<>();
        for (NYCompetitor c : competitors)
            for (int score : c.getScoreArray())
                freq.put(score, freq.getOrDefault(score,0)+1);
        return freq;
    }

    /**
     * Finds a competitor by their ID.
     * @param id Competitor ID
     * @return NYCompetitor if found, null otherwise
     */
    public NYCompetitor findCompetitorByID(int id) {
        for (NYCompetitor c : competitors) if (c.getCompetitorID() == id) return c;
        return null;
    }
/**
 * Find competitor by first and last name
 */
public NYCompetitor findCompetitorByName(String firstName, String lastName) {
    for (NYCompetitor c : competitors) {
        if (c.getName().getFirstName().equalsIgnoreCase(firstName) &&
            c.getName().getLastName().equalsIgnoreCase(lastName)) {
            return c;
        }
    }
    return null;
}
}
