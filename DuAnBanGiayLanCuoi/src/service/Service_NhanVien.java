/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import model.Model_KhachHang;
import model.Model_NhanVien;
import util.DBConnect;

public class Service_NhanVien {

    private Connection con = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;
    private String sql = null;

    public Service_NhanVien() {
        con = DBConnect.getConnection();
    }

    public ArrayList<String> getTenNhanVien() {
        sql = "select tenNhanVien from NhanVien where TrangThai = 1";
        ArrayList<String> lstnv = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ten = rs.getString(1);
                lstnv.add(ten);
            }
            return lstnv;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean checkTrungUsers(String user) {
        con = DBConnect.getConnection();
        String sql = "select TenDangNhap from NhanVien where TenDangNhap = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, user);
            rs = ps.executeQuery();

            return rs.next();
        } catch (Exception e) {
            System.out.println("Lỗi validate trùng tài khoản");
        }
        return false;
    }

    public ArrayList<Model_NhanVien> getNhanVienDangHoatDong() {
        ArrayList<Model_NhanVien> listkh = new ArrayList<>();
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,Email,MatKhau,SoDienThoai,chucVu,TrangThai, GioiTinh,NgaySinh from NhanVien where TrangThai = 1";
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten, tenDn, email, mk, sdt, cv;
                boolean gt, tt;
                Date ns;
                ma = rs.getString(1);
                ten = rs.getString(2);
                tenDn = rs.getString(3);
                email = rs.getString(4);
                mk = rs.getString(5);
                sdt = rs.getString(6);
                cv = rs.getString(7);
                tt = rs.getBoolean(8);
                gt = rs.getBoolean(9);
                ns = rs.getDate(10);
                Model_NhanVien model_NhanVien = new Model_NhanVien(ma, ten, tenDn, email, mk, sdt, cv, tt, gt, ns);
                listkh.add(model_NhanVien);
            }
            return listkh;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Model_NhanVien> getAll() {
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh from NhanVien";
        ArrayList<Model_NhanVien> list = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten, tk, mk, email, sdt, cv;
                boolean tt, gt;
                Date ns;
                ma = rs.getString(1);
                ten = rs.getString(2);
                tk = rs.getString(3);
                mk = rs.getString(4);
                email = rs.getString(5);
                sdt = rs.getString(6);
                cv = rs.getString(7);
                tt = rs.getBoolean(8);
                gt = rs.getBoolean(9);
                ns = rs.getDate(10);
                Model_NhanVien nv = new Model_NhanVien(ma, ten, tk, mk, email, sdt, cv, tt, gt, ns);
                list.add(nv);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int them(Model_NhanVien nv) {
        sql = "insert into NhanVien(TenNhanVien,TenDangNhap,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh) values(?,?,?,?,?,?,?,?)";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, nv.getTenNhanVien());
            ps.setObject(2, nv.getTenDangNhap());
            ps.setObject(3, nv.getEmail());
            ps.setObject(4, nv.getSoDienThoai());
            ps.setObject(5, nv.getChucVu());
            ps.setObject(6, nv.isTrangThai());
            ps.setObject(7, nv.isGioiTinh());
            ps.setObject(8, nv.getNgaySinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    //không cần dùng
    public Model_NhanVien checkMa(String matr) {
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh from NhanVien where MaNhanVien = ?";
        Model_NhanVien nv = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten, tk, mk, email, sdt, cv;
                boolean tt, gt;
                Date ns;
                ma = rs.getString(1);
                ten = rs.getString(2);
                tk = rs.getString(3);
                mk = rs.getString(4);
                email = rs.getString(5);
                sdt = rs.getString(6);
                cv = rs.getString(7);
                tt = rs.getBoolean(8);
                gt = rs.getBoolean(9);
                ns = rs.getDate(10);
                nv = new Model_NhanVien(ma, ten, tk, mk, email, sdt, cv, tt, gt, ns);
            }
            return nv;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int Sua(String ma, Model_NhanVien nv) {
        sql = "update NhanVien set TenNhanVien = ?, TenDangNhap = ?, Email = ?, SoDienThoai = ?, ChucVu = ?, TrangThai = ?, GioiTinh = ?, NgaySinh = ? where MaNhanVien = ?";
        try {
            // MatKhau = ?,
            ps = con.prepareStatement(sql);
            ps.setObject(1, nv.getTenNhanVien());
            ps.setObject(2, nv.getTenDangNhap());
//            ps.setObject(3, nv.getMatKhau());

            ps.setObject(3, nv.getEmail());
            ps.setObject(4, nv.getSoDienThoai());
            ps.setObject(5, nv.getChucVu());
            ps.setObject(6, nv.isTrangThai());
            ps.setObject(7, nv.isGioiTinh());
            ps.setObject(8, nv.getNgaySinh());
            ps.setObject(9, ma);

            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int checkQuantity(String ma) {
        // Kiểm tra xem có "Quản lý" nào còn lại trong hệ thống không
        String checkSql = "SELECT COUNT(*) FROM NhanVien WHERE ChucVu = 'Quản lý' AND MaNhanVien != ?";
        try {
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setObject(1, ma);
            ResultSet checkRs = checkPs.executeQuery();
            if (checkRs.next() && checkRs.getInt(1) == 0) {
                // Nếu không có "Quản lý" còn lại trong hệ thống, không cho phép chuyển sang "Nhân viên"
                JOptionPane.showMessageDialog(null, "Bạn là quản lý duy nhất, không thể thành nhân viên", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return 0;  // Không thực hiện update
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
        return 1;  // Nếu kiểm tra qua, trả về 1 để thực hiện update
    }

//    public int Sua(String ma, Model_NhanVien nv) {
//// Kiểm tra xem đã có nhân viên nào là "Quản lý" hay chưa
//        if ("Nhân viên".equals(nv.getChucVu())) {
//            String checkSql = "SELECT COUNT(*) FROM NhanVien WHERE ChucVu = 'Quản lý' AND MaNhanVien != ?";
//            try {
//                PreparedStatement checkPs = con.prepareStatement(checkSql);
//                checkPs.setObject(1, ma);
//                ResultSet checkRs = checkPs.executeQuery();
//                if (checkRs.next() && checkRs.getInt(1) == 0) {
//                    // Nếu không có "Quản lý" còn lại trong hệ thống, không cho phép chuyển sang "Nhân viên"
//                    System.out.println("Không thể chuyển chức vụ thành 'Nhân viên' vì không còn nhân viên nào là 'Quản lý'.");
//                    JOptionPane.showMessageDialog(null, "Bạn là quản lý duy nhất, không thể thành nhân viên");
//                    return 0;  // Không thực hiện update
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//                return 0;
//            }
//        }
//        // Tiến hành cập nhật thông tin nếu không gặp vấn đề
//        String sql = "UPDATE NhanVien SET TenNhanVien = ?, TenDangNhap = ?, Email = ?, SoDienThoai = ?, "
//                + "ChucVu = ?, TrangThai = ?, GioiTinh = ?, NgaySinh = ? WHERE MaNhanVien = ?";
//        try {
//            ps = con.prepareStatement(sql);
//            ps.setObject(1, nv.getTenNhanVien());
//            ps.setObject(2, nv.getTenDangNhap());
//            ps.setObject(3, nv.getEmail());
//            ps.setObject(4, nv.getSoDienThoai());
//            ps.setObject(5, nv.getChucVu());
//            ps.setObject(6, nv.isTrangThai());
//            ps.setObject(7, nv.isGioiTinh());
//            ps.setObject(8, nv.getNgaySinh());
//            ps.setObject(9, ma);
//
//            return ps.executeUpdate();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//    public int Xoa(String ma) {
//        sql = "delete from NhanVien where MaNhanVien = ?";
//        try {
//            ps = con.prepareStatement(sql);
//            ps.setObject(1, ma);
//            return ps.executeUpdate();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
    public ArrayList<Model_NhanVien> timKiem(String tennv) {
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh from NhanVien where TenNhanVien like ?";
        ArrayList<Model_NhanVien> list = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, "%" + tennv + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten, tk, mk, email, sdt, cv;
                boolean tt, gt;
                Date ns;
                ma = rs.getString(1);
                ten = rs.getString(2);
                tk = rs.getString(3);
                mk = rs.getString(4);
                email = rs.getString(5);
                sdt = rs.getString(6);
                cv = rs.getString(7);
                tt = rs.getBoolean(8);
                gt = rs.getBoolean(9);
                ns = rs.getDate(10);

                Model_NhanVien nv = new Model_NhanVien(ma, ten, tk, mk, email, sdt, cv, tt, gt, ns);
                list.add(nv);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //tim theo sdt
    public ArrayList<Model_NhanVien> timKiemSdt(String soDienThoai) {
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh from NhanVien where SoDienThoai like ?";
        ArrayList<Model_NhanVien> list = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, "%" + soDienThoai + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten, tk, mk, email, sdt, cv;
                boolean tt, gt;
                Date ns;
                ma = rs.getString(1);
                ten = rs.getString(2);
                tk = rs.getString(3);
                mk = rs.getString(4);
                email = rs.getString(5);
                sdt = rs.getString(6);
                cv = rs.getString(7);
                tt = rs.getBoolean(8);
                gt = rs.getBoolean(9);
                ns = rs.getDate(10);

                Model_NhanVien nv = new Model_NhanVien(ma, ten, tk, mk, email, sdt, cv, tt, gt, ns);
                list.add(nv);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //lấy ra mã nhân viên theo tên
    public String getMaNhanVien(String tenNhanVien) {
        String sql = "select MaNhanVien from NhanVien where TenNhanVien = ?";
        String ma = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, tenNhanVien);
            rs = ps.executeQuery();
            while (rs.next()) {
                ma = rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ma;
    }

    public boolean checkTrungSoDienThoai(String sdt) {
        String sql = "SELECT SoDienThoai FROM NhanVien WHERE SoDienThoai = ? "
                + "UNION "
                + "SELECT SoDienThoai FROM KhachHang WHERE SoDienThoai = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, sdt);
            ps.setString(2, sdt);
            rs = ps.executeQuery();

            return rs.next();  // Nếu có kết quả thì trả về true (số điện thoại tồn tại)

        } catch (Exception e) {
            System.out.println("Số điện thoại đã được sử dụng");
        }
        return false; // Số điện thoại tồn tại trong ít nhất một bảng
    }

    public boolean checkEmail(String email) {
        // Kết nối cơ sở dữ liệu
        con = DBConnect.getConnection();
        try {
            String sqlCheck = "SELECT email FROM NhanVien WHERE email = ?";
            PreparedStatement ps = con.prepareStatement(sqlCheck);

            // Đặt giá trị cho tham số
            ps.setString(1, email);

            // Thực thi truy vấn và kiểm tra kết quả
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true; // Email đã tồn tại
            }
        } catch (Exception e) {
            System.out.println("lỗi check trùng email nhân viên" +e);
        }
        return false; // Email chưa tồn tại
    }

}
