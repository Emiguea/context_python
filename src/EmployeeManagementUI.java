import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

public class EmployeeManagementUI extends JFrame {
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

    private EmployeeDAO employeeDAO;
    private Connection connection;

    private static final String[] GENDER_OPTIONS = {"", "男", "女"};
    private static final String[] EDUCATION_OPTIONS = {"", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"};
    private static final String[] SORT_FIELDS = {"name", "id", "gender", "birthDate", "education", "position", "address", "phone"};

    private static final Color PRIMARY_COLOR = new Color(51, 122, 183);
    private static final Color SECONDARY_COLOR = new Color(67, 142, 219);
    private static final Color HEADER_BG = new Color(245, 245, 245);
    private static final Color BORDER_COLOR = new Color(217, 217, 217);
    private static final Color TOOLBAR_BG = new Color(248, 248, 248);
    private static final Color ROW_HOVER = new Color(232, 245, 255);
    private static final Color SELECTED_ROW = new Color(217, 239, 252);

    public EmployeeManagementUI() {
        initializeDatabase();
        setupUI();
        loadEmployees();
    }

    private void initializeDatabase() {
        DBUtil.initializeDatabase();
        connection = null;
        try {
            connection = DBUtil.getConnection();
            employeeDAO = new EmployeeDAO(connection);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "数据库连接失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void setupUI() {
        setTitle("职工管理系统");
        setMinimumSize(new Dimension(900, 600));
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(HEADER_BG);

        JPanel headerPanel = createHeaderPanel();
        JPanel searchPanel = createSearchPanel();
        JPanel contentPanel = createContentPanel();
        JPanel footerPanel = createFooterPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(searchPanel, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        ComponentAdapter resizeAdapter = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                adjustColumnWidths();
            }
        };
        addComponentListener(resizeAdapter);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("职工信息管理系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("Employee Management System");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 220, 240));
        panel.add(subtitleLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(TOOLBAR_BG);
        panel.setBorder(new EmptyBorder(12, 20, 12, 20));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleBar.setBackground(TOOLBAR_BG);
        JLabel searchTitle = new JLabel("条件查询");
        searchTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        searchTitle.setForeground(PRIMARY_COLOR);
        titleBar.add(searchTitle);

        JPanel fieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        fieldsPanel.setBackground(TOOLBAR_BG);

        JLabel nameLabel = createFieldLabel("姓  名");
        searchNameField = createSearchField(10);

        JLabel genderLabel = createFieldLabel("性  别");
        searchGenderCombo = createStyledComboBox(GENDER_OPTIONS);

        JLabel educationLabel = createFieldLabel("学  历");
        searchEducationCombo = createStyledComboBox(EDUCATION_OPTIONS);

        JLabel positionLabel = createFieldLabel("职  务");
        searchPositionField = createSearchField(12);

        searchButton = createActionButton("查 询", PRIMARY_COLOR);
        clearSearchButton = createActionButton("清 空", new Color(108, 117, 125));

        searchButton.addActionListener(e -> performSearch());
        clearSearchButton.addActionListener(e -> clearSearch());

        fieldsPanel.add(nameLabel);
        fieldsPanel.add(searchNameField);
        fieldsPanel.add(genderLabel);
        fieldsPanel.add(searchGenderCombo);
        fieldsPanel.add(educationLabel);
        fieldsPanel.add(searchEducationCombo);
        fieldsPanel.add(positionLabel);
        fieldsPanel.add(searchPositionField);
        fieldsPanel.add(Box.createHorizontalStrut(10));
        fieldsPanel.add(searchButton);
        fieldsPanel.add(Box.createHorizontalStrut(5));
        fieldsPanel.add(clearSearchButton);

        panel.add(titleBar);
        panel.add(fieldsPanel);

        return panel;
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(0, 20, 0, 20));
        panel.setBackground(Color.WHITE);

        tableModel = new EmployeeTableModel(null);
        table = createStyledTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);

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

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(TOOLBAR_BG);
        panel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setBackground(TOOLBAR_BG);

        addButton = createActionButton("新 增", new Color(40, 167, 69));
        editButton = createActionButton("修 改", PRIMARY_COLOR);
        deleteButton = createActionButton("删 除", new Color(220, 53, 69));
        refreshButton = createActionButton("刷 新", new Color(108, 117, 125));

        Dimension btnSize = new Dimension(90, 32);
        addButton.setPreferredSize(btnSize);
        editButton.setPreferredSize(btnSize);
        deleteButton.setPreferredSize(btnSize);
        refreshButton.setPreferredSize(btnSize);

        addButton.addActionListener(e -> addEmployee());
        editButton.addActionListener(e -> editEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        refreshButton.addActionListener(e -> loadEmployees());

        leftPanel.add(addButton);
        leftPanel.add(editButton);
        leftPanel.add(deleteButton);
        leftPanel.add(refreshButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(TOOLBAR_BG);

        JLabel sortFieldLabel = createFieldLabel("排序字段");
        sortFieldCombo = createStyledComboBox(SORT_FIELDS);
        sortFieldCombo.setPreferredSize(new Dimension(90, 28));

        JLabel sortOrderLabel = createFieldLabel("排序方式");
        sortOrderCombo = createStyledComboBox(new String[]{"升序", "降序"});
        sortOrderCombo.setPreferredSize(new Dimension(70, 28));

        JButton sortButton = createActionButton("排 序", PRIMARY_COLOR);
        sortButton.setPreferredSize(new Dimension(75, 28));

        sortButton.addActionListener(e -> performSort());

        rightPanel.add(sortFieldLabel);
        rightPanel.add(sortFieldCombo);
        rightPanel.add(sortOrderLabel);
        rightPanel.add(sortOrderCombo);
        rightPanel.add(sortButton);

        statusLabel = new JLabel("就绪");
        statusLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createStyledTable() {
        JTable table = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(new Color(51, 51, 51));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        table.setSelectionBackground(SELECTED_ROW);
        table.setSelectionForeground(new Color(51, 51, 51));

        table.addMouseMotionListener(new MouseAdapter() {
            private int hoverRow = -1;

            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoverRow) {
                    hoverRow = row;
                    table.repaint();
                }
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                         boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(250, 250, 250));
                    }
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        adjustColumnWidths();

        return table;
    }

    private void adjustColumnWidths() {
        if (table == null) return;

        int tableWidth = table.getParent() instanceof JViewport
            ? ((JViewport) table.getParent()).getWidth()
            : table.getWidth();

        if (tableWidth <= 0) return;

        double[] columnWeights = {0.05, 0.10, 0.06, 0.12, 0.08, 0.10, 0.25, 0.14};
        TableColumnModel columnModel = table.getColumnModel();

        for (int i = 0; i < columnWeights.length && i < columnModel.getColumnCount(); i++) {
            columnModel.getColumn(i).setPreferredWidth((int)(tableWidth * columnWeights[i]));
        }
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        label.setForeground(new Color(51, 51, 51));
        return label;
    }

    private JTextField createSearchField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR),
            new EmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER_COLOR),
            new EmptyBorder(2, 4, 2, 4)
        ));
        return combo;
    }

    private JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void loadEmployees() {
        try {
            List<Employee> employees = employeeDAO.findAllSortedByName();
            tableModel.setEmployees(employees);
            statusLabel.setText("共 " + employees.size() + " 条记录");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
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
            statusLabel.setText("查询到 " + employees.size() + " 条记录");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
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
        String field = (String) sortFieldCombo.getSelectedItem();
        boolean ascending = "升序".equals(sortOrderCombo.getSelectedItem());

        try {
            List<Employee> employees = employeeDAO.findAllSorted(field, ascending);
            tableModel.setEmployees(employees);
            statusLabel.setText("排序完成，共 " + employees.size() + " 条记录");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "排序失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addEmployee() {
        EmployeeDialog dialog = new EmployeeDialog(this, "新增职工", null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Employee employee = dialog.getEmployee();
            if (employee != null) {
                try {
                    if (employeeDAO.insert(employee)) {
                        JOptionPane.showMessageDialog(this, "新增成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
                        loadEmployees();
                    } else {
                        JOptionPane.showMessageDialog(this, "新增失败!", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "新增失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void editEmployee() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的职工!", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Employee employee = tableModel.getEmployeeAt(selectedRow);
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "获取职工信息失败!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        EmployeeDialog dialog = new EmployeeDialog(this, "修改职工", employee);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Employee updatedEmployee = dialog.getEmployee();
            if (updatedEmployee != null) {
                try {
                    if (employeeDAO.update(updatedEmployee)) {
                        JOptionPane.showMessageDialog(this, "修改成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
                        loadEmployees();
                    } else {
                        JOptionPane.showMessageDialog(this, "修改失败!", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void deleteEmployee() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的职工!", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Employee employee = tableModel.getEmployeeAt(selectedRow);
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "获取职工信息失败!", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要删除职工【" + employee.getName() + "】吗?",
                "确认删除",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (employeeDAO.delete(employee.getId())) {
                    JOptionPane.showMessageDialog(this, "删除成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
                    loadEmployees();
                } else {
                    JOptionPane.showMessageDialog(this, "删除失败!", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "删除失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EmployeeManagementUI ui = new EmployeeManagementUI();
            ui.setVisible(true);
        });
    }

    @Override
    public void dispose() {
        if (connection != null) {
            DBUtil.closeConnection(connection);
        }
        super.dispose();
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
            setLocationRelativeTo(parent);
        }

        private void initComponents() {
            setSize(480, 450);
            setLayout(new BorderLayout(0, 0));
            getContentPane().setBackground(Color.WHITE);

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(PRIMARY_COLOR);
            headerPanel.setBorder(new EmptyBorder(12, 15, 12, 15));

            JLabel titleLabel = new JLabel(employee == null ? "新增职工信息" : "修改职工信息");
            titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
            titleLabel.setForeground(Color.WHITE);
            headerPanel.add(titleLabel, BorderLayout.WEST);

            JPanel formPanel = new JPanel();
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
            formPanel.setLayout(new GridBagLayout());

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 5, 8, 5);

            nameField = createDialogField();
            genderCombo = createStyledComboBox(new String[]{"男", "女"});
            birthDateField = createDialogField();
            educationCombo = createStyledComboBox(EDUCATION_OPTIONS);
            positionField = createDialogField();
            addressField = createDialogField();
            phoneField = createDialogField();

            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("姓  名"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("性  别"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(genderCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("出生日期"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(birthDateField, gbc);

            JPanel dateHintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            dateHintPanel.setBackground(Color.WHITE);
            JLabel dateHint = new JLabel("格式: yyyy-MM-dd");
            dateHint.setFont(new Font("Arial", Font.ITALIC, 11));
            dateHint.setForeground(new Color(150, 150, 150));
            dateHintPanel.add(dateHint);
            gbc.gridx = 2;
            gbc.weightx = 0.3;
            formPanel.add(dateHintPanel, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("学  历"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(educationCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("职  务"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(positionField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 5;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("住  址"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(addressField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 6;
            gbc.weightx = 0.3;
            formPanel.add(createFieldLabel("电  话"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(phoneField, gbc);

            JPanel phoneHintPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            phoneHintPanel.setBackground(Color.WHITE);
            JLabel phoneHint = new JLabel("手机或固话");
            phoneHint.setFont(new Font("Arial", Font.ITALIC, 11));
            phoneHint.setForeground(new Color(150, 150, 150));
            phoneHintPanel.add(phoneHint);
            gbc.gridx = 2;
            gbc.weightx = 0.3;
            formPanel.add(phoneHintPanel, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            buttonPanel.setBackground(HEADER_BG);
            buttonPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

            confirmButton = createActionButton("确  定", PRIMARY_COLOR);
            cancelButton = createActionButton("取  消", new Color(108, 117, 125));

            Dimension btnSize = new Dimension(100, 35);
            confirmButton.setPreferredSize(btnSize);
            cancelButton.setPreferredSize(btnSize);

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

        private JTextField createDialogField() {
            JTextField field = new JTextField();
            field.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
            field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR),
                new EmptyBorder(6, 10, 6, 10)
            ));
            return field;
        }

        private void populateFields() {
            nameField.setText(employee.getName());
            genderCombo.setSelectedItem(employee.getGender());
            birthDateField.setText(employee.getBirthDateStr());
            educationCombo.setSelectedItem(employee.getEducation());
            positionField.setText(employee.getPosition());
            addressField.setText(employee.getAddress());
            phoneField.setText(employee.getPhone());
        }

        private boolean validateInput() {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "姓名不能为空!", "验证错误", JOptionPane.ERROR_MESSAGE);
                nameField.requestFocus();
                return false;
            }

            String birthDateStr = birthDateField.getText().trim();
            if (!birthDateStr.isEmpty() && !DATE_PATTERN.matcher(birthDateStr).matches()) {
                JOptionPane.showMessageDialog(this, "出生日期格式不正确，请使用yyyy-MM-dd格式!", "验证错误", JOptionPane.ERROR_MESSAGE);
                birthDateField.requestFocus();
                return false;
            }

            String phone = phoneField.getText().trim();
            if (!phone.isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
                JOptionPane.showMessageDialog(this, "电话号码格式不正确!", "验证错误", JOptionPane.ERROR_MESSAGE);
                phoneField.requestFocus();
                return false;
            }

            return true;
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
                    JOptionPane.showMessageDialog(this, "出生日期解析失败!", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            if (employee == null) {
                employee = new Employee();
            }
            employee.setName(name);
            employee.setGender(gender);
            employee.setBirthDate(birthDate);
            employee.setEducation(education);
            employee.setPosition(position);
            employee.setAddress(address);
            employee.setPhone(phone);
        }

        public boolean isConfirmed() {
            return confirmed;
        }

        public Employee getEmployee() {
            return employee;
        }
    }
}