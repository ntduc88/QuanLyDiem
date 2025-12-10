import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeManager {
    // studentId -> subject -> gradeRecord
    private Map<String, Map<String, GradeRecord>> data = new HashMap<>();

    public void ensureStudent(String studentId) {
        data.computeIfAbsent(studentId, k -> new HashMap<>());
    }

    public void addTx(String studentId, String subject, double score) throws InvalidScoreException {
        if (score < 0 || score > 10) throw new InvalidScoreException(score);
        ensureStudent(studentId);
        Map<String, GradeRecord> m = data.get(studentId);
        GradeRecord r = m.computeIfAbsent(subject, k -> new GradeRecord());
        r.addTx(score);
    }

    public void setGk(String studentId, String subject, double score) throws InvalidScoreException {
        if (score < 0 || score > 10) throw new InvalidScoreException(score);
        ensureStudent(studentId);
        Map<String, GradeRecord> m = data.get(studentId);
        GradeRecord r = m.computeIfAbsent(subject, k -> new GradeRecord());
        r.setGk(score);
    }

    public void setCk(String studentId, String subject, double score) throws InvalidScoreException {
        if (score < 0 || score > 10) throw new InvalidScoreException(score);
        ensureStudent(studentId);
        Map<String, GradeRecord> m = data.get(studentId);
        GradeRecord r = m.computeIfAbsent(subject, k -> new GradeRecord());
        r.setCk(score);
    }

    public double getSubjectAverage(String studentId, String subject) {
        Map<String, GradeRecord> m = data.get(studentId);
        if (m == null) return 0.0;
        GradeRecord r = m.get(subject);
        if (r == null) return 0.0;
        return r.getAverage();
    }

    public double getOverallAverage(String studentId) {
        Map<String, GradeRecord> m = data.get(studentId);
        if (m == null || m.isEmpty()) return 0.0;
        double sum = 0;
        int count = 0;
        for (GradeRecord r : m.values()) {
            sum += r.getAverage();
            count++;
        }
        return count == 0 ? 0.0 : sum / count;
    }

    public List<String> subjectsOf(String studentId) {
        Map<String, GradeRecord> m = data.get(studentId);
        if (m == null) return new ArrayList<>();
        return new ArrayList<>(m.keySet());
    }

    public Map<String, Map<String, GradeRecord>> getAll() { return data; }
}
