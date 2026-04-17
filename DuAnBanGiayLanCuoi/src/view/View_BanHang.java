/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import model.Model_SanPhamChiTiet;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import model.Model_HoaDon;
import model.Model_HoaDonChiTiet;
import model.Model_KhachHang;
import model.Model_SPCTBanHang;
import service.Service_HoaDon;
import service.Service_HoaDonChiTiet;
import service.Service_NhanVien;
import service.Service_KhachHang;
import service.Service_Voucher;

import service.Service_SanPhamChiTiet;

public class View_BanHang extends javax.swing.JPanel {

    View_SanPham vsp = new View_SanPham();
    private Service_HoaDonChiTiet shdct = new Service_HoaDonChiTiet();
    private Service_SanPhamChiTiet sspct = new Service_SanPhamChiTiet();
    private Service_HoaDon hdsvr = new Service_HoaDon();
    private Service_NhanVien snv = new Service_NhanVien();
    private Service_KhachHang skh = new Service_KhachHang();
    private Service_Voucher vcsvr = new Service_Voucher();
    private DefaultTableModel defaultTableModelGioHang;
    private DefaultTableModel defaultTableModelHoaDon;
    private DefaultTableModel defaultTableModelSanPhamChitiet;

    public View_BanHang() {
        initComponents();
        fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
        fillTableHoaDon(hdsvr.getAllBanHang());
        fillcbbNhanVien();
        fillcbbKhachHang();
        fillcbbVoucher();
    }

    void setCustomerData(String ma, String tenKh) {
        txtMaKhachHang.setText(ma);
        cbbTenKhachHang.setSelectedItem(tenKh);
    }

    void setCustomerNhanVien(String ma, String tenNv) {
        txtMaNhanVien.setText(ma);
        cbbTenNhanVien.setSelectedItem(tenNv);
    }

    void setCustomerTenVoucher(String tenVoucher) {
        cbbVoucher.setSelectedItem(tenVoucher);
    }

    public void fillcbbVoucher() {
        String vc1 = "Không thêm voucher";
        cbbVoucher.removeAllItems();
        cbbVoucher.addItem(vc1);
        ArrayList<String> lstvc = vcsvr.getTenVoucher();
        for (String vc : lstvc) {
            cbbVoucher.addItem(vc);
        }
    }

    public void fillcbbNhanVien() {
        cbbTenNhanVien.removeAllItems();
        ArrayList<String> lstnv = snv.getTenNhanVien();
        for (String nv : lstnv) {
            cbbTenNhanVien.addItem(nv);
        }
    }

    public void fillcbbKhachHang() {
        cbbTenKhachHang.removeAllItems();
        ArrayList<String> lstkh = skh.getTenKhachHang();
        for (String kh : lstkh) {
            cbbTenKhachHang.addItem(kh);
        }
    }

    //fill sản phẩm chi tiết ở trang bán hàng
    public void fillTableSanPhamChiTiet(ArrayList<Model_SPCTBanHang> lst) {
        defaultTableModelSanPhamChitiet = (DefaultTableModel) tblDanhSachSanPham.getModel();
        defaultTableModelSanPhamChitiet.setRowCount(0);

        for (Model_SPCTBanHang spctbh : lst) {
            defaultTableModelSanPhamChitiet.addRow(spctbh.toDataRow());
        }
    }

    private void fillTableGioHang(ArrayList<Model_HoaDonChiTiet> lst) {
        defaultTableModelGioHang = (DefaultTableModel) tblGioHang_HDCT.getModel();
        defaultTableModelGioHang.setRowCount(0);

        for (Model_HoaDonChiTiet hdct : lst) {
            Object[] rowData = {
                hdct.getMa(),
                hdct.getTen(),
                formatTien(hdct.getGia()),
                hdct.getSoLuong()
            };
            defaultTableModelGioHang.addRow(rowData);
        }
    }

    //fill lên hóa đơn chờ bán hàng
    public void fillTableHoaDon(ArrayList<Model_HoaDon> lsthdc) {
        defaultTableModelHoaDon = (DefaultTableModel) tblHoaDonCho.getModel();
        defaultTableModelHoaDon.setRowCount(0); // Xóa dữ liệu cũ trên bảng

        for (Model_HoaDon model_HoaDon : lsthdc) {
            // Xử lý giá trị null cho SĐT và Tổng tiền
            String sdtKhach = (model_HoaDon.getSdtKhachHang() == null || model_HoaDon.getSdtKhachHang().isEmpty())
                    ? "0"
                    : model_HoaDon.getSdtKhachHang();

            // Thêm dòng vào bảng
            defaultTableModelHoaDon.addRow(new Object[]{
                model_HoaDon.getMa(),
                model_HoaDon.getNgayTao(),
                model_HoaDon.getNhanVien(),
                model_HoaDon.getKhachHang(),
                sdtKhach,
                formatTien(model_HoaDon.getTongTien()),
                model_HoaDon.getTrangThai() ? "Đã Thanh Toán" : "Chưa Thanh Toán"
            });
        }
//        startCountdownTimer();
    }

    public double tongTien() {
        double tongTien = 0;
        for (int i = 0; i < tblGioHang_HDCT.getRowCount(); i++) {
            String giaString = tblGioHang_HDCT.getValueAt(i, 2).toString().replaceAll("\\.", "");
            double gia = Double.parseDouble(giaString);
            double soLuong = Double.parseDouble(tblGioHang_HDCT.getValueAt(i, 3).toString());
            tongTien += (gia * soLuong);
        }
        return tongTien;
    }

    public double soTienGiamAfterAddVoucher(double tongTien, double phanTramGiam) {
        double soTienSauGiam = tongTien - (tongTien * (phanTramGiam / 100));
        return soTienSauGiam;
    }

    //giá trị tiền trừ (số tiền cụ thể)
    public double soTienTru(double tongTien, double phanTramGiamGia) {
        double soTienSauGiam = soTienGiamAfterAddVoucher(tongTien, phanTramGiamGia);
        double soTienTru = tongTien - soTienSauGiam;
        return soTienTru;
    }

    // Hàm định dạng số tiền với dấu phẩy
    public String formatTien(double soTien) {
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        decimalFormat.setParseBigDecimal(true); // Hỗ trợ số lớn
        return decimalFormat.format(soTien);
    }

    //chuyển đổi từ định dạng về số tiền gốc
    public double parseTien(String soTien) throws ParseException {
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        decimalFormat.setParseBigDecimal(true); // Hỗ trợ số lớn
        return decimalFormat.parse(soTien).doubleValue();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel3 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblDanhSachSanPham = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblHoaDonCho = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtMaKhachHang = new javax.swing.JTextField();
        cbbTenKhachHang = new javax.swing.JComboBox<>();
        btnChonKhachHang = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        lblMaHoaDon = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        btnTaoHoaDon = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        txtThanhTien = new javax.swing.JTextField();
        btnLamMoiBanHang = new javax.swing.JButton();
        btnThanhToan = new javax.swing.JButton();
        btnAddVocher = new javax.swing.JButton();
        txtTongTien = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        cbbTenNhanVien = new javax.swing.JComboBox<>();
        cbbVoucher = new javax.swing.JComboBox<>();
        btnHuyDonHang = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txtThemMoiKhach = new javax.swing.JTextField();
        btnThemKhachMoi = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        cbbGioiTinhNhanh = new javax.swing.JComboBox<>();
        btnLamMoiThemKhach = new javax.swing.JButton();
        jLabel21 = new javax.swing.JLabel();
        jdateNgaySinhNhanh = new com.toedter.calendar.JDateChooser();
        txtThemMoiSDT = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        txtTienTru = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        btnChonNhanVien = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        txtMaNhanVien = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        tblGioHang_HDCT = new javax.swing.JTable();
        btnXoa = new javax.swing.JButton();
        btnThemSanPhamToHoaDon = new javax.swing.JButton();
        btnUpdateHoaDonChiTiet = new javax.swing.JButton();
        btnXoaAll = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(1150, 800));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Hoá đơn chờ");

