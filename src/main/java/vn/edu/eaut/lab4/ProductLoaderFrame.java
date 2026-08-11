package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductLoaderFrame extends JFrame {
    private JButton btnLoad;
    private JProgressBar progressBar;
    private JTable table;
    private DefaultTableModel tableModel;

    public ProductLoaderFrame() {
        setTitle("Bài 9 - Mô phỏng tải danh sách sản phẩm");
        setSize(550, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        btnLoad = new JButton("Tải sản phẩm");
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);

        tableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên SP", "Đơn Giá"}, 0);
        table = new JTable(tableModel);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        topPanel.add(btnLoad, BorderLayout.WEST);
        topPanel.add(progressBar, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnLoad.addActionListener(e -> loadProducts());
    }

    private void loadProducts() {
        btnLoad.setEnabled(false);
        tableModel.setRowCount(0);
        progressBar.setValue(0);

        // Dữ liệu giả lập
        Object[][] fakeData = {
                {"SP01", "Bàn phím cơ", 250000.0},
                {"SP02", "Chuột Gaming", 150000.0},
                {"SP03", "Màn hình 24 inch", 2500000.0},
                {"SP04", "Tai nghe Over-ear", 450000.0},
                {"SP05", "Loa Bluetooth", 600000.0}
        };

        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i < fakeData.length; i++) {
                    Thread.sleep(600); // Giả lập trễ mạng/database
                    publish(fakeData[i]);
                    setProgress((i + 1) * 100 / fakeData.length);
                }
                return null;
            }

            @Override
            protected void process(List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    tableModel.addRow(row);
                }
            }

            @Override
            protected void done() {
                btnLoad.setEnabled(true);
                JOptionPane.showMessageDialog(ProductLoaderFrame.this, "Tải dữ liệu hoàn tất!");
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });

        worker.execute();
    }
}