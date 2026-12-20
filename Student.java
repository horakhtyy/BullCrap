public class Student extends Person {

    private String course;
    private int yearLevel;
    private String birthday;

    public Student(String id, String name, String course, int yearLevel) {
        this(id, name, course, yearLevel, "");
    }

    public Student(String id, String name, String course, int yearLevel,
                   String birthday) {
        super(id, name);
        this.course = course;
        this.yearLevel = yearLevel;
        this.birthday = birthday;
    }

    // Encapsulation :D
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setYearLevel(int yearLevel) {
        this.yearLevel = yearLevel;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    // Polymorphism :3
    @Override
    public void displayInfo() {
        System.out.println("\nID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Course: " + course);
        System.out.println("Year Level: " + yearLevel);
        System.out.println("Birthday: "
                + (birthday.isEmpty() ? "Not set" : birthday));
    }

    public String saveFormat() {
        return id + "," + name + "," + course + "," + yearLevel + "," + birthday;
    }
}