        tblDanhSachSanPham.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã SPCT", "Mã SP", "Tên sản phẩm", "Số lượng tồn", "Đơn giá", "Màu", "Size", "Chất liệu", "Đế giày", "Giảm giá(%)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDanhSachSanPham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDanhSachSanPhamMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tblDanhSachSanPham);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        tblHoaDonCho.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã hoá đơn", "Ngày tạo", "Nhân viên", "Khách hàng", "SĐT Khách", "Tổng Tiền", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHoaDonCho.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHoaDonChoMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblHoaDonCho);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Danh sách sản phẩm");

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Mã khách hàng:");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel10.setText("Tên khách hàng:");

        txtMaKhachHang.setEnabled(false);

        cbbTenKhachHang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nguyen Van A" }));
        cbbTenKhachHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbbTenKhachHangActionPerformed(evt);
            }
        });

        btnChonKhachHang.setBackground(new java.awt.Color(102, 204, 255));
        btnChonKhachHang.setFont(btnChonKhachHang.getFont());
        btnChonKhachHang.setForeground(new java.awt.Color(255, 255, 255));
        btnChonKhachHang.setText("Chọn");
        btnChonKhachHang.setMaximumSize(new java.awt.Dimension(90, 23));
        btnChonKhachHang.setMinimumSize(new java.awt.Dimension(90, 23));
        btnChonKhachHang.setPreferredSize(new java.awt.Dimension(90, 23));
        btnChonKhachHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChonKhachHangActionPerformed(evt);
            }
        });
        btnChonKhachHang.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                btnChonKhachHangKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(jLabel9))
                .addGap(26, 26, 26)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cbbTenKhachHang, 0, 133, Short.MAX_VALUE)
                    .addComponent(txtMaKhachHang))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnChonKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtMaKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(cbbTenKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChonKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setText("Mã hoá đơn:");

        lblMaHoaDon.setBackground(new java.awt.Color(255, 255, 255));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel15.setText("Voucher:");

        btnTaoHoaDon.setBackground(new java.awt.Color(102, 204, 255));
        btnTaoHoaDon.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        btnTaoHoaDon.setForeground(new java.awt.Color(255, 255, 255));
        btnTaoHoaDon.setText("Tạo Hóa Đơn");
        btnTaoHoaDon.setPreferredSize(new java.awt.Dimension(85, 23));
        btnTaoHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaoHoaDonActionPerformed(evt);
            }
        });

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setText("Tổng tiền:");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel17.setText("Tiền phải trả:");

        jLabel22.setText("VNĐ");

        jLabel23.setText("VNĐ");

        txtThanhTien.setText("0.0");
        txtThanhTien.setEnabled(false);
        txtThanhTien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtThanhTienActionPerformed(evt);
            }
        });

        btnLamMoiBanHang.setBackground(new java.awt.Color(102, 204, 255));
        btnLamMoiBanHang.setForeground(new java.awt.Color(255, 255, 255));
        btnLamMoiBanHang.setText("Làm mới");
        btnLamMoiBanHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiBanHangActionPerformed(evt);
            }
        });

        btnThanhToan.setBackground(new java.awt.Color(102, 204, 255));
        btnThanhToan.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnThanhToan.setForeground(new java.awt.Color(255, 255, 255));
        btnThanhToan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/image/Piggy bank.png"))); // NOI18N
        btnThanhToan.setText("Thanh toán");
        btnThanhToan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThanhToanActionPerformed(evt);
            }
        });

        btnAddVocher.setBackground(new java.awt.Color(102, 204, 255));
        btnAddVocher.setFont(btnAddVocher.getFont());
        btnAddVocher.setForeground(new java.awt.Color(255, 255, 255));
        btnAddVocher.setText("Áp dụng");
        btnAddVocher.setMaximumSize(new java.awt.Dimension(90, 23));
        btnAddVocher.setMinimumSize(new java.awt.Dimension(90, 23));
        btnAddVocher.setPreferredSize(new java.awt.Dimension(90, 23));
        btnAddVocher.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddVocherActionPerformed(evt);
            }
        });

        txtTongTien.setText("0.0");
        txtTongTien.setEnabled(false);
        txtTongTien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTongTienActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("Nhân viên:");

        cbbTenNhanVien.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nguyen Van F" }));
        cbbTenNhanVien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbbTenNhanVienActionPerformed(evt);
            }
        });

        cbbVoucher.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnHuyDonHang.setBackground(new java.awt.Color(102, 204, 255));
        btnHuyDonHang.setForeground(new java.awt.Color(255, 255, 255));
        btnHuyDonHang.setText("Huỷ");
        btnHuyDonHang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHuyDonHangActionPerformed(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel14.setText("Thêm nhanh khách hàng mới:");

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel18.setText("Tên khách:");

        txtThemMoiKhach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtThemMoiKhachActionPerformed(evt);
            }
        });

        btnThemKhachMoi.setBackground(new java.awt.Color(102, 204, 255));
        btnThemKhachMoi.setForeground(new java.awt.Color(255, 255, 255));
        btnThemKhachMoi.setText("Thêm");
        btnThemKhachMoi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemKhachMoiActionPerformed(evt);
            }
        });

        jLabel20.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel20.setText("Giới tính:");

        cbbGioiTinhNhanh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ" }));

        btnLamMoiThemKhach.setBackground(new java.awt.Color(102, 204, 255));
        btnLamMoiThemKhach.setForeground(new java.awt.Color(255, 255, 255));
        btnLamMoiThemKhach.setText("Làm mới");
        btnLamMoiThemKhach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiThemKhachActionPerformed(evt);
            }
        });

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel21.setText("Ngày sinh:");

        jdateNgaySinhNhanh.setDateFormatString("yyyy-MM-dd");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel19.setText("Số điện thoại:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel14))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel20)
                            .addComponent(jLabel21)
                            .addComponent(jLabel18))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtThemMoiKhach)
                            .addComponent(cbbGioiTinhNhanh, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jdateNgaySinhNhanh, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addGap(12, 12, 12)
                        .addComponent(txtThemMoiSDT)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnLamMoiThemKhach, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE)
                    .addComponent(btnThemKhachMoi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtThemMoiKhach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoiThemKhach)
                    .addComponent(jLabel18))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jdateNgaySinhNhanh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbbGioiTinhNhanh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel20))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThemKhachMoi)
                    .addComponent(txtThemMoiSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel19))
                .addContainerGap(25, Short.MAX_VALUE))
        );

        txtTienTru.setText("0.0");
        txtTienTru.setEnabled(false);
        txtTienTru.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTienTruActionPerformed(evt);
            }
        });

        jLabel24.setText("VNĐ");

        jLabel25.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel25.setText("Số tiền giảm:");

        btnChonNhanVien.setBackground(new java.awt.Color(102, 204, 255));
        btnChonNhanVien.setFont(btnChonNhanVien.getFont());
        btnChonNhanVien.setForeground(new java.awt.Color(255, 255, 255));
        btnChonNhanVien.setText("Chọn");
        btnChonNhanVien.setMaximumSize(new java.awt.Dimension(90, 23));
        btnChonNhanVien.setMinimumSize(new java.awt.Dimension(90, 23));
        btnChonNhanVien.setPreferredSize(new java.awt.Dimension(90, 23));
        btnChonNhanVien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChonNhanVienActionPerformed(evt);
            }
        });

        jLabel26.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel26.setText("Mã nhân viên:");

        txtMaNhanVien.setEnabled(false);

        jLabel27.setBackground(new java.awt.Color(102, 204, 255));
        jLabel27.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(102, 204, 255));
        jLabel27.setText("<html><u>Danh Sách voucher</u></html> ");
        jLabel27.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel27MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel17)
                                    .addComponent(jLabel25)
                                    .addComponent(jLabel13)
                                    .addComponent(jLabel26)
                                    .addComponent(jLabel1))
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel6Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(txtThanhTien))
                                    .addGroup(jPanel6Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cbbTenNhanVien, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addGroup(jPanel6Layout.createSequentialGroup()
                                                .addGap(78, 78, 78)
                                                .addComponent(btnHuyDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(0, 4, Short.MAX_VALUE))
                                            .addComponent(txtTienTru)))
                                    .addGroup(jPanel6Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(txtMaNhanVien))))
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel16)
                                    .addComponent(jLabel15))
                                .addGap(39, 39, 39)
                                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTongTien)
                                    .addComponent(cbbVoucher, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(jPanel6Layout.createSequentialGroup()
                                        .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE)))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAddVocher, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnChonNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(64, 64, 64)
                        .addComponent(btnLamMoiBanHang, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblMaHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(8, 8, 8))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel13)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(lblMaHoaDon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(9, 9, 9)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txtMaNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cbbTenNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChonNhanVien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel27, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addGap(10, 10, 10))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbbVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAddVocher, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(jLabel22)
                    .addComponent(txtTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel24)
                            .addComponent(jLabel25)))
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTienTru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel17)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtThanhTien)))
                .addGap(10, 10, 10)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLamMoiBanHang, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHuyDonHang, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTaoHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        tblGioHang_HDCT.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã sản phẩm chi tiết", "Tên sản phẩm", "Đơn giá", "Số lượng"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblGioHang_HDCT.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblGioHang_HDCTMouseClicked(evt);
            }
        });
        jScrollPane6.setViewportView(tblGioHang_HDCT);

        btnXoa.setBackground(new java.awt.Color(102, 204, 255));
        btnXoa.setForeground(new java.awt.Color(255, 255, 255));
        btnXoa.setText("Xoá sản phẩm");
        btnXoa.setPreferredSize(new java.awt.Dimension(120, 30));
        btnXoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaActionPerformed(evt);
            }
        });

        btnThemSanPhamToHoaDon.setBackground(new java.awt.Color(102, 204, 255));
        btnThemSanPhamToHoaDon.setForeground(new java.awt.Color(255, 255, 255));
        btnThemSanPhamToHoaDon.setText("Thêm sản phẩm");
        btnThemSanPhamToHoaDon.setPreferredSize(new java.awt.Dimension(120, 30));
        btnThemSanPhamToHoaDon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemSanPhamToHoaDonActionPerformed(evt);
            }
        });

        btnUpdateHoaDonChiTiet.setBackground(new java.awt.Color(102, 204, 255));
        btnUpdateHoaDonChiTiet.setForeground(new java.awt.Color(255, 255, 255));
        btnUpdateHoaDonChiTiet.setText("Sửa sản phẩm");
        btnUpdateHoaDonChiTiet.setPreferredSize(new java.awt.Dimension(120, 30));
        btnUpdateHoaDonChiTiet.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateHoaDonChiTietActionPerformed(evt);
            }
        });

        btnXoaAll.setBackground(new java.awt.Color(102, 204, 255));
        btnXoaAll.setForeground(new java.awt.Color(255, 255, 255));
        btnXoaAll.setText("Xoá tất cả");
        btnXoaAll.setPreferredSize(new java.awt.Dimension(120, 30));
        btnXoaAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaAllActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 575, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 35, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnThemSanPhamToHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateHoaDonChiTiet, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoaAll, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(btnThemSanPhamToHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                        .addComponent(btnUpdateHoaDonChiTiet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(btnXoaAll, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Giỏ hàng");

        txtTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTimKiemActionPerformed(evt);
            }
        });
        txtTimKiem.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTimKiemKeyReleased(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel8.setText("Đơn hàng");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Tìm kiếm sản phẩm:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane4)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel6)
                        .addGap(31, 31, 31)
                        .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel8))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6)
                            .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(53, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tblDanhSachSanPhamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblDanhSachSanPhamMouseClicked

    }//GEN-LAST:event_tblDanhSachSanPhamMouseClicked

    private void btnThemSanPhamToHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemSanPhamToHoaDonActionPerformed

        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int j = tblDanhSachSanPham.getSelectedRow();
        if (j == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Sản Phẩm", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
        String maSanPhamChiTiet = tblDanhSachSanPham.getValueAt(j, 0).toString();
        // Lấy giá trị từ bảng và loại bỏ dấu phân cách nghìn
        String giaStr = tblDanhSachSanPham.getValueAt(j, 4).toString().replaceAll("\\.", "");

        // Chuyển đổi chuỗi thành số
        double gia = Double.parseDouble(giaStr);

        int SoLuongHienTai = Integer.parseInt(tblDanhSachSanPham.getValueAt(j, 3).toString());

        double phanTram = Double.valueOf(tblDanhSachSanPham.getValueAt(j, 9).toString());
        double giaSauKhiGiam = soTienGiamAfterAddVoucher(gia, phanTram);
        double soTienTru = soTienTru(gia, phanTram);

        String soStr = JOptionPane.showInputDialog(this, "Nhập số lượng", "Nhập số lượng", JOptionPane.INFORMATION_MESSAGE);
        int soLuong;
        try {
            soLuong = Integer.parseInt(soStr);
            if (soLuong <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (soLuong > SoLuongHienTai) {
                JOptionPane.showMessageDialog(this, "Số lượng nhập vượt quá số lượng sản phẩm", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ. Vui lòng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean sanPhamDaCo = false;
        for (Model_HoaDonChiTiet mhdct : shdct.getHDCTFromHD(maHoaDon)) {
            if (mhdct.getMa().equals(maSanPhamChiTiet)) {
                int newSoLuong = mhdct.getSoLuong() + soLuong;
                shdct.updateSoLuong(mhdct.getMa(), maHoaDon, newSoLuong);
                shdct.upateTongTien(maSanPhamChiTiet, maHoaDon, giaSauKhiGiam);
                mhdct.setSoLuong(newSoLuong);
                mhdct.setGia(giaSauKhiGiam);
                sanPhamDaCo = true;
                break;
            }
        }

        if (!sanPhamDaCo) {
            shdct.addHoaDonChiTiet(maHoaDon, maSanPhamChiTiet, soLuong, giaSauKhiGiam);
        }
        int newSoLuongSanPhamCHiTiet = SoLuongHienTai - soLuong;
        sspct.updateSoLuongSanPhamChiTiet(maSanPhamChiTiet, newSoLuongSanPhamCHiTiet);
        fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
        fillTableGioHang(shdct.getHDCTFromHD(maHoaDon));
        txtTongTien.setText(formatTien(tongTien())); // Định dạng tổng tiền
        txtTienTru.setText(formatTien(soTienTru));   // Định dạng số tiền trừ
        txtThanhTien.setText(formatTien(tongTien())); // Định dạng tổng tiền (hoặc giá trị khác nếu cần)

        hdsvr.updateHoaDonCho(maHoaDon, tongTien());
        vsp.fillTableSanPhamCHiTiet();
        // Lưu lại hàng được chọn trước khi cập nhật bảng
        int selectedRow = tblHoaDonCho.getSelectedRow();
        fillTableHoaDon(hdsvr.getAllBanHang());
//        tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);

// Đặt lại hàng đã chọn (nếu vẫn hợp lệ)
        if (selectedRow >= 0 && selectedRow < tblHoaDonCho.getRowCount()) {
            tblHoaDonCho.setRowSelectionInterval(selectedRow, selectedRow);
        }

    }//GEN-LAST:event_btnThemSanPhamToHoaDonActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int j = tblGioHang_HDCT.getSelectedRow();
        if (j == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Sản Phẩm", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
        String maSanPhamChiTiet = tblGioHang_HDCT.getValueAt(j, 0).toString();

        String giaStr = tblGioHang_HDCT.getValueAt(j, 2).toString().trim().replaceAll("\\.", "");
//        double gia = Double.parseDouble(tblGioHang_HDCT.getValueAt(j, 2).toString());

        //số lượng hiện tại của sản phẩm đang tồn
        int SoLuongHienTai = sspct.getSoLuongSanPhamChiTiet(maSanPhamChiTiet);

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có muốn xóa sản phẩm khỏi hóa đơn không", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        //giả định sản phẩm không tồn tại trong hóa đơn
        boolean sanPhamCo = false;
        for (Model_HoaDonChiTiet mhdct : shdct.getHDCTFromHD(maHoaDon)) {
            //nếu tìm thấy sản phẩm có mã trùng với maSanPhamChiTiet, thì giá trị của sanPhamCo được gán là true (line 1079)
            if (mhdct.getMa().equals(maSanPhamChiTiet)) {
                //số lượng của spct trong hóa đơn hiện tại trước khi xóa (số lượng được bán ra nhưng chưa thanh toán)
                int soLuongCu = mhdct.getSoLuong();
                shdct.deleteHoaDonChiTiet(maHoaDon, maSanPhamChiTiet);
                int soLuongMoi = soLuongCu + SoLuongHienTai; //back lại số lượng sp khi xóa khỏi giỏ
                sspct.updateSoLuongSanPhamChiTiet(maSanPhamChiTiet, soLuongMoi);
                fillTableGioHang(shdct.getHDCTFromHD(maHoaDon));
                fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
                txtTongTien.setText(formatTien(tongTien()));
                txtThanhTien.setText(formatTien(tongTien()));
                hdsvr.updateHoaDonCho(maHoaDon, tongTien());
                // Lưu lại hàng được chọn trước khi cập nhật bảng
                int selectedRow = tblHoaDonCho.getSelectedRow();
                fillTableHoaDon(hdsvr.getAllBanHang());
//        tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);

// Đặt lại hàng đã chọn (nếu vẫn hợp lệ)
                if (selectedRow >= 0 && selectedRow < tblHoaDonCho.getRowCount()) {
                    tblHoaDonCho.setRowSelectionInterval(selectedRow, selectedRow);
                }
//                tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);
                sanPhamCo = true; // cập nhật lại giá trị của sản phẩm khi được tìm thấy 
                JOptionPane.showMessageDialog(this, "Xóa thành công");
                return;
            }
        }
        //Nếu vòng lặp kết thúc mà không tìm thấy sản phẩm
        //Nếu tìm thấy thì sanPhamCo mang giá trị true => !sanPhamCo = !true = false  => điều kiện false => không thực hiện câu lệnh
        //Nếu không tìm thấy thì sanPhamCo vẫn mang giá trị false(giá trị khởi tạo ban đầu) => !sanPhamCo = !false = true => thực hiện câu lệnh
        if (!sanPhamCo) {
            JOptionPane.showMessageDialog(this, "Sản phẩm không tồn tại", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        //if(false) là vô nghĩa và ko bao giờ chạy vào
        //if(true) luôn đúng, luôn luôn chạy vào 
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnXoaAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaAllActionPerformed
        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xoá tất cả sản phẩm khỏi giỏ hàng?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        boolean sanPhamCo = false;
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        ArrayList<Model_HoaDonChiTiet> lstHDCT = shdct.getHDCTFromHD(maHoaDon);

        //quét giỏ hàng xem có những sản phẩm nào
        for (Model_HoaDonChiTiet mhdct : lstHDCT) {
            String maSanPhamChiTiet = mhdct.getMa();

            int soLuongCu = mhdct.getSoLuong();
            int SoLuongHienTai = sspct.getSoLuongSanPhamChiTiet(maSanPhamChiTiet);
            shdct.deleteAllHoaDonChiTiet(maHoaDon);
            int soLuongMoi = soLuongCu + SoLuongHienTai;
            sspct.updateSoLuongSanPhamChiTiet(maSanPhamChiTiet, soLuongMoi);
            sanPhamCo = true;
        }

        //xóa hết những sản phẩm có trong giỏ
        if (sanPhamCo) {
            fillTableGioHang(shdct.getHDCTFromHD(maHoaDon));
            fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
            txtTongTien.setText(String.valueOf(tongTien()));
            txtThanhTien.setText(String.valueOf(tongTien()));
            hdsvr.updateHoaDonCho(maHoaDon, tongTien());
            vsp.fillTableSanPhamCHiTiet();
            // Lưu lại hàng được chọn trước khi cập nhật bảng
            int selectedRow = tblHoaDonCho.getSelectedRow();
            fillTableHoaDon(hdsvr.getAllBanHang());
//        tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);

// Đặt lại hàng đã chọn (nếu vẫn hợp lệ)
            if (selectedRow >= 0 && selectedRow < tblHoaDonCho.getRowCount()) {
                tblHoaDonCho.setRowSelectionInterval(selectedRow, selectedRow);
            }

            JOptionPane.showMessageDialog(this, "Đã xoá tất cả sản phẩm khỏi giỏ hàng.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
        if (!sanPhamCo) {
            JOptionPane.showMessageDialog(this, "Sản phẩm không tồn tại", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }//GEN-LAST:event_btnXoaAllActionPerformed

    private void startCountdownTimer() {
        // Tạo Timer chạy mỗi giây (1000 mili giây)
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Lặp qua từng hàng trong bảng và cập nhật thời gian đếm ngược
                for (int i = 0; i < defaultTableModelHoaDon.getRowCount(); i++) {
                    String timeString = (String) defaultTableModelHoaDon.getValueAt(i, 7);  // Lấy thời gian từ cột 7 ("Thời Gian Đếm Ngược")
                    int minutes = Integer.parseInt(timeString.split(":")[0]);  // Lấy số phút
                    int seconds = Integer.parseInt(timeString.split(":")[1]);  // Lấy số giây

                    // Nếu còn thời gian
                    if (minutes > 0 || seconds > 0) {
                        // Giảm số giây
                        if (seconds > 0) {
                            seconds--;
                        } else {
                            minutes--;
                            seconds = 59;
                        }

                        // Cập nhật lại thời gian trong bảng (cột "Thời Gian Đếm Ngược")
                        defaultTableModelHoaDon.setValueAt(String.format("%02d:%02d", minutes, seconds), i, 7);
                    } else {
                        // Nếu thời gian hết, cập nhật trạng thái hoặc xử lý khác
                        defaultTableModelHoaDon.setValueAt("00:00", i, 7); // Cập nhật thời gian là 00:00
                        defaultTableModelHoaDon.setValueAt("Đã Hết Thời Gian", i, 6); // Cập nhật trạng thái
                    }
                }
            }
        });

        // Bắt đầu Timer
        timer.start();
    }


    private void btnTaoHoaDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaoHoaDonActionPerformed
//        // Tạo Timer để xóa hóa đơn chờ sau mỗi khoảng thời gian nhất định (ví dụ 30 phút)
//        int xoaHoaDonDelay = 5 * 60 * 1000; //  5 phút ,đổi ra milliseconds , 1 giây = 1000 milliseconds
//        Timer timer = new Timer(xoaHoaDonDelay, new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                // Kiểm tra số lượng hóa đơn chờ và xóa nếu cần
//                if (tblHoaDonCho.getRowCount() > 0) {
//                    String maHoaDonCho = tblHoaDonCho.getValueAt(0, 0).toString();
//                    // Xóa hóa đơn chờ (giả sử bạn muốn xóa hóa đơn đầu tiên trong danh sách)
//                    hdsvr.deleteHoaDonCho(maHoaDonCho);
//                    fillTableHoaDon(hdsvr.getAllBanHang()); // Cập nhật lại bảng
//                }
//            }
//        });
//
//// Đảm bảo Timer bắt đầu khi ứng dụng chạy
//        timer.start();

        if (tblHoaDonCho.getRowCount() < 6) { // tối đa 6 hóa đơn chờ, index của tblHoaDonCho bắt đầu từ 0
            String tenKhachHang = (String) cbbTenKhachHang.getSelectedItem();
            String tenNhanVien = (String) cbbTenNhanVien.getSelectedItem();
            Model_HoaDon model_HoaDon = new Model_HoaDon(tenNhanVien, tenKhachHang);
            hdsvr.addHoaDonCho(tenKhachHang, tenNhanVien);

            fillTableHoaDon(hdsvr.getAllBanHang());
            tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);
            int i = tblHoaDonCho.getSelectedRow();
            lblMaHoaDon.setText(tblHoaDonCho.getValueAt(i, 0).toString());
            if (tblGioHang_HDCT.getRowCount() > 0) {
                this.defaultTableModelGioHang.setRowCount(0);
            }
            JOptionPane.showMessageDialog(this, "Tạo hóa đơn thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Số lượng hóa đơn chờ vượt quá số lượng cho phép");
        }
    }//GEN-LAST:event_btnTaoHoaDonActionPerformed

    private void tblHoaDonChoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHoaDonChoMouseClicked
        int i = tblHoaDonCho.getSelectedRow();
        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();// lấy ra mã hóa đơn trong table hóa đơn chờ
        lblMaHoaDon.setText(tblHoaDonCho.getValueAt(i, 0).toString());
        cbbTenNhanVien.setSelectedItem(tblHoaDonCho.getValueAt(i, 2).toString());
        cbbTenKhachHang.setSelectedItem(tblHoaDonCho.getValueAt(i, 3).toString());

        if (hdsvr.getVoucherByIDHoaDon(maHoaDon) == null) {
            txtTongTien.setText(String.valueOf(tongTien()));
            txtThanhTien.setText(tblHoaDonCho.getValueAt(i, 5).toString());
            cbbVoucher.setSelectedIndex(0);
        } else {
            String phanTramGiamStr = hdsvr.getVoucherByIDHoaDon(maHoaDon);
            double phanTramGiam = Double.valueOf(phanTramGiamStr);
            String tongTienStr = hdsvr.getTongTienByHoaDon(maHoaDon);
            double tongTien = Double.valueOf(tongTienStr);
            txtTongTien.setText(formatTien(tongTien));
            txtThanhTien.setText(String.valueOf(soTienGiamAfterAddVoucher(tongTien, phanTramGiam)));
            cbbVoucher.setSelectedItem(hdsvr.getTenVoucherByIDHoaDon(maHoaDon));
        }
        //click hóa đơn chờ nào --> hiển thị giỏ hàng tương ứng 
        fillTableGioHang(shdct.getHDCTFromHD(tblHoaDonCho.getValueAt(i, 0).toString()));
    }//GEN-LAST:event_tblHoaDonChoMouseClicked

    private void tblGioHang_HDCTMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblGioHang_HDCTMouseClicked
        int i = tblHoaDonCho.getSelectedRow();

        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();// lấy ra mã hóa đơn trong table hóa đơn chờ

        String tongTienStr = hdsvr.getTongTienByHoaDon(maHoaDon);

        txtTongTien.setText(formatTien(Double.parseDouble(tongTienStr)));
    }//GEN-LAST:event_tblGioHang_HDCTMouseClicked

    private void btnUpdateHoaDonChiTietActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateHoaDonChiTietActionPerformed
        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int k = tblGioHang_HDCT.getSelectedRow();
        if (k == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Sản Phẩm", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
        String maSanPhamChiTiet = tblGioHang_HDCT.getValueAt(k, 0).toString();
        double gia = sspct.getGiaSanPhamChiTiet(maSanPhamChiTiet);
        double phanTramGiamGia = sspct.getPhanTramGiamGia(maSanPhamChiTiet);
        double giaSauKhiGiam = soTienGiamAfterAddVoucher(gia, phanTramGiamGia);
        int SoLuongHienTai = sspct.getSoLuongSanPhamChiTiet(maSanPhamChiTiet);
        int soLuongSPGioHang = Integer.valueOf(tblGioHang_HDCT.getValueAt(k, 3).toString());
        int soLuongBanDau = soLuongSPGioHang + SoLuongHienTai;
        boolean sanPhamCo = false;

        if (sanPhamCo) {
            JOptionPane.showMessageDialog(this, "Sản phẩm không tồn tại", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String soStr = JOptionPane.showInputDialog(this, "Nhập số lượng", "Nhập số lượng", JOptionPane.INFORMATION_MESSAGE);
        int soLuongMoi;
        try {
            soLuongMoi = Integer.parseInt(soStr);
            if (soLuongMoi <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (soLuongMoi > soLuongBanDau) {
                JOptionPane.showMessageDialog(this, "Số lượng nhập vượt quá số lượng sản phẩm", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ. Vui lòng nhập lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận sửa", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        int soLuongCu = 0;

        for (Model_HoaDonChiTiet mhdct : shdct.getHDCTFromHD(maHoaDon)) {
            if (mhdct.getMa().equals(maSanPhamChiTiet)) {
                soLuongCu = mhdct.getSoLuong();
                mhdct.setSoLuong(soLuongMoi);
                mhdct.setGia(giaSauKhiGiam);
                shdct.updateSoLuong(maSanPhamChiTiet, maHoaDon, soLuongMoi);
                shdct.upateTongTien(maSanPhamChiTiet, maHoaDon, giaSauKhiGiam);

            }
        }

        int soLuongSanPhamChiTietMoi = SoLuongHienTai + (soLuongCu - soLuongMoi);
        sspct.updateSoLuongSanPhamChiTiet(maSanPhamChiTiet, soLuongSanPhamChiTietMoi);
        fillTableGioHang(shdct.getHDCTFromHD(maHoaDon));
        fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
        txtTongTien.setText(formatTien(tongTien()));
        txtThanhTien.setText(formatTien(tongTien()));
        hdsvr.updateHoaDonCho(maHoaDon, tongTien());
        // Lưu lại hàng được chọn trước khi cập nhật bảng
        int selectedRow = tblHoaDonCho.getSelectedRow();
        fillTableHoaDon(hdsvr.getAllBanHang());
//        tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);

// Đặt lại hàng đã chọn (nếu vẫn hợp lệ)
        if (selectedRow >= 0 && selectedRow < tblHoaDonCho.getRowCount()) {
            tblHoaDonCho.setRowSelectionInterval(selectedRow, selectedRow);
        }
        JOptionPane.showMessageDialog(this, "Sửa thành công");
//        tblHoaDonCho.setRowSelectionInterval(tblHoaDonCho.getRowCount() - 1, tblHoaDonCho.getRowCount() - 1);
    }//GEN-LAST:event_btnUpdateHoaDonChiTietActionPerformed

    private void txtTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTimKiemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTimKiemActionPerformed

    private void btnThanhToanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThanhToanActionPerformed
        try {
            int i = tblHoaDonCho.getSelectedRow();
            if (i == -1) {
                JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
            String nhanVien = tblHoaDonCho.getValueAt(i, 2).toString();
            String khachHang = tblHoaDonCho.getValueAt(i, 3).toString();
            double tongTien = parseTien(txtThanhTien.getText());

            if (!nhanVien.equalsIgnoreCase(cbbTenNhanVien.getSelectedItem().toString())) {
                JOptionPane.showMessageDialog(this, "Tên nhân viên không trùng với hóa đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!khachHang.equalsIgnoreCase(cbbTenKhachHang.getSelectedItem().toString())) {
                JOptionPane.showMessageDialog(this, "Tên khách hàng không trùng với hóa đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                if (tblGioHang_HDCT.getRowCount() > 0) {
                    int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận thanh toán ?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                    hdsvr.updateHoaDonThanhToan(maHoaDon, tongTien);
                    JOptionPane.showMessageDialog(this, "Thanh toán thành công", "Thông Báo", JOptionPane.INFORMATION_MESSAGE);
                    fillTableHoaDon(hdsvr.getAllBanHang());
                    defaultTableModelGioHang.setRowCount(0);
                    fillTableSanPhamChiTiet(sspct.getAllSPBanHang());// load lại table sản phẩm chi tiết trang bán hàng
                    txtThanhTien.setText("0.0");
                    txtTongTien.setText("0.0");
                    txtTienTru.setText("0.0");
                    cbbVoucher.setSelectedIndex(0);
                    lblMaHoaDon.setText("");
                    vsp.fillTableSanPhamCHiTiet();//load lại biến thể sp trong table spct ở trang spct khi đã thanh toán
                } else {
                    JOptionPane.showMessageDialog(this, "Chưa có sản phẩm nào trong hóa đơn", "Thông báo", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Thanh toán thất bại", "Thông Báo", JOptionPane.WARNING_MESSAGE);

            }
        } catch (ParseException ex) {
            Logger.getLogger(View_BanHang.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_btnThanhToanActionPerformed

    private void btnLamMoiBanHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiBanHangActionPerformed
        txtMaKhachHang.setText("");
        cbbTenKhachHang.setSelectedIndex(0);
        cbbTenNhanVien.setSelectedIndex(0);
        lblMaHoaDon.setText("");
        cbbVoucher.setSelectedIndex(0);
        txtTongTien.setText("0.0");
        txtThanhTien.setText("0.0");
        txtTienTru.setText("0.0");
        fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
        int rowCount = tblHoaDonCho.getRowCount();
        if (rowCount > 0) {
            tblHoaDonCho.setRowSelectionInterval(rowCount - 1, rowCount - 1);
        }
    }//GEN-LAST:event_btnLamMoiBanHangActionPerformed

    private void cbbTenKhachHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbbTenKhachHangActionPerformed
        Object selectedItem = cbbTenKhachHang.getSelectedItem();

        if (selectedItem != null) {
            String tenkh = selectedItem.toString();
            String maKhachHang = skh.getMaKhachHang(tenkh);

            if (maKhachHang != null) {
                txtMaKhachHang.setText(maKhachHang);
            } else {
                txtMaKhachHang.setText("Không tìm thấy");
            }
        }

    }//GEN-LAST:event_cbbTenKhachHangActionPerformed

    //áp dụng voucher
    private void btnAddVocherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddVocherActionPerformed
//        int i = tblHoaDonCho.getSelectedRow();
//        if (i == -1) {
//            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
//            return;
//        }
//
//        String selectedVoucher = cbbVoucher.getSelectedItem().toString();
//        int soLuongVoucher = vcsvr.getSoLuongVoucher(selectedVoucher);
//        if (soLuongVoucher <= 0) {
//            JOptionPane.showMessageDialog(this, "Hết voucher", "Thông Báo", JOptionPane.ERROR_MESSAGE);
//            return;
//        }
//
//        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
//        if (hdsvr.checkVoucher(maHoaDon) != 0) {
//            JOptionPane.showMessageDialog(this, "Hóa đơn đã áp dụng voucher", "Lỗi", JOptionPane.ERROR_MESSAGE);
//            return;
//        } else {
////            String tenVoucher = cbbVoucher.getSelectedItem().toString();
////            hdsvr.addVoucher(maHoaDon, tenVoucher);
////            String phanTramGiamStr = vcsvr.getPhamTramVoucherByTen(tenVoucher);
////            double phanTramGiam = Double.valueOf(phanTramGiamStr);
////            String tongTienStr = hdsvr.getTongTienByHoaDon(maHoaDon);
////            double tongTien = Double.valueOf(tongTienStr);
////            txtTienTru.setText(String.valueOf(soTienTru(tongTien, phanTramGiam)));
////            txtThanhTien.setText(String.valueOf(soTienGiamAfterAddVoucher(tongTien, phanTramGiam)));
////            vcsvr.updateVoucherSoLuong(selectedVoucher, soLuongVoucher - 1);
//
//            // Lấy thông tin từ voucher
//            String tenVoucher = cbbVoucher.getSelectedItem().toString();
//            hdsvr.addVoucher(maHoaDon, tenVoucher);
//
//            // Lấy thông tin từ voucher
//            String phanTramGiamStr = vcsvr.getPhamTramVoucherByTen(tenVoucher); // % giảm
//            String maxGiamGiaStr = vcsvr.getMaxGiamGiaByTen(tenVoucher);       // Mức giảm tối đa
//            String soTienGiamStr = vcsvr.getSoTienVoucherByTen(tenVoucher);    // Số tiền giảm
//            double tongTien = tongTien(); // Tổng tiền lấy từ giỏ hàng
//            double tienTru = 0;
//
//            // Phân loại voucher
//            if (phanTramGiamStr != null && !phanTramGiamStr.isEmpty() && !phanTramGiamStr.equals("0")) {
//                // Giảm giá theo %
//                double phanTramGiam = Double.parseDouble(phanTramGiamStr);
//                tienTru = soTienTru(tongTien, phanTramGiam); // Tính tiền trừ
//
//                // Áp dụng mức giảm giá tối đa nếu có
//                if (maxGiamGiaStr != null && !maxGiamGiaStr.isEmpty() && !maxGiamGiaStr.equals("0")) {
//                    double maxGiamGia = Double.parseDouble(maxGiamGiaStr);
//                    if (tienTru > maxGiamGia) {
//                        tienTru = maxGiamGia; // Giới hạn giảm
//                    }
//                }
//            } else if (soTienGiamStr != null && !soTienGiamStr.isEmpty() && !soTienGiamStr.equals("0")) {
//                // Xử lý giảm giá theo số tiền
//                soTienGiamStr = soTienGiamStr.replaceAll("\\.", ""); // Loại bỏ dấu phân cách
//                tienTru = Double.parseDouble(soTienGiamStr);
//
//                // Đảm bảo số tiền giảm không vượt quá tổng tiền
//                if (tienTru > tongTien) {
//                    tienTru = tongTien; // Giới hạn giảm không vượt quá tổng tiền
//                }
//            } else {
//                // Không có giảm giá hợp lệ
//                JOptionPane.showMessageDialog(this, "Voucher không hợp lệ.", "Thông báo", JOptionPane.WARNING_MESSAGE);
//                return;
//            }
//
//            int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận áp dụng voucher", "Xác nhận", JOptionPane.YES_NO_OPTION);
//            if (confirm != JOptionPane.YES_OPTION) {
//                return;
//            }
//            // Tính tổng tiền sau khi giảm
//            double thanhTien = tongTien - tienTru;
//            if (thanhTien < 0) {
//                thanhTien = 0; // Đảm bảo tổng tiền không âm
//            }
//
//            // Cập nhật giao diện
//            txtTienTru.setText(formatTien(tienTru)); // Hiển thị số tiền trừ
//            txtThanhTien.setText(formatTien(thanhTien)); // Hiển thị tổng tiền phải trả
//            
//            JOptionPane.showMessageDialog(this, "Áp dụng thành công");
//            // Cập nhật số lượng voucher
//            vcsvr.updateVoucherSoLuong(tenVoucher, soLuongVoucher - 1);
//        }

        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn Hóa Đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selectedVoucher = cbbVoucher.getSelectedItem().toString();
        int soLuongVoucher = vcsvr.getSoLuongVoucher(selectedVoucher);
        if (soLuongVoucher <= 0) {
            JOptionPane.showMessageDialog(this, "Hết voucher", "Thông Báo", JOptionPane.ERROR_MESSAGE);
            return;
        }

// Lấy mã hóa đơn
        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();

// Kiểm tra nếu hóa đơn đã áp voucher trước đó
        String currentVoucher = hdsvr.getCurrentVoucher(maHoaDon);
        if (currentVoucher != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Hóa đơn đã áp dụng voucher " + currentVoucher + ". Bạn có muốn thay đổi voucher không?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            // Hủy voucher cũ: Cộng lại số lượng cho voucher cũ
            int soLuongVoucherCu = vcsvr.getSoLuongVoucher(currentVoucher);
            vcsvr.updateVoucherSoLuong(currentVoucher, soLuongVoucherCu + 1);

            // Xóa voucher cũ khỏi hóa đơn
            hdsvr.removeVoucher(maHoaDon);
        }

// Áp dụng voucher mới
        hdsvr.addVoucher(maHoaDon, selectedVoucher);

// Tính toán giảm giá
        String phanTramGiamStr = vcsvr.getPhamTramVoucherByTen(selectedVoucher); // % giảm
        String maxGiamGiaStr = vcsvr.getMaxGiamGiaByTen(selectedVoucher);       // Mức giảm tối đa
        String soTienGiamStr = vcsvr.getSoTienVoucherByTen(selectedVoucher);    // Số tiền giảm
        double tongTien = tongTien(); // Tổng tiền lấy từ giỏ hàng
        double tienTru = 0;

// Phân loại voucher
        if (phanTramGiamStr != null && !phanTramGiamStr.isEmpty() && !phanTramGiamStr.equals("0")) {
            // Giảm giá theo %
            double phanTramGiam = Double.parseDouble(phanTramGiamStr);
            tienTru = soTienTru(tongTien, phanTramGiam);

            // Áp dụng mức giảm giá tối đa nếu có
            if (maxGiamGiaStr != null && !maxGiamGiaStr.isEmpty() && !maxGiamGiaStr.equals("0")) {
                double maxGiamGia = Double.parseDouble(maxGiamGiaStr);
                if (tienTru > maxGiamGia) {
                    tienTru = maxGiamGia;
                }
            }
        } else if (soTienGiamStr != null && !soTienGiamStr.isEmpty() && !soTienGiamStr.equals("0")) {
            // Giảm giá theo số tiền
            soTienGiamStr = soTienGiamStr.replaceAll("\\.", "");
            tienTru = Double.parseDouble(soTienGiamStr);

            // Đảm bảo số tiền giảm không vượt quá tổng tiền
            if (tienTru > tongTien) {
                tienTru = tongTien;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Voucher không hợp lệ.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

// Tính tổng tiền sau khi giảm
        double thanhTien = tongTien - tienTru;
        if (thanhTien < 0) {
            thanhTien = 0;
        }

// Cập nhật giao diện
        txtTienTru.setText(formatTien(tienTru));
        txtThanhTien.setText(formatTien(thanhTien));

// Cập nhật số lượng voucher
        vcsvr.updateVoucherSoLuong(selectedVoucher, soLuongVoucher - 1);

        JOptionPane.showMessageDialog(this, "Áp dụng voucher thành công");

    }//GEN-LAST:event_btnAddVocherActionPerformed

    private void txtThanhTienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtThanhTienActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtThanhTienActionPerformed

    private void btnHuyDonHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyDonHangActionPerformed
        int i = tblHoaDonCho.getSelectedRow();
        if (i == -1) {
            JOptionPane.showMessageDialog(this, "Bạn phải chọn hoá đơn", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn hủy hóa đơn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        String maHoaDon = tblHoaDonCho.getValueAt(i, 0).toString();
        if (hdsvr.checkVoucher(maHoaDon) != 0) {
            String getSoLuongVoucherStr = hdsvr.getSoLuongVoucherByIDHoaDon(maHoaDon);
            int getSoLuongVoucherMoi = Integer.parseInt(getSoLuongVoucherStr);
            hdsvr.updateVoucherSoLuongByMaHoaDon(maHoaDon, getSoLuongVoucherMoi + 1);
        }
        ArrayList<Model_HoaDonChiTiet> lstHDCT = shdct.getHDCTFromHD(maHoaDon);
        hdsvr.deleteHoaDonCho(maHoaDon);
        for (Model_HoaDonChiTiet mhdct : lstHDCT) {

            String maSanPhamChiTiet = mhdct.getMa();
            int soLuongCu = mhdct.getSoLuong();
            int SoLuongHienTai = sspct.getSoLuongSanPhamChiTiet(maSanPhamChiTiet);
            shdct.deleteAllHoaDonChiTiet(maHoaDon);
            int soLuongMoi = soLuongCu + SoLuongHienTai;
            sspct.updateSoLuongSanPhamChiTiet(maSanPhamChiTiet, soLuongMoi);
        }

        fillTableGioHang(shdct.getHDCTFromHD(maHoaDon));
        fillTableSanPhamChiTiet(sspct.getAllSPBanHang());
        txtTongTien.setText("0.0");
        txtThanhTien.setText("0.0");
        txtTienTru.setText("0.0");
        fillTableHoaDon(hdsvr.getAllBanHang());
        JOptionPane.showMessageDialog(this, "Huỷ hoá đơn chờ thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnHuyDonHangActionPerformed

    private void txtTimKiemKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTimKiemKeyReleased
        fillTableSanPhamChiTiet(sspct.searchSPBanHang(txtTimKiem.getText()));
    }//GEN-LAST:event_txtTimKiemKeyReleased

    private void btnChonKhachHangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChonKhachHangActionPerformed
        View_ChonKhachHang chonKhachHang = new View_ChonKhachHang(this);
        chonKhachHang.setVisible(true);
        chonKhachHang.setLocationRelativeTo(null);
    }//GEN-LAST:event_btnChonKhachHangActionPerformed

    private void txtTongTienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTongTienActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTongTienActionPerformed

    //hàm validate định dạng khi người dùng nhập mà ko chọn jcelandar
//    public Date getNgaySinhFromInput() {
//        // Tạo định dạng ngày mong muốn
//        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//        dateFormat.setLenient(false); // Cấm ngày không hợp lệ, ví dụ như 30/02
//
//        // Lấy ngày từ JDateChooser
//        Date ngaySinh = jdateNgaySinhNhanh.getDate();
//
//        // Chuyển ngày thành chuỗi theo định dạng yyyy-MM-dd để kiểm tra
//        String inputDate = dateFormat.format(ngaySinh);
//
//        if (ngaySinh != null) { //nếu ô nhập ngày sinh không trống thì kiểm tra
//            // Kiểm tra định dạng ngày (yyyy-MM-dd)
//            if (inputDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
//                // Chia chuỗi ngày thành các phần: năm, tháng, ngày
//                String[] parts = inputDate.split("-");
//
//                // Kiểm tra tính hợp lệ của tháng và ngày
//                int year = Integer.parseInt(parts[0]);
//                int month = Integer.parseInt(parts[1]);
//                int day = Integer.parseInt(parts[2]);
//
//                // Kiểm tra tháng (từ 1 đến 12) và ngày hợp lệ trong tháng
//                if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
//                    Date currentDate = new Date(); // Lấy ngày hiện tại
//                    if (ngaySinh.after(currentDate)) {
//                        JOptionPane.showMessageDialog(null, "Ngày sinh không thể là ngày trong tương lai.", "Lỗi", JOptionPane.ERROR_MESSAGE);
//                        return null;
//                    }
//
//                    // Nếu mọi thứ hợp lệ, trả về ngày
//                    return ngaySinh;
//                } else {
//                    // Nếu ngày hoặc tháng không hợp lệ
//                    JOptionPane.showMessageDialog(null, "Ngày hoặc tháng không hợp lệ. Vui lòng kiểm tra lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
//                    return null;
//                }
//            } else {
//                // Nếu định dạng không hợp lệ
//                JOptionPane.showMessageDialog(null, "Vui lòng nhập ngày theo định dạng yyyy-MM-dd", "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
//                return null;
//            }
//        }
//        return ngaySinh;
//    }
    public Date getNgaySinhFromInput() {
        // Lấy ngày từ JDateChooser
        Date ngaySinh = jdateNgaySinhNhanh.getDate();

        // Kiểm tra nếu người dùng không chọn ngày hoặc nhập tay ngày không hợp lệ
//        if (ngaySinh == null) {
//            return null;  // Trả về null nếu không có ngày sinh
//        } 
        // Kiểm tra ngày sinh không phải là ngày trong tương lai
        Date currentDate = new Date();  // Lấy ngày hiện tại
        if (ngaySinh.after(currentDate)) {
            JOptionPane.showMessageDialog(null, "Ngày sinh không thể là ngày trong tương lai.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return null;  // Trả về null nếu ngày sinh là ngày trong tương lai
        }

        // Nếu mọi thứ hợp lệ, trả về ngày sinh
        return ngaySinh;
    }


    private void btnThemKhachMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemKhachMoiActionPerformed
        // TODO add your handling code here:
//        String tenKhachHangMoi = txtThemMoiKhach.getText().trim();
//        String sdtKhachMoi = txtThemMoiSDT.getText().trim();
//        boolean gt = true;
//        String isGioiTinh = (String) cbbGioiTinhNhanh.getSelectedItem();
//        if (isGioiTinh != null && isGioiTinh.equalsIgnoreCase("Nữ")) {
//            gt = false;
//        }
//
//        String phoneRegex = "^0\\d{9}$"; // Regex: Bắt đầu bằng 0, theo sau là 9 chữ số
//        if (sdtKhachMoi != null) {
//            if (!sdtKhachMoi.matches(phoneRegex)) {
//                JOptionPane.showMessageDialog(null, "Số điện thoại không hợp lệ (Bắt đầu bằng 0 và đủ 10 số)");
//                return; // Thoát khỏi phương thức nếu số điện thoại không hợp lệ
//            }
//        }
//
//        Date ngaySinh = getNgaySinhFromInput();
//        if (ngaySinh == null) {
//            //biến ngày sinh đã gán getNgaySinhFromInput() chứa thông báo validate
//        } else if (tenKhachHangMoi != null && !tenKhachHangMoi.trim().isEmpty() && sdtKhachMoi.trim() != null && !sdtKhachMoi.trim().isEmpty()) {
//            if (snv.checkTrungSoDienThoai(txtThemMoiSDT.getText().trim()) == true) {
//                JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại");
//            } else {
//                Model_KhachHang kh = new Model_KhachHang();
//                kh.setTenKhachHang(tenKhachHangMoi);
//                kh.setSoDienThoai(sdtKhachMoi);
//                kh.setGioiTinh(gt);
//                kh.setNgaySinh(ngaySinh);
//                skh.themNhanhKhachHang(kh);
//                JOptionPane.showMessageDialog(this, "Thêm thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
//            }
//        } else {
//            JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ các trường", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
//        }

        // TODO add your handling code here:
        String tenKhachHangMoi = txtThemMoiKhach.getText().trim();
        String sdtKhachMoi = txtThemMoiSDT.getText().trim();
        String tenFormat = formatName(tenKhachHangMoi);
        boolean gt = true;
        String isGioiTinh = (String) cbbGioiTinhNhanh.getSelectedItem();
        if (isGioiTinh != null && isGioiTinh.equalsIgnoreCase("Nữ")) {
            gt = false;
        }

        String phoneRegex = "^0\\d{9}$"; // Regex: Bắt đầu bằng 0, theo sau là 9 chữ số
        if (!tenKhachHangMoi.isEmpty()) {
            // Kiểm tra số điện thoại chỉ khi có nhập
            if (!sdtKhachMoi.isEmpty()) {
                if (!sdtKhachMoi.matches(phoneRegex)) {
                    JOptionPane.showMessageDialog(null, "Số điện thoại không hợp lệ (Bắt đầu bằng 0 và đủ 10 số)");
                    return; // Thoát khỏi phương thức nếu số điện thoại không hợp lệ
                }
            }

//            Date ngaySinh = getNgaySinhFromInput();
            if (jdateNgaySinhNhanh.getDate() != null) {
                // Kiểm tra ngày sinh không phải là ngày trong tương lai
                Date currentDate = new Date();  // Lấy ngày hiện tại
                if (jdateNgaySinhNhanh.getDate().after(currentDate)) {
                    JOptionPane.showMessageDialog(null, "Ngày sinh không thể là ngày trong tương lai.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;  // Trả về null nếu ngày sinh là ngày trong tương lai
                }
            }

            //nếu được nhập mới kiểm tra trùng
            if (!sdtKhachMoi.isEmpty()) {
                // Kiểm tra số điện thoại đã tồn tại trong hệ thống
                if (snv.checkTrungSoDienThoai(sdtKhachMoi)) {
                    JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Xác nhận thêm nhanh khách hàng mới", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
            // Tạo đối tượng khách hàng và thêm vào hệ thống
            Model_KhachHang kh = new Model_KhachHang();
            kh.setTenKhachHang(tenFormat);
            kh.setSoDienThoai(sdtKhachMoi);
            kh.setGioiTinh(gt);
            kh.setNgaySinh(jdateNgaySinhNhanh.getDate());
            skh.themNhanhKhachHang(kh);
            txtThemMoiKhach.setText(tenFormat);
            fillcbbKhachHang();
            JOptionPane.showMessageDialog(this, "Thêm thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Tên khách hàng là bắt buộc", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }

    }//GEN-LAST:event_btnThemKhachMoiActionPerformed

    public static String formatName(String name) {
        // Loại bỏ khoảng trắng thừa ở đầu và cuối, chuyển toàn bộ về chữ thường
        String[] words = name.trim().toLowerCase().split("\\s+");
        StringBuilder formattedName = new StringBuilder();

        // Viết hoa chữ cái đầu mỗi từ
        for (String word : words) {
            if (!word.isEmpty()) {
                formattedName.append(Character.toUpperCase(word.charAt(0))) // Chữ cái đầu viết hoa
                        .append(word.substring(1)) // Phần còn lại giữ nguyên
                        .append(" "); // Thêm khoảng trắng sau từ
            }
        }

        // Trả về chuỗi đã được format (loại bỏ khoảng trắng thừa ở cuối)
        return formattedName.toString().trim();
    }

    private void btnLamMoiThemKhachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiThemKhachActionPerformed
        // TODO add your handling code here:
        txtThemMoiKhach.setText("");
        txtThemMoiSDT.setText("");
        cbbGioiTinhNhanh.setSelectedIndex(0);
        jdateNgaySinhNhanh.setDate(null);
    }//GEN-LAST:event_btnLamMoiThemKhachActionPerformed

    private void txtThemMoiKhachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtThemMoiKhachActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtThemMoiKhachActionPerformed

    private void txtTienTruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTienTruActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTienTruActionPerformed

    private void btnChonNhanVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChonNhanVienActionPerformed
        // TODO add your handling code here:
        View_ChonNhanVien chonNhanVien = new View_ChonNhanVien(this);
        chonNhanVien.setVisible(true);
        chonNhanVien.setLocationRelativeTo(null);
    }//GEN-LAST:event_btnChonNhanVienActionPerformed

    private void btnChonKhachHangKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnChonKhachHangKeyReleased
        // TODO add your handling code here:

    }//GEN-LAST:event_btnChonKhachHangKeyReleased

    private void cbbTenNhanVienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbbTenNhanVienActionPerformed
        // TODO add your handling code here:
        Object selectedItem = cbbTenNhanVien.getSelectedItem();

        if (selectedItem != null) {
            String tenNv = selectedItem.toString();
            String maNhanVien = snv.getMaNhanVien(tenNv);

            if (maNhanVien != null) {
                txtMaNhanVien.setText(maNhanVien);
            } else {
                txtMaNhanVien.setText("Không tìm thấy");
            }
        }
    }//GEN-LAST:event_cbbTenNhanVienActionPerformed

    private void jLabel27MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel27MouseClicked
        // TODO add your handling code here:
        View_ChonVoucher v = new View_ChonVoucher(this);
        v.setVisible(true);
        v.setLocationRelativeTo(this);

    }//GEN-LAST:event_jLabel27MouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddVocher;
    private javax.swing.JButton btnChonKhachHang;
    private javax.swing.JButton btnChonNhanVien;
    private javax.swing.JButton btnHuyDonHang;
    private javax.swing.JButton btnLamMoiBanHang;
    private javax.swing.JButton btnLamMoiThemKhach;
    private javax.swing.JButton btnTaoHoaDon;
    private javax.swing.JButton btnThanhToan;
    private javax.swing.JButton btnThemKhachMoi;
    private javax.swing.JButton btnThemSanPhamToHoaDon;
    private javax.swing.JButton btnUpdateHoaDonChiTiet;
    private javax.swing.JButton btnXoa;
    private javax.swing.JButton btnXoaAll;
    private javax.swing.JComboBox<String> cbbGioiTinhNhanh;
    private javax.swing.JComboBox<String> cbbTenKhachHang;
    private javax.swing.JComboBox<String> cbbTenNhanVien;
    private javax.swing.JComboBox<String> cbbVoucher;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane6;
    private com.toedter.calendar.JDateChooser jdateNgaySinhNhanh;
    private javax.swing.JLabel lblMaHoaDon;
    private javax.swing.JTable tblDanhSachSanPham;
    private javax.swing.JTable tblGioHang_HDCT;
    private javax.swing.JTable tblHoaDonCho;
    private javax.swing.JTextField txtMaKhachHang;
    private javax.swing.JTextField txtMaNhanVien;
    private javax.swing.JTextField txtThanhTien;
    private javax.swing.JTextField txtThemMoiKhach;
    private javax.swing.JTextField txtThemMoiSDT;
    private javax.swing.JTextField txtTienTru;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JTextField txtTongTien;
    // End of variables declaration//GEN-END:variables
}
