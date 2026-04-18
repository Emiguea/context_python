import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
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

    private EmployeeDAO employeeDAO;
    private Connection connection;

    private static final String[] GENDER_OPTIONS = {"", "男", "女"};
    private static final String[] EDUCATION_OPTIONS = {"", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"};
    private static final String[] SORT_FIELDS = {"name", "id", "gender", "birthDate", "education", "position", "address", "phone"};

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
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = createTopPanel();
        JPanel centerPanel = createCenterPanel();
        JPanel bottomPanel = createBottomPanel();

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel();
        panel.setBorder(new TitledBorder("查询条件"));
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));

        JLabel nameLabel = new JLabel("姓名:");
        searchNameField = new JTextField(10);

        JLabel genderLabel = new JLabel("性别:");
        searchGenderCombo = new JComboBox<>(GENDER_OPTIONS);

        JLabel educationLabel = new JLabel("学历:");
        searchEducationCombo = new JComboBox<>(EDUCATION_OPTIONS);

        JLabel positionLabel = new JLabel("职务:");
        searchPositionField = new JTextField(10);

        searchButton = new JButton("查询");
        clearSearchButton = new JButton("清空");

        searchButton.addActionListener(e -> performSearch());
        clearSearchButton.addActionListener(e -> clearSearch());

        panel.add(nameLabel);
        panel.add(searchNameField);
        panel.add(genderLabel);
        panel.add(searchGenderCombo);
        panel.add(educationLabel);
        panel.add(searchEducationCombo);
        panel.add(positionLabel);
        panel.add(searchPositionField);
        panel.add(searchButton);
        panel.add(clearSearchButton);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        tableModel = new EmployeeTableModel(null);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(50);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(60);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);
        table.getColumnModel().getColumn(7).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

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

        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton = new JButton("新增");
        editButton = new JButton("修改");
        deleteButton = new JButton("删除");
        refreshButton = new JButton("刷新");

        addButton.addActionListener(e -> addEmployee());
        editButton.addActionListener(e -> editEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        refreshButton.addActionListener(e -> loadEmployees());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JLabel sortFieldLabel = new JLabel("排序字段:");
        sortFieldCombo = new JComboBox<>(SORT_FIELDS);
        sortFieldCombo.setSelectedItem("name");

        JLabel sortOrderLabel = new JLabel("排序方式:");
        sortOrderCombo = new JComboBox<>(new String[]{"升序", "降序"});
        sortOrderCombo.setSelectedItem("升序");

        JButton sortButton = new JButton("排序");

        sortButton.addActionListener(e -> performSort());
        sortFieldCombo.addActionListener(e -> performSort());
        sortOrderCombo.addActionListener(e -> performSort());

        sortPanel.add(sortFieldLabel);
        sortPanel.add(sortFieldCombo);
        sortPanel.add(sortOrderLabel);
        sortPanel.add(sortOrderCombo);
        sortPanel.add(sortButton);

        panel.add(buttonPanel, BorderLayout.WEST);
        panel.add(sortPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadEmployees() {
        try {
            List<Employee> employees = employeeDAO.findAllSortedByName();
            tableModel.setEmployees(employees);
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
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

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
            setSize(450, 400);
            setLayout(new BorderLayout(10, 10));

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            nameField = new JTextField(15);
            genderCombo = new JComboBox<>(new String[]{"男", "女"});
            birthDateField = new JTextField(15);
            educationCombo = new JComboBox<>(EDUCATION_OPTIONS);
            positionField = new JTextField(15);
            addressField = new JTextField(15);
            phoneField = new JTextField(15);

            gbc.gridx = 0;
            gbc.gridy = 0;
            formPanel.add(new JLabel("姓名:"), gbc);
            gbc.gridx = 1;
            formPanel.add(nameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            formPanel.add(new JLabel("性别:"), gbc);
            gbc.gridx = 1;
            formPanel.add(genderCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            formPanel.add(new JLabel("出生日期:"), gbc);
            gbc.gridx = 1;
            formPanel.add(birthDateField, gbc);

            JLabel dateHint = new JLabel("格式: yyyy-MM-dd");
            dateHint.setFont(new Font("宋体", Font.ITALIC, 10));
            gbc.gridx = 2;
            gbc.gridy = 2;
            formPanel.add(dateHint, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            formPanel.add(new JLabel("学历:"), gbc);
            gbc.gridx = 1;
            formPanel.add(educationCombo, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            formPanel.add(new JLabel("职务:"), gbc);
            gbc.gridx = 1;
            formPanel.add(positionField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 5;
            formPanel.add(new JLabel("住址:"), gbc);
            gbc.gridx = 1;
            formPanel.add(addressField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 6;
            formPanel.add(new JLabel("电话:"), gbc);
            gbc.gridx = 1;
            formPanel.add(phoneField, gbc);

            JLabel phoneHint = new JLabel("手机或固话");
            phoneHint.setFont(new Font("宋体", Font.ITALIC, 10));
            gbc.gridx = 2;
            gbc.gridy = 6;
            formPanel.add(phoneHint, gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            confirmButton = new JButton("确定");
            cancelButton = new JButton("取消");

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

            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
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