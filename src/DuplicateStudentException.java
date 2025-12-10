public class DuplicateStudentException extends Exception {
    public DuplicateStudentException(String id) { super("Mã học sinh đã tồn tại: " + id); }
}
