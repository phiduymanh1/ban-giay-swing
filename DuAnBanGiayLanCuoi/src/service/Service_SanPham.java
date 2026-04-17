package service;

import model.Model_SanPham;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.xmlbeans.impl.xb.xmlconfig.NamespaceList.Member2.Item;
import util.DBConnect;
import view.View_SanPham;

public class Service_SanPham {

    private Connection c = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;
    private String sql = null;

    public Service_SanPham() {
        c = DBConnect.getConnection();
    }

//    public ArrayList<Model_SanPham> getAll() {
//        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
//        sql = "select MaSanPham,TenSanPham,dmsp.TenDanhMuc as DanhMucSanPham ,ncc.TenNhaCungCap as NhaCungCap,sp.TrangThai as TrangThai from SanPham sp\n"
//                + "join NhaCungCap ncc on ncc.ID_NhaCungCap = sp.ID_NhaCungCap\n"
//                + "join DanhMucSanPham dmsp on dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham";
//        try {
//            ps = c.prepareStatement(sql);
//            rs = ps.executeQuery();
//            while (rs.next()) {
//                String masanpham = rs.getString(1);
//                String tensanpham = rs.getString(2);
//                String danhmuc = rs.getString(3);
//                String nhacungcap = rs.getString(4);
//                boolean trangthai = rs.getBoolean(5);
//
//                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, nhacungcap, trangthai);
//                lstsp.add(model_SanPham);
//            }
//            return lstsp;
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//    }
//    
    public ArrayList<Model_SanPham> getAll() {
        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
        sql = "SELECT \n"
                + "    sp.MaSanPham,\n"
                + "    sp.TenSanPham,\n"
                + "    dmsp.TenDanhMuc AS DanhMucSanPham,\n"
                + "    ISNULL(SUM(SanPhamChiTiet.SoLuong), 0) AS SoLuong, -- Nếu không có số lượng, mặc định là 0\n"
                + "    ncc.TenNhaCungCap AS NhaCungCap,\n"
                + "    sp.TrangThai AS TrangThai\n"
                + "FROM \n"
                + "    SanPham sp\n"
                + "LEFT JOIN \n"
                + "    NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap\n"
                + "LEFT JOIN \n"
                + "    DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham\n"
                + "LEFT JOIN \n"
                + "    SanPhamChiTiet ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham\n"
                + "GROUP BY \n"
                + "    sp.MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc, ncc.TenNhaCungCap, sp.TrangThai;";
        try {
            c = DBConnect.getConnection();
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String masanpham = rs.getString(1);
                String tensanpham = rs.getString(2);
                String danhmuc = rs.getString(3);
                int soLuong = rs.getInt(4);
                String nhacungcap = rs.getString(5);
                boolean trangthai = rs.getBoolean(6);

                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, soLuong, nhacungcap, trangthai);
                lstsp.add(model_SanPham);
//                System.out.println(model_SanPham.getTensanpham() + " - Số lượng: " + model_SanPham.getSoLuong());
            }
            return lstsp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<String> getNameSP() {
        ArrayList<String> lstsp = new ArrayList<>();
        sql = "Select TenSanPham from sanpham";
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lstsp.add(rs.getString(1));
            }
            return lstsp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<Model_SanPham> getNameSpCbb() {
        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
        sql = "Select TenSanPham from sanpham";
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Model_SanPham model = new Model_SanPham();
                model.setTensanpham(rs.getString(1));
                lstsp.add(model);
            }
            return lstsp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<Model_SanPham> getNameSpChon() {
        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
        String sql = "SELECT MaSanPham,TenSanPham,DanhMucSanPham.TenDanhMuc, NhaCungCap.TenNhaCungCap, ID_SanPham\n"
                + "FROM SanPham \n"
                + "left join DanhMucSanPham on DanhMucSanPham.ID_DanhMuc = SanPham.ID_DanhMucSanPham \n"
                + "left join NhaCungCap on NhaCungCap.ID_NhaCungCap = SanPham.ID_NhaCungCap";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String masanpham = rs.getString(1);
                String tensanpham = rs.getString(2);
                String danhmuc = rs.getString(3);
                String nhaCungCap = rs.getString(4);
                int idSp = rs.getInt(5);
                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, nhaCungCap, idSp);
                lstsp.add(model_SanPham);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lstsp;
    }

    public ArrayList<String> getDanhMuc() {
        sql = "select TenDanhMuc from DanhMucSanPham";
        ArrayList<String> list = new ArrayList<>();
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String tendanhmuc = rs.getString(1);
                list.add(tendanhmuc);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<String> getNhaCungCap() {
        sql = "select TenNhaCungCap from NhaCungCap";
        ArrayList<String> lst = new ArrayList<>();
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String tennhacungcap = rs.getString(1);
                lst.add(tennhacungcap);
            }
            return lst;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private int getIdFromName(String tableName, String nameColumn, String idColumn, String name) {
        sql = "SELECT " + idColumn + " FROM " + tableName + " WHERE " + nameColumn + " = ?";
        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, name);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(idColumn);
            } else {
                JOptionPane.showMessageDialog(null, "Bạn chưa chọn danh mục", "", JOptionPane.WARNING_MESSAGE);
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public boolean addSanPham(String tenSanPham, String tenDanhMucSanPham, String tenNhaCungCap, boolean trangThai) {
        int idDanhMucSanPham = getIdFromName("DanhMucSanPham", "TenDanhMuc", "ID_DanhMuc", tenDanhMucSanPham);
        int idNhaCungCap = getIdFromName("NhaCungCap", "TenNhaCungCap", "ID_NhaCungCap", tenNhaCungCap);

        if (idDanhMucSanPham == -1 || idNhaCungCap == -1) {
            return false;  // Không tìm thấy ID danh mục hoặc nhà cung cấp
        }

        sql = "INSERT INTO SanPham ( TenSanPham, ID_DanhMucSanPham, ID_NhaCungCap, TrangThai) "
                + "VALUES ( ?, ?, ?, ?)";

        try {
            ps = c.prepareStatement(sql);
//            ps.setString(1, maSanPham);
            ps.setString(1, tenSanPham);
            ps.setInt(2, idDanhMucSanPham);
            ps.setInt(3, idNhaCungCap);
            ps.setBoolean(4, trangThai);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//    public boolean updateSanPham(String maSanPham, String tenSanPham, String tenDanhMucSanPham, String tenNhaCungCap, boolean trangThai) {
//        int idDanhMucSanPham = getIdFromName("DanhMucSanPham", "TenDanhMuc", "ID_DanhMuc", tenDanhMucSanPham);
//        int idNhaCungCap = getIdFromName("NhaCungCap", "TenNhaCungCap", "ID_NhaCungCap", tenNhaCungCap);
//
//        if (idDanhMucSanPham == -1 || idNhaCungCap == -1) {
//            return false;
//        }
//
//        sql = "UPDATE SanPham SET TenSanPham = ?, ID_DanhMucSanPham = ?, ID_NhaCungCap = ?, TrangThai = ? WHERE MaSanPham = ?";
//
//        try {
//            ps = c.prepareStatement(sql);
//            ps.setString(1, tenSanPham);
//            ps.setInt(2, idDanhMucSanPham);
//            ps.setInt(3, idNhaCungCap);
//            ps.setBoolean(4, trangThai);
//            ps.setString(5, maSanPham);
//
//            int rowsAffected = ps.executeUpdate();
//            return rowsAffected > 0;
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
    public boolean updateSanPham(String maSanPham, String tenSanPham, String tenDanhMucSanPham, String tenNhaCungCap, boolean trangThai) {
        int idDanhMucSanPham = getIdFromName("DanhMucSanPham", "TenDanhMuc", "ID_DanhMuc", tenDanhMucSanPham);
        int idNhaCungCap = getIdFromName("NhaCungCap", "TenNhaCungCap", "ID_NhaCungCap", tenNhaCungCap);

        if (idDanhMucSanPham == -1 || idNhaCungCap == -1) {
            return false;
        }

        sql = "UPDATE SanPham SET TenSanPham = ?, ID_DanhMucSanPham = ?, ID_NhaCungCap = ?, TrangThai = ? WHERE MaSanPham = ?";

        try {
            c.setAutoCommit(false);
            ps = c.prepareStatement(sql);
            ps.setString(1, tenSanPham);
            ps.setInt(2, idDanhMucSanPham);
            ps.setInt(3, idNhaCungCap);
            ps.setBoolean(4, trangThai);
            ps.setString(5, maSanPham);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                sql = "UPDATE SanPhamChiTiet SET TrangThai = ? WHERE ID_SanPham = (SELECT ID_SanPham FROM SanPham WHERE MaSanPham = ?)";
                ps = c.prepareStatement(sql);
                ps.setBoolean(1, trangThai);
                ps.setString(2, maSanPham);
                ps.executeUpdate();
            }

            c.commit();
            return rowsAffected > 0;
        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void updateSanPhamChiTietStatus(String maSanPham, boolean trangThai) {
        String updateChiTietSql = "UPDATE SanPhamChiTiet SET TrangThai = ? WHERE ID_SanPham = ?";
        try {
            ps = c.prepareStatement(updateChiTietSql);
            ps.setBoolean(1, trangThai);
            ps.setString(2, maSanPham);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Model_SanPham checkTrungMaSanPham(String maForm) {

        sql = "select MaSanPham, TenSanPham, DanhMucSanPham, NhaCungCap, TrangThai from V_SanPham where MaSanPham = ?";
        Model_SanPham msp = null;
        try {
            ps = c.prepareStatement(sql);
            ps.setObject(1, maForm);
            rs = ps.executeQuery();
            while (rs.next()) {
                String masanpham = rs.getString(1);
                String tensanpham = rs.getString(2);
                String danhmuc = rs.getString(3);
                String nhacungcap = rs.getString(4);
                boolean trangthai = rs.getBoolean(5);

                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, nhacungcap, trangthai);
                msp = model_SanPham;
            }
            return msp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ArrayList<Model_SanPham> timKiem(String tenSP) {
        ArrayList lstsp = new ArrayList<>();
        sql = """
              select MaSanPham,sp.TenSanPham,dmsp.TenDanhMuc as DanhMucSanPham, coalesce(spct.SoLuong,0) ,ncc.TenNhaCungCap as NhaCungCap,sp.TrangThai as TrangThai, sp.ID_SanPham from SanPham sp
                left join NhaCungCap ncc on ncc.ID_NhaCungCap = sp.ID_NhaCungCap
                left join DanhMucSanPham dmsp on dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
                left join SanPhamChiTiet as spct on spct.ID_SanPhamChiTiet = sp.ID_SanPham 
                where sp.TenSanPham like ?
              """;
        try {
            ps = c.prepareStatement(sql);
            ps.setObject(1, "%" + tenSP + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                String masanpham = rs.getString(1);
                String tensanpham = rs.getString(2);
                String danhmuc = rs.getString(3);
                int soluong = rs.getInt(4);
                String nhacungcap = rs.getString(5);
                boolean trangthai = rs.getBoolean(6);
                int idSanPham = rs.getInt(7);

                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, soluong, nhacungcap, trangthai, idSanPham);
                lstsp.add(model_SanPham);
            }
            return lstsp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

//    Loc
//    public ArrayList<Model_SanPham> getSanPhamLoc(int danhMuccbb, int nhaCungCapcbb, int trangThaicbb) {
//        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
//        StringBuilder sql = new StringBuilder("""
//select MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc as DanhMucSanPham,SanPhamChiTiet.SoLuong, ncc.TenNhaCungCap as NhaCungCap, sp.TrangThai as TrangThai 
//from SanPham sp
//inner join NhaCungCap ncc on ncc.ID_NhaCungCap = sp.ID_NhaCungCap
//inner join DanhMucSanPham dmsp on dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
//left join SanPhamChiTiet on SanPhamChiTiet.ID_SanPham = sp.ID_SanPham
//where 1 = 1""");
//
//        if (danhMuccbb != 0) {
//            sql.append(" and dmsp.ID_DanhMuc = ").append(danhMuccbb);
//        }
//        if (nhaCungCapcbb != 0) {
//            sql.append(" and ncc.ID_NhaCungCap = ").append(nhaCungCapcbb);
//        }
//        if (trangThaicbb == 1) {
//            sql.append(" and sp.TrangThai = 1");
//        } else if (trangThaicbb == 2) {
//            sql.append(" and sp.TrangThai = 0");
//        }
//
//        try (PreparedStatement ps = c.prepareStatement(sql.toString()); ResultSet rs = ps.executeQuery()) {
//            while (rs.next()) {
//                String masanpham = rs.getString("MaSanPham");
//                String tensanpham = rs.getString("TenSanPham");
//                String danhmuc = rs.getString("DanhMucSanPham");
//                int soLuong = rs.getInt("soLuong");
//                String nhacungcap = rs.getString("NhaCungCap");
//                boolean trangthai = rs.getBoolean("TrangThai");
//
//                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, soLuong, nhacungcap, trangthai);
//                lstsp.add(model_SanPham);
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return null;
//        }
//        return lstsp;
//    }
    public ArrayList<Model_SanPham> getSanPhamLoc(int danhMuccbb, int nhaCungCapcbb, int trangThaicbb) {
        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
      	SELECT 
            sp.MaSanPham, 
            sp.TenSanPham, 
            dmsp.TenDanhMuc AS DanhMucSanPham, 
            SUM(SanPhamChiTiet.SoLuong) AS TongSoLuong, 
            ncc.TenNhaCungCap AS NhaCungCap, 
            sp.TrangThai AS TrangThai
        FROM 
            SanPham sp
        INNER JOIN 
            NhaCungCap ncc 
            ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap
        INNER JOIN 
            DanhMucSanPham dmsp 
            ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham
        LEFT JOIN 
            SanPhamChiTiet 
            ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham
        WHERE 
            1 = 1""");

        // Điều kiện lọc
        if (danhMuccbb != 0) {
            sql.append(" AND dmsp.ID_DanhMuc = ").append(danhMuccbb);
        }
        if (nhaCungCapcbb != 0) {
            sql.append(" AND ncc.ID_NhaCungCap = ").append(nhaCungCapcbb);
        }
        if (trangThaicbb == 1) {
            sql.append(" AND sp.TrangThai = 1");
        } else if (trangThaicbb == 2) {
            sql.append(" AND sp.TrangThai = 0");
        }

        // Thêm GROUP BY
        sql.append("""
        GROUP BY 
            sp.MaSanPham, 
            sp.TenSanPham, 
            dmsp.TenDanhMuc, 
            ncc.TenNhaCungCap, 
            sp.TrangThai
    """);

        try (PreparedStatement ps = c.prepareStatement(sql.toString()); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String masanpham = rs.getString("MaSanPham");
                String tensanpham = rs.getString("TenSanPham");
                String danhmuc = rs.getString("DanhMucSanPham");
                int tongSoLuong = rs.getInt("TongSoLuong"); // Tổng số lượng thay vì số lượng chi tiết
                String nhacungcap = rs.getString("NhaCungCap");
                boolean trangthai = rs.getBoolean("TrangThai");

                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, tongSoLuong, nhacungcap, trangthai);
                lstsp.add(model_SanPham);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
        return lstsp;
    }

    // get tenSanPham
    public ArrayList<String> getTenSanPham() {
        sql = "select TenSanPham from SanPham";
        ArrayList<String> list = new ArrayList<>();
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String tensp = rs.getString(1);
                list.add(tensp);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //k cần
    public Map<Integer, String> getSanPham() {
        String sql = "SELECT ID_SanPham, TenSanPham FROM SanPham";
        Map<Integer, String> map = new HashMap<>();
        try {
            ps = c.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("ID_SanPham");
                String tenSanPham = rs.getString("TenSanPham");
                map.put(id, tenSanPham); // Lưu vào Map với ID làm key và Tên làm value
            }
            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Model_SanPham checkTrungTenSanPham(String tentr) {

        sql = "select MaSanPham, TenSanPham, DanhMucSanPham, NhaCungCap, TrangThai from V_SanPham where TenSanPham = ?";
        Model_SanPham msp = null;
        try {
            ps = c.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String masanpham = rs.getString(1);
                String tensanpham = rs.getString(2);
                String danhmuc = rs.getString(3);
                String nhacungcap = rs.getString(4);
                boolean trangthai = rs.getBoolean(5);

                Model_SanPham model_SanPham = new Model_SanPham(masanpham, tensanpham, danhmuc, nhacungcap, trangthai);
                msp = model_SanPham;
            }
            return msp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    
    //update check trùng tên sản phẩm
    public boolean checkTrungTenUpdate(String tenSanPham) {
        ArrayList<Model_SanPham> lstsp = new ArrayList<>();
        sql = "SELECT \n" +
"                    sp.MaSanPham,\n" +
"                    sp.TenSanPham,\n" +
"                   dmsp.TenDanhMuc AS DanhMucSanPham,\n" +
"                    ISNULL(SUM(SanPhamChiTiet.SoLuong), 0) AS SoLuong,\n" +
"                   ncc.TenNhaCungCap AS NhaCungCap,\n" +
"                  sp.TrangThai AS TrangThai\n" +
"                FROM \n" +
"                    SanPham sp\n" +
"                LEFT JOIN \n" +
"                   NhaCungCap ncc ON ncc.ID_NhaCungCap = sp.ID_NhaCungCap\n" +
"                LEFT JOIN \n" +
"                   DanhMucSanPham dmsp ON dmsp.ID_DanhMuc = sp.ID_DanhMucSanPham\n" +
"                LEFT JOIN \n" +
"                  SanPhamChiTiet ON SanPhamChiTiet.ID_SanPham = sp.ID_SanPham\n" +
"				  where sp.TenSanPham = ? \n" +
"                GROUP BY\n" +
"                   sp.MaSanPham, sp.TenSanPham, dmsp.TenDanhMuc, ncc.TenNhaCungCap, sp.TrangThai";
        try {
            c = DBConnect.getConnection();
            ps = c.prepareStatement(sql);
            ps.setString(1, tenSanPham);
            rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean checkTrungTenAndDanhMuc(String tenSp, int idDanhMuc, int idNhaCungCap) {
        String sql = "SELECT COUNT(*) FROM SanPham WHERE TenSanPham = ? AND ID_DanhMucSanPham = ? AND ID_NhaCungCap =?";
        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, tenSp);  // Set tên sản phẩm
            ps.setInt(2, idDanhMuc); // Set ID danh mục
            ps.setInt(3, idNhaCungCap);
//        ps.setObject(4, TrangThai);

            System.out.println("Executing query: " + sql + " with " + tenSp + " and " + idDanhMuc);  // In ra để debug

            rs = ps.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);  // Đếm số bản ghi trả về
                System.out.println("Count from SQL: " + count);  // In ra số lượng kết quả đếm được
                return count > 0;  // Nếu count > 0 có nghĩa là sản phẩm đã tồn tại
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false; // Không tìm thấy sản phẩm trùng
    }

    public List<Model_SanPham> getIdNccAndIdDm() {

        List<Model_SanPham> list = new ArrayList<>();
        String sql = "select TenSanPham, ID_DanhMucSanPham, ID_NhaCungCap from SanPham";

        try {
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tensp = rs.getString(1);
                int idDanhMuc = rs.getInt(2);
                int idNhaCungCap = rs.getInt(3);
                list.add(new Model_SanPham(tensp, idNhaCungCap, idDanhMuc));
            }
        } catch (Exception e) {
            System.out.println("lỗi gọi tên, id danh mục, id nhà cung cấp" + e);
        }
        return list;
    }

    public static void main(String[] args) {
        Service_SanPham repo = new Service_SanPham();
        List<Model_SanPham> list = repo.getIdNccAndIdDm();
        for (Model_SanPham x : list) {
            System.out.println(x.getId_DanhMucSanPham());
        }
    }
}
