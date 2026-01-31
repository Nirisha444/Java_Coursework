package gui;

import backend.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class QuizGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField firstNameField, lastNameField, ageField;
    private String loggedInFirstName;
    private String loggedInLastName;
    private String loggedInLevel;
    private int loggedInAge;


    // Dashboard
    private JLabel welcomeLabel;

    // Quiz
    private CompetitorList competitorList;
    private NYCompetitor currentCompetitor;
    private ArrayList<Questions> quizQuestions;
    private int currentQuestionIndex = 0, currentRoundIndex = 0;
    private int[] userScores = new int[5];
    private int roundScore = 0;

    private JLabel questionLabel, roundLabel;
    private JRadioButton[] options;
    private ButtonGroup optionGroup;
    private JButton nextBtn;

    // Leaderboard
    private JTable leaderboardTable;
    private JLabel statsLabel;

    // Competitor Details
    private JTextField idField;
    private JTextArea detailsArea;

    public QuizGUI() {
        setTitle("Quiz Competition Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245,245,245));

        competitorList = new CompetitorList();
        loadCompetitors();

        mainPanel.add(buildLoginPanel(), "Login");
        mainPanel.add(buildDashboardPanel(), "Dashboard");
        mainPanel.add(buildLeaderboardPanel(), "Leaderboard");
        mainPanel.add(buildCompetitorDetailsPanel(), "Details");
        mainPanel.add(buildQuizPanel(), "Quiz");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
        setVisible(true);
    }

    private void loadCompetitors() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/CompetitionDB","root","")) {
            competitorList.loadFromDatabase(conn);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,"Database error: "+e.getMessage());
        }
    }

    private void styleButton(JButton btn, Color bg, Color hover) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK); 
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(bg.darker(),2,true));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(220,50));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(bg); }
        });
    }

    private JPanel createCardPanel(JComponent content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new EmptyBorder(20,20,20,20),
                new LineBorder(new Color(200,200,200),1,true)
        ));
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel createHeaderLabel(String text, int size) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, size));
        lbl.setForeground(new Color(30,30,30));
        lbl.setBorder(new EmptyBorder(20,0,20,0));
        return lbl;
    }

        private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(250,250,250)); 
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel headingLabel = new JLabel("Quiz App Login");
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        headingLabel.setHorizontalAlignment(JLabel.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;   
        panel.add(headingLabel, gbc);

        int row = 1;
        gbc.gridwidth = 1;   

        // First Name
        JLabel firstNameLabel = new JLabel("First Name:");
        firstNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(firstNameLabel, gbc);

        firstNameField = new JTextField(15);
        firstNameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        gbc.gridx = 1;
        panel.add(firstNameField, gbc);

        row++;

        // Last Name
        JLabel lastNameLabel = new JLabel("Last Name:");
        lastNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(lastNameLabel, gbc);

        lastNameField = new JTextField(15);
        lastNameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        gbc.gridx = 1;
        panel.add(lastNameField, gbc);

        row++;

        // Age
        JLabel ageLabel = new JLabel("Age:");
        ageLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(ageLabel, gbc);

        ageField = new JTextField(15);
        ageField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        gbc.gridx = 1;
        panel.add(ageField, gbc);

        gbc.gridy++; gbc.gridx=0;
        JLabel levelLabel = new JLabel("Level:");
        levelLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(levelLabel, gbc);
        JComboBox<String> levelCombo = new JComboBox<>(new String[]{"Beginner","Intermediate","Advanced"});
        levelCombo.setFont(new Font("Segoe UI", Font.PLAIN,18));
        gbc.gridx=1; panel.add(levelCombo, gbc);

        gbc.gridy++; gbc.gridx=0; gbc.gridwidth=2; gbc.anchor=GridBagConstraints.CENTER;
        JButton loginBtn = new JButton("Login");
        styleButton(loginBtn, new Color(200,200,200), new Color(180,180,180));
        loginBtn.addActionListener(e -> {

            loggedInFirstName = firstNameField.getText().trim();
            loggedInLastName  = lastNameField.getText().trim();
            loggedInLevel = (String) levelCombo.getSelectedItem();

            if (loggedInFirstName.isEmpty() || loggedInLastName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both first and last name");
                return;
            }

            try {
                loggedInAge = Integer.parseInt(ageField.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid age");
                return;
            }

            currentCompetitor = new NYCompetitor(
                0,
                new Name(loggedInFirstName, loggedInLastName),
                loggedInLevel,
                loggedInAge,
                new int[5]
            );

            welcomeLabel.setText(
                "Welcome, " + loggedInFirstName + " " + loggedInLastName
            );

            cardLayout.show(mainPanel, "Dashboard");
        });

        panel.add(loginBtn, gbc);

        return panel;
    }

    // Dashboard 
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245,245,245));

        welcomeLabel = createHeaderLabel("", 32);
        panel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245,245,245));
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBorder(new EmptyBorder(50, 250, 50, 250));

        JButton startBtn = new JButton("Start Quiz");
        JButton leaderboardBtn = new JButton("Leaderboard");
        JButton detailsBtn = new JButton("Competitor Details");
        JButton logoutBtn = new JButton("Logout");

        JButton[] buttons = {startBtn, leaderboardBtn, detailsBtn, logoutBtn};
        Color[] colors = {new Color(220,220,220), new Color(200,220,200), new Color(255,220,180), new Color(250,180,180)};
        Color[] hover = {new Color(200,200,200), new Color(180,220,180), new Color(255,200,150), new Color(240,150,150)};
        for(int i=0;i<buttons.length;i++){
            styleButton(buttons[i], colors[i], hover[i]);
            buttons[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            buttons[i].setAlignmentX(Component.CENTER_ALIGNMENT);
            btnPanel.add(buttons[i]);
            btnPanel.add(Box.createRigidArea(new Dimension(0,20)));
        }

        startBtn.addActionListener(e -> startQuiz());
        leaderboardBtn.addActionListener(e -> { updateLeaderboardTable(); cardLayout.show(mainPanel,"Leaderboard"); });
        detailsBtn.addActionListener(e -> cardLayout.show(mainPanel,"Details"));
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel,"Login"));

        panel.add(btnPanel, BorderLayout.CENTER);
        return panel;
    }

    //Quiz Panel
    private JPanel buildQuizPanel() {
        JPanel quizPanel = new JPanel(new BorderLayout());
        quizPanel.setBackground(new Color(245,245,245));

        roundLabel = new JLabel("Round 1", SwingConstants.CENTER);
        roundLabel.setFont(new Font("Segoe UI", Font.BOLD,24));
        roundLabel.setBorder(new EmptyBorder(10,0,10,0));

        questionLabel = new JLabel("Question", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Segoe UI", Font.PLAIN,20));
        questionLabel.setBorder(new EmptyBorder(0,20,20,20));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245,245,245));
        JPanel questionCard = createCardPanel(questionLabel);
        topPanel.add(roundLabel, BorderLayout.NORTH);
        topPanel.add(questionCard, BorderLayout.CENTER);
        quizPanel.add(topPanel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4,1,15,15));
        optionsPanel.setBorder(new EmptyBorder(30,250,30,250));
        optionsPanel.setBackground(new Color(245,245,245));

        optionGroup = new ButtonGroup();
        options = new JRadioButton[4];
        for(int i=0;i<4;i++){
            options[i] = new JRadioButton("Option");
            options[i].setFont(new Font("Segoe UI",Font.PLAIN,18));
            options[i].setBackground(Color.WHITE);
            options[i].setBorder(new LineBorder(new Color(200,200,200),1,true));
            optionGroup.add(options[i]);
            optionsPanel.add(options[i]);
        }
        quizPanel.add(optionsPanel, BorderLayout.CENTER);

        nextBtn = new JButton("Next");
        styleButton(nextBtn, new Color(220,220,220), new Color(200,200,200));
        nextBtn.setPreferredSize(new Dimension(180,50));
        nextBtn.addActionListener(e -> processAnswer());
        JPanel bottom = new JPanel(); bottom.setBackground(new Color(245,245,245)); bottom.add(nextBtn);
        quizPanel.add(bottom, BorderLayout.SOUTH);

        return quizPanel;
    }

    private JPanel buildLeaderboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245,245,245));

        JLabel title = createHeaderLabel("Leaderboard", 28);
        panel.add(title, BorderLayout.NORTH);

        leaderboardTable = new JTable();
        leaderboardTable.setFillsViewportHeight(true);
        leaderboardTable.setRowHeight(32);
        leaderboardTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD,18));
        leaderboardTable.setFont(new Font("Segoe UI", Font.PLAIN,16));
        leaderboardTable.setGridColor(new Color(200,200,200));

        JScrollPane tableScroll = new JScrollPane(leaderboardTable);
        panel.add(tableScroll, BorderLayout.CENTER);

        // ----------------- Bottom Panel -----------------
        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN,16));

        JButton backBtn = new JButton("Back");
        styleButton(backBtn, new Color(250,180,180), new Color(240,150,150));
        backBtn.setPreferredSize(new Dimension(120,40));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel,"Dashboard"));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245,245,245));

        // Wrap statsLabel in scroll pane
        JScrollPane statsScroll = new JScrollPane(statsLabel);
        statsScroll.setPreferredSize(new Dimension(0, 100)); // give some height
        bottomPanel.add(statsScroll, BorderLayout.CENTER);

        // back button at bottom
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245,245,245));
        btnPanel.add(backBtn);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    
    private void updateLeaderboardTable() {

        ArrayList<NYCompetitor> competitors = competitorList.getCompetitors();

        String[] cols = {
            "ID", "Name", "Level",
            "score1", "score2", "score3", "score4", "score5",
            "Overall"
        };
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        HashMap<Integer, Integer> freq = new HashMap<>();
        NYCompetitor top = null;
        double maxScore = -1;

        for (NYCompetitor c : competitors) {

            Object[] row = new Object[9];
            row[0] = c.getCompetitorID();
            row[1] = c.getName().getFullName();
            row[2] = c.getLevel();

            int[] s = c.getScoreArray();
            for (int i = 0; i < 5; i++) {
                row[3 + i] = s[i];
                freq.put(s[i], freq.getOrDefault(s[i], 0) + 1);
            }

            double overall = c.getOverallScore();
            row[8] = String.format("%.2f", overall);

            if (overall > maxScore) {
                maxScore = overall;
                top = c;
            }

            model.addRow(row);
        }

        leaderboardTable.setModel(model);

        // ---------------- Build summary ----------------
        StringBuilder summary = new StringBuilder("<html><body style='text-align:center'>");
        summary.append("<b>Total competitors:</b> ").append(competitors.size()).append("<br>");

        if (top != null) {
            summary.append("<b>Top performer:</b> ")
                   .append(top.getName().getFullName())
                   .append(" (")
                   .append(String.format("%.2f", top.getOverallScore()))
                   .append(")<br>");
        }

        summary.append("<b>Frequency of individual scores:</b><br>");
        summary.append("<b>Score:</b> ");
        for (Integer score : new TreeSet<>(freq.keySet())) {
            summary.append(score).append(" ");
        }
        summary.append("<br>");

        summary.append("<b>Frequency:</b> ");
        for (Integer score : new TreeSet<>(freq.keySet())) {
            summary.append(freq.get(score)).append(" ");
        }
        summary.append("<br></body></html>");

        statsLabel.setText(summary.toString());
        statsLabel.revalidate();
        statsLabel.repaint();
    }

    private JPanel buildCompetitorDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245,245,245));

        JLabel title = createHeaderLabel("Competitor Details",24);
        panel.add(title,BorderLayout.NORTH);

        // Input panel for competitor ID
        JPanel inputPanel = new JPanel(); 
        inputPanel.setBackground(new Color(245,245,245));
        JLabel idLabel = new JLabel("Enter Competitor ID:");
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        inputPanel.add(idLabel);

        idField = new JTextField(10); 
        idField.setFont(new Font("Segoe UI", Font.PLAIN,16)); 
        inputPanel.add(idField);

        JButton fullBtn = new JButton("Full Details"); 
        styleButton(fullBtn, new Color(200,220,200), new Color(180,200,180)); 
        inputPanel.add(fullBtn);

        JButton shortBtn = new JButton("Short Details"); 
        styleButton(shortBtn, new Color(200,220,220), new Color(180,200,200)); 
        inputPanel.add(shortBtn);

        panel.add(inputPanel,BorderLayout.NORTH);

        // Text area to display details
        detailsArea = new JTextArea(15,50); 
        detailsArea.setFont(new Font("Segoe UI",Font.PLAIN,16));
        detailsArea.setEditable(false); 
        detailsArea.setLineWrap(true); 
        detailsArea.setWrapStyleWord(true);
        detailsArea.setBorder(new LineBorder(new Color(200,200,200),1,true));
        panel.add(new JScrollPane(detailsArea),BorderLayout.CENTER);

        // Action listeners for buttons
        fullBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                NYCompetitor c = competitorList.findCompetitorByID(id);
                if(c != null) detailsArea.setText(c.getFullDetails());
                else detailsArea.setText("Competitor not found!");
            } catch(NumberFormatException ex) {
                detailsArea.setText("Enter valid ID!");
            }
        });

        shortBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                NYCompetitor c = competitorList.findCompetitorByID(id);
                if(c != null) detailsArea.setText(c.getShortDetails());
                else detailsArea.setText("Competitor not found!");
            } catch(NumberFormatException ex) {
                detailsArea.setText("Enter valid ID!");
            }
        });

        // Back button
        JButton backBtn = new JButton("Back"); 
        styleButton(backBtn,new Color(250,180,180), new Color(240,150,150));
        backBtn.addActionListener(e -> cardLayout.show(mainPanel,"Dashboard"));
        panel.add(backBtn,BorderLayout.SOUTH);

        return panel;
    }

    // Quiz Logic
    private void startQuiz() {
        quizQuestions = QuizDatabase.getQuestionsByLevel(loggedInLevel);
        Collections.shuffle(quizQuestions);
        currentQuestionIndex = 0;
        currentRoundIndex = 0;
        userScores = new int[5];
        roundScore = 0;
        showQuestion();
        cardLayout.show(mainPanel,"Quiz");
    }

    private void showQuestion() {
        if (currentQuestionIndex >= quizQuestions.size()) { endQuiz(); return; }

        Questions q = quizQuestions.get(currentQuestionIndex);
        int questionInRound = (currentQuestionIndex % 5) + 1;
        roundLabel.setText("Round " + (currentRoundIndex+1) + " - Question " + questionInRound);
        questionLabel.setText("<html><p style='width:700px'>" + q.getQuestionText() + "</p></html>");
        options[0].setText("A. " + q.getOptionA());
        options[1].setText("B. " + q.getOptionB());
        options[2].setText("C. " + q.getOptionC());
        options[3].setText("D. " + q.getOptionD());
        optionGroup.clearSelection();
    }

    private void processAnswer() {
        Questions q = quizQuestions.get(currentQuestionIndex);

        // Check which option is selected
        String selected = null;
        for(int i=0;i<4;i++){
            if(options[i].isSelected()){
                selected = switch(i){
                    case 0 -> "A"; case 1 -> "B"; case 2 -> "C"; case 3 -> "D"; default -> null;
                };
            }
        }

        // If nothing selected, treat as 0 (roundScore unchanged)
        if(selected != null && selected.equals(q.getCorrectOption())){
            roundScore += 1; // add point for correct
        }

        currentQuestionIndex++;

        // Every 5 questions, store round score
        if(currentQuestionIndex % 5 == 0){
            userScores[currentRoundIndex] = roundScore;
            currentRoundIndex++;
            roundScore = 0;
        }

        if(currentRoundIndex >= 5) endQuiz();
        else showQuestion();
    }


    private void endQuiz() {
        currentCompetitor.setScores(userScores);

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/CompetitionDB", "root", "")) {

            // Check if competitor already exists by name
            NYCompetitor existing = competitorList.findCompetitorByName(
                    loggedInFirstName, loggedInLastName
            );

            if (existing != null) {
                // Update scores of existing competitor
                existing.setScores(userScores);
                existing.updateScoresInDatabase(conn);
            } else {
                // New competitor, save to DB
                currentCompetitor.saveToDatabase(conn);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving competitor: " + e.getMessage());
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Quiz completed! Your scores: " + Arrays.toString(userScores));

        loadCompetitors();            // Reload all competitors from DB
        updateLeaderboardTable();     // Update leaderboard
        cardLayout.show(mainPanel, "Dashboard");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuizGUI::new);
    }
}
