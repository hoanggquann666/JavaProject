package GUI;

import Human.NhanVien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class NhanVienPanel extends JPanel {

    private JTextField txtHoTen, txtSdt, txtDiaChi, txtNgaySinh, txtEmail, txtCccd;
    private JTextField txtChucVu, txtLuong, txtGioVaoLam, txtGioKetThuc;
    private JTextField txtTimKiem;

    private JTable tableNhanVien;
    private DefaultTableModel tableModel;
    private List<NhanVien> danhSachNhanVien;
    private String maNhanVienDaChon = null;

    public NhanVienPanel() {
        danhSachNhanVien = NhanVien.docTuSQL();
        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.CLR_BG);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        add(buildTopSection(),   BorderLayout.NORTH);
        add(buildTableSection(), BorderLayout.CENTER);

        capNhatBang();
    }

    // ── Phần trên ─────────────────────────────────────────────────────────────
    private JPanel buildTopSection() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(buildSearchBar(),  BorderLayout.NORTH);
        p.add(buildInputForm(),  BorderLayout.CENTER);
        p.add(buildButtonBar(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildSearchBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        p.setOpaque(false);

        JLabel lbl = new JLabel("🔍  Tìm kiếm (Mã / Tên):");
        lbl.setForeground(MainFrame.CLR_SUBTEXT);

        txtTimKiem = new JTextField(22);
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Nhập từ khóa...");

        JButton btnTimKiem   = MainFrame.makeButton("Tìm",         MainFrame.CLR_ACCENT_1);
        JButton btnHienTatCa = MainFrame.makeButton("↺  Làm Mới", MainFrame.CLR_SURFACE);

        p.add(lbl); p.add(txtTimKiem); p.add(btnTimKiem); p.add(btnHienTatCa);

        btnTimKiem.addActionListener(e -> xuLyTimKiem());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            danhSachNhanVien = NhanVien.docTuSQL();
            capNhatBang(); xoaRongForm();
        });
        return p;
    }

    private JPanel buildInputForm() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0x3A3A5E)),
                        "  Thông tin Nhân Viên  "),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel grid = new JPanel(new GridLayout(5, 4, 12, 10));
        grid.setOpaque(false);

        txtHoTen      = field("Nguyễn Văn B");
        txtSdt        = field("0901234567");
        txtDiaChi     = field("456 Đường XYZ");
        txtChucVu     = field("Nhân viên bán hàng");
        txtNgaySinh   = field("dd/MM/yyyy");
        txtLuong      = field("5000000");
        txtEmail      = field("nhanvien@email.com");
        txtGioVaoLam  = field("08:00");
        txtCccd       = field("012345678901");
        txtGioKetThuc = field("17:00");

        // Row 1
        grid.add(lbl("Họ tên:"));        grid.add(txtHoTen);
        grid.add(lbl("SĐT:"));           grid.add(txtSdt);
        // Row 2
        grid.add(lbl("Địa chỉ:"));       grid.add(txtDiaChi);
        grid.add(lbl("Chức vụ:"));       grid.add(txtChucVu);
        // Row 3
        grid.add(lbl("Ngày sinh:"));     grid.add(txtNgaySinh);
        grid.add(lbl("Lương (VNĐ):"));   grid.add(txtLuong);
        // Row 4
        grid.add(lbl("Email:"));         grid.add(txtEmail);
        grid.add(lbl("Giờ vào làm:"));   grid.add(txtGioVaoLam);
        // Row 5
        grid.add(lbl("CCCD:"));          grid.add(txtCccd);
        grid.add(lbl("Giờ kết thúc:"));  grid.add(txtGioKetThuc);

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

        for (JButton b : new JButton[]{btnThem, btnSua, btnXoa, btnClear})
            b.setPreferredSize(new Dimension(130, 36));

        p.add(btnThem); p.add(btnSua); p.add(btnXoa); p.add(btnClear);

        btnThem.addActionListener(this::xuLyThemNhanVien);
        btnSua.addActionListener(this::xuLySuaNhanVien);
        btnXoa.addActionListener(this::xuLyXoaNhanVien);
        btnClear.addActionListener(e -> xoaRongForm());

        return p;
    }

    private JPanel buildTableSection() {
        String[] cols = {"Mã NV", "Họ Tên", "SĐT", "Ngày Sinh", "CCCD",
                         "Chức Vụ", "Lương", "Vào Làm", "Kết Thúc"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableNhanVien = new JTable(tableModel);
        tableNhanVien.setRowHeight(30);
        tableNhanVien.setShowGrid(false);
        tableNhanVien.setIntercellSpacing(new Dimension(0, 0));
        tableNhanVien.setSelectionBackground(
                new Color(MainFrame.CLR_ACCENT_1.getRed(),
                          MainFrame.CLR_ACCENT_1.getGreen(),
                          MainFrame.CLR_ACCENT_1.getBlue(), 80));
        tableNhanVien.setSelectionForeground(MainFrame.CLR_TEXT);
        tableNhanVien.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableNhanVien.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableNhanVien.getTableHeader().setBackground(new Color(0x252538));
        tableNhanVien.getTableHeader().setForeground(MainFrame.CLR_TEXT);

        tableNhanVien.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tableNhanVien.getSelectedRow();
                if (row < 0) return;
                maNhanVienDaChon = tableModel.getValueAt(row, 0).toString();
                for (NhanVien nv : danhSachNhanVien) {
                    if (nv.getMaDinhDanh().equals(maNhanVienDaChon)) {
                        java.time.format.DateTimeFormatter dtf =
                                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        txtHoTen.setText(nv.getHoTen() != null ? nv.getHoTen() : "");
                        txtSdt.setText(nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "");
                        txtDiaChi.setText(nv.getDiaChi() != null ? nv.getDiaChi() : "");
                        txtNgaySinh.setText(nv.getNgaySinh() != null ? dtf.format(nv.getNgaySinh()) : "");
                        txtEmail.setText(nv.getEmail() != null ? nv.getEmail() : "");
                        txtCccd.setText(nv.getCccd() != null ? nv.getCccd() : "");
                        txtChucVu.setText(nv.getChucVu() != null ? nv.getChucVu() : "");
                        txtLuong.setText(String.format("%.0f", nv.getLuong()));
                        txtGioVaoLam.setText(nv.getGioVaoLam() != null ? nv.getGioVaoLam().toString() : "");
                        txtGioKetThuc.setText(nv.getGioKetThuc() != null ? nv.getGioKetThuc().toString() : "");
                        break;
                    }
                }
            }
        });

        JScrollPane sp = new JScrollPane(tableNhanVien);
        sp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(0x3A3A5E)),
                        "  Danh sách Nhân Viên  "),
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
        danhSachNhanVien = kw.isEmpty() ? NhanVien.docTuSQL() : NhanVien.timKiemSQL(kw);
        capNhatBang();
    }

    private void xuLyThemNhanVien(ActionEvent e) {
        try {
            NhanVien nv = buildFromForm(new NhanVien());
            nv.luuVaoSQL();
            refresh();
            showInfo("Thêm nhân viên thành công!");
        } catch (IllegalArgumentException ex) { showError(ex.getMessage());
        } catch (Exception ex)               { showError("Lỗi: " + ex.getMessage()); ex.printStackTrace(); }
    }

    private void xuLySuaNhanVien(ActionEvent e) {
        if (maNhanVienDaChon == null) { showWarn("Vui lòng chọn nhân viên cần sửa!"); return; }
        try {
            NhanVien nv = findSelected();
            if (nv == null) return;
            buildFromForm(nv);
            nv.capNhatSQL();
            refresh();
            showInfo("Cập nhật nhân viên thành công!");
        } catch (IllegalArgumentException ex) { showError(ex.getMessage());
        } catch (Exception ex)               { showError("Lỗi: " + ex.getMessage()); }
    }

    private void xuLyXoaNhanVien(ActionEvent e) {
        if (maNhanVienDaChon == null) { showWarn("Vui lòng chọn nhân viên cần xóa!"); return; }
        int opt = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa nhân viên " + maNhanVienDaChon + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            NhanVien.xoaKhoiSQL(maNhanVienDaChon);
            refresh();
            showInfo("Đã xóa nhân viên thành công!");
        }
    }

    private NhanVien buildFromForm(NhanVien nv) {
        nv.setHoTen(txtHoTen.getText());
        nv.setSoDienThoai(txtSdt.getText());
        nv.setDiaChi(txtDiaChi.getText());
        nv.setNgaySinh(txtNgaySinh.getText());
        nv.setEmail(txtEmail.getText());
        nv.setCccd(txtCccd.getText());
        nv.setChucVu(txtChucVu.getText());
        String ls = txtLuong.getText().trim();
        if (ls.isEmpty()) throw new IllegalArgumentException("Lương không được để trống.");
        try { nv.setLuong(Double.parseDouble(ls)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Lương phải là số."); }
        nv.setGioVaoLam(txtGioVaoLam.getText());
        nv.setGioKetThuc(txtGioKetThuc.getText());
        return nv;
    }

    private NhanVien findSelected() {
        for (NhanVien nv : danhSachNhanVien)
            if (nv.getMaDinhDanh().equals(maNhanVienDaChon)) return nv;
        return null;
    }

    private void refresh() {
        danhSachNhanVien = NhanVien.docTuSQL();
        capNhatBang(); xoaRongForm();
    }

    private void xoaRongForm() {
        maNhanVienDaChon = null;
        tableNhanVien.clearSelection();
        txtHoTen.setText(""); txtSdt.setText(""); txtDiaChi.setText("");
        txtNgaySinh.setText(""); txtEmail.setText(""); txtCccd.setText("");
        txtChucVu.setText(""); txtLuong.setText("");
        txtGioVaoLam.setText(""); txtGioKetThuc.setText("");
        txtHoTen.requestFocus();
    }

    private void capNhatBang() {
        tableModel.setRowCount(0);
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (NhanVien nv : danhSachNhanVien)
            tableModel.addRow(new Object[]{
                nv.getMaDinhDanh(), nv.getHoTen(), nv.getSoDienThoai(),
                nv.getNgaySinh() != null ? dtf.format(nv.getNgaySinh()) : "",
                nv.getCccd(), nv.getChucVu(), nv.getLuong(),
                nv.getGioVaoLam() != null ? nv.getGioVaoLam().toString() : "",
                nv.getGioKetThuc() != null ? nv.getGioKetThuc().toString() : ""
            });
    }

    // ── Tiện ích ──────────────────────────────────────────────────────────────
    private JTextField field(String placeholder) {
        JTextField f = new JTextField();
        f.putClientProperty("JTextField.placeholderText", placeholder);
        return f;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MainFrame.CLR_SUBTEXT);
        return l;
    }

    private void showInfo(String msg)  { JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.INFORMATION_MESSAGE); }
    private void showWarn(String msg)  { JOptionPane.showMessageDialog(this, msg, "Cảnh báo",  JOptionPane.WARNING_MESSAGE); }
    private void showError(String msg) { JOptionPane.showMessageDialog(this, msg, "Lỗi",       JOptionPane.ERROR_MESSAGE); }
}
