package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;

public class CancelableTaskFrame extends JFrame {
    private JButton btnStart, btnCancel;
    private JProgressBar progressBar;
    private JLabel lblStatus;
    private SwingWorker<Void, Integer> worker;

    public CancelableTaskFrame() {
        setTitle("Bài 6 - Nâng cấp Bài 2: Bổ sung chức năng hủy tác vụ");
        setSize(480, 220);

        // Đổi thành DISPOSE_ON_CLOSE để không bị tắt menu chính App.java khi đóng cửa sổ này
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        btnStart = new JButton("Bắt đầu");
        btnCancel = new JButton("Hủy");
        btnCancel.setEnabled(false); // Ban đầu chưa chạy tác vụ nên khóa nút Hủy

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        lblStatus = new JLabel("Chưa chạy tác vụ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnStart);
        btnPanel.add(btnCancel);

        JPanel mainPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.add(btnPanel);
        mainPanel.add(progressBar);
        mainPanel.add(lblStatus);

        add(mainPanel);

        // Đăng ký sự kiện
        btnStart.addActionListener(e -> startTask());
        btnCancel.addActionListener(e -> cancelTask());
    }

    private void startTask() {
        // Khóa nút Bắt đầu, bật nút Hủy khi tác vụ chạy
        btnStart.setEnabled(false);
        btnCancel.setEnabled(true);
        progressBar.setValue(0);
        lblStatus.setText("Đang xử lý tác vụ...");

        worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i += 5) {
                    // 1. Kiểm tra cờ hủy từ SwingWorker
                    if (isCancelled()) {
                        return null;
                    }

                    setProgress(i);

                    // 2. Giả lập công việc tốn thời gian và bắt InterruptedException khi bị hủy
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException e) {
                        // Khi cancel(true) được gọi trong lúc sleep, ngoại lệ này sẽ bắn ra -> Thoát luồng ngay
                        return null;
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                // Mở lại nút Bắt đầu, khóa nút Hủy khi kết thúc
                btnStart.setEnabled(true);
                btnCancel.setEnabled(false);

                // 3. Kiểm tra trạng thái xem kết thúc do Hủy hay Hoàn thành
                if (isCancelled()) {
                    lblStatus.setText("Đã hủy tác vụ!");
                    progressBar.setValue(0);
                } else {
                    lblStatus.setText("Hoàn thành tác vụ!");
                    progressBar.setValue(100);
                }
            }
        };

        // Lắng nghe sự thay đổi thuộc tính progress để cập nhật JProgressBar
        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });

        // Kích hoạt chạy trên luồng nền
        worker.execute();
    }

    private void cancelTask() {
        if (worker != null && !worker.isDone()) {
            // Gửi tín hiệu ngắt tác vụ đang chạy trên luồng nền
            worker.cancel(true);
        }
    }
}