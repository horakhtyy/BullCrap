import java.io.*;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public class StudentManager {

    public static final int MAX_STUDENT_ID_LENGTH = 6;

    private ArrayList<Student> students = new ArrayList<>();

    public static boolean isValidStudentId(String id) {
        return id != null && !id.trim().isEmpty()
                && id.trim().length() <= MAX_STUDENT_ID_LENGTH;
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public boolean addStudent(Student student) {
        if (student == null || !isValidStudentId(student.getId())) {
            return false;
        }
        students.add(student);
        return true;
    }

    public void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (Student s : students) {
            s.displayInfo();
        }
    }

    public Student searchStudent(String id) {
        for (Student s : students) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    public boolean deleteStudent(String id) {
        Student s = searchStudent(id);

        if (s != null) {
            students.remove(s);
            return true;
        }

        return false;
    }

    public boolean updateStudent(String id, String newId, String name,
                                  String course, int yearLevel, String birthday) {
        if (!isValidStudentId(newId)) {
            return false;
        }

        Student s = searchStudent(id);

        if (s == null) {
            return false;
        }

        s.setId(newId);
        s.setName(name);
        s.setCourse(course);
        s.setYearLevel(yearLevel);
        s.setBirthday(birthday);
        return true;
    }

    public void saveToFile() {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter("students.txt"))) {

            for (Student s : students) {
                writer.write(s.saveFormat());
                writer.newLine();
            }

            System.out.println("Records saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving file.");
        }
    }

    public void loadFromFile() {

        students.clear();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader("students.txt"))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                String birthday = data.length > 4 ? data[4] : "";
                if (!birthday.isEmpty()) {
                    birthday = normalizeBirthday(birthday);
                }

                Student student = new Student(
                        data[0],
                        data[1],
                        data[2],
                        Integer.parseInt(data[3]),
                        birthday
                );

                students.add(student);
            }
            System.out.println("Records loaded successfully.");

        } catch (IOException e) {
            System.out.println("No saved records found.");
        }
    }

    private String normalizeBirthday(String birthday) {
        try {
            LocalDate parsed = LocalDate.parse(birthday);
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("MM-dd-uuuu", Locale.US)
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            return parsed.format(formatter);
        } catch (DateTimeParseException exception) {
            return birthday;
        }
    }
}