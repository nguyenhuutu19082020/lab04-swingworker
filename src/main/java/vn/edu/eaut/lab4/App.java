package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // CÁCH 1: Chạy Menu chính có 10 nút mở 10 bài (Rất tiện khi chạy demo cho giảng viên)
            showMainMenu();

            // CÁCH 2: Nếu chỉ muốn mở trực tiếp 1 bài duy nhất, bạn bỏ comment bài đó bên dưới:
            // new CountdownFrame().setVisible(true);          // Bài 1
            // new ProgressDemoFrame().setVisible(true);      // Bài 2
            // new PrimeSumFrame().setVisible(true);          // Bài 3
            // new FibonacciFrame().setVisible(true);         // Bài 4
            // new FileLineCounterFrame().setVisible(true);    // Bài 5
            // new CancelableTaskFrame().setVisible(true);     // Bài 6
            // new KeywordSearchFrame().setVisible(true);     // Bài 7
            // new CsvStudentFrame().setVisible(true);        // Bài 8
            // new ProductLoaderFrame().setVisible(true);     // Bài 9
            // new ProductManagerFrame().setVisible(true);    // Bài 10
        });
    }

    /**
     * Tạo bảng điều khiển trung tâm chứa nút bấm khởi chạy cho tất cả 10 bài tập
     */
    private static void showMainMenu() {
        JFrame mainFrame = new JFrame("Lab 4 - Bảng Điều Khiển Chạy Bài Tập");
        mainFrame.setSize(550, 480);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Tạo 10 nút bấm cho 10 bài
        JButton b1 = new JButton("Bài 1: Đồng hồ đếm ngược");
        JButton b2 = new JButton("Bài 2: Mô phỏng tải dữ liệu");
        JButton b3 = new JButton("Bài 3: Tính tổng số nguyên tố");
        JButton b4 = new JButton("Bài 4: Tìm số Fibonacci");
        JButton b5 = new JButton("Bài 5: Đếm số dòng File");
        JButton b6 = new JButton("Bài 6: Hủy tác vụ nền");
        JButton b7 = new JButton("Bài 7: Tìm từ khóa trong File");
        JButton b8 = new JButton("Bài 8: Đọc CSV & Thống kê SV");
        JButton b9 = new JButton("Bài 9: Mô phỏng tải sản phẩm");
        JButton b10 = new JButton("Bài 10: Mini Project QLSP");

        // Gắn sự kiện mở từng Frame tương ứng
        b1.addActionListener(e -> createFrame(new CountdownFrame()));
        b2.addActionListener(e -> createFrame(new ProgressDemoFrame()));
        b3.addActionListener(e -> createFrame(new PrimeSumFrame()));
        b4.addActionListener(e -> createFrame(new FibonacciFrame()));
        b5.addActionListener(e -> createFrame(new FileLineCounterFrame()));
        b6.addActionListener(e -> createFrame(new CancelableTaskFrame()));
        b7.addActionListener(e -> createFrame(new KeywordSearchFrame()));
        b8.addActionListener(e -> createFrame(new CsvStudentFrame()));
        b9.addActionListener(e -> createFrame(new ProductLoaderFrame()));
        b10.addActionListener(e -> createFrame(new ProductManagerFrame()));

        panel.add(b1); panel.add(b2);
        panel.add(b3); panel.add(b4);
        panel.add(b5); panel.add(b6);
        panel.add(b7); panel.add(b8);
        panel.add(b9); panel.add(b10);

        mainFrame.add(panel);
        mainFrame.setVisible(true);
    }

    private static void createFrame(JFrame frame) {
        // Đặt chế độ đóng cửa sổ con không làm tắt luôn Dashboard chính
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }
}