public class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String id) { super("Không tìm thấy học sinh: " + id); }
}
