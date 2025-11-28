package dataaccess;

import domain.Student;

import java.sql.Date;
import java.util.List;

public interface MyStudentRepository extends BaseRepository<Student, Long> {

    // 3 studentenspezifische Methoden
    List<Student> findAllStudentsByLastName(String lastName);

    List<Student> findAllStudentsByBirthYear(int year);

    List<Student> findStudentsBornBetween(Date from, Date to);
}
