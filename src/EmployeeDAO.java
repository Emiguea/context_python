import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    private Connection connection;

    public EmployeeDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean insert(Employee employee) {
        String sql = "INSERT INTO employees (name, gender, birth_date, education, position, address, phone) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getGender());
            pstmt.setString(3, employee.getBirthDateStr());
            pstmt.setString(4, employee.getEducation());
            pstmt.setString(5, employee.getPosition());
            pstmt.setString(6, employee.getAddress());
            pstmt.setString(7, employee.getPhone());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        employee.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Employee employee) {
        String sql = "UPDATE employees SET name = ?, gender = ?, birth_date = ?, education = ?, position = ?, address = ?, phone = ? WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getGender());
            pstmt.setString(3, employee.getBirthDateStr());
            pstmt.setString(4, employee.getEducation());
            pstmt.setString(5, employee.getPosition());
            pstmt.setString(6, employee.getAddress());
            pstmt.setString(7, employee.getPhone());
            pstmt.setInt(8, employee.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Employee findById(int id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY name";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(extractFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public List<Employee> searchByName(String keyword) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE name LIKE ? ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                employees.add(extractFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public List<Employee> search(String name, String gender, String education, String position) {
        List<Employee> employees = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM employees WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND name LIKE ?");
            params.add("%" + name.trim() + "%");
        }
        if (gender != null && !gender.trim().isEmpty()) {
            sql.append(" AND gender = ?");
            params.add(gender.trim());
        }
        if (education != null && !education.trim().isEmpty()) {
            sql.append(" AND education = ?");
            params.add(education.trim());
        }
        if (position != null && !position.trim().isEmpty()) {
            sql.append(" AND position LIKE ?");
            params.add("%" + position.trim() + "%");
        }

        sql.append(" ORDER BY name");

        try (PreparedStatement pstmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                employees.add(extractFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public List<Employee> findAllSortedByName() {
        return findAll();
    }

    public List<Employee> findAllSorted(String field, boolean ascending) {
        List<Employee> employees = new ArrayList<>();
        String orderField;
        switch (field) {
            case "id":
                orderField = "id";
                break;
            case "name":
                orderField = "name";
                break;
            case "gender":
                orderField = "gender";
                break;
            case "birthDate":
                orderField = "birth_date";
                break;
            case "education":
                orderField = "education";
                break;
            case "position":
                orderField = "position";
                break;
            case "address":
                orderField = "address";
                break;
            case "phone":
                orderField = "phone";
                break;
            default:
                orderField = "name";
        }

        String sql = "SELECT * FROM employees ORDER BY " + orderField + (ascending ? " ASC" : " DESC");
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(extractFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    private Employee extractFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt("id"));
        employee.setName(rs.getString("name"));
        employee.setGender(rs.getString("gender"));

        String birthDateStr = rs.getString("birth_date");
        if (birthDateStr != null && !birthDateStr.isEmpty()) {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                employee.setBirthDate(sdf.parse(birthDateStr));
            } catch (java.text.ParseException e) {
                employee.setBirthDate(null);
            }
        }

        employee.setEducation(rs.getString("education"));
        employee.setPosition(rs.getString("position"));
        employee.setAddress(rs.getString("address"));
        employee.setPhone(rs.getString("phone"));
        return employee;
    }
}