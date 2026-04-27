package GUI;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // ── Bảng màu chủ đạo ──────────────────────────────────────────────────────
    static final Color CLR_BG         = new Color(0x1E1E2E);
    static final Color CLR_SURFACE    = new Color(0x2A2A3E);
    static final Color CLR_ACCENT_1   = new Color(0x7C5CBF); // tím nhạt
    static final Color CLR_ACCENT_2   = new Color(0x4CAF7D); // xanh lá
    static final Color CLR_DANGER     = new Color(0xE05C6A);
    static final Color CLR_WARNING    = new Color(0xF0A500);
    static final Color CLR_TEXT       = new Color(0xEAE8FF);
    static final Color CLR_SUBTEXT    = new Color(0x9090B0);

    public MainFrame() {
        // ── Áp dụng FlatLaf Dark ──────────────────────────────────────────────
        try {
            FlatDarkLaf.setup();
            UIManager.put("Button.arc",                20);
            UIManager.put("Component.arc",             12);
            UIManager.put("TextComponent.arc",         10);
            UIManager.put("ScrollBar.thumbArc",        999);
            UIManager.put("ScrollBar.width",           8);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("Table.rowHeight",           30);
            UIManager.put("TableHeader.height",        34);
            UIManager.put("TitledBorder.titleFont",    new Font("Segoe UI", Font.BOLD, 12));
            UIManager.put("defaultFont",               new Font("Segoe UI", Font.PLAIN, 13));
            UIManager.put("Button.default.boldText",   true);
            // Màu nền toàn bộ component
            UIManager.put("Panel.background",          CLR_BG);
            UIManager.put("TextField.background",      CLR_SURFACE);
            UIManager.put("TextField.foreground",      CLR_TEXT);
            UIManager.put("Table.background",          CLR_SURFACE);
            UIManager.put("Table.foreground",          CLR_TEXT);
            UIManager.put("Table.gridColor",           new Color(0x3A3A5E));
            UIManager.put("TableHeader.background",    new Color(0x252538));
            UIManager.put("TableHeader.foreground",    CLR_TEXT);
            UIManager.put("ScrollPane.background",     CLR_BG);
            UIManager.put("TitledBorder.titleColor",   CLR_ACCENT_1);
            UIManager.put("Label.foreground",          CLR_TEXT);
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("✦  Quản Lý Cửa Hàng");
        setSize(1200, 760);
        setMinimumSize(new Dimension(900, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(CLR_BG);

        // ── Menu chính ────────────────────────────────────────────────────────
        mainPanel.add(buildMenuPanel(),                            "Menu");
        mainPanel.add(createPanelWithBackBtn(new NhanVienPanel()), "NhanVien");
        mainPanel.add(createPanelWithBackBtn(new KhachHangPanel()),"KhachHang");

        add(mainPanel);
    }

    // ── Xây dựng màn hình Menu ───────────────────────────────────────────────
    private JPanel buildMenuPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CLR_BG);

        // ── Header ──
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CLR_SURFACE);
        header.setBorder(BorderFactory.createEmptyBorder(28, 40, 28, 40));

        JLabel logo = new JLabel("✦ STORE MANAGER");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(CLR_TEXT);

        JLabel sub = new JLabel("Hệ thống quản lý cửa hàng tích hợp");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(CLR_SUBTEXT);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(logo);
        headerText.add(Box.createVerticalStrut(4));
        headerText.add(sub);

        header.add(headerText, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // ── Card chọn chức năng ──
        JPanel cardArea = new JPanel(new GridBagLayout());
        cardArea.setBackground(CLR_BG);

        JPanel cards = new JPanel(new GridLayout(1, 2, 30, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(760, 240));

        cards.add(buildMenuCard(
                "👤  Nhân Viên",
                "Thêm, sửa, xóa và tìm kiếm\nthông tin nhân viên",
                CLR_ACCENT_1, "NhanVien"));
        cards.add(buildMenuCard(
                "🛒  Khách Hàng",
                "Quản lý hồ sơ khách hàng\nvà điểm tích lũy",
                CLR_ACCENT_2, "KhachHang"));

        cardArea.add(cards);
        root.add(cardArea, BorderLayout.CENTER);

        // ── Footer ──
        JLabel footer = new JLabel("© 2025 Store Manager — All rights reserved", SwingConstants.CENTER);
        footer.setForeground(CLR_SUBTEXT);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        root.add(footer, BorderLayout.SOUTH);

        return root;
    }

    private JPanel buildMenuCard(String title, String desc, Color accent, String target) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(CLR_SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80), 1),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(accent);

        String[] lines = desc.split("\n");
        JPanel descPanel = new JPanel();
        descPanel.setOpaque(false);
        descPanel.setLayout(new BoxLayout(descPanel, BoxLayout.Y_AXIS));
        for (String line : lines) {
            JLabel l = new JLabel(line);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            l.setForeground(CLR_SUBTEXT);
            descPanel.add(l);
        }

        JButton btn = makeButton("Mở chức năng →", accent);
        btn.addActionListener(e -> {
            FlatAnimatedLafChange.showSnapshot();
            cardLayout.show(mainPanel, target);
            FlatAnimatedLafChange.hideSnapshotWithAnimation();
        });

        card.add(lblTitle,   BorderLayout.NORTH);
        card.add(descPanel,  BorderLayout.CENTER);
        card.add(btn,        BorderLayout.SOUTH);

        // hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(0x32324A));
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBackground(CLR_SURFACE);
            }
        });
        return card;
    }

    // ── Bọc panel con với thanh top-bar ──────────────────────────────────────
    JPanel createPanelWithBackBtn(JPanel contentPanel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(CLR_BG);

        // Top-bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        topBar.setBackground(CLR_SURFACE);
        topBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3A3A5E)));

        JButton btnBack = makeButton("← Trang Chủ", CLR_DANGER);
        btnBack.addActionListener(e -> {
            FlatAnimatedLafChange.showSnapshot();
            cardLayout.show(mainPanel, "Menu");
            FlatAnimatedLafChange.hideSnapshotWithAnimation();
        });

        topBar.add(btnBack);

        wrapper.add(topBar,        BorderLayout.NORTH);
        wrapper.add(contentPanel,  BorderLayout.CENTER);
        return wrapper;
    }

    // ── Tiện ích tạo button đẹp ───────────────────────────────────────────────
    static JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }
}
