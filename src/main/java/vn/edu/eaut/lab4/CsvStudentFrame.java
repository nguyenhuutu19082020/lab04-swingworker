package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CsvStudentFrame extends JFrame {
    private JButton btnLoadCsv;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStats;

    // Inner Class đại diện cho Sinh viên
    static class Student {
        String id, name;
        double score;

        public Student(String id, String name, double score) {
            this.id = id;
            this.name = name;
            this.score = score;
        }
    }

    public CsvStudentFrame() {
        setTitle("Bài 8 - Đọc CSV điểm Sinh Viên & Thống kê");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        btnLoadCsv = new JButton("Chọn & Đọc file CSV");
        lblStats = new JLabel("Chưa có dữ liệu thống kê", SwingConstants.CENTER);

        tableModel = new DefaultTableModel(new String[]{"Mã SV", "Họ Tên", "Điểm"}, 0);
        table = new JTable(tableModel);

        JPanel topPanel = new JPanel();
        topPanel.add(btnLoadCsv);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStats, BorderLayout.SOUTH);

        btnLoadCsv.addActionListener(e -> loadCsvData());
    }

    private void loadCsvData() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = chooser.getSelectedFile();
        tableModel.setRowCount(0);
        lblStats.setText("Đang đọc dữ liệu...");

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                List<Student> list = new ArrayList<>();
                try (BufferedReader reader = Files.newBufferedReader(selectedFile.toPath(), StandardCharsets.UTF_8)) {
                    String line = reader.readLine(); // Bỏ qua dòng Tiêu đề (Header)
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length >= 3) {
                            String id = parts[0].trim();
                            String name = parts[1].trim();
                            double score = Double.parseDouble(parts[2].trim());
                            list.add(new Student(id, name, score));
                        }
                    }
                }
                return list;
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    if (students.isEmpty()) {
                        lblStats.setText("File rỗng hoặc không đúng định dạng!");
                        return;
                    }

                    double totalScore = 0;
                    Student topStudent = students.get(0);

                    for (Student s : students) {
                        tableModel.addRow(new Object[]{s.id, s.name, s.score});
                        totalScore += s.score;
                        if (s.score > topStudent.score) {
                            topStudent = s;
                        }
                    }

                    double avg = totalScore / students.size();
                    lblStats.setText(String.format("ĐTB: %.2f | Cao nhất: %s - %s (%.1f điểm)",
                            avg, topStudent.id, topStudent.name, topStudent.score));

                } catch (Exception ex) {
                    lblStats.setText("Lỗi khi đọc file CSV!");
                }
            }
        };

        worker.execute();
    }
}