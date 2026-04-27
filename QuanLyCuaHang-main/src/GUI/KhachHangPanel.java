package GUI;

import Human.KhachHang;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class KhachHangPanel extends JPanel {

    private JTextField txtHoTen, txtSdt, txtDiaChi, txtDiemTichLuy;
    private JTextField txtTimKiem;
    private JTable tableKhachHang;
    private DefaultTableModel tableModel;
    private List<KhachHang> danhSachKhachHang;
    private String maKhachHangDaChon = null;

    public KhachHangPanel() {
        danhSachKhachHang = KhachHang.docTuSQL();
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.CLR_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        add(buildTopSection(),    BorderLayout.NORTH);
        add(buildTableSection(),  BorderLayout.CENTER);

        capNhatBang();
    }

    // ── Phần trên: tìm kiếm + form + nút ────────────────────────────────────
    private JPanel buildTopSection() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setOpaque(false);

        // Tìm kiếm
        pnl.add(buildSearchBar(), BorderLayout.NORTH);

        // Form nhập liệu
        pnl.add(buildInputForm(), BorderLayout.CENTER);

        // Nút chức năng
        pnl.add(buildButtonBar(), BorderLayout.SOUTH);

        return pnl;
    }

    private JPanel buildSearchBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(false);

        JLabel lbl = new JLabel("🔍  Tìm kiếm (Mã / Tên):");
        lbl.setForeground(MainFrame.CLR_SUBTEXT);

        txtTimKiem = new JTextField(22);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Nhập từ khóa...");

        JButton btnTimKiem    = MainFrame.makeButton("Tìm", MainFrame.CLR_ACCENT_1);
        JButton btnHienTatCa  = MainFrame.makeButton("↺  Làm Mới", MainFrame.CLR_SURFACE);

        p.add(lbl);
        p.add(txtTimKiem);
        p.add(btnTimKiem);
        p.add(btnHienTatCa);

        btnTimKiem.addActionListener(e -> xuLyTimKiem());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            danhSachKhachHang = KhachHang.docTuSQL();
            capNhatBang();
            xoaRongForm();
        });
        return p;
    }

    private JPanel buildInputForm() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0x3A3A5E)),
                        "  Thông tin Khách Hàng  "),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel grid = new JPanel(new GridLayout(2, 4, 12, 10));
        grid.setOpaque(false);

        txtHoTen      = styledField("Nguyễn Văn A");
        txtSdt        = styledField("0901234567");
        txtDiaChi     = styledField("123 Đường ABC, TP.HCM");
        txtDiemTichLuy = styledField("0");

        grid.add(label("Họ tên:"));
        grid.add(txtHoTen);
        grid.add(label("Số điện thoại:"));
        grid.add(txtSdt);
        grid.add(label("Địa chỉ:"));
        grid.add(txtDiaChi);
        grid.add(label("Điểm tích lũy:"));
        grid.add(txtDiemTichLuy);

        outer.add(grid, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildButtonBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        p.setOpaque(false);

        JButton btnThem  = MainFrame.makeButton("＋  Thêm",    MainFrame.CLR_ACCENT_2);
        JButton btnSua   = MainFrame.makeButton("✎  Sửa",     MainFrame.CLR_ACCENT_1);
        JButton btnXoa   = MainFrame.makeButton("✕  Xóa",     MainFrame.CLR_DANGER);
        JButton btnClear = MainFrame.makeButton("⟳  Làm Mới", MainFrame.CLR_WARNING);

        styleWideButton(btnThem);
        styleWideButton(btnSua);
        styleWideButton(btnXoa);
        styleWideButton(btnClear);

        p.add(btnThem);
        p.add(btnSua);
        p.add(btnXoa);
        p.add(btnClear);

        btnThem.addActionListener(this::xuLyThemKhachHang);
        btnSua.addActionListener(this::xuLySuaKhachHang);
        btnXoa.addActionListener(this::xuLyXoaKhachHang);
        btnClear.addActionListener(e -> xoaRongForm());

        return p;
    }

    private JPanel buildTableSection() {
        String[] cols = {"Mã KH", "Họ Tên", "SĐT", "Địa Chỉ", "Điểm Tích Lũy"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableKhachHang = new JTable(tableModel);
        tableKhachHang.setRowHeight(30);
        tableKhachHang.setShowGrid(false);
        tableKhachHang.setIntercellSpacing(new Dimension(0, 0));
        tableKhachHang.setSelectionBackground(new Color(MainFrame.CLR_ACCENT_1.getRed(),
                MainFrame.CLR_ACCENT_1.getGreen(), MainFrame.CLR_ACCENT_1.getBlue(), 80));
        tableKhachHang.setSelectionForeground(MainFrame.CLR_TEXT);
        tableKhachHang.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableKhachHang.getTableHeader().setBackground(new Color(0x252538));
        tableKhachHang.getTableHeader().setForeground(MainFrame.CLR_TEXT);
        tableKhachHang.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Căn giữa cột Điểm tích lũy
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tableKhachHang.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        tableKhachHang.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tableKhachHang.getSelectedRow();
                if (row < 0) return;
                maKhachHangDaChon = tableModel.getValueAt(row, 0).toString();
                for (KhachHang kh : danhSachKhachHang) {
                    if (kh.getMaDinhDanh().equals(maKhachHangDaChon)) {
                        txtHoTen.setText(kh.getHoTen() != null ? kh.getHoTen() : "");
                        txtSdt.setText(kh.getSoDienThoai() != null ? kh.getSoDienThoai() : "");
                        txtDiaChi.setText(kh.getDiaChi() != null ? kh.getDiaChi() : "");
                        txtDiemTichLuy.setText(String.valueOf(kh.getDiemTichLuy()));
                        break;
                    }
                }
            }
        });

        JScrollPane sp = new JScrollPane(tableKhachHang);
        sp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0x3A3A5E)),
                        "  Danh sách Khách Hàng  "),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        sp.setBackground(MainFrame.CLR_BG);
        sp.getViewport().setBackground(MainFrame.CLR_SURFACE);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Logic CRUD ────────────────────────────────────────────────────────────
    private void xuLyTimKiem() {
        String kw = txtTimKiem.getText().trim();
        danhSachKhachHang = kw.isEmpty() ? KhachHang.docTuSQL() : KhachHang.timKiemSQL(kw);
        capNhatBang();
    }

    private void xuLyThemKhachHang(ActionEvent e) {
        try {
            int diem = 0;
            String diemStr = txtDiemTichLuy.getText().trim();
            if (!diemStr.isEmpty()) diem = Integer.parseInt(diemStr);

            KhachHang kh = new KhachHang();
            kh.setHoTen(txtHoTen.getText());
            kh.setSoDienThoai(txtSdt.getText());
            kh.setDiaChi(txtDiaChi.getText());
            if (diem > 0) kh.setDiemTichLuy(diem);
            kh.luuVaoSQL();

            refresh();
            showInfo("Thêm khách hàng thành công!");
        } catch (NumberFormatException ex) {
            showError("Điểm tích lũy phải là số nguyên.");
        } catch (Exception ex) {
            showError("Lỗi: " + ex.getMessage());
        }
    }

    private void xuLySuaKhachHang(ActionEvent e) {
        if (maKhachHangDaChon == null) { showWarn("Vui lòng chọn khách hàng cần sửa!"); return; }
        try {
            KhachHang kh = findSelected();
            if (kh == null) return;
            kh.setHoTen(txtHoTen.getText());
            kh.setSoDienThoai(txtSdt.getText());
            kh.setDiaChi(txtDiaChi.getText());
            kh.setDiemTichLuy(Integer.parseInt(txtDiemTichLuy.getText().trim()));
            kh.capNhatSQL();
            refresh();
            showInfo("Cập nhật khách hàng thành công!");
        } catch (NumberFormatException ex) {
            showError("Điểm tích lũy phải là số nguyên.");
        } catch (Exception ex) {
            showError("Lỗi: " + ex.getMessage());
        }
    }

    private void xuLyXoaKhachHang(ActionEvent e) {
        if (maKhachHangDaChon == null) { showWarn("Vui lòng chọn khách hàng cần xóa!"); return; }
        int opt = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa khách hàng " + maKhachHangDaChon + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            KhachHang.xoaKhoiSQL(maKhachHangDaChon);
            refresh();
            showInfo("Đã xóa khách hàng thành công!");
        }
    }

    private KhachHang findSelected() {
        for (KhachHang kh : danhSachKhachHang)
            if (kh.getMaDinhDanh().equals(maKhachHangDaChon)) return kh;
        return null;
    }

    private void refresh() {
        danhSachKhachHang = KhachHang.docTuSQL();
        capNhatBang();
        xoaRongForm();
    }

    private void xoaRongForm() {
        maKhachHangDaChon = null;
        tableKhachHang.clearSelection();
        txtHoTen.setText(""); txtSdt.setText("");
        txtDiaChi.setText(""); txtDiemTichLuy.setText("0");
        txtHoTen.requestFocus();
    }

    private void capNhatBang() {
        tableModel.setRowCount(0);
        for (KhachHang kh : danhSachKhachHang)
            tableModel.addRow(new Object[]{
                kh.getMaDinhDanh(), kh.getHoTen(),
                kh.getSoDienThoai(), kh.getDiaChi(), kh.getDiemTichLuy()
            });
    }

    // ── Tiện ích UI ───────────────────────────────────────────────────────────
    private JTextField styledField(String placeholder) {
        JTextField f = new JTextField();
        f.putClientProperty("JTextField.placeholderText", placeholder);
        return f;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MainFrame.CLR_SUBTEXT);
        return l;
    }

    private void styleWideButton(JButton btn) {
        btn.setPreferredSize(new Dimension(130, 36));
    }

    private void showInfo(String msg)  { JOptionPane.showMessageDialog(this, msg, "Thông báo",  JOptionPane.INFORMATION_MESSAGE); }
    private void showWarn(String msg)  { JOptionPane.showMessageDialog(this, msg, "Cảnh báo",   JOptionPane.WARNING_MESSAGE); }
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Lỗi",        JOptionPane.ERROR_MESSAGE); }
}
