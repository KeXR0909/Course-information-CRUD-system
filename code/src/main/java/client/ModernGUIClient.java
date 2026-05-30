package client;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import util.PasswordEncryptor;

public class ModernGUIClient extends JFrame {
    private final ClientNetwork network = new ClientNetwork();
    private JTextField txtCode, txtTitle, txtInstructor, txtSemester, txtClassroom, txtTimeSlot;
    private JTable resultTable;
    private JTextArea logArea;
    private JLabel statusLabel;
    private JPanel actionPanel;
    private JTabbedPane tabs;
    private boolean isLoggedIn = false;

    static {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("Failed to initialize FlatLaf: " + e.getMessage());
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        Font defaultFont = new Font("Segoe UI", Font.PLAIN, 18);
        UIManager.put("defaultFont", defaultFont);
        UIManager.put("Button.font", defaultFont.deriveFont(Font.BOLD, 18));
        UIManager.put("Label.font", defaultFont);
        UIManager.put("TextField.font", defaultFont);
        UIManager.put("TextArea.font", new Font("JetBrains Mono", Font.PLAIN, 16));
        UIManager.put("Table.font", defaultFont);
        UIManager.put("TableHeader.font", defaultFont.deriveFont(Font.BOLD));
        UIManager.put("TabbedPane.font", defaultFont.deriveFont(Font.BOLD, 18));
        UIManager.put("OptionPane.buttonFont", defaultFont.deriveFont(Font.BOLD, 18));

        UIManager.put("Button.arc", 16);
        UIManager.put("TextField.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("ScrollPane.arc", 10);
        UIManager.put("TabbedPane.arc", 12);
        
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancel");
        UIManager.put("OptionPane.yesButtonText", "Yes");
        UIManager.put("OptionPane.noButtonText", "No");
    }

    public ModernGUIClient() {
        setTitle("Course Timetable Inquiry System");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, 
                    new Color(66, 153, 225), getWidth(), 0, 
                    new Color(156, 39, 176));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(25, 40, 25, 40));

        JPanel titlePanel = new JPanel(new BorderLayout(15, 0));
        titlePanel.setOpaque(false);

