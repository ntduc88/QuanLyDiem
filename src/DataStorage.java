import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class DataStorage {
    private static final String STUDENTS_FILE = "data/students.json";
    private static final String GRADES_FILE = "data/grades.json";

    public static void saveStudents(StudentManager sm) {
        try {
            new File("data").mkdirs();
            JSONArray arr = new JSONArray();
            for (Student s : sm.listStudents()) {
                JSONObject obj = new JSONObject();
                obj.put("id", s.getId());
                obj.put("name", s.getName());
                obj.put("class", s.getClassName());
                obj.put("birthYear", (long) s.getBirthYear());
                arr.add(obj);
            }
            try (FileWriter fw = new FileWriter(STUDENTS_FILE)) {
                fw.write(arr.toJSONString());
            }
            System.out.println("Đã lưu học sinh.");
        } catch (Exception e) {
            System.out.println("Lỗi lưu học sinh: " + e.getMessage());
        }
    }

    public static void loadStudents(StudentManager sm) {
        try {
            File f = new File(STUDENTS_FILE);
            if (!f.exists()) return;
            JSONParser parser = new JSONParser();
            JSONArray arr = (JSONArray) parser.parse(new FileReader(f));
            for (Object o : arr) {
                JSONObject obj = (JSONObject) o;
                String id = (String) obj.get("id");
                String name = (String) obj.get("name");
                String cls = (String) obj.get("class");
                long y = (long) obj.get("birthYear");
                Student s = new Student(id, name, cls, (int) y);
                sm.addStudent(s);
            }
            System.out.println("Đã tải " + arr.size() + " học sinh.");
        } catch (Exception e) {
            System.out.println("Lỗi tải học sinh: " + e.getMessage());
        }
    }

    public static void saveGrades(GradeManager gm) {
        try {
            new File("data").mkdirs();
            JSONObject root = new JSONObject();
            Map<String, Map<String, GradeRecord>> all = gm.getAll();
            for (String sid : all.keySet()) {
                JSONObject student = new JSONObject();
                for (String subj : all.get(sid).keySet()) {
                    GradeRecord gr = all.get(sid).get(subj);
                    JSONObject subjObj = new JSONObject();
                    JSONArray txArr = new JSONArray();
                    for (Double tx : gr.getTx()) txArr.add(tx);
                    subjObj.put("tx", txArr);
                    // lưu GK/CK nếu có (phức tạp hơn; tạm dùng cách đơn giản)
                    student.put(subj, subjObj);
                }
                root.put(sid, student);
            }
            try (FileWriter fw = new FileWriter(GRADES_FILE)) {
                fw.write(root.toJSONString());
            }
            System.out.println("Đã lưu điểm.");
        } catch (Exception e) {
            System.out.println("Lỗi lưu điểm: " + e.getMessage());
        }
    }

    public static void loadGrades(GradeManager gm) {
        try {
            File f = new File(GRADES_FILE);
            if (!f.exists()) return;
            JSONParser parser = new JSONParser();
            JSONObject root = (JSONObject) parser.parse(new FileReader(f));
            for (String sid : (Iterable<String>) root.keySet()) {
                JSONObject student = (JSONObject) root.get(sid);
                for (String subj : (Iterable<String>) student.keySet()) {
                    JSONObject subjObj = (JSONObject) student.get(subj);
                    JSONArray txArr = (JSONArray) subjObj.get("tx");
                    for (Object tx : txArr) {
                        double v = ((Number) tx).doubleValue();
                        try {
                            gm.addTx(sid, subj, v);
                        } catch (InvalidScoreException ex) {
                            System.out.println("Lỗi: " + ex.getMessage());
                        }
                    }
                }
            }
            System.out.println("Đã tải điểm.");
        } catch (Exception e) {
            System.out.println("Lỗi tải điểm: " + e.getMessage());
        }
    }
}
