package ui;

import com.google.protobuf.ExperimentalApi;
import dataaccess.DataBaseException;
import dataaccess.MyCourseRepository;
import dataaccess.MyStudentRepository;
import domain.Course;
import domain.CourseType;
import domain.InvalidValueException;
import domain.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.sql.Date;

public class Cli {
    Scanner scan;
    MyCourseRepository repo;
    MyStudentRepository studentRepo;

    public Cli(MyCourseRepository repo, MyStudentRepository studentRepo) {
        this.scan = new Scanner(System.in);
        this.repo = repo;
        this.studentRepo = studentRepo;
    }
    public void start(){
        String input = "-";
        while(!input.equals("x")) {
            showMenue();
            input = scan.nextLine();
            switch(input) {
                case "1":
                    addCourse();
                    break;
                case "2":
                    showAllCourses();
                    break;
                case "3":
                    showCoursesDetails();
                    break;
                case "4":
                    updateCourseDetails();
                    break;
                case "5":
                    deleteCourse();
                    break;
                case "6":
                    courseSearch();
                    break;
                case "7":
                    runningCourses();
                    break;

                // Studentenabteil

                case "8":
                    addStudent();
                    break;
                case "9":
                    showAllStudents();
                    break;
                case "10":
                    searchStudentsByLastName();
                    break;
                case "11":
                    searchStudentsByBirthYear();
                    break;
                case "12":
                    searchStudentsByBirthDateRange();
                    break;
                case "x":
                    System.out.println("Auf Wiedersehen!");
                    break;
                default:
                    inputErorr();
                    break;
            }
        }
        scan.close();
    }

    private void addStudent() {
        try {
            System.out.println("Bitte Studentendaten angeben:");
            System.out.print("Vorname: ");
            String firstname = scan.nextLine();
            System.out.print("Nachname: ");
            String lastname = scan.nextLine();
            System.out.print("Geburtsdatum (YYYY-MM-DD): ");
            Date birthdate = Date.valueOf(scan.nextLine());

            Student s = new Student(firstname, lastname, birthdate);
            Optional<Student> opt = studentRepo.insert(s);

            if (opt.isPresent()) {
                System.out.println("Student angelegt: " + opt.get());
            } else {
                System.out.println("Student konnte nicht angelegt werden!");
            }

        } catch (IllegalArgumentException e) {
            System.out.println("Eingabefehler: " + e.getMessage());
        } catch (InvalidValueException e) {
            System.out.println("Studentendaten nicht korrekt: " + e.getMessage());
        } catch (DataBaseException e) {
            System.out.println("Datenbankfehler beim Einfügen: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler beim Einfügen: " + e.getMessage());
        }
    }

    private void showAllStudents() {
        try {
            List<Student> list = studentRepo.getAll();
            if (list.isEmpty()) {
                System.out.println("Keine Studenten vorhanden!");
            } else {
                for (Student s : list) {
                    System.out.println(s);
                }
            }
        } catch (DataBaseException e) {
            System.out.println("Datenbankfehler bei Anzeige aller Studenten: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler bei Anzeige aller Studenten: " + e.getMessage());
        }
    }

    private void searchStudentsByLastName() {
        System.out.print("Nachname eingeben: ");
        String lastname = scan.nextLine();
        try {
            List<Student> list = studentRepo.findAllStudentsByLastName(lastname);
            if (list.isEmpty()) {
                System.out.println("Keine Studenten mit diesem Nachnamen gefunden.");
            } else {
                for (Student s : list) {
                    System.out.println(s);
                }
            }
        } catch (DataBaseException e) {
            System.out.println("Datenbankfehler bei Studentsuche: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler bei Studentsuche: " + e.getMessage());
        }
    }

    private void searchStudentsByBirthYear() {
        System.out.print("Geburtsjahr eingeben (z.B. 2005): ");
        int year = Integer.parseInt(scan.nextLine());
        try {
            List<Student> list = studentRepo.findAllStudentsByBirthYear(year);
            if (list.isEmpty()) {
                System.out.println("Keine Studenten in diesem Jahrgang gefunden.");
            } else {
                for (Student s : list) {
                    System.out.println(s);
                }
            }
        } catch (DataBaseException e) {
            System.out.println("Datenbankfehler bei Suche nach Geburtsjahr: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler bei Suche nach Geburtsjahr: " + e.getMessage());
        }
    }

