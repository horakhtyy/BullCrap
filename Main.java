    import java.util.Scanner;
    import java.lang.reflect.Method;
    import java.time.LocalDate;
    import java.time.format.DateTimeFormatter;
    import java.time.format.DateTimeParseException;
    import java.util.Locale;

public class Main {

    public static void main(String[] args) {
            if (args.length > 0 && args[0].equalsIgnoreCase("gui")) {
                try {
                    Class<?> applicationClass =
                            Class.forName("javafx.application.Application");
                    Class<?> studentFXClass = Class.forName("StudentFX");
                    Method launchMethod = applicationClass.getMethod(
                            "launch", Class.class, String[].class);
                    launchMethod.invoke(null,
                            new Object[]{studentFXClass,
                                    new String[]{"gui"}});
                } catch (ReflectiveOperationException exception) {
                    System.out.println(
                            "JavaFX could not start. Run run.bat instead.");
                    System.out.println(exception.getCause());
                }
                return;
            }

        Scanner sc = new Scanner(System.in);
        StudentManager manager = new StudentManager();

        manager.loadFromFile();

        int choice;

        do {

            System.out.println("\n===== STUDENT RECORD SYSTEM =====");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student");
            System.out.println("5. Delete Student");
            System.out.println("6. Save Records");
            System.out.println("7. Load Records");
            System.out.println("0. Exit");
            choice = readInt(sc, "Enter Choice: ");

            switch (choice) {

                case 1:

                    String id = readStudentId(sc, "Student ID");

                    System.out.print("Name: ");
                    String name = sc.nextLine();

                    System.out.print("Course: ");
                    String course = sc.nextLine();

                    int year = readInt(sc, "Year Level: ");
                    String birthday = readBirthday(sc, "Birthday");

                    Student student =
                            new Student(id, name, course, year, birthday);

                    if (manager.addStudent(student)) {
                        System.out.println("Student Added!");
                    } else {
                        System.out.println("Student ID must be 1 to "
                                + StudentManager.MAX_STUDENT_ID_LENGTH
                                + " characters. Please enter a shorter ID.");
                    }
                    break;

                case 2:
                    manager.viewStudents();
                    break;

                case 3:

                    System.out.print("Enter Student ID: ");
                    String searchId = sc.nextLine();

                    Student found =
                            manager.searchStudent(searchId);

                    if (found != null) {
                        found.displayInfo();
                    } else {
                        System.out.println("Student Not Found.");
                    }

                    break;

                case 4:

                    System.out.print("Enter Student ID to Update: ");
                    String updateId = sc.nextLine();

                    if (manager.searchStudent(updateId) == null) {
                        System.out.println("Student Not Found.");
                        break;
                    }

                    String newId = readStudentId(sc, "New Student ID");

                    System.out.print("New Name: ");
                    String newName = sc.nextLine();

                    System.out.print("New Course: ");
                    String newCourse = sc.nextLine();

                    int newYear = readInt(sc, "New Year Level: ");
                    String newBirthday = readBirthday(sc, "New Birthday");

                    if (manager.updateStudent(updateId, newId, newName,
                            newCourse, newYear, newBirthday)) {
                        System.out.println("Student Updated.");
                    } else {
                        System.out.println("Student Not Found.");
                    }
                    break;

                case 5:

                    System.out.print("Enter Student ID: ");
                    String deleteId = sc.nextLine();

                    if (manager.deleteStudent(deleteId)) {
                        System.out.println("Student Deleted.");
                    } else {
                        System.out.println("Student Not Found.");
                    }

                    break;

                case 6:
                    manager.saveToFile();
                    break;

                case 7:
                    manager.loadFromFile();
                    break;

                case 0:
                    manager.saveToFile();
                    System.out.println("Program Closed.");
                    break;

                default:
                    System.out.println("Invalid Choice.");
            }

        } while (choice != 0);

        sc.close();
    }

    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static String readBirthday(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (MM-DD-YYYY): ");
            String birthday = sc.nextLine().trim();

            if (birthday.isEmpty()) {
                return "";
            }

            try {
                DateTimeFormatter formatter = DateTimeFormatter
                        .ofPattern("MM-dd-uuuu", Locale.US)
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
                LocalDate parsed = LocalDate.parse(birthday, formatter);
                if (parsed.isAfter(LocalDate.now())) {
                    System.out.println("Birthday cannot be in the future.");
                } else {
                    return parsed.format(formatter);
                }
            } catch (DateTimeParseException exception) {
                System.out.println("Please use the MM-DD-YYYY format.");
            }
        }
    }

    private static String readStudentId(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (max "
                    + StudentManager.MAX_STUDENT_ID_LENGTH + " characters): ");
            String id = sc.nextLine().trim();
            if (StudentManager.isValidStudentId(id)) {
                return id;
            }
            System.out.println("Student ID must be 1 to "
                    + StudentManager.MAX_STUDENT_ID_LENGTH
                    + " characters. Please shorten it and try again.");
        }
    }
}