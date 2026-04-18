import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

public class EmployeeManagementUI extends JFrame {
    private static final Logger LOGGER = Logger.getLogger(EmployeeManagementUI.class.getName());

    private JTable table;
    private EmployeeTableModel tableModel;
    private JTextField searchNameField;
    private JComboBox<String> searchGenderCombo;
    private JComboBox<String> searchEducationCombo;
    private JTextField searchPositionField;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton searchButton;
    private JButton clearSearchButton;
    private JComboBox<String> sortFieldCombo;
    private JComboBox<String> sortOrderCombo;
    private JLabel statusLabel;

    private final EmployeeDAO employeeDAO;

    private static final String[] GENDER_OPTIONS = {"", "男", "女"};
    private static final String[] EDUCATION_OPTIONS = {"", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"};
    private static final String[] SORT_FIELDS = {"name", "id", "gender", "birthDate", "education", "position", "address", "phone"};
    private static final String[] SORT_FIELD_NAMES = {"姓名", "ID", "性别", "出生日期", "学历", "职务", "住址", "电话"};

    private static final Color PRIMARY_COLOR = new Color(41, 98, 255);
    private static final Color PRIMARY_HOVER = new Color(30, 80, 220);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color BG_LIGHT = new Color(245, 247, 250);
    private static final Color BG_WHITE = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(222, 226, 230);
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);

    public EmployeeManagementUI() {
        employeeDAO = new EmployeeDAO();
        initializeDatabase();
        setupUI();
        loadEmployees();
    }

