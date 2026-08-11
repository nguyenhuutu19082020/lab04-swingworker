package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class KeywordSearchFrame extends JFrame {
    private JTextField txtKeyword;
    private JButton btnChooseFile, btnSearch;
    private JLabel lblFile, lblStatus;
    private JTextArea txtAreaResults;
    private File selectedFile;

    public KeywordSearchFrame() {
        setTitle("Bài 7 - Tìm kiếm từ khóa trong file");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        btnChooseFile = new JButton("Chọn file .txt");
        lblFile = new JLabel("Chưa chọn file");
        txtKeyword = new JTextField(15);
        btnSearch = new JButton("Tìm kiếm");
        lblStatus = new JLabel("Sẵn sàng", SwingConstants.LEFT);

        txtAreaResults = new JTextArea();
        txtAreaResults.setEditable(false);

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filePanel.add(btnChooseFile);
        filePanel.add(lblFile);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtKeyword);
        searchPanel.add(btnSearch);

        topPanel.add(filePanel);
        topPanel.add(searchPanel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(txtAreaResults), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        btnChooseFile.addActionListener(e -> chooseFile());
        btnSearch.addActionListener(e -> searchKeyword());
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            lblFile.setText("File: " + selectedFile.getName());
        }
    }

    private void searchKeyword() {
        String keyword = txtKeyword.getText().trim().toLowerCase();
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn file trước!");
            return;
        }
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa cần tìm!");
            return;
        }

        btnSearch.setEnabled(false);
        txtAreaResults.setText("");
        lblStatus.setText("Đang tìm kiếm...");

        // Dùng Worker đẩy từng dòng khớp kết quả lên UI qua publish/process
        SwingWorker<Integer, String> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                int matchCount = 0;
                int lineNumber = 0;

                try (BufferedReader reader = Files.newBufferedReader(selectedFile.toPath(), StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        lineNumber++;
                        if (line.toLowerCase().contains(keyword)) {
                            matchCount++;
                            publish("Dòng " + lineNumber + ": " + line);
                        }
                    }
                }
                return matchCount;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String text : chunks) {
                    txtAreaResults.append(text + "\n");
                }
            }

            @Override
            protected void done() {
                try {
                    int total = get();
                    lblStatus.setText("Hoàn thành! Tìm thấy " + total + " dòng chứa từ khóa.");
                } catch (Exception ex) {
                    lblStatus.setText("Lỗi khi đọc file!");
                }
                btnSearch.setEnabled(true);
            }
        };

        worker.execute();
    }
}