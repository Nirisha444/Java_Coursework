package tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import backend.NYCompetitor;
import backend.Name;
import backend.CompetitorList;

public class CompetitorSystemTest {

    // 1. Number of scores validation
    @Test
    public void testValidNumberOfScores() {
        int[] scores = {5, 4, 3, 2, 1};
        NYCompetitor c = new NYCompetitor(1, new Name("Nirisha", "Yadav"), "Beginner", 20, scores);
        assertEquals(5, c.getScoreArray().length, "Competitor should have exactly 5 scores");
    }

    // 2. Object naming / full name validation
    @Test
    public void testNameNotEmpty() {
        NYCompetitor c = new NYCompetitor(2, new Name("Rozan", "Giri"), "Advanced", 30, new int[]{3,3,3,3,3});
        assertFalse(c.getName().getFullName().isEmpty(), "Competitor name should not be empty");
    }

    // 3. Initials calculation
    @Test
    public void testInitialsCorrect() {
        NYCompetitor c = new NYCompetitor(3, new Name("Pritija", "Ghising"), "Beginner", 22, new int[]{4,4,4,4,4});
        assertEquals("PG", c.getName().getInitials(), "Initials should match first letters of first and last name");
    }

    // 4. Overall score calculation (weighted by level)
    @Test
    public void testOverallScoreCalculation() {
        int[] scores = {5, 5, 5, 5, 5};
        NYCompetitor c = new NYCompetitor(4, new Name("Eve", "Black"), "Intermediate", 28, scores);
        double expected = (5+5+5+5+5)/5.0 * 0.75; // Intermediate weight = 0.75
        assertEquals(expected, c.getOverallScore(), 0.001, "Overall score should match weighted calculation");
    }

    // 5. Top performer / leaderboard validation
    @Test
    public void testTopPerformerInCompetitorList() {
        CompetitorList list = new CompetitorList();

        list.getCompetitors().add(new NYCompetitor(1, new Name("A", "A"), "Beginner", 20, new int[]{5,5,5,5,5}));
        list.getCompetitors().add(new NYCompetitor(2, new Name("B", "B"), "Advanced", 22, new int[]{4,4,4,4,4}));
        list.getCompetitors().add(new NYCompetitor(3, new Name("C", "C"), "Intermediate", 25, new int[]{5,5,5,5,5}));

        NYCompetitor top = list.getTopPerformer();
        assertEquals("B B", top.getName().getFullName(), "Top performer should be B B based on weighted scores");
    }
}