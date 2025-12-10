import java.util.Objects;

public class Student {
    private String id;
    private String name;
    private String className;
    private int birthYear;

    public Student(String id, String name, String className, int birthYear) {
        this.id = id;
        this.name = name;
        this.className = className;
        this.birthYear = birthYear;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public int getBirthYear() { return birthYear; }
    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }

    @Override
    public String toString() {
        return String.format("%s | %s | Lớp: %s | SN: %d", id, name, className, birthYear);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
