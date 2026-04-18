import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmployeeDAO {
    private static final Logger LOGGER = Logger.getLogger(EmployeeDAO.class.getName());

    private static final List<String> VALID_SORT_FIELDS = Arrays.asList(
            "id", "name", "gender", "birth_date", "education", "position", "address", "phone"
    );

    private static final String FIELD_ID = "id";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_GENDER = "gender";
    private static final String FIELD_BIRTH_DATE = "birth_date";
    private static final String FIELD_EDUCATION = "education";
    private static final String FIELD_POSITION = "position";
    private static final String FIELD_ADDRESS = "address";
    private static final String FIELD_PHONE = "phone";

    public boolean insert(Employee employee) throws DataAccessException {
        String sql = "INSERT INTO employees (name, gender, birth_date, education, position, address, phone) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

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
                LOGGER.info("新增职工成功，ID: " + employee.getId() + "，姓名: " + employee.getName());
                return true;
            }
            return false;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "新增职工失败，姓名: " + employee.getName(), e);
            throw new DataAccessException("新增职工信息失败: " + e.getMessage(), e);
        }
    }

    public boolean update(Employee employee) throws DataAccessException {
        String sql = "UPDATE employees SET name = ?, gender = ?, birth_date = ?, " +
                     "education = ?, position = ?, address = ?, phone = ? WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getGender());
            pstmt.setString(3, employee.getBirthDateStr());
            pstmt.setString(4, employee.getEducation());
            pstmt.setString(5, employee.getPosition());
            pstmt.setString(6, employee.getAddress());
            pstmt.setString(7, employee.getPhone());
            pstmt.setInt(8, employee.getId());

            boolean result = pstmt.executeUpdate() > 0;
            if (result) {
                LOGGER.info("更新职工成功，ID: " + employee.getId());
            }
            return result;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "更新职工失败，ID: " + employee.getId(), e);
            throw new DataAccessException("更新职工信息失败: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) throws DataAccessException {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            boolean result = pstmt.executeUpdate() > 0;
            if (result) {
                LOGGER.info("删除职工成功，ID: " + id);
            }
            return result;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "删除职工失败，ID: " + id, e);
            throw new DataAccessException("删除职工信息失败: " + e.getMessage(), e);
        }
    }

    public Employee findById(int id) throws DataAccessException {
        String sql = "SELECT * FROM employees WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractFromResultSet(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "查询职工失败，ID: " + id, e);
            throw new DataAccessException("查询职工信息失败: " + e.getMessage(), e);
        }
    }

    public List<Employee> findAll() throws DataAccessException {
        return findAllSortedByName();
    }

    public List<Employee> findAllSortedByName() throws DataAccessException {
        return findAllSortedInternal(FIELD_NAME, true);
    }

    public List<Employee> findAllSorted(String field, boolean ascending) throws DataAccessException {
        String dbField = mapToDbField(field);
        if (dbField == null) {
            LOGGER.warning("无效的排序字段: " + field + "，使用默认字段 name");
            dbField = FIELD_NAME;
        }
        return findAllSortedInternal(dbField, ascending);
    }

    private List<Employee> findAllSortedInternal(String dbField, boolean ascending) throws DataAccessException {
        if (!VALID_SORT_FIELDS.contains(dbField)) {
            LOGGER.severe("尝试使用非法排序字段: " + dbField);
            throw new IllegalArgumentException("非法的排序字段，存在安全风险");
        }

        String order = ascending ? "ASC" : "DESC";
        String sql = "SELECT * FROM employees ORDER BY " + dbField + " " + order;

        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                employees.add(extractFromResultSet(rs));
            }
            LOGGER.fine("查询所有职工成功，共 " + employees.size() + " 条记录");
            return employees;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "查询所有职工失败", e);
            throw new DataAccessException("查询职工列表失败: " + e.getMessage(), e);
        }
    }

    public List<Employee> searchByName(String keyword) throws DataAccessException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAllSortedByName();
        }

        String sql = "SELECT * FROM employees WHERE name LIKE ? ORDER BY name";

        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(extractFromResultSet(rs));
                }
            }
            LOGGER.info("按姓名查询成功，共 " + employees.size() + " 条记录，关键词: " + keyword);
            return employees;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "按姓名查询失败，关键词: " + keyword, e);
            throw new DataAccessException("查询职工信息失败: " + e.getMessage(), e);
        }
    }

    public List<Employee> search(String name, String gender, String education, String position) throws DataAccessException {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM employees WHERE 1=1");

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

        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(extractFromResultSet(rs));
                }
            }
            LOGGER.info("多条件查询成功，共 " + employees.size() + " 条记录");
            return employees;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "多条件查询失败", e);
            throw new DataAccessException("查询职工信息失败: " + e.getMessage(), e);
        }
    }

    private String mapToDbField(String field) {
        if (field == null) return null;
        switch (field) {
            case "id": return FIELD_ID;
            case "name": return FIELD_NAME;
            case "gender": return FIELD_GENDER;
            case "birthDate": return FIELD_BIRTH_DATE;
            case "education": return FIELD_EDUCATION;
            case "position": return FIELD_POSITION;
            case "address": return FIELD_ADDRESS;
            case "phone": return FIELD_PHONE;
            default: return null;
        }
    }

    private Employee extractFromResultSet(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt(FIELD_ID));
        employee.setName(rs.getString(FIELD_NAME));
        employee.setGender(rs.getString(FIELD_GENDER));

        String birthDateStr = rs.getString(FIELD_BIRTH_DATE);
        if (birthDateStr != null && !birthDateStr.isEmpty()) {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                employee.setBirthDate(sdf.parse(birthDateStr));
            } catch (java.text.ParseException e) {
                employee.setBirthDate(null);
                LOGGER.log(Level.WARNING, "解析出生日期失败，值为: " + birthDateStr, e);
            }
        }

        employee.setEducation(rs.getString(FIELD_EDUCATION));
        employee.setPosition(rs.getString(FIELD_POSITION));
        employee.setAddress(rs.getString(FIELD_ADDRESS));
        employee.setPhone(rs.getString(FIELD_PHONE));
        return employee;
    }
}

class DataAccessException extends Exception {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}