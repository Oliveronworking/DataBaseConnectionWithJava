package domain;

import java.sql.Date;

public class Student extends BaseEntity {

    private String firstname;
    private String lastname;
    private Date birthdate;

    public Student(Long id, String firstname, String lastname, Date birthdate) {
        super(id);
        setFirstname(firstname);
        setLastname(lastname);
        setBirthdate(birthdate);
    }

    public Student(String firstname, String lastname, Date birthdate) {
        this(null, firstname, lastname, birthdate);
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        if (firstname == null || firstname.trim().length() < 2) {
            throw new InvalidValueException("Vorname muss mindestens 2 Zeichen haben!");
        }
        this.firstname = firstname.trim();
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        if (lastname == null || lastname.trim().length() < 2) {
            throw new InvalidValueException("Nachname muss mindestens 2 Zeichen haben!");
        }
        this.lastname = lastname.trim();
    }

    public Date getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(Date birthdate) {
        if (birthdate == null) throw new InvalidValueException("Geburtsdatum darf nicht null sein!");
        Date today = new Date(System.currentTimeMillis());
        if (birthdate.after(today)) throw new InvalidValueException("Geburtsdatum darf nicht in der Zukunft liegen!");

        this.birthdate = birthdate;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + getId() +
                ", firstname='" + firstname + '\'' +
                ", lastname='" + lastname + '\'' +
                ", birthdate=" + birthdate +
                '}';
    }
}
