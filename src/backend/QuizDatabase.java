package backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Handles database operations related to quiz questions.
 * <p>
 * Connects to the MySQL CompetitionDB database and fetches questions
 * by difficulty level and round number.
 * </p>
 * 
 * <p>Each round contains up to 5 questions, and this class ensures
 * a total of 25 questions (5 per round) for a given level.</p>
 * 
 * <p>Database connection details are hardcoded:
 * URL = "jdbc:mysql://localhost:3306/CompetitionDB", USER = "root", PASSWORD = ""</p>
 * 
 * <p>Note: Ensure the MySQL server is running and the database/schema exists.</p>
 * 
 * @author Nirisha
 * @version 1.0
 */
public class QuizDatabase {

    /** JDBC URL for the MySQL database. */
    private static final String URL = "jdbc:mysql://localhost:3306/CompetitionDB";

    /** Database username. */
    private static final String USER = "root";

    /** Database password (empty string in this setup). */
    private static final String PASSWORD = "";

    // ---------------- Methods ----------------

    /**
     * Fetches 5 random questions for each of the 5 rounds for the specified level.
     * <p>
     * For each round (1–5), all questions matching the level are retrieved from
     * the database, shuffled randomly, and up to 5 are selected.
     * </p>
     * <p>
     * Total returned questions = 25 per level (if at least 5 questions exist per round).
     * </p>
     *
     * @param level the difficulty level ("Beginner", "Intermediate", "Advanced")
     * @return an ArrayList of Questions objects (total up to 25)
     */
    public static ArrayList<Questions> getQuestionsByLevel(String level) {
        ArrayList<Questions> finalQuestions = new ArrayList<>();
        String sql = "SELECT * FROM Questions WHERE level = ? AND round = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int round = 1; round <= 5; round++) {
                stmt.setString(1, level);
                stmt.setInt(2, round);

                ResultSet rs = stmt.executeQuery();
                ArrayList<Questions> roundQuestions = new ArrayList<>();

                while (rs.next()) {
                    roundQuestions.add(new Questions(
                            rs.getInt("questionID"),
                            rs.getString("text"),
                            rs.getString("level"),
                            rs.getInt("round"),
                            rs.getString("optionA"),
                            rs.getString("optionB"),
                            rs.getString("optionC"),
                            rs.getString("optionD"),
                            rs.getString("correctAnswer")
                    ));
                }

                // Shuffle and take up to 5 questions per round
                Collections.shuffle(roundQuestions);
                int questionsToTake = Math.min(5, roundQuestions.size());
                for (int i = 0; i < questionsToTake; i++) {
                    finalQuestions.add(roundQuestions.get(i));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return finalQuestions;
    }
}
