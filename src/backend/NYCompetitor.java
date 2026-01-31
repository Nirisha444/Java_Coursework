package backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

/**
 * Represents a competitor in a competition.
 * <p>
 * Stores competitor personal details, level, age, and scores for 5 rounds.
 * Provides methods to calculate weighted overall score and interact with a database.
 * </p>
 * 
 * @author Nirisha
 * @version 1.0
 */
public class NYCompetitor {

    /** Unique ID for the competitor. */
    private int competitorID;

    /** Name object storing first and last name of the competitor. */
    private Name name;

    /** Level of the competitor: Beginner, Intermediate, or Advanced. */
    private String level;

    /** Age of the competitor. */
    private int age;

    /** Array of scores for 5 rounds, each out of 5. */
    private int[] scores;

    // ---------------- Constructor ----------------

    /**
     * Constructs a new NYCompetitor with the specified details.
     *
     * @param competitorID the unique ID of the competitor 
     * @param name the Name object containing first and last name
     * @param level the level of the competitor (Beginner, Intermediate, Advanced)
     * @param age the age of the competitor
     * @param scores an array of 5 integer scores for the rounds (each 0–5)
     * @throws IllegalArgumentException if scores array is null or does not have length 5
     */
    public NYCompetitor(int competitorID, Name name, String level, int age, int[] scores) {
        if (scores == null || scores.length != 5) {
            throw new IllegalArgumentException("Scores must contain exactly 5 values.");
        }
        this.competitorID = competitorID;
        this.name = name;
        this.level = level;
        this.age = age;
        this.scores = scores;
    }

    // ---------------- Getters ----------------

    /**
     * Returns the competitor ID.
     *
     * @return competitorID
     */
    public int getCompetitorID() {
        return competitorID;
    }

    /**
     * Returns the Name object of the competitor.
     *
     * @return name
     */
    public Name getName() {
        return name;
    }

    /**
     * Returns the level of the competitor.
     *
     * @return level
     */
    public String getLevel() {
        return level;
    }

    /**
     * Returns the age of the competitor.
     *
     * @return age
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the array of scores for 5 rounds.
     *
     * @return scores array
     */
    public int[] getScoreArray() {
        return scores;
    }

    // ---------------- Setters ----------------

    /**
     * Sets the competitor ID.
     *
     * @param competitorID the new competitor ID
     */
    public void setCompetitorID(int competitorID) {
        this.competitorID = competitorID;
    }

    /**
     * Sets the Name object of the competitor.
     *
     * @param name the new Name object
     */
    public void setName(Name name) {
        this.name = name;
    }

    /**
     * Sets the level of the competitor.
     *
     * @param level the new level (Beginner, Intermediate, Advanced)
     */
    public void setLevel(String level) {
        this.level = level;
    }

    /**
     * Sets the age of the competitor.
     *
     * @param age the new age
     */
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Sets the scores array for 5 rounds.
     *
     * @param scores an array of 5 integer scores
     * @throws IllegalArgumentException if scores array is null or does not have length 5
     */
    public void setScores(int[] scores) {
        if (scores == null || scores.length != 5) {
            throw new IllegalArgumentException("Scores must contain exactly 5 values.");
        }
        this.scores = scores;
    }

    // ---------------- Scoring Logic ----------------

    /**
     * Calculates the weighted overall score of the competitor.
     * <p>
     * Total score is the sum of 5 rounds.
     * Average score = total / 5.
     * Weighted by level: Beginner=0.5, Intermediate=0.75, Advanced=1.0.
     * </p>
     *
     * @return weighted overall score as double
     */
    public double getOverallScore() {
        int total = 0;
        for (int s : scores) {
            total += s;
        }

        double average = total / 5.0;

        double weight;
        switch (level.toLowerCase()) {
            case "beginner":
                weight = 0.5;
                break;
            case "intermediate":
                weight = 0.75;
                break;
            case "advanced":
                weight = 1.0;
                break;
            default:
                weight = 1.0;
        }

        return average * weight;
    }

    // ---------------- Report Methods ----------------

    /**
     * Returns a detailed string with all competitor information.
     *
     * @return full details as string
     */
    public String getFullDetails() {
        return "Competitor ID: " + competitorID +
               ", Name: " + name.getFullName() +
               ", Age: " + age +
               ", Level: " + level +
               ", Scores: " + Arrays.toString(scores) +
               ", Overall Score: " + String.format("%.2f", getOverallScore());
    }

    /**
     * Returns a concise string with competitor ID, initials, and overall score.
     *
     * @return short details as string
     */
    public String getShortDetails() {
        return "ID-" + competitorID +
               " (" + name.getInitials() + ")" +
               " - Overall Score: " + String.format("%.2f", getOverallScore());
    }

    // ---------------- Database Methods ----------------

    /**
     * Saves this competitor's details into the database.
     * <p>
     * If the competitorID is 0, the ID will be auto-generated and updated in this object.
     * </p>
     *
     * @param conn the database connection
     * @throws SQLException if a database error occurs
     */
    public void saveToDatabase(Connection conn) throws SQLException {
        String sql = """
            INSERT INTO Competitors 
            (firstName, lastName, level, age, score1, score2, score3, score4, score5)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name.getFirstName());
            stmt.setString(2, name.getLastName());
            stmt.setString(3, level);
            stmt.setInt(4, age);

            for (int i = 0; i < 5; i++) {
                stmt.setInt(5 + i, scores[i]);
            }

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                competitorID = rs.getInt(1);
            }
        }
    }

    /**
     * Reads a competitor from the database by competitor ID.
     *
     * @param conn the database connection
     * @param competitorID the ID of the competitor to read
     * @return NYCompetitor object if found, otherwise null
     * @throws SQLException if a database error occurs
     */
    public static NYCompetitor readFromDatabase(Connection conn, int competitorID)
            throws SQLException {

        String sql = "SELECT * FROM Competitors WHERE competitorID = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, competitorID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Name name = new Name(
                        rs.getString("firstName"),
                        rs.getString("lastName")
                );

                int[] scores = new int[5];
                for (int i = 0; i < 5; i++) {
                    scores[i] = rs.getInt("score" + (i + 1));
                }

                return new NYCompetitor(
                        competitorID,
                        name,
                        rs.getString("level"),
                        rs.getInt("age"),
                        scores
                );
            }
        }
        return null;
    }

    /**
     * Updates this competitor's scores in the database.
     *
     * @param conn the database connection
     * @throws SQLException if a database error occurs
     */
    public void updateScoresInDatabase(Connection conn) throws SQLException {
        String sql = "UPDATE Competitors SET score1=?, score2=?, score3=?, score4=?, score5=? WHERE competitorID=?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < 5; i++) {
                stmt.setInt(i + 1, scores[i]);
            }
            stmt.setInt(6, competitorID);
            stmt.executeUpdate();
        }
    }
}