    private void searchStudentsByBirthDateRange() {
        try {
            System.out.print("Von-Datum (YYYY-MM-DD): ");
            Date from = Date.valueOf(scan.nextLine());
            System.out.print("Bis-Datum (YYYY-MM-DD): ");
            Date to = Date.valueOf(scan.nextLine());

            List<Student> list = studentRepo.findStudentsBornBetween(from, to);
            if (list.isEmpty()) {
                System.out.println("Keine Studenten im angegebenen Zeitraum gefunden.");
            } else {
                for (Student s : list) {
                    System.out.println(s);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Eingabefehler: " + e.getMessage());
        } catch (DataBaseException e) {
            System.out.println("Datenbankfehler bei Suche nach Zeitraum: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler bei Suche nach Zeitraum: " + e.getMessage());
        }
    }


    private void runningCourses() {
        System.out.println("Aktuell laufende Kurse: ");
        List<Course> list;
        try {
            list = repo.findAllRunningCourses();
            for(Course course:list)
            {
                System.out.println(course);
            }
        } catch(DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler bei Kurs-Anzeige für laufende Kurse: "+dataBaseException.getMessage());
        } catch(Exception exception)
        {
            System.out.println("Unbekannter Fehler bei Kurs-Anzeige für laufende Kurse: "+exception.getMessage());
        }
    }

    private void courseSearch() {
        System.out.println("Geben Sie einen Suchbegriff an!");
        String searchString = scan.nextLine();
        List<Course> courseList;
        try
        {
            courseList = repo.findAllCoursesByNameOrDescription(searchString);
            for(Course course : courseList) {
                System.out.println(course);
            }
        } catch(DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler bei der Kurssuche: "+dataBaseException.getMessage());
        } catch(Exception exception) {
            System.out.println("Unbekannter Fehler bei der Kurssuche: "+exception.getMessage());
        }
    }

    private void deleteCourse() {
        System.out.println(("Welchen Kurs möchten Sie löschen? Bitte ID eingeben: "));
        Long courseIdToDelete = Long.parseLong(scan.nextLine());

        try {
            repo.deleteById(courseIdToDelete);
        } catch(DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler beim Löschen: "+dataBaseException.getMessage());
        } catch (Exception e) {
            System.out.println("Unbekannter Fehler beim Löschen: "+e.getMessage());
        }

    }

    private void updateCourseDetails() {
        System.out.println("Für welche Kurs-ID möchten Sie die Kursdetails ändern?");
        Long courseId = Long.parseLong(scan.nextLine());

        try {
            Optional<Course> courseOptional = repo.getById(courseId);
            if (!courseOptional.isPresent()) {
                System.out.println("Kurs mit der gegebenen ID ist nicht in der Datenbank!");
            } else {
                Course course = courseOptional.get();

                System.out.println("Änderungen für folgenden Kurs: ");
                System.out.println(course);

                String name, description, hours, dateFrom, dateTo, courseType;

                System.out.println("Bitte neue Kursdaten angeben (Enter, falls keine Änderung gewünscht ist):");
                System.out.println("Name: ");
                name = scan.nextLine();
                System.out.println("Beschreibung: ");
                description = scan.nextLine();
                System.out.println("Stundenanzahl: ");
                hours = scan.nextLine();              // <– siehe Punkt 2
                System.out.println("Startdatum (YYYY-MM-DD): ");
                dateFrom = scan.nextLine();           // <– siehe Punkt 2
                System.out.println("Enddatum (YYYY-MM-DD): ");
                dateTo = scan.nextLine();
                System.out.println("Kurstyp (ZA/BF/FF/OE): ");
                courseType = scan.nextLine();

                Optional<Course> optionalCourseUpdated = repo.update(
                        new Course(
                                course.getId(),
                                name.equals("") ? course.getName() : name,
                                description.equals("") ? course.getDescription() : description,
                                hours.equals("") ? course.getHours() : Integer.parseInt(hours),
                                dateFrom.equals("") ? course.getBeginDate() : Date.valueOf(dateFrom),
                                dateTo.equals("") ? course.getEndDate() : Date.valueOf(dateTo),
                                courseType.equals("") ? course.getCourseType() : CourseType.valueOf(courseType)
                        )
                );

                if (optionalCourseUpdated.isPresent()) {
                    System.out.println("Kurs aktualisiert: " + optionalCourseUpdated.get());
                } else {
                    System.out.println("Kurs konnte nicht aktualisiert werden!");
                }
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            System.out.println("Eingabefehler: " + illegalArgumentException.getMessage());
        } catch (InvalidValueException invalidValueException) {
            System.out.println("Kursdaten nicht korrekt angegeben: " + invalidValueException.getMessage());
        } catch (DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler beim Einfügen: " + dataBaseException.getMessage());
        } catch (Exception exception) {
            System.out.println("Unbekannter Fehler beim Einfügen: " + exception.getMessage());
        }
    }


    private void addCourse() {
        String name, description;
        int hours;
        Date dateFrom, dateTo;
        CourseType courseType;

        try {
            System.out.println("Bitte alle Kursdaten angeben: ");
            System.out.println("Name: ");
            name = scan.nextLine();
            if (name.equals("")) throw new IllegalArgumentException("Eingabe darf nicht leer sein!");
            System.out.println("Beschreibung: ");
            description = scan.nextLine();
            if (description.equals("")) throw new IllegalArgumentException("Eingabe darf nicht leer sein!");
            System.out.println("Stundenanzahl");
            hours = Integer.parseInt(scan.nextLine());
            System.out.println("Startdatum (YYYY-MM-DD");
            dateFrom = Date.valueOf(scan.nextLine());
            System.out.println("Enddatum (YYYY-MM-DD");
            dateTo = Date.valueOf(scan.nextLine());
            System.out.println("Kurstyp: (ZA/BF/FF/OE): ");
            courseType = CourseType.valueOf(scan.nextLine());

            Optional<Course> optionalCourse = repo.insert(
                    new Course(name, description, hours, dateFrom, dateTo, courseType)
            );
            if (optionalCourse.isPresent()) {
                System.out.println("Kurs angelegt: " + optionalCourse.get());
            } else {
                System.out.println("Kurs konnte nicht angelegt werden!");
            }

        } catch(IllegalArgumentException illegalArgumentException) {
            System.out.println("Eingabefehler: "+illegalArgumentException.getMessage());
        } catch(InvalidValueException invalidValueException) {
            System.out.println("Kursdaten nicht korrekt angegeben: "+invalidValueException.getMessage());
        } catch (DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler beim Einfügen: "+dataBaseException.getMessage());
        } catch(Exception exception){
            System.out.print("Unbekannter Fehler beim Einfügen: "+exception.getMessage());
        }
    }

    private void showCoursesDetails() {
        System.out.println("Für welchen Kurs möchten Sie die Kursdetails anzeigen?");
        Long courseId = Long.parseLong(scan.nextLine());
        try {
            Optional<Course> courseOptional = repo.getById(courseId);
            if(courseOptional.isPresent()) {
                System.out.println(courseOptional.get());
            } else {
                System.out.println("Kurs mit der ID "+courseId+" nicht gefunden!");
            }
        } catch(DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler bei Kurs-Detailanzeige: "+dataBaseException.getMessage());
        }catch(Exception exception) {
            System.out.println("Unbekannter Fehler bei Kurs-Detailanzeige: "+exception.getMessage());
        }
    }

    private void showAllCourses() {
        List<Course> list;

        try {
            list = repo.getAll();
            if (!list.isEmpty()) {
                for (Course course : list) {
                    System.out.println(course);
                }
            } else {
                System.out.println(("Kursliste leer!"));
            }
        } catch(DataBaseException dataBaseException) {
            System.out.println("Datenbankfehler bei Anzeige aller Kurse: " +dataBaseException.getMessage());
        } catch(Exception exception) {
            System.out.println("Unbekannter  Fehler bei Anzeige aller Kurse: "+exception.getMessage());
        }
    }

    private void showMenue(){
        System.out.println("------------ KURSMANAGEMENT ----------------");
        System.out.println("(1) Kurs eingeben \t (2) Alle Kurse anzeigen \t" + "(3) Kursdetails anzeigen");
        System.out.println("(4) Kursdetails ändern \t (5) Kurs löschen \t" + "(6) Kurssuche");
        System.out.println("(7) Laufende Kurse \t (-) xxx \t" + "(-) xxx");
        System.out.println("------------ KURSMANAGEMENT ----------------");
        System.out.println("(8) Student eingeben \t (9) Alle Studenten anzeigen");
        System.out.println("(10) Studenten nach Nachname suchen");
        System.out.println("(11) Studenten nach Geburtsjahr suchen");
        System.out.println("(12) Studenten nach Geburtsdatum-Zeitraum suchen");

        System.out.println("(x) ENDE");
    }
    private void inputErorr(){
        System.out.println("Bitte nur die Zahlen der Menüauswahl eingeben!");
    }
}