        JLabel iconLabel = new JLabel("\uD83D\uDCDA");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel title = new JLabel("Course Timetable Inquiry");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        titlePanel.add(iconLabel, BorderLayout.WEST);
        titlePanel.add(title, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 5));
        rightPanel.setOpaque(false);
        
        statusLabel = new JLabel("Connecting...");
        statusLabel.setForeground(new Color(255, 200, 100));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JLabel dateLabel = new JLabel(new Date().toString());
        dateLabel.setForeground(new Color(200, 220, 255));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        rightPanel.add(statusLabel, BorderLayout.NORTH);
        rightPanel.add(dateLabel, BorderLayout.SOUTH);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() {
        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainContent.setBackground(new Color(30, 30, 35));

        this.tabs = new JTabbedPane();
        this.tabs.setBackground(new Color(35, 35, 40));
        this.tabs.setForeground(Color.WHITE);
        this.tabs.setBorder(BorderFactory.createEmptyBorder());
        this.tabs.setTabPlacement(JTabbedPane.TOP);

        ImageIcon studentIcon = createIcon("\uD83D\uDC64", 20);
        ImageIcon adminIcon = createIcon("\uD83D\uDC68", 20);
        ImageIcon logIcon = createIcon("\uD83D\uDCCB", 20);

        this.tabs.addTab("  Student Query  ", studentIcon, createStudentPanel());
        this.tabs.addTab("  Admin Dashboard  ", adminIcon, createAdminPanel());
        this.tabs.addTab("  System Logs  ", logIcon, createLogPanel());
        this.tabs.setSelectedIndex(0);

        mainContent.add(this.tabs, BorderLayout.CENTER);
        return mainContent;
    }

    private ImageIcon createIcon(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size));
        label.setSize(size + 10, size + 10);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            size + 10, size + 10, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        label.paint(g2d);
        g2d.dispose();
        return new ImageIcon(image);
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setBackground(new Color(35, 35, 40));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel searchCard = new JPanel(new BorderLayout(10, 10));
        searchCard.setBackground(new Color(40, 40, 50));
        searchCard.setBorder(createCardBorder("Search Courses"));

        JPanel quickSearch = new JPanel(new GridLayout(4, 2, 10, 8));
        quickSearch.setBackground(new Color(40, 40, 50));
        quickSearch.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEmptyBorder(8, 3, 8, 3),
            "Basic Search",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(150, 150, 160)
        ));

        quickSearch.add(createLabel("Course Code"));
        txtCode = createTextFieldSmall();
        quickSearch.add(txtCode);

        quickSearch.add(createLabel("Course Title"));
        txtTitle = createTextFieldSmall();
        quickSearch.add(txtTitle);

        quickSearch.add(createLabel("Instructor"));
        txtInstructor = createTextFieldSmall();
        quickSearch.add(txtInstructor);

        quickSearch.add(createLabel("Semester"));
        txtSemester = createTextFieldSmall();
        quickSearch.add(txtSemester);

        JPanel advancedSearch = new JPanel(new GridLayout(2, 2, 10, 8));
        advancedSearch.setBackground(new Color(40, 40, 50));
        advancedSearch.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEmptyBorder(5, 0, 5, 0),
            "Advanced Search",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(150, 150, 160)
        ));

        advancedSearch.add(createLabel("Classroom"));
        txtClassroom = createTextFieldSmall();
        advancedSearch.add(txtClassroom);

        advancedSearch.add(createLabel("Time Slot"));
        txtTimeSlot = createTextFieldSmall();
        advancedSearch.add(txtTimeSlot);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        buttonPanel.setBackground(new Color(40, 40, 50));
        buttonPanel.setBorder(new EmptyBorder(8, 0, 3, 0));
        JButton unifiedSearchBtn = createButton("Search", new Color(66, 153, 225), e -> unifiedSearch());
        unifiedSearchBtn.setPreferredSize(new Dimension(160, 38));
        buttonPanel.add(unifiedSearchBtn);

        searchCard.add(quickSearch, BorderLayout.NORTH);
        searchCard.add(advancedSearch, BorderLayout.CENTER);
        searchCard.add(buttonPanel, BorderLayout.SOUTH);

        JPanel resultCard = new JPanel(new BorderLayout(10, 10));
        resultCard.setBackground(new Color(40, 40, 50));
        resultCard.setBorder(createCardBorder("Search Results"));

        String[] columnNames = {"Code", "Title", "Instructor", "Semester", "Time", "Classroom"};
        Object[][] data = {};
        resultTable = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable.setBackground(new Color(35, 35, 40));
        resultTable.setForeground(Color.WHITE);
        resultTable.setRowHeight(32);
        resultTable.setGridColor(new Color(60, 60, 70));
        resultTable.getTableHeader().setBackground(new Color(50, 50, 60));
        resultTable.getTableHeader().setForeground(Color.WHITE);
        resultTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < resultTable.getColumnCount(); i++) {
            resultTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane sp = new JScrollPane(resultTable);
        sp.setBackground(new Color(40, 40, 50));
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        resultCard.add(sp, BorderLayout.CENTER);

        panel.add(searchCard, BorderLayout.NORTH);
        panel.add(resultCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 25));
        panel.setBackground(new Color(35, 35, 40));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1, true),
            new EmptyBorder(25, 30, 25, 30)
        ));

        JPanel loginCard = new JPanel(new BorderLayout(20, 20));
        loginCard.setBackground(new Color(40, 40, 50));
        loginCard.setBorder(createCardBorder("Admin Login"));
        loginCard.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));

        JPanel loginForm = new JPanel();
        loginForm.setLayout(new BoxLayout(loginForm, BoxLayout.Y_AXIS));
        loginForm.setBackground(new Color(40, 40, 50));
        loginForm.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        row1.setBackground(new Color(40, 40, 50));
        row1.add(createLabel("Username"));
        JTextField userField = createTextField();
        userField.setToolTipText("Enter username");
        userField.setPreferredSize(new Dimension(220, 45));
        row1.add(userField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        row2.setBackground(new Color(40, 40, 50));
        row2.add(createLabel("Password"));
        JPasswordField passField = new JPasswordField();
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        passField.setMargin(new Insets(8, 12, 8, 12));
        passField.setBackground(new Color(35, 35, 40));
        passField.setForeground(Color.WHITE);
        passField.setCaretColor(Color.WHITE);
        passField.setToolTipText("Enter password");
        passField.setPreferredSize(new Dimension(220, 45));
        row2.add(passField);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        row3.setBackground(new Color(40, 40, 50));
        JCheckBox showPassBox = new JCheckBox("Show Password");
        showPassBox.setBackground(new Color(40, 40, 50));
        showPassBox.setForeground(Color.WHITE);
        showPassBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        showPassBox.addActionListener(e -> {
            passField.setEchoChar(showPassBox.isSelected() ? (char) 0 : '*');
        });
        row3.add(showPassBox);

        JPanel row5 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        row5.setBackground(new Color(40, 40, 50));
        final JLabel loginStatus = new JLabel("Status: Not logged in");
        loginStatus.setForeground(new Color(255, 100, 100));
        loginStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        row5.add(loginStatus);

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        row4.setBackground(new Color(40, 40, 50));
        
        // =============== 修改开始：修复登录逻辑 ===============
        JButton loginBtn = createButton("Login", new Color(34, 197, 94), e -> {
            String user = userField.getText().trim();
            String pwd = new String(passField.getPassword());
            
            String encryptedPwd = PasswordEncryptor.encrypt(pwd);
            String res = network.send("LOGIN " + user + " " + encryptedPwd);
            
            if (res != null && res.startsWith("SUCCESS")) {
                loginStatus.setText("Status: Logged in");
                loginStatus.setForeground(new Color(34, 197, 94));
                isLoggedIn = true;
                if (actionPanel != null) {
                    actionPanel.setVisible(true);
                }
                appendLog("Admin login success - User: " + user);
            } else {
                loginStatus.setText("Status: Login failed");
                loginStatus.setForeground(new Color(255, 100, 100));
                appendLog("Admin login failed - User: " + user);
            }
        });
        // =============== 修改结束 ===============
        
        loginBtn.setPreferredSize(new Dimension(120, 35));
        row4.add(loginBtn);

        loginForm.add(row1);
        loginForm.add(row2);
        loginForm.add(row3);
        loginForm.add(row4);
        loginForm.add(row5);

        loginCard.add(loginForm, BorderLayout.CENTER);

        this.actionPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        this.actionPanel.setBackground(new Color(40, 40, 50));
        actionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEmptyBorder(15, 0, 15, 0),
            "Course Management",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 16),
            new Color(66, 153, 225)
        ));

        JButton addBtn = createButton("Add Course", new Color(34, 197, 94), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            showCourseDialog("Add New Course", true);
        });

        JButton updateBtn = createButton("Update Course", new Color(251, 191, 36), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            showCourseDialog("Update Course", false);
        });

        JButton delBtn = createButton("Delete Course", new Color(239, 68, 68), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String[] courses = getCourseListFromServer();
            if (courses.length == 0) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "No courses available to delete", "Delete Course", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String selected = (String) JOptionPane.showInputDialog(ModernGUIClient.this,
                "Select a course to delete:", "Delete Course",
                JOptionPane.QUESTION_MESSAGE, null, courses, courses[0]);
            if (selected != null) {
                String courseCode = selected.split(" - ")[0];
                int confirm = JOptionPane.showConfirmDialog(ModernGUIClient.this,
                    "Are you sure you want to delete course " + courseCode + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    String res = network.send("DELETE " + courseCode);
                    if (res != null && res.startsWith("SUCCESS")) {
                        JOptionPane.showMessageDialog(ModernGUIClient.this, "Course " + courseCode + " deleted successfully");
                        appendLog("Admin deleted course: " + courseCode);
                    } else {
                        JOptionPane.showMessageDialog(ModernGUIClient.this, "Failed to delete course " + courseCode, "Error", JOptionPane.ERROR_MESSAGE);
                        appendLog("Delete failed: " + res);
                    }
                }
            }
        });

        JButton viewBtn = createButton("View All", new Color(66, 153, 225), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            search("QUERY ALL");
            tabs.setSelectedIndex(0);
        });

        JButton importBtn = createButton("Import Data", new Color(139, 92, 246), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Select CSV file to import");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
            int result = fileChooser.showOpenDialog(ModernGUIClient.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Importing data from: " + filePath);
                appendLog("Admin imported data from: " + filePath);
            }
        });

        JButton exportBtn = createButton("Export Data", new Color(139, 92, 246), e -> {
            if (!isLoggedIn) {
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Please login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save exported data as CSV");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
            fileChooser.setSelectedFile(new java.io.File("courses_export.csv"));
            int result = fileChooser.showSaveDialog(ModernGUIClient.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                JOptionPane.showMessageDialog(ModernGUIClient.this, "Exporting data to: " + filePath);
                appendLog("Admin exported data to: " + filePath);
            }
        });

        actionPanel.add(addBtn);
        actionPanel.add(updateBtn);
        actionPanel.add(delBtn);
        actionPanel.add(viewBtn);
        actionPanel.add(importBtn);
        actionPanel.add(exportBtn);
        actionPanel.setVisible(true);

        panel.add(loginCard, BorderLayout.NORTH);
        panel.add(actionPanel, BorderLayout.CENTER);
        return panel;
    }

    private void showCourseDialog(String title, boolean isAdd) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(550, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(new Color(40, 40, 50));

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(40, 40, 50));
        mainPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        formPanel.setBackground(new Color(40, 40, 50));
        formPanel.setOpaque(true);

        JTextField codeField = createTextField();
        codeField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        codeField.setPreferredSize(new Dimension(240, 50));
        JTextField titleField = createTextField();
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        titleField.setPreferredSize(new Dimension(240, 50));
        JTextField instructorField = createTextField();
        instructorField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        instructorField.setPreferredSize(new Dimension(240, 50));
        JTextField semesterField = createTextField();
        semesterField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        semesterField.setPreferredSize(new Dimension(240, 50));
        JTextField timeField = createTextField();
        timeField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        timeField.setPreferredSize(new Dimension(240, 50));
        JTextField classroomField = createTextField();
        classroomField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        classroomField.setPreferredSize(new Dimension(240, 50));

        if (!isAdd) {
            codeField.setEditable(true);
        }

        JLabel lblCode = createLabel("Course Code");
        lblCode.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblCode);
        formPanel.add(codeField);
        JLabel lblTitle = createLabel("Course Title");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblTitle);
        formPanel.add(titleField);
        JLabel lblInstructor = createLabel("Instructor");
        lblInstructor.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblInstructor);
        formPanel.add(instructorField);
        JLabel lblSemester = createLabel("Semester");
        lblSemester.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblSemester);
        formPanel.add(semesterField);
        JLabel lblTime = createLabel("Time Slot");
        lblTime.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblTime);
        formPanel.add(timeField);
        JLabel lblClassroom = createLabel("Classroom");
        lblClassroom.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(lblClassroom);
        formPanel.add(classroomField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        btnPanel.setBackground(new Color(40, 40, 50));

        JButton okBtn = createButton(isAdd ? "Add" : "Update",
            new Color(34, 197, 94), e -> {
            if (codeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()
                || instructorField.getText().trim().isEmpty() || semesterField.getText().trim().isEmpty()
                || timeField.getText().trim().isEmpty() || classroomField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Course information is missing", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String code = codeField.getText().trim();
            String courseTitle = titleField.getText().trim();
            String instructor = instructorField.getText().trim();
            String semester = semesterField.getText().trim();
            String time = timeField.getText().trim();
            String classroom = classroomField.getText().trim();
            
            String res;
            if (isAdd) {
                String addCommand = "ADD code=" + code + " title=" + courseTitle + " instructor=" + instructor + " semester=" + semester + " time=" + time + " classroom=" + classroom;
                res = network.send(addCommand);
            } else {
                String updateCommand = "ADD code=" + code + " title=" + courseTitle + " instructor=" + instructor + " semester=" + semester + " time=" + time + " classroom=" + classroom;
                res = network.send(updateCommand);
            }
            
            if (res != null && res.startsWith("SUCCESS")) {
                String action = isAdd ? "added" : "updated";
                JOptionPane.showMessageDialog(dialog, "Course " + action + " successfully");
                appendLog("Admin " + action + " course: " + code);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to " + (isAdd ? "add" : "update") + " course", "Error", JOptionPane.ERROR_MESSAGE);
                appendLog((isAdd ? "Add" : "Update") + " failed: " + res);
            }
        });
        okBtn.setPreferredSize(new Dimension(100, 40));

        JButton cancelBtn = createButton("Cancel", new Color(100, 100, 110), e ->
            dialog.dispose());
        cancelBtn.setPreferredSize(new Dimension(100, 40));

        btnPanel.add(okBtn);
        btnPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private String[] getCourseListFromServer() {
        try {
            String data = network.send("QUERY ALL");
            if (data == null || data.trim().isEmpty() || data.startsWith("ERROR")) {
                return new String[0];
            }
            
            String[] records = data.split("\\s*\\|\\|\\s*");
            String[] courses = new String[records.length];
            for (int i = 0; i < records.length; i++) {
                String code = extractField(records[i], "Code");
                String title = extractField(records[i], "Title");
                courses[i] = code + " - " + title;
            }
            return courses;
        } catch (Exception e) {
            appendLog("Error getting course list: " + e.getMessage());
            return new String[0];
        }
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(35, 35, 40));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1, true),
            new EmptyBorder(25, 30, 25, 30)
        ));

        JPanel headerPanel = new JPanel(new BorderLayout(10, 0));
        headerPanel.setBackground(new Color(40, 40, 50));

        JLabel logTitle = new JLabel("System Audit Logs");
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logTitle.setForeground(new Color(66, 153, 225));

        JButton clearBtn = createButton("Clear Logs", new Color(239, 68, 68), e -> {
            logArea.setText("");
            appendLog("Logs cleared");
        });

        headerPanel.add(logTitle, BorderLayout.WEST);
        headerPanel.add(clearBtn, BorderLayout.EAST);

        logArea = new JTextArea();
        logArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        logArea.setEditable(false);
        logArea.setBackground(new Color(25, 25, 30));
        logArea.setForeground(new Color(200, 210, 220));
        logArea.setBorder(new EmptyBorder(12, 15, 12, 15));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane sp = new JScrollPane(logArea);
        sp.setBackground(new Color(40, 40, 50));
        sp.setBorder(BorderFactory.createEmptyBorder());

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);

        appendLog("GUI started successfully");
        appendLog("Connected to server");
        return panel;
    }

    private Border createCardBorder(String title) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20),
                title,
                0, 0,
                new Font("Segoe UI", Font.BOLD, 18),
                new Color(66, 153, 225)
            ),
            BorderFactory.createEmptyBorder(0, 0, 10, 0)
        );
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(200, 210, 220));
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        label.setBorder(new EmptyBorder(0, 5, 0, 5));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setMargin(new Insets(8, 12, 8, 12));
        field.setBackground(new Color(35, 35, 40));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(new Dimension(180, 40));
        return field;
    }

    private JTextField createTextFieldSmall() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMargin(new Insets(5, 10, 5, 10));
        field.setBackground(new Color(35, 35, 40));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setPreferredSize(new Dimension(160, 32));
        return field;
    }

    private JButton createButton(String text, Color bgColor, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(listener);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setOpaque(true);
                button.setBackground(bgColor.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void unifiedSearch() {
        String code = txtCode.getText().trim();
        String title = txtTitle.getText().trim();
        String instructor = txtInstructor.getText().trim();
        String semester = txtSemester.getText().trim();
        String classroom = txtClassroom.getText().trim();
        String timeSlot = txtTimeSlot.getText().trim();

        if (!code.isEmpty()) {
            search("QUERY CODE " + code);
        } else if (!title.isEmpty()) {
            search("QUERY TITLE " + title);
        } else if (!instructor.isEmpty()) {
            search("QUERY INSTRUCTOR " + instructor);
        } else if (!semester.isEmpty()) {
            search("QUERY SEMESTER " + semester);
        } else if (!classroom.isEmpty()) {
            search("QUERY CLASSROOM " + classroom);
        } else if (!timeSlot.isEmpty()) {
            search("QUERY TIME " + timeSlot);
        } else {
            search("QUERY ALL");
        }
    }

    private void search(String req) {
        // 禁用缓存，确保每次都是最新查询结果
        String data = network.send(req);
        
        appendLog("Search: " + req);
        appendLog("Response: " + (data != null ? data : "null"));

        if (data == null || data.trim().isEmpty()) {
            showQueryMessage("No result returned from server", JOptionPane.WARNING_MESSAGE);
            clearResultTable();
            return;
        }

        if (data.startsWith("ERROR")) {
            showQueryMessage(data, JOptionPane.ERROR_MESSAGE);
            clearResultTable();
            return;
        }

        updateResultTable(data);
        // 移除弹窗，让用户直接看到表格中的结果
    }

    private void clearResultTable() {
        resultTable.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Code", "Title", "Instructor", "Semester", "Time", "Classroom"}
        ));
    }

    private void updateResultTable(String data) {
        String[] cols = {"Code", "Title", "Instructor", "Semester", "Time", "Classroom"};
        String[] records = data.split("\\s*\\|\\|\\s*");
        Object[][] rows = new Object[records.length][cols.length];

        for (int i = 0; i < records.length; i++) {
            rows[i][0] = extractField(records[i], "Code");
            rows[i][1] = extractField(records[i], "Title");
            rows[i][2] = extractField(records[i], "Instructor");
            rows[i][3] = extractField(records[i], "Semester");
            rows[i][4] = extractField(records[i], "Time");
            rows[i][5] = extractField(records[i], "Classroom");
        }

        resultTable.setModel(new DefaultTableModel(rows, cols) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private String extractField(String record, String fieldName) {
        String prefix = fieldName + "=";
        for (String part : record.split(";")) {
            String trimmed = part.trim();
            if (trimmed.startsWith(prefix)) {
                return trimmed.substring(prefix.length()).trim();
            }
        }
        return "";
    }

    private String formatResultText(String data) {
        return data.replace(" || ", "\n\n");
    }

    private void showQueryMessage(String message, int messageType) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Query Result",
                messageType
        );
    }

    private void appendLog(String msg) {
        logArea.append("[" + new Date().toString() + "] " + msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ModernGUIClient client = new ModernGUIClient();
            if (client.network.connect()) {
                client.statusLabel.setText("Connected");
                client.statusLabel.setForeground(new Color(34, 197, 94));
            } else {
                client.statusLabel.setText("Disconnected");
                client.statusLabel.setForeground(new Color(255, 100, 100));
            }
            client.setVisible(true);
        });
    }
}