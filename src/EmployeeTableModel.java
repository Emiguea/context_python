import javax.swing.table.AbstractTableModel;
import java.util.List;

public class EmployeeTableModel extends AbstractTableModel {
    private final String[] columnNames = {"ID", "姓名", "性别", "出生日期", "学历", "职务", "住址", "电话"};
    private List<Employee> employees;

    public EmployeeTableModel(List<Employee> employees) {
        this.employees = employees;
    }

    @Override
    public int getRowCount() {
        return employees.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= employees.size()) {
            return null;
        }

        Employee employee = employees.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return String.valueOf(employee.getId());
            case 1:
                return employee.getName();
            case 2:
                return employee.getGender();
            case 3:
                return employee.getBirthDateStr();
            case 4:
                return employee.getEducation();
            case 5:
                return employee.getPosition();
            case 6:
                return employee.getAddress();
            case 7:
                return employee.getPhone();
            default:
                return null;
        }
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void setEmployees(List<Employee> employees) {
        this.employees = employees;
        fireTableDataChanged();
    }

    public Employee getEmployeeAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= employees.size()) {
            return null;
        }
        return employees.get(rowIndex);
    }

    public void clear() {
        this.employees.clear();
        fireTableDataChanged();
    }
}