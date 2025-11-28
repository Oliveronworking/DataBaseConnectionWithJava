package dataaccess;

import domain.Student;
import util.Assert;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySqlStudentRepository implements MyStudentRepository {

    private final Connection con;

    public MySqlStudentRepository() throws SQLException, ClassNotFoundException {
        this.con = MysqlDatabaseConnection.getConnection(
                "jdbc:mysql://localhost:3306/kurssystem",
                "root",
                ""
        );
    }

    @Override
    public Optional<Student> insert(Student s) {
        Assert.notNull(s);
        String sql = "INSERT INTO students (firstname, lastname, birthdate) VALUES (?, ?, ?)";

        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, s.getFirstname());
            ps.setString(2, s.getLastname());
            ps.setDate(3, s.getBirthdate());

            int rows = ps.executeUpdate();
            if (rows == 0) return Optional.empty();

            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? getById(keys.getLong(1)) : Optional.empty();

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public Optional<Student> getById(Long id) {
        Assert.notNull(id);
        String sql = "SELECT * FROM students WHERE id = ?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return Optional.empty();

            return Optional.of(map(rs));

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public List<Student> getAll() {
        String sql = "SELECT * FROM students";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public Optional<Student> update(Student s) {
        Assert.notNull(s);

        String sql = "UPDATE students SET firstname=?, lastname=?, birthdate=? WHERE id=?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, s.getFirstname());
            ps.setString(2, s.getLastname());
            ps.setDate(3, s.getBirthdate());
            ps.setLong(4, s.getId());

            int rows = ps.executeUpdate();
            return rows == 0 ? Optional.empty() : getById(s.getId());

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public void deleteById(Long id) {
        Assert.notNull(id);
        String sql = "DELETE FROM students WHERE id = ?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }


    @Override
    public List<Student> findAllStudentsByLastName(String lastName) {
        String sql = "SELECT * FROM students WHERE LOWER(lastname) = LOWER(?)";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, lastName);
            ResultSet rs = ps.executeQuery();

            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public List<Student> findAllStudentsByBirthYear(int year) {
        String sql = "SELECT * FROM students WHERE YEAR(birthdate) = ?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, year);
            ResultSet rs = ps.executeQuery();

            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    @Override
    public List<Student> findStudentsBornBetween(Date from, Date to) {
        String sql = "SELECT * FROM students WHERE birthdate BETWEEN ? AND ?";

        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, from);
            ps.setDate(2, to);
            ResultSet rs = ps.executeQuery();

            List<Student> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;

        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getLong("id"),
                rs.getString("firstname"),
                rs.getString("lastname"),
                rs.getDate("birthdate")
        );
    }
}
