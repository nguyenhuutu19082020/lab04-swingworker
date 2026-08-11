package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class ProductManagerFrame extends JFrame {
    private JTextField txtCode, txtName, txtPrice;
    private JButton btnAdd, btnEdit, btnDelete, btnLoad, btnSave;
    private JTable table;
    private DefaultTableModel tableModel;

    public ProductManagerFrame() {
        setTitle("Bài 10 - Mini Project: Quản lý sản phẩm (CSV & SwingWorker)");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Form Nhập liệu
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        txtCode = new JTextField();
        txtName = new JTextField();
        txtPrice = new JTextField();

        inputPanel.add(new JLabel("Mã SP:")); inputPanel.add(txtCode);
        inputPanel.add(new JLabel("Tên SP:")); inputPanel.add(txtName);
        inputPanel.add(new JLabel("Đơn Giá:")); inputPanel.add(txtPrice);

        // Nút chức năng
        JPanel btnPanel = new JPanel();
        btnAdd = new JButton("Thêm");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnLoad = new JButton("Đọc CSV");
        btnSave = new JButton("Lưu CSV");

        btnPanel.add(btnAdd); btnPanel.add(btnEdit); btnPanel.add(btnDelete);
        btnPanel.add(btnLoad); btnPanel.add(btnSave);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(inputPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);

        // Bảng JTable
        tableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên SP", "Đơn Giá"}, 0);
        table = new JTable(tableModel);

        add(topContainer, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Đăng ký sự kiện
        btnAdd.addActionListener(e -> addProduct());
        btnEdit.addActionListener(e -> editProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnLoad.addActionListener(e -> loadCsvInBackground());
        btnSave.addActionListener(e -> saveCsvInBackground());

        // Lấy dữ liệu dòng đang chọn lên form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtCode.setText(tableModel.getValueAt(row, 0).toString());
                txtName.setText(tableModel.getValueAt(row, 1).toString());
                txtPrice.setText(tableModel.getValueAt(row, 2).toString());
            }
        });
    }

    private void addProduct() {
        if (txtCode.getText().isEmpty() || txtName.getText().isEmpty() || txtPrice.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        tableModel.addRow(new Object[]{txtCode.getText(), txtName.getText(), txtPrice.getText()});
        clearForm();
    }

    private void editProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần sửa!");
            return;
        }
        tableModel.setValueAt(txtCode.getText(), row, 0);
        tableModel.setValueAt(txtName.getText(), row, 1);
        tableModel.setValueAt(txtPrice.getText(), row, 2);
        clearForm();
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            tableModel.removeRow(row);
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!");
        }
    }

    private void clearForm() {
        txtCode.setText(""); txtName.setText(""); txtPrice.setText("");
        table.clearSelection();
    }

    // --- ĐỌC FILE CSV BẰNG SWINGWORKER ---
    private void loadCsvInBackground() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        tableModel.setRowCount(0);

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> list = new ArrayList<>();
                try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split(",");
                        if (parts.length >= 3) list.add(parts);
                    }
                }
                return list;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    for (Object[] r : rows) tableModel.addRow(r);
                    JOptionPane.showMessageDialog(ProductManagerFrame.this, "Đọc file CSV thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ProductManagerFrame.this, "Lỗi đọc file CSV!");
                }
            }
        }.execute();
    }

    // --- LƯU FILE CSV BẰNG SWINGWORKER ---
    private void saveCsvInBackground() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu để lưu!");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        String line = tableModel.getValueAt(i, 0) + "," +
                                tableModel.getValueAt(i, 1) + "," +
                                tableModel.getValueAt(i, 2);
                        writer.write(line);
                        writer.newLine();
                    }
                }
                return true;
            }

            @Override
            protected void done() {
                JOptionPane.showMessageDialog(ProductManagerFrame.this, "Lưu file CSV thành công!");
            }
        }.execute();
    }
}