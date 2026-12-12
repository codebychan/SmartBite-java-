package smartbite;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;


public class SmartBiteApp extends JFrame {

    // ---- Theme colours ----
    static final Color PRIMARY = new Color(46, 139, 87);      // sea green
    static final Color PRIMARY_DARK = new Color(27, 94, 58);
    static final Color ACCENT = new Color(255, 140, 66);      // orange
    static final Color BG = new Color(245, 250, 245);
    static final Color CARD_BG = Color.WHITE;
    static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    static final Font FONT_H2 = new Font("SansSerif", Font.BOLD, 16);
    static final Font FONT_PLAIN = new Font("SansSerif", Font.PLAIN, 14);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private final UserDAO userDAO = new UserDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final MealPlanDAO mealPlanDAO = new MealPlanDAO();

    private User currentUser;
    private List<Recipe> currentRecipes;

    private final DefaultListModel<String> userIngModel = new DefaultListModel<>();
    private final DefaultListModel<String> recipeListModel = new DefaultListModel<>();
    private final DefaultListModel<String> missingListModel = new DefaultListModel<>();
    private final DefaultListModel<String> planListModel = new DefaultListModel<>();
    private List<MealPlan> currentPlans;

    private JComboBox<String> suggestCombo;
    private JComboBox<String> planDayCombo, planMealCombo, planRecipeCombo;

    public SmartBiteApp() {
        setTitle("SmartBite - Recipe Recommender");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(buildLoginPage(), "LOGIN");
        mainPanel.add(buildHomePage(), "HOME");
        mainPanel.add(buildRecipePage(), "RECIPES");
        mainPanel.add(buildMissingPage(), "MISSING");
        mainPanel.add(buildMealPlanPage(), "PLANNER");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // ---------------- Helpers for consistent styling ----------------
    private JLabel header(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_TITLE);
        l.setOpaque(true);
        l.setBackground(PRIMARY);
        l.setForeground(Color.WHITE);
        l.setBorder(new EmptyBorder(14, 10, 14, 10));
        return l;
    }

