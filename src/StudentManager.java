import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentManager {
    private Map<String, Student> students = new LinkedHashMap<>();

    public void addStudent(Student s) throws DuplicateStudentException {
        if (students.containsKey(s.getId())) throw new DuplicateStudentException(s.getId());
        students.put(s.getId(), s);
    }

    public void updateStudent(Student s) throws StudentNotFoundException {
        if (!students.containsKey(s.getId())) throw new StudentNotFoundException(s.getId());
        students.put(s.getId(), s);
    }

    public void removeStudent(String id) throws StudentNotFoundException {
        if (!students.containsKey(id)) throw new StudentNotFoundException(id);
        students.remove(id);
    }

    public Student getStudent(String id) { return students.get(id); }

    public List<Student> listStudents() {
        return new ArrayList<>(students.values());
    }

    public int totalStudents() { return students.size(); }
}
