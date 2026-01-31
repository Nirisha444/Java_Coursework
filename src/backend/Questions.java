package backend;

/**
 * Represents a quiz question in the competition.
 * <p>
 * Stores question text, difficulty level, round number, multiple-choice options,
 * and the correct answer.
 * </p>
 * 
 * <p>Levels can be: Beginner, Intermediate, Advanced.</p>
 * <p>Round numbers range from 1 to 5.</p>
 * 
 * @author Nirisha
 * @version 1.0
 */
public class Questions {

    /** Unique ID for the question. */
    private int questionID;

    /** The text of the question. */
    private String questionText;

    /** Difficulty level of the question: Beginner, Intermediate, Advanced. */
    private String level;

    /** The round number this question belongs to (1–5). */
    private int roundNumber;

    /** Option A for the multiple-choice question. */
    private String optionA;

    /** Option B for the multiple-choice question. */
    private String optionB;

    /** Option C for the multiple-choice question. */
    private String optionC;

    /** Option D for the multiple-choice question. */
    private String optionD;

    /** The correct option: "A", "B", "C", or "D". */
    private String correctOption;

    // ---------------- Constructor ----------------

    /**
     * Constructs a new Questions object with the specified details.
     *
     * @param questionID unique identifier for the question
     * @param questionText the text of the question
     * @param level the difficulty level (Beginner, Intermediate, Advanced)
     * @param roundNumber the round number this question belongs to (1–5)
     * @param optionA text for option A
     * @param optionB text for option B
     * @param optionC text for option C
     * @param optionD text for option D
     * @param correctOption the correct option ("A", "B", "C", or "D")
     */
    public Questions(int questionID, String questionText, String level,
                     int roundNumber, String optionA, String optionB,
                     String optionC, String optionD, String correctOption) {

        this.questionID = questionID;
        this.questionText = questionText;
        this.level = level;
        this.roundNumber = roundNumber;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
    }

    // ---------------- Getters ----------------

    /**
     * Returns the unique question ID.
     *
     * @return questionID
     */
    public int getQuestionID() {
        return questionID;
    }

    /**
     * Returns the text of the question.
     *
     * @return questionText
     */
    public String getQuestionText() {
        return questionText;
    }

    /**
     * Returns the difficulty level of the question.
     *
     * @return level
     */
    public String getLevel() {
        return level;
    }

    /**
     * Returns the round number this question belongs to.
     *
     * @return roundNumber
     */
    public int getRoundNumber() {
        return roundNumber;
    }

    /**
     * Returns option A text.
     *
     * @return optionA
     */
    public String getOptionA() {
        return optionA;
    }

    /**
     * Returns option B text.
     *
     * @return optionB
     */
    public String getOptionB() {
        return optionB;
    }

    /**
     * Returns option C text.
     *
     * @return optionC
     */
    public String getOptionC() {
        return optionC;
    }

    /**
     * Returns option D text.
     *
     * @return optionD
     */
    public String getOptionD() {
        return optionD;
    }

    /**
     * Returns the correct option for the question.
     *
     * @return correctOption ("A", "B", "C", or "D")
     */
    public String getCorrectOption() {
        return correctOption;
    }
}