    private JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_PLAIN);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        return b;
    }

    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(0, 15, 15, 15));
        return p;
    }

    // ---------------- PAGE 0: Login ----------------
    private JPanel buildLoginPage() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(PRIMARY_DARK);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel logo = new JLabel("SmartBite", SwingConstants.CENTER);
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(PRIMARY);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tag = new JLabel("Plan. Cook. Enjoy.", SwingConstants.CENTER);
        tag.setForeground(ACCENT);
        tag.setFont(FONT_PLAIN);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        userField.setMaximumSize(new Dimension(250, 30));
        passField.setMaximumSize(new Dimension(250, 30));

        JButton loginBtn = styledButton("Login", PRIMARY);
        JButton registerBtn = styledButton("Register New User", ACCENT);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        userField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passField.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginBtn.addActionListener(e -> {
            User u = userDAO.login(userField.getText().trim(), new String(passField.getPassword()));
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                currentUser = u;
                afterLogin();
            }
        });

        registerBtn.addActionListener(e -> {
            String uname = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (uname.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a username and password first.");
                return;
            }
            try {
                currentUser = userDAO.register(uname, pass);
                JOptionPane.showMessageDialog(this, "Registered! Logging you in...");
                afterLogin();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(logo);
        card.add(Box.createVerticalStrut(4));
        card.add(tag);
        card.add(Box.createVerticalStrut(20));
        JLabel userLabel = new JLabel("Username");
userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
card.add(userLabel);
card.add(userField);

card.add(Box.createVerticalStrut(10));

JLabel passLabel = new JLabel("Password");
passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
card.add(passLabel);
card.add(passField);
        card.add(Box.createVerticalStrut(18));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(10));
        JLabel hint = new JLabel("Demo login: demo / demo123");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(hint);

        outer.add(card);
        return outer;
    }

    private void afterLogin() {
        refreshUserIngredients();
        refreshSuggestions();
        cardLayout.show(mainPanel, "HOME");
    }

    // ---------------- PAGE 1: Manage Ingredients (dropdown suggestions) ----------------
    private JPanel buildHomePage() {
        JPanel panel = basePanel();
        panel.add(header("🥗 SMART BITE"), BorderLayout.NORTH);

        JList<String> userList = new JList<>(userIngModel);
        userList.setFont(FONT_PLAIN);
        JScrollPane scroll = new JScrollPane(userList);
        scroll.setBorder(BorderFactory.createTitledBorder("Available in your kitchen"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(BG);

        JPanel suggestRow = new JPanel(new BorderLayout(5, 5));
        suggestRow.setBackground(BG);
        suggestCombo = new JComboBox<>();
        JButton addBtn = styledButton("Add", PRIMARY);
        suggestRow.add(new JLabel("Suggested ingredient: "), BorderLayout.WEST);
        suggestRow.add(suggestCombo, BorderLayout.CENTER);
        suggestRow.add(addBtn, BorderLayout.EAST);

        addBtn.addActionListener(e -> {
            String sel = (String) suggestCombo.getSelectedItem();
            if (sel == null) return;
            ingredientDAO.addIngredient(currentUser.getId(), sel);
            refreshUserIngredients();
            refreshSuggestions();
        });

        JButton removeBtn = styledButton("Remove Selected", new Color(200, 60, 60));
        removeBtn.addActionListener(e -> {
            String sel = userList.getSelectedValue();
            if (sel != null) {
                ingredientDAO.removeIngredient(currentUser.getId(), sel);
                refreshUserIngredients();
                refreshSuggestions();
            }
        });

        JPanel navRow = new JPanel(new GridLayout(1, 3, 8, 8));
        navRow.setBackground(BG);
        JButton findBtn = styledButton("Find Recipes I Can Make", PRIMARY);
        JButton browseBtn = styledButton("Browse by Diet", ACCENT);
        JButton plannerBtn = styledButton("Meal Planner", PRIMARY_DARK);

        findBtn.addActionListener(e -> {
            currentRecipes = recipeDAO.getMakeableRecipes(userIngredientList());
            populateRecipeList(currentRecipes);
            cardLayout.show(mainPanel, "RECIPES");
        });
        browseBtn.addActionListener(e -> {
            currentRecipes = recipeDAO.filterByPreference("ALL");
            populateRecipeList(currentRecipes);
            cardLayout.show(mainPanel, "RECIPES");
        });
        plannerBtn.addActionListener(e -> {
            refreshPlanner();
            cardLayout.show(mainPanel, "PLANNER");
        });

        navRow.add(findBtn);
        navRow.add(browseBtn);
        navRow.add(plannerBtn);

        bottom.add(suggestRow);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(removeBtn);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(navRow);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- PAGE 2: Recipes + Dietary Filter + View Steps ----------------
    private JPanel buildRecipePage() {
        JPanel panel = basePanel();
        panel.add(header("🍽 Recipes"), BorderLayout.NORTH);

        JList<String> recipeJList = new JList<>(recipeListModel);
        recipeJList.setFont(FONT_PLAIN);
        panel.add(new JScrollPane(recipeJList), BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.setBackground(BG);

        JPanel filterRow = new JPanel(new GridLayout(1, 5, 4, 4));
        filterRow.setBackground(BG);
        String[] prefs = {"ALL", "VEG", "NON_VEG", "HIGH_PROTEIN", "HIGH_FAT"};
        Color[] prefColors = {PRIMARY_DARK, new Color(60,150,60), new Color(180,70,40), new Color(120,80,200), new Color(210,150,30)};
        for (int i = 0; i < prefs.length; i++) {
            String pref = prefs[i];
            JButton b = styledButton(pref.replace("_", " "), prefColors[i]);
            b.addActionListener(e -> {
                currentRecipes = recipeDAO.filterByPreference(pref);
                populateRecipeList(currentRecipes);
            });
            filterRow.add(b);
        }

        JPanel navRow = new JPanel(new GridLayout(1, 3, 8, 8));
        navRow.setBackground(BG);
        JButton viewBtn = styledButton("View Recipe (How to Make)", ACCENT);
        JButton missingBtn = styledButton("Missing Ingredients", PRIMARY);
        JButton backBtn = styledButton("Back", Color.GRAY);

        viewBtn.addActionListener(e -> {
            int idx = recipeJList.getSelectedIndex();
            if (idx < 0 || currentRecipes == null) return;
            showRecipeDialog(currentRecipes.get(idx));
        });
        missingBtn.addActionListener(e -> {
            int idx = recipeJList.getSelectedIndex();
            if (idx < 0 || currentRecipes == null) return;
            populateMissingList(currentRecipes.get(idx));
            cardLayout.show(mainPanel, "MISSING");
        });
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));

        navRow.add(viewBtn);
        navRow.add(missingBtn);
        navRow.add(backBtn);

        south.add(filterRow);
        south.add(Box.createVerticalStrut(8));
        south.add(navRow);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void showRecipeDialog(Recipe r) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(FONT_PLAIN);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        String ingList = String.join(", ", r.getIngredients());
        area.setText("Ingredients:\n" + ingList + "\n\nSteps:\n" + r.getInstructions());
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, sp, r.getName() + " (" + r.getCategory() + ")", JOptionPane.PLAIN_MESSAGE);
    }

    // ---------------- PAGE 3: Missing Ingredients ----------------
    private JPanel buildMissingPage() {
        JPanel panel = basePanel();
        panel.add(header("🛒 Missing Ingredients / Shopping List"), BorderLayout.NORTH);

        JList<String> missingJList = new JList<>(missingListModel);
        missingJList.setFont(FONT_PLAIN);
        panel.add(new JScrollPane(missingJList), BorderLayout.CENTER);

        JButton backBtn = styledButton("Back to Recipes", PRIMARY);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "RECIPES"));
        panel.add(backBtn, BorderLayout.SOUTH);
        return panel;
    }

    // ---------------- PAGE 4: Meal Planner ----------------
    private JPanel buildMealPlanPage() {
        JPanel panel = basePanel();
        panel.add(header("📅 Weekly Meal Planner"), BorderLayout.NORTH);

        JList<String> planJList = new JList<>(planListModel);
        planJList.setFont(FONT_PLAIN);
        panel.add(new JScrollPane(planJList), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2, 3, 6, 6));
        form.setBackground(BG);
        String[] days = {"Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday"};
        String[] meals = {"Breakfast","Lunch","Dinner"};
        planDayCombo = new JComboBox<>(days);
        planMealCombo = new JComboBox<>(meals);
        planRecipeCombo = new JComboBox<>();
        form.add(planDayCombo);
        form.add(planMealCombo);
        form.add(planRecipeCombo);

        JButton addPlanBtn = styledButton("Add to Plan", PRIMARY);
        JButton removePlanBtn = styledButton("Remove Selected", new Color(200,60,60));
        JButton backBtn = styledButton("Back", Color.GRAY);
        form.add(addPlanBtn);
        form.add(removePlanBtn);
        form.add(backBtn);

        addPlanBtn.addActionListener(e -> {
            String recipeName = (String) planRecipeCombo.getSelectedItem();
            if (recipeName == null) return;
            List<Recipe> all = recipeDAO.getAllRecipes();
            all.stream().filter(r -> r.getName().equals(recipeName)).findFirst()
                    .ifPresent(r -> mealPlanDAO.addPlan(currentUser.getId(),
                            (String) planDayCombo.getSelectedItem(),
                            (String) planMealCombo.getSelectedItem(), r.getId()));
            refreshPlanner();
        });

        removePlanBtn.addActionListener(e -> {
            int idx = planJList.getSelectedIndex();
            if (idx < 0 || currentPlans == null) return;
            mealPlanDAO.removePlan(currentPlans.get(idx).getId());
            refreshPlanner();
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshPlanner() {
        List<Recipe> all = recipeDAO.getAllRecipes();
        planRecipeCombo.removeAllItems();
        for (Recipe r : all) planRecipeCombo.addItem(r.getName());

        currentPlans = mealPlanDAO.getPlansForUser(currentUser.getId());
        planListModel.clear();
        if (currentPlans.isEmpty()) planListModel.addElement("No meals planned yet.");
        for (MealPlan mp : currentPlans) planListModel.addElement(mp.toString());
    }

    // ---------------- Helpers ----------------
    private void refreshUserIngredients() {
        userIngModel.clear();
        for (String s : ingredientDAO.getUserIngredients(currentUser.getId())) userIngModel.addElement(s);
    }

    private void refreshSuggestions() {
        suggestCombo.removeAllItems();
        for (String s : ingredientDAO.getSuggestableIngredients(currentUser.getId())) suggestCombo.addItem(s);
    }

    private List<String> userIngredientList() {
        return java.util.Collections.list(userIngModel.elements());
    }

    private void populateRecipeList(List<Recipe> recipes) {
        recipeListModel.clear();
        if (recipes.isEmpty()) {
            recipeListModel.addElement("No recipes found.");
            return;
        }
        for (Recipe r : recipes) recipeListModel.addElement(r.display());
    }

    private void populateMissingList(Recipe r) {
        missingListModel.clear();
        List<String> missing = r.findMissing(userIngredientList());
        if (missing.isEmpty()) {
            missingListModel.addElement("You have everything for " + r.getName() + "!");
        } else {
            missingListModel.addElement("For " + r.getName() + ":");
            for (String m : missing) missingListModel.addElement(" - " + m);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartBiteApp().setVisible(true));
    }
}