    private void initializeDatabase() {
        try {
            DBUtil.initializeDatabase();
            LOGGER.info("数据库初始化完成");
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "数据库初始化失败", e);
            JOptionPane.showMessageDialog(this,
                    "<html><div style='padding:5px;font-size:13px;'>" +
                    "<b>数据库初始化失败！</b><br><br>" +
                    "错误信息: " + e.getMessage() + "<br>" +
                    "请检查: SQLite JDBC 驱动是否已正确放置在 lib 目录中" +
                    "</div></html>",
                    "致命错误",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void setupUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Button.background", BG_WHITE);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("TextField.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("TextArea.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("Label.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("ComboBox.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("Table.font", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("TableHeader.font", new Font("Microsoft YaHei", Font.BOLD, 13));
            UIManager.put("OptionPane.messageFont", new Font("Microsoft YaHei", Font.PLAIN, 13));
            UIManager.put("OptionPane.buttonFont", new Font("Microsoft YaHei", Font.PLAIN, 13));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "无法设置系统外观", e);
        }

        setTitle("职工管理系统 v1.0");
        setMinimumSize(new Dimension(1100, 700));
        setSize(1280, 800);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BG_LIGHT);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClosing();
            }
        });

        JPanel headerPanel = createHeaderPanel();
        JPanel toolBarPanel = createToolBarPanel();
        JPanel searchPanel = createSearchPanel();
        JPanel centerPanel = createCenterPanel();
        JPanel statusPanel = createStatusPanel();

        JPanel contentPanel = new JPanel(new BorderLayout(0, 0));
        contentPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        contentPanel.setBackground(BG_LIGHT);

        JPanel northContainer = new JPanel();
        northContainer.setLayout(new BoxLayout(northContainer, BoxLayout.Y_AXIS));
        northContainer.setBackground(BG_LIGHT);
        northContainer.add(toolBarPanel);
        northContainer.add(Box.createVerticalStrut(15));
        northContainer.add(searchPanel);

        contentPanel.add(northContainer, BorderLayout.NORTH);
        contentPanel.add(centerPanel, BorderLayout.CENTER);
        contentPanel.add(statusPanel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void handleWindowClosing() {
        int option = JOptionPane.showConfirmDialog(this,
                "确定要退出职工管理系统吗？",
                "确认退出",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            LOGGER.info("职工管理系统正常退出");
            dispose();
            System.exit(0);
        }
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setPreferredSize(new Dimension(0, 55));
        panel.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel titleLabel = new JLabel("职工管理系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setIcon(createIcon("\uD83D\uDCBC", 24, Color.WHITE));
        titleLabel.setIconTextGap(10);

        JLabel subLabel = new JLabel("Enterprise Employee Management");
        subLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        subLabel.setForeground(new Color(200, 210, 255));

        JPanel titlePanel = new JPanel(new GridBagLayout());
        titlePanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 0, 0);
        titlePanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(-2, 0, 0, 0);
        titlePanel.add(subLabel, gbc);

        panel.add(titlePanel, BorderLayout.WEST);

        JLabel logoLabel = new JLabel("\uD83C\uDFE2");
        logoLabel.setFont(new Font("Dialog", Font.PLAIN, 28));
        logoLabel.setForeground(Color.WHITE);
        panel.add(logoLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createToolBarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(10, 15, 10, 15)
        ));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setOpaque(false);

        addButton = createButton("\u2795 新增", SUCCESS_COLOR, Color.WHITE);
        editButton = createButton("\u270F\uFE0F 修改", PRIMARY_COLOR, Color.WHITE);
        deleteButton = createButton("\uD83D\uDDD1 删除", DANGER_COLOR, Color.WHITE);
        refreshButton = createButton("\uD83D\uDD04 刷新", SECONDARY_COLOR, Color.WHITE);

        addButton.addActionListener(e -> addEmployee());
        editButton.addActionListener(e -> editEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        refreshButton.addActionListener(e -> loadEmployees());

        leftPanel.add(addButton);
        leftPanel.add(editButton);
        leftPanel.add(deleteButton);
        leftPanel.add(Box.createHorizontalStrut(10));
        leftPanel.add(createSeparatorLabel());
        leftPanel.add(Box.createHorizontalStrut(10));
        leftPanel.add(refreshButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JLabel sortLabel = new JLabel("\uD83D\uDCCB 排序:");
        sortLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        sortLabel.setForeground(TEXT_SECONDARY);

        sortFieldCombo = new JComboBox<>(SORT_FIELD_NAMES);
        sortFieldCombo.setPreferredSize(new Dimension(100, 32));
        sortFieldCombo.setBackground(BG_WHITE);

        sortOrderCombo = new JComboBox<>(new String[]{"升序 ↑", "降序 ↓"});
        sortOrderCombo.setPreferredSize(new Dimension(90, 32));
        sortOrderCombo.setBackground(BG_WHITE);

        JButton sortButton = createSmallButton("执行", PRIMARY_COLOR, Color.WHITE);
        sortButton.addActionListener(e -> performSort());

        rightPanel.add(sortLabel);
        rightPanel.add(sortFieldCombo);
        rightPanel.add(sortOrderCombo);
        rightPanel.add(sortButton);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("\uD83D\uDD0D 查询条件");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        titleLabel.setForeground(TEXT_PRIMARY);
        titlePanel.add(titleLabel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("姓名:");
        nameLabel.setLabelFor(searchNameField);
        searchNameField = new JTextField();
        searchNameField.setPreferredSize(new Dimension(150, 32));
        searchNameField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(searchNameField, gbc);

        JLabel genderLabel = new JLabel("性别:");
        genderLabel.setLabelFor(searchGenderCombo);
        searchGenderCombo = new JComboBox<>(GENDER_OPTIONS);
        searchGenderCombo.setPreferredSize(new Dimension(150, 32));
        searchGenderCombo.setBackground(BG_WHITE);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(genderLabel, gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(searchGenderCombo, gbc);

        JLabel educationLabel = new JLabel("学历:");
        educationLabel.setLabelFor(searchEducationCombo);
        searchEducationCombo = new JComboBox<>(EDUCATION_OPTIONS);
        searchEducationCombo.setPreferredSize(new Dimension(150, 32));
        searchEducationCombo.setBackground(BG_WHITE);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(educationLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formPanel.add(searchEducationCombo, gbc);

        JLabel positionLabel = new JLabel("职务:");
        positionLabel.setLabelFor(searchPositionField);
        searchPositionField = new JTextField();
        searchPositionField.setPreferredSize(new Dimension(150, 32));
        searchPositionField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(positionLabel, gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formPanel.add(searchPositionField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        searchButton = createButton("查询", PRIMARY_COLOR, Color.WHITE);
        clearSearchButton = createButton("清空", SECONDARY_COLOR, Color.WHITE);

        searchButton.addActionListener(e -> performSearch());
        clearSearchButton.addActionListener(e -> clearSearch());

        buttonPanel.add(searchButton);
        buttonPanel.add(clearSearchButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(5, 10, 5, 10);
        formPanel.add(buttonPanel, gbc);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        tableModel = new EmployeeTableModel(null);
        table = new JTable(tableModel);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(232, 240, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(248, 249, 250));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        headerRenderer.setBorder(new EmptyBorder(8, 5, 8, 5));
        headerRenderer.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(8, 8, 8, 8));
                setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? BG_WHITE : new Color(249, 250, 251));
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setCellRenderer(cellRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(180);
        table.getColumnModel().getColumn(7).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(0, 0, 0, 0)
        ));
        scrollPane.setViewportBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BG_WHITE);
        scrollPane.getViewport().setBackground(BG_WHITE);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow >= 0) {
                        editEmployee();
                    }
                }
            }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(8, 15, 8, 15)
        ));
        panel.setPreferredSize(new Dimension(0, 35));

        statusLabel = new JLabel("就绪");
        statusLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);
        statusLabel.setIcon(createIcon("\uD83D\uDCCB", 14, TEXT_SECONDARY));
        statusLabel.setIconTextGap(8);

        JLabel versionLabel = new JLabel("v1.0 | SQLite 数据库");
        versionLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        versionLabel.setForeground(TEXT_SECONDARY);

        panel.add(statusLabel, BorderLayout.WEST);
        panel.add(versionLabel, BorderLayout.EAST);

        return panel;
    }

    private void updateStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 36));
        button.setBorder(new EmptyBorder(8, 15, 8, 15));

        Color hoverColor;
        if (bg.equals(PRIMARY_COLOR)) {
            hoverColor = PRIMARY_HOVER;
        } else if (bg.equals(SUCCESS_COLOR)) {
            hoverColor = new Color(33, 140, 60);
        } else if (bg.equals(DANGER_COLOR)) {
            hoverColor = new Color(185, 45, 58);
        } else {
            hoverColor = bg.darker();
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });

        return button;
    }

    private JButton createSmallButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(60, 30));
        button.setBorder(new EmptyBorder(5, 10, 5, 10));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });

        return button;
    }

    private JLabel createSeparatorLabel() {
        JLabel label = new JLabel("|");
        label.setForeground(BORDER_COLOR);
        label.setFont(new Font("Dialog", Font.PLAIN, 20));
        return label;
    }

    private Icon createIcon(String text, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.setFont(new Font("Dialog", Font.PLAIN, size));
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(text, x, y + fm.getAscent() - (fm.getHeight() - size) / 2);
                g2d.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private void loadEmployees() {
        try {
            List<Employee> employees = employeeDAO.findAllSortedByName();
            tableModel.setEmployees(employees);
            updateStatus("就绪 | 共 " + employees.size() + " 条记录");
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "加载职工数据失败", e);
            showDataAccessError("加载数据失败", e);
            updateStatus("数据加载失败");
        }
    }

    private void performSearch() {
        String name = searchNameField.getText().trim();
        String gender = (String) searchGenderCombo.getSelectedItem();
        String education = (String) searchEducationCombo.getSelectedItem();
        String position = searchPositionField.getText().trim();

        if (name.isEmpty() && (gender == null || gender.isEmpty()) &&
            (education == null || education.isEmpty()) && position.isEmpty()) {
            loadEmployees();
            return;
        }

        try {
            List<Employee> employees = employeeDAO.search(name, gender, education, position);
            tableModel.setEmployees(employees);
            updateStatus("查询结果 | 共 " + employees.size() + " 条记录");
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "查询职工数据失败", e);
            showDataAccessError("查询失败", e);
            updateStatus("查询失败");
        }
    }

    private void clearSearch() {
        searchNameField.setText("");
        searchGenderCombo.setSelectedIndex(0);
        searchEducationCombo.setSelectedIndex(0);
        searchPositionField.setText("");
        loadEmployees();
    }

    private void performSort() {
        int fieldIndex = sortFieldCombo.getSelectedIndex();
        String field = SORT_FIELDS[Math.min(fieldIndex, SORT_FIELDS.length - 1)];
        boolean ascending = sortOrderCombo.getSelectedIndex() == 0;

        try {
            List<Employee> employees = employeeDAO.findAllSorted(field, ascending);
            tableModel.setEmployees(employees);
            updateStatus("已按" + SORT_FIELD_NAMES[fieldIndex] + (ascending ? "升序" : "降序") + "排列 | 共 " + employees.size() + " 条记录");
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "排序职工数据失败", e);
            showDataAccessError("排序失败", e);
        }
    }

    private void addEmployee() {
        EmployeeDialog dialog = new EmployeeDialog(this, "新增职工", null);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Employee employee = dialog.getEmployee();
            if (employee != null) {
                try {
                    if (employeeDAO.insert(employee)) {
                        LOGGER.info("新增职工成功，ID: " + employee.getId() + "，姓名: " + employee.getName());
                        showSuccessMessage("新增职工信息成功！");
                        loadEmployees();
                    } else {
                        showErrorMessage("新增失败，未影响任何记录。请重试。");
                    }
                } catch (DataAccessException e) {
                    LOGGER.log(Level.SEVERE, "新增职工失败，姓名: " + employee.getName(), e);
                    showDataAccessError("新增失败", e);
                }
            }
        }
    }

    private void editEmployee() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showWarningMessage("请先选择要修改的职工记录！");
            return;
        }

        Employee employee = tableModel.getEmployeeAt(selectedRow);
        if (employee == null) {
            showErrorMessage("获取职工信息失败！");
            return;
        }

        EmployeeDialog dialog = new EmployeeDialog(this, "修改职工", employee);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Employee updatedEmployee = dialog.getEmployee();
            if (updatedEmployee != null) {
                try {
                    if (employeeDAO.update(updatedEmployee)) {
                        LOGGER.info("更新职工成功，ID: " + updatedEmployee.getId());
                        showSuccessMessage("修改职工信息成功！");
                        loadEmployees();
                    } else {
                        showErrorMessage("修改失败，未影响任何记录。该记录可能已被删除。");
                    }
                } catch (DataAccessException e) {
                    LOGGER.log(Level.SEVERE, "更新职工失败，ID: " + updatedEmployee.getId(), e);
                    showDataAccessError("修改失败", e);
                }
            }
        }
    }

    private void deleteEmployee() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showWarningMessage("请先选择要删除的职工记录！");
            return;
        }

        Employee employee = tableModel.getEmployeeAt(selectedRow);
        if (employee == null) {
            showErrorMessage("获取职工信息失败！");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html><div style='padding:5px;font-size:13px;'>确定要删除职工 <b style='color:" + rgbToHex(DANGER_COLOR) + ";'>"
                + employee.getName() + "</b> 吗？<br><span style='color:#999;font-size:12px;'>此操作不可恢复</span></div></html>",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (employeeDAO.delete(employee.getId())) {
                    LOGGER.info("删除职工成功，ID: " + employee.getId() + "，姓名: " + employee.getName());
                    showSuccessMessage("删除职工信息成功！");
                    loadEmployees();
                } else {
                    showErrorMessage("删除失败，未影响任何记录。该记录可能已被删除。");
                }
            } catch (DataAccessException e) {
                LOGGER.log(Level.SEVERE, "删除职工失败，ID: " + employee.getId(), e);
                showDataAccessError("删除失败", e);
            }
        }
    }

    private void showDataAccessError(String title, DataAccessException e) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><div style='padding:5px;font-size:13px;'>");
        sb.append("<b>").append(title).append("</b><br><br>");
        sb.append("错误信息: ").append(e.getMessage()).append("<br>");
        if (e.getCause() != null) {
            sb.append("<span style='color:#999;font-size:11px;'>");
            sb.append("详细原因: ").append(e.getCause().getClass().getSimpleName());
            sb.append("</span>");
        }
        sb.append("</div></html>");

        JOptionPane.showMessageDialog(this, sb.toString(), "数据访问错误", JOptionPane.ERROR_MESSAGE);
    }

    private String rgbToHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding:5px;font-size:13px;'>" + message + "</div></html>",
                "操作成功",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding:5px;font-size:13px;color:red;'>" + message + "</div></html>",
                "错误",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this,
                "<html><div style='padding:5px;font-size:13px;'>" + message + "</div></html>",
                "提示",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EmployeeManagementUI ui = new EmployeeManagementUI();
            ui.setVisible(true);
        });
    }

    private class EmployeeDialog extends JDialog {
        private JTextField nameField;
        private JComboBox<String> genderCombo;
        private JTextField birthDateField;
        private JComboBox<String> educationCombo;
        private JTextField positionField;
        private JTextField addressField;
        private JTextField phoneField;
        private JButton confirmButton;
        private JButton cancelButton;
        private boolean confirmed = false;
        private Employee employee;

        private static final String DATE_FORMAT = "yyyy-MM-dd";
        private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$|^\\d{3,4}-?\\d{7,8}$");
        private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

        public EmployeeDialog(Frame parent, String title, Employee employee) {
            super(parent, title, true);
            this.employee = employee;
            initComponents();
            if (employee != null) {
                populateFields();
            }
        }

        private void initComponents() {
            setSize(500, 520);
            setResizable(false);
            setLayout(new BorderLayout(0, 0));
            getContentPane().setBackground(BG_LIGHT);

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(PRIMARY_COLOR);
            headerPanel.setPreferredSize(new Dimension(0, 50));
            headerPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

            JLabel titleLabel = new JLabel(getTitle());
            titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setIcon(createIcon("\uD83D\uDC64", 20, Color.WHITE));
            titleLabel.setIconTextGap(10);
            headerPanel.add(titleLabel, BorderLayout.WEST);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(BG_WHITE);
            formPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(12, 0, 12, 0);
            gbc.anchor = GridBagConstraints.WEST;

            nameField = createStyledTextField();
            genderCombo = new JComboBox<>(new String[]{"男", "女"});
            genderCombo.setBackground(BG_WHITE);
            genderCombo.setPreferredSize(new Dimension(180, 34));
            genderCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
            birthDateField = createStyledTextField();
            educationCombo = new JComboBox<>(EDUCATION_OPTIONS);
            educationCombo.setSelectedIndex(0);
            educationCombo.setBackground(BG_WHITE);
            educationCombo.setPreferredSize(new Dimension(180, 34));
            educationCombo.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
            positionField = createStyledTextField();
            addressField = createStyledTextField();
            phoneField = createStyledTextField();

            addFormRow(formPanel, gbc, 0, "姓　　名", nameField, null);
            addFormRow(formPanel, gbc, 1, "性　　别", genderCombo, null);
            addFormRow(formPanel, gbc, 2, "出生日期", birthDateField, "格式: yyyy-MM-dd");
            addFormRow(formPanel, gbc, 3, "学　　历", educationCombo, null);
            addFormRow(formPanel, gbc, 4, "职　　务", positionField, null);
            addFormRow(formPanel, gbc, 5, "住　　址", addressField, null);
            addFormRow(formPanel, gbc, 6, "联系电话", phoneField, "手机或固定电话");

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            buttonPanel.setBackground(BG_WHITE);
            buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                    new EmptyBorder(15, 20, 15, 20)
            ));

            confirmButton = createButton("确定保存", PRIMARY_COLOR, Color.WHITE);
            cancelButton = createButton("取　　消", SECONDARY_COLOR, Color.WHITE);

            confirmButton.addActionListener(e -> {
                if (validateInput()) {
                    saveEmployee();
                    confirmed = true;
                    dispose();
                }
            });

            cancelButton.addActionListener(e -> dispose());

            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);

            add(headerPanel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private JTextField createStyledTextField() {
            JTextField field = new JTextField();
            field.setPreferredSize(new Dimension(180, 34));
            field.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
            field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(BORDER_COLOR, 1, true),
                    new EmptyBorder(6, 10, 6, 10)
            ));
            field.setBackground(BG_WHITE);
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(PRIMARY_COLOR, 2, true),
                            new EmptyBorder(5, 9, 5, 9)
                    ));
                }

                @Override
                public void focusLost(FocusEvent e) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(BORDER_COLOR, 1, true),
                            new EmptyBorder(6, 10, 6, 10)
                    ));
                }
            });
            return field;
        }

        private void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                String label, Component field, String hint) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            gbc.gridwidth = 1;

            JLabel labelComp = new JLabel(label + ":");
            labelComp.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
            labelComp.setForeground(TEXT_PRIMARY);
            labelComp.setPreferredSize(new Dimension(80, 34));
            panel.add(labelComp, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;

            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            fieldPanel.setOpaque(false);
            fieldPanel.add(field);

            if (hint != null) {
                JLabel hintLabel = new JLabel(hint);
                hintLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
                hintLabel.setForeground(TEXT_SECONDARY);
                fieldPanel.add(hintLabel);
            }

            panel.add(fieldPanel, gbc);
        }

        private void populateFields() {
            nameField.setText(employee.getName());
            genderCombo.setSelectedItem(employee.getGender());
            birthDateField.setText(employee.getBirthDateStr());
            educationCombo.setSelectedItem(employee.getEducation() != null ? employee.getEducation() : "");
            positionField.setText(employee.getPosition());
            addressField.setText(employee.getAddress());
            phoneField.setText(employee.getPhone());
        }

        private boolean validateInput() {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                showValidationError("姓名不能为空！", nameField);
                return false;
            }

            String birthDateStr = birthDateField.getText().trim();
            if (!birthDateStr.isEmpty() && !DATE_PATTERN.matcher(birthDateStr).matches()) {
                showValidationError("出生日期格式不正确，请使用 yyyy-MM-dd 格式！", birthDateField);
                return false;
            }

            if (!birthDateStr.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
                    sdf.setLenient(false);
                    sdf.parse(birthDateStr);
                } catch (ParseException e) {
                    showValidationError("出生日期无效，请检查日期是否正确！", birthDateField);
                    return false;
                }
            }

            String phone = phoneField.getText().trim();
            if (!phone.isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
                showValidationError("电话号码格式不正确！\n请输入11位手机号或固定电话。", phoneField);
                return false;
            }

            return true;
        }

        private void showValidationError(String message, JComponent component) {
            JOptionPane.showMessageDialog(this,
                    "<html><div style='padding:5px;font-size:13px;'>" + message + "</div></html>",
                    "输入验证",
                    JOptionPane.WARNING_MESSAGE);
            component.requestFocus();
        }

        private void saveEmployee() {
            String name = nameField.getText().trim();
            String gender = (String) genderCombo.getSelectedItem();
            String birthDateStr = birthDateField.getText().trim();
            String education = (String) educationCombo.getSelectedItem();
            String position = positionField.getText().trim();
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();

            Date birthDate = null;
            if (!birthDateStr.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
                    sdf.setLenient(false);
                    birthDate = sdf.parse(birthDateStr);
                } catch (ParseException e) {
                }
            }

            if (employee == null) {
                employee = new Employee();
            }
            employee.setName(name);
            employee.setGender(gender);
            employee.setBirthDate(birthDate);
            employee.setEducation(education != null && !education.isEmpty() ? education : null);
            employee.setPosition(position.isEmpty() ? null : position);
            employee.setAddress(address.isEmpty() ? null : address);
            employee.setPhone(phone.isEmpty() ? null : phone);
        }

        public boolean isConfirmed() {
            return confirmed;
        }

        public Employee getEmployee() {
            return employee;
        }
    }
}