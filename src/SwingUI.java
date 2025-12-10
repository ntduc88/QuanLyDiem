import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SwingUI extends JFrame {
    private StudentManager sm;
    private GradeManager gm;
    private JTabbedPane tabbedPane;

    public SwingUI() {
        sm = new StudentManager();
        gm = new GradeManager();
        DataStorage.loadStudents(sm);
        DataStorage.loadGrades(gm);

        setTitle("Quản Lý Điểm - Trung Học Cơ Sở");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Quản Lý HS", createStudentPanel());
        tabbedPane.addTab("Quản Lý Điểm", createGradePanel());
        tabbedPane.addTab("Báo Cáo", createReportPanel());

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("=== BẢNG ĐIỀU KHIỂN ===\n\n");
        int total = sm.totalStudents();
        sb.append("Tổng học sinh: ").append(total).append("\n\n");

        Map<String, Long> counts = sm.listStudents().stream()
            .collect(Collectors.groupingBy(this::classify, Collectors.counting()));
        sb.append("Phân loại học lực:\n");
        for (Map.Entry<String, Long> e : counts.entrySet()) {
            sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        }
        sb.append("\n");

        List<Student> top5 = sm.listStudents().stream()
            .sorted(Comparator.comparingDouble(s -> -gm.getOverallAverage(s.getId())))
            .limit(5)
            .collect(Collectors.toList());
        sb.append("Top 5 học sinh cao nhất:\n");
        for (int i = 0; i < top5.size(); i++) {
            Student s = top5.get(i);
            sb.append(String.format("%d. %s - DTBC: %.2f\n", i + 1, s.getName(), gm.getOverallAverage(s.getId())));
        }

        ta.setText(sb.toString());
        p.add(new JScrollPane(ta), BorderLayout.CENTER);
        return p;
    }

    private String classify(Student s) {
        double avg = gm.getOverallAverage(s.getId());
        if (avg >= 8.0) return "Giỏi";
        if (avg >= 6.5) return "Khá";
        if (avg >= 5.0) return "Trung Bình";
        return "Yếu";
    }

    private JPanel createStudentPanel() {
        JPanel p = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"Mã HS", "Họ Tên", "Lớp", "Năm Sinh"}, 0);
        JTable table = new JTable(model);
        refreshStudentTable(model);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Thêm");
        JButton editBtn = new JButton("Sửa");
        JButton deleteBtn = new JButton("Xóa");

        addBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog("Mã HS:");
            if (id == null) return;
            String name = JOptionPane.showInputDialog("Họ tên:");
            if (name == null) return;
            String cls = JOptionPane.showInputDialog("Lớp:");
            if (cls == null) return;
            String by = JOptionPane.showInputDialog("Năm sinh:");
            if (by == null) return;
            try {
                Student s = new Student(id, name, cls, Integer.parseInt(by));
                sm.addStudent(s);
                DataStorage.saveStudents(sm);
                refreshStudentTable(model);
                JOptionPane.showMessageDialog(this, "Thêm thành công.");
            } catch (DuplicateStudentException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn học sinh.");
                return;
            }
            String id = (String) model.getValueAt(row, 0);
            Student s = sm.getStudent(id);
            String name = JOptionPane.showInputDialog("Họ tên:", s.getName());
            if (name == null) return;
            String cls = JOptionPane.showInputDialog("Lớp:", s.getClassName());
            if (cls == null) return;
            String by = JOptionPane.showInputDialog("Năm sinh:", s.getBirthYear());
            if (by == null) return;
            s.setName(name);
            s.setClassName(cls);
            s.setBirthYear(Integer.parseInt(by));
            try {
                sm.updateStudent(s);
                DataStorage.saveStudents(sm);
                refreshStudentTable(model);
                JOptionPane.showMessageDialog(this, "Cập nhật thành công.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Chọn học sinh.");
                return;
            }
            String id = (String) model.getValueAt(row, 0);
            int opt = JOptionPane.showConfirmDialog(this, "Xác nhận xóa?", "Xóa", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                try {
                    sm.removeStudent(id);
                    DataStorage.saveStudents(sm);
                    refreshStudentTable(model);
                    JOptionPane.showMessageDialog(this, "Đã xóa.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);

        p.add(buttonPanel, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void refreshStudentTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Student s : sm.listStudents()) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getClassName(), s.getBirthYear()});
        }
    }

    private JPanel createGradePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Nhập Điểm"));

        JComboBox<String> studentCombo = new JComboBox<>();
        refreshStudentCombo(studentCombo);

        inputPanel.add(new JLabel("Mã HS:"));
        inputPanel.add(studentCombo);
        inputPanel.add(new JLabel("Môn:"));
        JTextField subjField = new JTextField();
        inputPanel.add(subjField);
        inputPanel.add(new JLabel("Loại (TX/GK/CK):"));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"TX", "GK", "CK"});
        inputPanel.add(typeCombo);
        inputPanel.add(new JLabel("Điểm:"));
        JTextField scoreField = new JTextField();
        inputPanel.add(scoreField);

        JButton saveBtn = new JButton("Lưu Điểm");
        saveBtn.addActionListener(e -> {
            try {
                String id = (String) studentCombo.getSelectedItem();
                String subject = subjField.getText().trim();
                String type = (String) typeCombo.getSelectedItem();
                double score = Double.parseDouble(scoreField.getText().trim());

                if (type.equals("TX")) gm.addTx(id, subject, score);
                else if (type.equals("GK")) gm.setGk(id, subject, score);
                else if (type.equals("CK")) gm.setCk(id, subject, score);

                DataStorage.saveGrades(gm);
                scoreField.setText("");
                JOptionPane.showMessageDialog(this, "Đã lưu điểm.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        p.add(topPanel, BorderLayout.NORTH);
        return p;
    }

    private void refreshStudentCombo(JComboBox<String> combo) {
        combo.removeAllItems();
        for (Student s : sm.listStudents()) {
            combo.addItem(s.getId());
        }
    }

    private JPanel createReportPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 11));

        StringBuilder sb = new StringBuilder();
        sb.append("=== BÁO CÁO & THỐNG KÊ ===\n\n");

        List<Student> ranked = sm.listStudents().stream()
            .sorted(Comparator.comparingDouble(s -> -gm.getOverallAverage(s.getId())))
            .collect(Collectors.toList());

        sb.append("Xếp hạng theo DTBC:\n");
        for (int i = 0; i < ranked.size(); i++) {
            Student s = ranked.get(i);
            double avg = gm.getOverallAverage(s.getId());
            String rank = classify(s);
            sb.append(String.format("%d. %s (%s) - %.2f\n", i + 1, s.getName(), rank, avg));
        }

        sb.append("\nThống kê theo môn:\n");
        Map<String, List<Double>> subjectStats = gm.getAll().values().stream()
            .flatMap(m -> m.entrySet().stream())
            .collect(Collectors.groupingBy(Map.Entry::getKey,
                Collectors.mapping(e -> e.getValue().getAverage(), Collectors.toList())));

        for (Map.Entry<String, List<Double>> e : subjectStats.entrySet()) {
            List<Double> vals = e.getValue();
            double max = vals.stream().mapToDouble(d -> d).max().orElse(0);
            double min = vals.stream().mapToDouble(d -> d).min().orElse(0);
            double avg = vals.stream().mapToDouble(d -> d).average().orElse(0);
            sb.append(String.format("%s: max=%.2f, min=%.2f, avg=%.2f\n", e.getKey(), max, min, avg));
        }

        ta.setText(sb.toString());
        p.add(new JScrollPane(ta), BorderLayout.CENTER);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingUI());
    }
}
