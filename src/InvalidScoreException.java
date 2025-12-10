public class InvalidScoreException extends Exception {
    public InvalidScoreException(double v) { super("Điểm không hợp lệ: " + v + " (phải trong 0-10)"); }
}
