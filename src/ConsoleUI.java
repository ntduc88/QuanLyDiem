import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ConsoleUI {
    private StudentManager sm = new StudentManager();
    private GradeManager gm = new GradeManager();
    private Scanner sc = new Scanner(System.in);

    public ConsoleUI() {
        DataStorage.loadStudents(sm);
        DataStorage.loadGrades(gm);
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Quản Lý Điểm - Trung Học Cơ Sở ===");
            System.out.println("1. Bảng Điều Khiển (Dashboard)");
            System.out.println("2. Quản Lý Học Sinh");
            System.out.println("3. Quản Lý Điểm");
            System.out.println("4. Báo Cáo & Thống Kê");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": dashboard(); break;
                case "2": studentMenu(); break;
                case "3": gradeMenu(); break;
                case "4": reports(); break;
                case "0": System.out.println("Thoát."); 
                    DataStorage.saveStudents(sm);
                    DataStorage.saveGrades(gm);
                    return;
                default: System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void dashboard() {
        System.out.println("\n-- Dashboard --");
        int total = sm.totalStudents();
        System.out.println("Tổng học sinh: " + total);
        // classification counts
        Map<String, Long> counts = sm.listStudents().stream()
            .collect(Collectors.groupingBy(s -> classify(s.getId()), Collectors.counting()));
        System.out.println("Số lượng theo xếp loại: " + counts);

        // Top 5
        List<Student> top5 = sm.listStudents().stream()
            .sorted(Comparator.comparingDouble(s -> -gm.getOverallAverage(s.getId())))
            .limit(5)
            .collect(Collectors.toList());
        System.out.println("Top 5 học sinh theo DTBC:");
        for (Student s : top5) {
            System.out.printf("%s | DTBC=%.2f\n", s, gm.getOverallAverage(s.getId()));
        }
    }

    private String classify(String studentId) {
        double avg = gm.getOverallAverage(studentId);
        if (avg >= 8.0) return "Giỏi";
        if (avg >= 6.5) return "Khá";
        if (avg >= 5.0) return "Trung Bình";
        return "Yếu";
    }

    private void studentMenu() {
        while (true) {
            System.out.println("\n-- Quản Lý Học Sinh --");
            System.out.println("1. Thêm học sinh");
            System.out.println("2. Sửa học sinh");
            System.out.println("3. Xóa học sinh");
            System.out.println("4. Danh sách học sinh");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");
            String c = sc.nextLine().trim();
            try {
                switch (c) {
                    case "1": addStudent(); break;
                    case "2": editStudent(); break;
                    case "3": deleteStudent(); break;
                    case "4": listStudents(); break;
                    case "0": return;
                    default: System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            }
        }
    }

    private void addStudent() throws DuplicateStudentException {
        System.out.print("Mã HS: "); String id = sc.nextLine().trim();
        System.out.print("Họ tên: "); String name = sc.nextLine().trim();
        System.out.print("Lớp: "); String cls = sc.nextLine().trim();
        System.out.print("Năm sinh: "); int y = Integer.parseInt(sc.nextLine().trim());
        Student s = new Student(id, name, cls, y);
        sm.addStudent(s);
        System.out.println("Đã thêm: " + s);
    }

    private void editStudent() throws StudentNotFoundException {
        System.out.print("Mã HS cần sửa: "); String id = sc.nextLine().trim();
        Student s = sm.getStudent(id);
        if (s == null) throw new StudentNotFoundException(id);
        System.out.print("Họ tên (" + s.getName() + "): "); String name = sc.nextLine().trim();
        if (!name.isEmpty()) s.setName(name);
        System.out.print("Lớp (" + s.getClassName() + "): "); String cls = sc.nextLine().trim();
        if (!cls.isEmpty()) s.setClassName(cls);
        System.out.print("Năm sinh (" + s.getBirthYear() + "): "); String by = sc.nextLine().trim();
        if (!by.isEmpty()) s.setBirthYear(Integer.parseInt(by));
        sm.updateStudent(s);
        System.out.println("Cập nhật: " + s);
    }

    private void deleteStudent() throws StudentNotFoundException {
        System.out.print("Mã HS cần xóa: "); String id = sc.nextLine().trim();
        sm.removeStudent(id);
        System.out.println("Đã xóa: " + id);
    }

    private void listStudents() {
        System.out.println("\nDanh sách học sinh:");
        for (Student s : sm.listStudents()) System.out.println(s);
    }

    private void gradeMenu() {
        while (true) {
            System.out.println("\n-- Quản Lý Điểm --");
            System.out.println("1. Thêm điểm TX");
            System.out.println("2. Gán điểm GK");
            System.out.println("3. Gán điểm CK");
            System.out.println("4. Xem điểm & DTB học sinh");
            System.out.println("0. Quay lại");
            System.out.print("Chọn: ");
            String c = sc.nextLine().trim();
            try {
                switch (c) {
                    case "1": addTx(); break;
                    case "2": setGk(); break;
                    case "3": setCk(); break;
                    case "4": viewStudentGrades(); break;
                    case "0": return;
                    default: System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception ex) {
                System.out.println("Lỗi: " + ex.getMessage());
            }
        }
    }

    private void addTx() throws InvalidScoreException {
        System.out.print("Mã HS: "); String id = sc.nextLine().trim();
        System.out.print("Môn: "); String subject = sc.nextLine().trim();
        System.out.print("Điểm TX: "); double v = Double.parseDouble(sc.nextLine().trim());
        gm.addTx(id, subject, v);
        System.out.println("Đã thêm TX.");
    }

    private void setGk() throws InvalidScoreException {
        System.out.print("Mã HS: "); String id = sc.nextLine().trim();
        System.out.print("Môn: "); String subject = sc.nextLine().trim();
        System.out.print("Điểm GK: "); double v = Double.parseDouble(sc.nextLine().trim());
        gm.setGk(id, subject, v);
        System.out.println("Đã gán GK.");
    }

    private void setCk() throws InvalidScoreException {
        System.out.print("Mã HS: "); String id = sc.nextLine().trim();
        System.out.print("Môn: "); String subject = sc.nextLine().trim();
        System.out.print("Điểm CK: "); double v = Double.parseDouble(sc.nextLine().trim());
        gm.setCk(id, subject, v);
        System.out.println("Đã gán CK.");
    }

    private void viewStudentGrades() {
        System.out.print("Mã HS: "); String id = sc.nextLine().trim();
        Student s = sm.getStudent(id);
        if (s == null) { System.out.println("Không tìm thấy học sinh."); return; }
        System.out.println("Học sinh: " + s);
        List<String> subjects = gm.subjectsOf(id);
        if (subjects.isEmpty()) { System.out.println("Chưa có điểm."); }
        for (String sub : subjects) {
            double avg = gm.getSubjectAverage(id, sub);
            System.out.printf("%s -> DTB môn: %.2f\n", sub, avg);
        }
        System.out.printf("DTB chung: %.2f\n", gm.getOverallAverage(id));
    }

    private void reports() {
        System.out.println("\n-- Báo Cáo & Thống Kê --");
        // ranking
        List<Student> ranked = sm.listStudents().stream()
            .sorted(Comparator.comparingDouble(s -> -gm.getOverallAverage(s.getId())))
            .collect(Collectors.toList());
        System.out.println("Xếp hạng theo DTBC:");
        for (Student s : ranked) System.out.printf("%s | DTBC=%.2f\n", s, gm.getOverallAverage(s.getId()));

        // stats per subject
        Map<String, List<Double>> subjectStats = gm.getAll().values().stream()
            .flatMap(m -> m.entrySet().stream())
            .collect(Collectors.groupingBy(Map.Entry::getKey,
                Collectors.mapping(e -> e.getValue().getAverage(), Collectors.toList())));
        System.out.println("Thống kê theo môn:");
        for (Map.Entry<String, List<Double>> e : subjectStats.entrySet()) {
            List<Double> vals = e.getValue();
            double max = vals.stream().mapToDouble(d->d).max().orElse(0);
            double min = vals.stream().mapToDouble(d->d).min().orElse(0);
            double avg = vals.stream().mapToDouble(d->d).average().orElse(0);
            System.out.printf("%s -> max=%.2f min=%.2f avg=%.2f\n", e.getKey(), max, min, avg);
        }
    }
}
