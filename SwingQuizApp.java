import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class SwingQuizApp {
    static Map<String, String> users = new HashMap<>(); // username -> password
    static JFrame frame;
    static CardLayout cardLayout;
    static JPanel mainPanel;

    static String currentUser;
    static int currentQuestion = 0;
    static int score = 0;
    static int timeLeft = 30; // seconds per quiz

    static String[][] questions = {
       {"Which of this feature was present in java?", "platform-dependent", "low-level", "object-oriented", "scripting language","object-oriented"},
        {"Which of this was a pillar of OOPS?", "exception handling", "swings", "object", "inheritance","inheritance"},
        {"what is method OverLoading ?", "same method name, same parameters", "Same method name, different parameters", "same method name ,but different class", "same method name,same class","same method,name different "},
        {"Which of these is used to handle exceptions in java ?","try-catch","throw-catch","error handling block","throws","try-catch"},
        {"What is the size of an int variable in java ?","8 bits","16 bits","32 bits","64 bits","32 bits"}
    };

    static Timer timer;
    static JLabel timerLabel;
    static ButtonGroup optionsGroup;
    static JRadioButton opt1, opt2, opt3, opt4;

    public static void main(String[] args) {
        frame = new JFrame("Swing Quiz Application");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Pages
        mainPanel.add(loginPage(), "login");
        mainPanel.add(registerPage(), "register");
        mainPanel.add(quizPage(), "quiz");
        mainPanel.add(resultPage(), "result");

        frame.add(mainPanel);
        frame.setVisible(true);

        cardLayout.show(mainPanel, "login");
    }

    // LOGIN PAGE
    public static JPanel loginPage() {
        JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = String.valueOf(passField.getPassword());

            if (users.containsKey(user) && users.get(user).equals(pass)) {
                currentUser = user;
                startQuiz();
                cardLayout.show(mainPanel, "quiz");
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid username or password");
            }
        });

        registerBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "register");
        });

        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        panel.add(userLabel); panel.add(userField);
        panel.add(passLabel); panel.add(passField);
        panel.add(loginBtn); panel.add(registerBtn);

        return panel;
    }

    // REGISTRATION PAGE
    public static JPanel registerPage() {
        JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));

        JLabel userLabel = new JLabel("Choose Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Choose Password:");
        JPasswordField passField = new JPasswordField();
        JLabel nameLabel = new JLabel("Full Name:");
        JTextField nameField = new JTextField(20);
        JLabel phoneLabel = new JLabel("Phone Number:");
        JTextField phoneField = new JTextField(10);
        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(20);
        JLabel repassLabel = new JLabel("Password:");
        JPasswordField repassField = new JPasswordField(20);
        JLabel confirmPassLabel = new JLabel("Re-enter Password:");
        JPasswordField confirmPassField = new JPasswordField(20);
        JButton registerBtn = new JButton("Register");
        JButton backBtn = new JButton("Back to Login");
 

        registerBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = String.valueOf(passField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter username and password");
            } else if (users.containsKey(user)) {
                JOptionPane.showMessageDialog(frame, "Username already exists");
            } else {
                users.put(user, pass);
                JOptionPane.showMessageDialog(frame, "Registration successful!");
                cardLayout.show(mainPanel, "login");
            }
        });

        backBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "login");
        });

        registerBtn.addActionListener(e -> {
          String name = nameField.getText();
          String phone = phoneField.getText();
          String email = emailField.getText();
          String password = new String(passField.getPassword());
          String confirmPassword = new String(confirmPassField.getPassword());

          if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                 JOptionPane.showMessageDialog(panel, "All fields must be filled!");
               return;
           }

          if (!password.equals(confirmPassword)) {
                  JOptionPane.showMessageDialog(panel, "Passwords do not match!");
                return;
           }
        });

        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        panel.add(userLabel); panel.add(userField);
        panel.add(passLabel); panel.add(passField);
        panel.add(nameLabel);panel.add(nameField);
        panel.add(phoneLabel); panel.add(phoneField);
        panel.add(emailLabel); panel.add(emailField);
        panel.add(userLabel); panel.add(userField);
        panel.add(passLabel); panel.add(passField);
        panel.add(passLabel);panel.add(passField);
        panel.add(confirmPassLabel);panel.add(confirmPassField);
        panel.add(registerBtn); panel.add(backBtn);
        return panel;
    }

    // QUIZ PAGE
    public static JPanel quizPage() {
        JPanel panel = new JPanel(new BorderLayout());

        timerLabel = new JLabel("Time Left: 30", JLabel.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(timerLabel, BorderLayout.NORTH);

        JPanel questionPanel = new JPanel(new GridLayout(5, 1));
        JLabel questionLabel = new JLabel("", JLabel.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        opt1 = new JRadioButton();
        opt2 = new JRadioButton();
        opt3 = new JRadioButton();
        opt4 = new JRadioButton();

        optionsGroup = new ButtonGroup();
        optionsGroup.add(opt1); optionsGroup.add(opt2);
        optionsGroup.add(opt3); optionsGroup.add(opt4);

        JButton nextBtn = new JButton("Next");
        nextBtn.addActionListener(e -> {
            checkAnswer();
            currentQuestion++;
            if (currentQuestion < questions.length) {
                loadQuestion();
            } else {
                timer.stop();
                cardLayout.show(mainPanel, "result");
            }
        });

        questionPanel.add(questionLabel);
        questionPanel.add(opt1);
        questionPanel.add(opt2);
        questionPanel.add(opt3);
        questionPanel.add(opt4);

        panel.add(questionPanel, BorderLayout.CENTER);
        panel.add(nextBtn, BorderLayout.SOUTH);

        // Load question dynamically
        panel.putClientProperty("questionLabel", questionLabel);

        return panel;
    }

    // RESULT PAGE
    public static JPanel resultPage() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        JLabel scoreLabel = new JLabel("", JLabel.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JButton backBtn = new JButton("Back to Login");
        backBtn.addActionListener(e -> {
            cardLayout.show(mainPanel, "login");
        });

        panel.putClientProperty("scoreLabel", scoreLabel);
        panel.add(scoreLabel);
        panel.add(backBtn);

        return panel;
    }

    // QUIZ LOGIC
    public static void startQuiz() {
        currentQuestion = 0;
        score = 0;
        timeLeft = 60;
        loadQuestion();

        timer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time Left: " + timeLeft);
            if (timeLeft <= 0) {
                timer.stop();
                cardLayout.show(mainPanel, "result");
                showResult();
            }
        });
        timer.start();
    }

    public static void loadQuestion() {
        JPanel quizPanel = (JPanel) mainPanel.getComponent(2);
        JLabel questionLabel = (JLabel) quizPanel.getClientProperty("questionLabel");

        questionLabel.setText(questions[currentQuestion][0]);
        opt1.setText(questions[currentQuestion][1]);
        opt2.setText(questions[currentQuestion][2]);
        opt3.setText(questions[currentQuestion][3]);
        opt4.setText(questions[currentQuestion][4]);

        optionsGroup.clearSelection();
    }

    public static void checkAnswer() {
        String answer = questions[currentQuestion][5];
        if (opt1.isSelected() && opt1.getText().equals(answer)) score++;
        if (opt2.isSelected() && opt2.getText().equals(answer)) score++;
        if (opt3.isSelected() && opt3.getText().equals(answer)) score++;
        if (opt4.isSelected() && opt4.getText().equals(answer)) score++;

        if (currentQuestion == questions.length - 1) {
            showResult();
        }
    }

    public static void showResult() {
        JPanel resultPanel = (JPanel) mainPanel.getComponent(3);
        JLabel scoreLabel = (JLabel) resultPanel.getClientProperty("scoreLabel");
        scoreLabel.setText(currentUser + ", your score is: " + score + "/" + questions.length);
    }
}

