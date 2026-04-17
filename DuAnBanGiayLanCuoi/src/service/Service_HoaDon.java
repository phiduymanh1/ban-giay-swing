/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import javax.swing.JOptionPane;
import model.Model_HoaDon;
import model.Model_HoaDon02;
import model.Model_HoaDonChiTiet02;
import util.DBConnect;

public class Service_HoaDon {

    private Connection c = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;
    private String sql = null;

    public Service_HoaDon() {
        c = DBConnect.getConnection();
    }

    //select hóa đơn chưa thanh toán
    public ArrayList<Model_HoaDon> getAllBanHang() {
        sql = "select MaHoaDon1,NgayTao,nv.TenNhanVien,kh.TenKhachHang,kh.SoDienThoai,TongTienThanhToan,hd.TrangThai as TrangThai from HoaDon hd\n"
                + "inner join KhachHang kh on kh.ID_KhachHang=hd.ID_KhachHang\n"
                + "inner join NhanVien nv on nv.ID_NhanVien=hd.ID_NhanVien where hd.TrangThai = 0";
        ArrayList<Model_HoaDon> lsthd = new ArrayList<>();
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();//ResultSet chứa tất cả các dòng kết quả từ câu truy vấn SQL.
            //cần phải duyệt qua từng dòng dữ liệu và add nó vào Model_HoaDon được chứa trong list
            while (rs.next()) {
                String ma = rs.getString(1);
                Date ngayTao = rs.getDate(2);
                String nhanVien = rs.getString(3);
                String khachHang = rs.getString(4);
                String sdtKhach = rs.getString(5);
                Double tongTien = rs.getDouble(6);
                Boolean trangThai = rs.getBoolean(7);
                lsthd.add(new Model_HoaDon(ma, ngayTao, nhanVien, khachHang, sdtKhach, tongTien, trangThai));
            }
            return lsthd;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //lấy id từ tên
    private int getIdFromName(String tableName, String nameColumn, String idColumn, String name) {
        String sql = "SELECT " + idColumn + " FROM " + tableName + " WHERE " + nameColumn + " = ?";
        try {
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(idColumn);
            } else {
//                JOptionPane.showMessageDialog(null, "Không tìm thấy " + nameColumn + " với tên: " + name);
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean addHoaDonCho(String tenKhachHang, String tenNhanVien) {
        int idKhachHang = getIdFromName("KhachHang", "TenKhachHang", "ID_KhachHang", tenKhachHang);
        int idNhanVien = getIdFromName("NhanVien", "TenNhanVien", "ID_NhanVien", tenNhanVien);

        if (idKhachHang == -1 || idNhanVien == -1) {
            return false;
        }

        String sql = "INSERT INTO HoaDon (NgayTao, ID_NhanVien, ID_KhachHang, TongTienThanhToan, TrangThai) "
                + "VALUES (GETDATE(), ?, ?, 0, 0)";

        try {
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, idNhanVien);
            ps.setInt(2, idKhachHang);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
            //  rowsAffected > 0 sẽ trả về true nếu ít nhất một bản ghi đã được thêm vào bảng, 
            //  <=0 thì ko được thêm bản ghi nào ---> return false
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateHoaDonThanhToan(String maHoaDon, double tongTienThanhToan) {
        int idHoaDon = getIdFromName("HoaDon", "MaHoaDon1", "ID_HoaDon", maHoaDon);

        if (idHoaDon == -1) {
            return false; // Không tìm thấy ID danh mục hoặc nhà cung cấp
        }

        sql = "UPDATE HoaDon SET TongTienThanhToan = ?,TrangThai = 1 WHERE ID_HoaDon = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setDouble(1, tongTienThanhToan);
            ps.setInt(2, idHoaDon);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateHoaDonCho(String maHoaDon, double tongTien) {
        int idHoaDon = getIdFromName("HoaDon", "MaHoaDon1", "ID_HoaDon", maHoaDon);

        if (idHoaDon == -1) {
            return false; // Không tìm thấy ID danh mục hoặc nhà cung cấp
        }

        sql = "UPDATE HoaDon SET TongTienThanhToan = ?,TrangThai = 0 WHERE ID_HoaDon = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setDouble(1, tongTien);
            ps.setInt(2, idHoaDon);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//  lọc bảng hoá đơn trong trang hóa đơn theo ngày tháng năm, tên nhân viên
    public ArrayList<Model_HoaDon02> getAllBanHang(String id, int ngay, int thang, String nam, String ten) {
        ArrayList<Model_HoaDon02> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
    SELECT 
        hd.MaHoaDon1,
        -- Tổng tiền gốc đã bao gồm giảm giá trực tiếp từ sản phẩm
        SUM(cthd.Gia * cthd.SoLuong) AS TongTienGocDaGiamTrucTiep,
        -- Tổng tiền sau khi áp dụng voucher
        hd.TongTienThanhToan AS TongTienSauVoucher,
        COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
        hd.NgayTao,
        hd.TrangThai,
        nv.TenNhanVien,
        kh.TenKhachHang,
        kh.SoDienThoai
    FROM HoaDon hd
    LEFT JOIN ChiTietHoaDon cthd ON hd.ID_HoaDon = cthd.ID_HoaDon
    LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
    LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
    LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
    WHERE hd.TrangThai = 1 AND nv.TenNhanVien LIKE ?
    """);

        // Điều kiện lọc ngày/tháng/năm
        if (ngay != 0) {
            sql.append(" AND DAY(hd.NgayTao) = ").append(ngay);
        }
        if (thang != 0) {
            sql.append(" AND MONTH(hd.NgayTao) = ").append(thang);
        }
        if (!nam.equals("Chọn năm")) {
            sql.append(" AND YEAR(hd.NgayTao) = ").append(nam);
        }

        // Đưa GROUP BY xuống cuối câu lệnh
        sql.append("""
    GROUP BY 
        hd.MaHoaDon1, 
        hd.TongTienThanhToan, 
        v.TenVoucher, 
        hd.NgayTao, 
        hd.TrangThai, 
        nv.TenNhanVien, 
        kh.TenKhachHang, 
        kh.SoDienThoai
    """);

        try {
            ps = c.prepareStatement(sql.toString());
            ps.setString(1, "%" + ten + "%");
            rs = ps.executeQuery();

            while (rs.next()) {
                String maHoaDon = rs.getString(1);
                int tongTienTruocVoucher = rs.getInt(2); // Dữ liệu giữ nguyên kiểu int
                int tongTienSauVoucher = rs.getInt(3);   // Dữ liệu giữ nguyên kiểu int
                String tenVoucher = rs.getString(4);    // Tên voucher
                String ngayTao = rs.getString(5);       // Ngày tạo
                int trangThai = rs.getInt(6);           // Trạng thái hóa đơn
                String tenNhanVien = rs.getString(7);   // Tên nhân viên
                String tenKhachHang = rs.getString(8);  // Tên khách hàng
                String soDienThoai = rs.getString(9);   // Số điện thoại khách hàng

                // Thêm vào danh sách
                list.add(new Model_HoaDon02(maHoaDon, tongTienTruocVoucher, tongTienSauVoucher, tenVoucher,
                        ngayTao, trangThai, tenNhanVien, tenKhachHang, soDienThoai));
            }
            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //tìm kiếm sdt khách hàng trong trang hóa đơn
    public ArrayList<Model_HoaDon02> SearchSdtKhachHangHoaDon(int ngay, int thang, String nam, String sdtKhach) {
        ArrayList<Model_HoaDon02> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
    SELECT 
        hd.MaHoaDon1,
        -- Tổng tiền gốc đã bao gồm giảm giá trực tiếp từ sản phẩm
        SUM(cthd.Gia * cthd.SoLuong) AS TongTienGocDaGiamTrucTiep,
        -- Tổng tiền sau khi áp dụng voucher
        hd.TongTienThanhToan AS TongTienSauVoucher,
        COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
        hd.NgayTao,
        hd.TrangThai,
        nv.TenNhanVien,
        kh.TenKhachHang,
        kh.SoDienThoai
    FROM HoaDon hd
    LEFT JOIN ChiTietHoaDon cthd ON hd.ID_HoaDon = cthd.ID_HoaDon
    LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
    LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
    LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
    WHERE hd.TrangThai = 1 AND kh.SoDienThoai LIKE ?
    """);

        // Điều kiện lọc ngày/tháng/năm
        if (ngay != 0) {
            sql.append(" AND DAY(hd.NgayTao) = ").append(ngay);
        }
        if (thang != 0) {
            sql.append(" AND MONTH(hd.NgayTao) = ").append(thang);
        }
        if (!nam.equals("Chọn năm")) {
            sql.append(" AND YEAR(hd.NgayTao) = ").append(nam);
        }

        // Đưa GROUP BY xuống cuối câu lệnh
        sql.append("""
    GROUP BY 
        hd.MaHoaDon1, 
        hd.TongTienThanhToan, 
        v.TenVoucher, 
        hd.NgayTao, 
        hd.TrangThai, 
        nv.TenNhanVien, 
        kh.TenKhachHang, 
        kh.SoDienThoai
    """);

        try {
            ps = c.prepareStatement(sql.toString());
            ps.setString(1, "%" + sdtKhach + "%");
            rs = ps.executeQuery();

            while (rs.next()) {
                String maHoaDon = rs.getString(1);
                int tongTienTruocVoucher = rs.getInt(2); // Dữ liệu giữ nguyên kiểu int
                int tongTienSauVoucher = rs.getInt(3);   // Dữ liệu giữ nguyên kiểu int
                String tenVoucher = rs.getString(4);    // Tên voucher
                String ngayTao = rs.getString(5);       // Ngày tạo
                int trangThai = rs.getInt(6);           // Trạng thái hóa đơn
                String tenNhanVien = rs.getString(7);   // Tên nhân viên
                String tenKhachHang = rs.getString(8);  // Tên khách hàng
                String soDienThoai = rs.getString(9);   // Số điện thoại khách hàng

                // Thêm vào danh sách
                list.add(new Model_HoaDon02(maHoaDon, tongTienTruocVoucher, tongTienSauVoucher, tenVoucher,
                        ngayTao, trangThai, tenNhanVien, tenKhachHang, soDienThoai));
            }
            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //chưa làm xong
    //tìm kiếm ngày cụ thể bằng jcalender trong trang hóa đơn
    public List<Model_HoaDon02> timKiemTheoNgay(String ngay) throws Exception {
        List<Model_HoaDon02> danhSachHoaDon = new ArrayList<>();

        String sql = """
            SELECT 
                hd.MaHoaDon1, 
                -- Kiểm tra nếu có phần trăm giảm và giảm tối đa
                CASE
                    WHEN v.PhanTramGiamGia IS NOT NULL AND v.PhanTramGiamGia > 0 
                    THEN 
                        CASE 
                            -- Nếu có giảm giá tối đa
                            WHEN v.GiamGiaToiDa IS NOT NULL AND v.GiamGiaToiDa > 0 
                            THEN 
                                -- So sánh tiền giảm theo % và giảm tối đa, chọn cái nhỏ hơn
                                CASE 
                                    WHEN hd.TongTienThanhToan * (v.PhanTramGiamGia / 100) > v.GiamGiaToiDa 
                                    THEN hd.TongTienThanhToan + v.GiamGiaToiDa  -- Nếu tiền giảm theo phần trăm > giảm tối đa thì áp dụng giảm tối đa
                                    ELSE hd.TongTienThanhToan / (1 - v.PhanTramGiamGia / 100.0)  -- Nếu không có giới hạn, tính bình thường
                                END
                            ELSE 
                                hd.TongTienThanhToan / (1 - v.PhanTramGiamGia / 100.0)
                        END
                    ELSE 
                        hd.TongTienThanhToan
                END AS TongTienTruocVoucher,
                -- Tổng tiền sau khi áp dụng voucher
                hd.TongTienThanhToan AS TongTienSauVoucher,
                COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
                hd.NgayTao,
                hd.TrangThai,
                nv.TenNhanVien,
                kh.TenKhachHang,
                kh.SoDienThoai
            FROM HoaDon hd
            LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
            LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
            LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher;
        """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ngay); // Đặt tham số ngày

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model_HoaDon02 hoaDon = new Model_HoaDon02();
                    hoaDon.setMaHoaDon1(rs.getString("MaHoaDon1"));
                    hoaDon.setTongTienTruocVch(rs.getInt("TongTienTruocVoucher"));
                    hoaDon.setTongTienSauVch(rs.getInt("TongTienSauVoucher"));
                    hoaDon.setTenVoucher(rs.getString("TenVoucher"));
                    hoaDon.setNgayTao(rs.getString("NgayTao"));
                    hoaDon.setTrangThai(rs.getInt("TrangThai"));
                    hoaDon.setTenNhanVien(rs.getString("TenNhanVien"));
                    hoaDon.setTenKhachHang(rs.getString("TenKhachHang"));
                    hoaDon.setSdtKhachHang(rs.getString("SoDienThoai"));

                    danhSachHoaDon.add(hoaDon);
                }
            }
        }
        return danhSachHoaDon;
    }

    //select bảng hóa đơn trong mục hóa đơn
    public ArrayList<Model_HoaDon02> getIdHoaDon() {
        ArrayList<Model_HoaDon02> list = new ArrayList<>();
        String sql = """
              SELECT 
                      hd.MaHoaDon1,
                      -- Tổng tiền gốc đã bao gồm giảm giá trực tiếp từ sản phẩm
                      SUM(cthd.Gia * cthd.SoLuong) AS TongTienGocDaGiamTrucTiep,
                      -- Tổng tiền sau khi áp dụng voucher
                      hd.TongTienThanhToan AS TongTienSauVoucher,
                      COALESCE(v.TenVoucher, N'Không áp dụng') AS TenVoucher,
                      hd.NgayTao,
                      hd.TrangThai,
                      nv.TenNhanVien,
                      kh.TenKhachHang,
                      kh.SoDienThoai
                  FROM HoaDon hd
                  LEFT JOIN ChiTietHoaDon cthd ON hd.ID_HoaDon = cthd.ID_HoaDon
                  LEFT JOIN NhanVien nv ON hd.ID_NhanVien = nv.ID_NhanVien
                  LEFT JOIN KhachHang kh ON hd.ID_KhachHang = kh.ID_KhachHang
                  LEFT JOIN Voucher v ON hd.ID_Voucher = v.ID_Voucher
                  GROUP BY 
                      hd.MaHoaDon1, 
                      hd.TongTienThanhToan, 
                      v.TenVoucher, 
                      hd.NgayTao, 
                      hd.TrangThai, 
                      nv.TenNhanVien, 
                      kh.TenKhachHang, 
                      kh.SoDienThoai;""";
        try {
            ps = c.prepareStatement(sql);

            rs = ps.executeQuery();
            while (rs.next()) {
                String maHoaDon = rs.getString(1);
                int tongTienTruocVoucher = rs.getInt(2);
                int tongTienSauVoucher = rs.getInt(3);
                String tenVoucher = rs.getString(4);
                list.add(new Model_HoaDon02(maHoaDon, rs.getInt(2), rs.getInt(3), tenVoucher, rs.getString(5), rs.getInt(6), rs.getString(7), rs.getString(8), rs.getString(9)));
            }
            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<Model_HoaDonChiTiet02> getHoaDonChiTietById(String idHd) {
        ArrayList<Model_HoaDonChiTiet02> list = new ArrayList<>();
        sql = """
              SELECT 
                    cthd.ID_ChiTietHoaDon, 
                    spct.MaSanPhamChiTiet, 
                    spct.TenSanPham, 
                    cthd.SoLuong, 
                    spct.Gia, 
                    COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS DonGiaSauKhuyenMai, 
                    cthd.SoLuong * COALESCE(spct.Gia - (spct.Gia * gg.PhanTramGiamGia / 100), spct.Gia) AS TongTienSauKhuyenMai
                    FROM ChiTietHoaDon cthd
                    LEFT JOIN SanPhamChiTiet spct ON cthd.ID_SanPhamChiTiet = spct.ID_SanPhamChiTiet
                    LEFT JOIN HoaDon hd ON cthd.ID_HoaDon = hd.ID_HoaDon
                    LEFT JOIN GiamGia gg ON spct.ID_GiamGia = gg.ID_GiamGia
                    WHERE hd.MaHoaDon1 = ?
              """;

        try {
            ps = c.prepareStatement(sql);

            ps.setString(1, idHd.toString());

            rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Model_HoaDonChiTiet02(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5), rs.getInt(6), rs.getInt(7)));
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int deleteHoaDonCho(String maHoaDon) {
        int idHoaDon = getIdFromName("HoaDon", "MaHoaDon1", "ID_HoaDon", maHoaDon);

        sql = "exec DeleteHoaDonBanHang ?";
        if (idHoaDon == -1) {
            return 0;
        }

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idHoaDon);
            ps.executeUpdate();
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int checkVoucher(String maHoaDon) {
        sql = "select ID_Voucher from HoaDon where MaHoaDon1 = ?";
        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, maHoaDon);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
        return 0;
    }
    
    
    //lấy ra tên voucher đã áp hiện tại 
    public String getCurrentVoucher(String maHoaDon) {
    sql = "SELECT v.TenVoucher FROM HoaDon h " +
          "JOIN Voucher v ON h.ID_Voucher = v.ID_Voucher " +
          "WHERE h.MaHoaDon1 = ?";
    try {
        ps = c.prepareStatement(sql);
        ps.setString(1, maHoaDon);
        rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getString(1); // Trả về tên voucher
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null; // Không có voucher
}
    
    
    //xóa voucher đã áp theo tên
    public boolean removeVoucher(String maHoaDon) {
    String sql = "UPDATE HoaDon SET ID_Voucher = NULL WHERE MaHoaDon1 = ?";
    try {
        ps = c.prepareStatement(sql);
        ps.setString(1, maHoaDon);
        int rowsAffected = ps.executeUpdate();
        
        // Nếu có ít nhất 1 dòng bị ảnh hưởng, nghĩa là xóa thành công
        return rowsAffected > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false; // Trả về false nếu có lỗi xảy ra
    }
}



    public void addVoucher(String maHoaDon, String tenVoucher) {
        int idHoaDon = getIdFromName("HoaDon", "MaHoaDon1", "ID_HoaDon", maHoaDon);
        int idVoucher = getIdFromName("Voucher", "TenVoucher", "ID_Voucher", tenVoucher);
        sql = "update HoaDon\n"
                + "set ID_Voucher  = ?\n"
                + "where ID_HoaDon = ?";
        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idVoucher);
            ps.setInt(2, idHoaDon);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getTongTienByHoaDon(String maHoaDon) {
        int idHoaDon = getIdFromName("HoaDon", "MaHoaDon1", "ID_HoaDon", maHoaDon);
        sql = "select TongTienThanhToan from HoaDon where ID_HoaDon=?";
        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idHoaDon);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getVoucherByIDHoaDon(String maHoaDon) {
        int idVoucher = getIdFromName("HoaDon", "MaHoaDon1", "ID_Voucher", maHoaDon);
        sql = "select PhanTramGiamGia from Voucher where ID_Voucher = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idVoucher);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getTenVoucherByIDHoaDon(String maHoaDon) {
        int idVoucher = getIdFromName("HoaDon", "MaHoaDon1", "ID_Voucher", maHoaDon);
        sql = "select TenVoucher from Voucher where ID_Voucher = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idVoucher);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getSoLuongVoucherByIDHoaDon(String maHoaDon) {
        int idVoucher = getIdFromName("HoaDon", "MaHoaDon1", "ID_Voucher", maHoaDon);
        sql = "select SoLuong from Voucher where ID_Voucher = ?";

        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, idVoucher);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateVoucherSoLuongByMaHoaDon(String maHoaDon, int newSoLuong) {
        int idVoucher = getIdFromName("HoaDon", "MaHoaDon1", "ID_Voucher", maHoaDon);
        String sql = "UPDATE Voucher SET SoLuong = ? WHERE ID_Voucher = ?";
        try {
            ps = c.prepareStatement(sql);
            ps.setInt(1, newSoLuong);
            ps.setInt(2, idVoucher);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //DTNH
        public ArrayList<Model_HoaDon02> fillCage(){
            sql = "select TongTienThanhToan, Ngaytao from HoaDon where TrangThai = 1";
            ArrayList<Model_HoaDon02> md2 = new ArrayList<>();
            try {
                ps = c.prepareStatement(sql);
                rs = ps.executeQuery();
                while (rs.next()) {                
                    int tongtien = rs.getInt(1);
                    String ngaytao = rs.getString(2);
                    md2.add(new Model_HoaDon02(tongtien, ngaytao));    
                }
                return md2;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

}
