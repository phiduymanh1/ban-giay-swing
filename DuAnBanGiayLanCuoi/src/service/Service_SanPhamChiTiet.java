/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import model.Model_SanPhamChiTiet;
import java.sql.*;
import java.util.ArrayList;
import model.Model_SPCTBanHang;
import model.Model_SanPham;
import util.DBConnect;

/**
 *
 * @author Admin
 */
public class Service_SanPhamChiTiet {

    Connection conn;
    PreparedStatement ps;
    ResultSet rs;
    String sql;

    public ArrayList<Model_SanPhamChiTiet> getAll(int sizeCbo, int mauCbo, int chatLieuCbo, int sanPhamCbo) {
        ArrayList<Model_SanPhamChiTiet> list = new ArrayList<>();
        try {
            conn = DBConnect.getConnection();
            StringBuilder sql = new StringBuilder("""
                  select 
                  	 spct.MaSanPhamChiTiet, spct.TenSanPham, spct.SoLuong, spct.Gia,
                  	m.TenMau, s.TenSize, c.TenChatLieu, d.TenDeGiay,
                  	spct.TrangThai,sp.TenSanPham, spct.ID_SanPhamChiTiet, sp.MaSanPham
                  from SanPhamChiTiet spct
                  left join SanPham sp on spct.ID_SanPham = sp.ID_SanPham
                  left join Mau M ON spct.ID_Mau = M.ID_Mau
                  left join Size S on spct.ID_Size = S.ID_Size
                  left join ChatLieu C  on spct.ID_ChatLieu = c.ID_ChatLieu
                  left join DeGiay D  on spct.ID_DeGiay = D.ID_DeGiay
                    where 1 = 1""");
            if (sanPhamCbo != 0) {
                sql.append(" and spct.id_sanpham = ").append(sanPhamCbo);
            }
            if (mauCbo != 0) {
                sql.append(" and spct.id_mau = ").append(mauCbo);
            }
            if (sizeCbo != 0) {
                sql.append(" and spct.id_size = ").append(sizeCbo);
            }
            if (chatLieuCbo != 0) {
                sql.append(" and spct.id_chatlieu =").append(chatLieuCbo);
            }

            ps = conn.prepareStatement(sql.toString());
            rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt(11);
                String ma = rs.getString(1);
                String ten = rs.getString(2);
                int soLuong = rs.getInt(3);
                int gia = rs.getInt(4);
                String mau = rs.getString(5);
                String size = rs.getString(6);
                String chatlieu = rs.getString(7);
                String degiay = rs.getString(8);
                boolean trangthai = rs.getBoolean(9);
                String tensanpham = rs.getString(10);
                String masanpham = rs.getString(12);

                Model_SanPhamChiTiet spct = new Model_SanPhamChiTiet(id, ma, ten, soLuong, gia, mau, size, chatlieu, degiay, trangthai, tensanpham, masanpham);
                list.add(spct);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public int them(Model_SanPhamChiTiet spct, int mau, int size, int chatLieu, int deGiay, int sanPham) {
        try {
            conn = DBConnect.getConnection();
            sql = """
                  insert into SanPhamChiTiet
                        	(TenSanPham,SoLuong,Gia,ID_Mau,ID_Size,ID_ChatLieu,ID_DeGiay,TrangThai,ID_SanPham)
                        values 
                        	( ?, ?, ?, ?, ?, ?, ?, ?, ?)""";

            ps = conn.prepareStatement(sql);

            ps.setString(1, spct.getTenSanPhamChiTiet());
            ps.setInt(2, spct.getSoLuong());
            ps.setInt(3, spct.getGia());
            ps.setInt(4, mau);
            ps.setInt(5, size);
            ps.setInt(6, chatLieu);
            ps.setInt(7, deGiay);
            ps.setBoolean(8, spct.isTrangThai());
            ps.setInt(9, sanPham);

            return ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int sua(Model_SanPhamChiTiet spct, int mau, int size, int chatLieu, int deGiay, int sanPham) {
        try {
            conn = DBConnect.getConnection();
            sql = """
                  update SanPhamChiTiet
                        	set TenSanPham = ?,SoLuong=?,Gia=?,ID_Mau=?,ID_Size=?,ID_ChatLieu=?,ID_DeGiay=?,TrangThai=?,ID_SanPham=?
                  where ID_SanPhamChiTiet = ?
                       """;

            ps = conn.prepareStatement(sql);

            ps.setString(1, spct.getTenSanPhamChiTiet());
            ps.setInt(2, spct.getSoLuong());
            ps.setInt(3, spct.getGia());
            ps.setInt(4, mau);
            ps.setInt(5, size);
            ps.setInt(6, chatLieu);
            ps.setInt(7, deGiay);
            ps.setBoolean(8, spct.isTrangThai());
            ps.setInt(9, sanPham);
            ps.setInt(10, spct.getId());

            return ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean checkMaSPCT(String matr) {
        sql = """
                  select *
                  from SanPhamChiTiet 
                    where MaSanPhamChiTiet = ?""";
        try {
            ps = conn.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            if (rs.next()) {
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return true;
    }

    public ArrayList<Model_SPCTBanHang> getAllSPBanHang() {
        ArrayList<Model_SPCTBanHang> list = new ArrayList<>();
        try {
            conn = DBConnect.getConnection();
            StringBuilder sql = new StringBuilder("""
                  select 
                  	spct.MaSanPhamChiTiet, spct.TenSanPham, spct.SoLuong, spct.Gia,
                  	 m.TenMau, s.TenSize, c.TenChatLieu, d.TenDeGiay,
                  	gg.PhanTramGiamGia, sp.MaSanPham
                  from SanPhamChiTiet spct
                  left join SanPham sp on spct.ID_SanPham = sp.ID_SanPham
                  left join Mau M ON spct.ID_Mau = M.ID_Mau
                  left join Size S on spct.ID_Size = S.ID_Size
                  left join ChatLieu C  on spct.ID_ChatLieu = c.ID_ChatLieu
                  left join DeGiay D  on spct.ID_DeGiay = D.ID_DeGiay
                  left join GiamGia gg on spct.ID_GiamGia = gg.ID_GiamGia
                    where spct.TrangThai = 1""");

            ps = conn.prepareStatement(sql.toString());
            rs = ps.executeQuery();

            while (rs.next()) {
                String ma = rs.getString(1);
                String ten = rs.getString(2);
                int soLuong = rs.getInt(3);
                int gia = rs.getInt(4);
                String mau = rs.getString(5);
                String size = rs.getString(6);
                String chatlieu = rs.getString(7);
                String degiay = rs.getString(8);
                double phanTram = rs.getDouble(9);
                String maSanPham = rs.getString(10);

                list.add(new Model_SPCTBanHang(ma, ten, soLuong, gia, mau, size, chatlieu, degiay, phanTram, maSanPham));
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void updateSoLuongSanPhamChiTiet(String maSanPhamChiTiet, int newSoLuong) {
        String sql = "UPDATE SanPhamChiTiet SET SoLuong = ? WHERE MaSanPhamChiTiet = ?";
        try {
            conn = DBConnect.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, newSoLuong);
            ps.setString(2, maSanPhamChiTiet);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();

        }
    }

    public int getSoLuongSanPhamChiTiet(String maSanPhamChiTiet) {
        String sql = "select SoLuong from SanPhamChiTiet WHERE MaSanPhamChiTiet = ?";
        try {
            conn = DBConnect.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSanPhamChiTiet);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getInt("SoLuong");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double getGiaSanPhamChiTiet(String maSanPhamChiTiet) {
        String sql = "select Gia from SanPhamChiTiet WHERE MaSanPhamChiTiet = ?";
        try {
            conn = DBConnect.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSanPhamChiTiet);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getDouble("Gia");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;

    }

    public double getPhanTramGiamGia(String maSanPhamChiTiet) {
        String sql = "select gg.PhanTramGiamGia from SanPhamChiTiet spct\n"
                + "join GiamGia gg on gg.ID_GiamGia = spct.ID_GiamGia\n"
                + "where MaSanPhamChiTiet = ?";
        try {
            conn = DBConnect.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSanPhamChiTiet);
            rs = ps.executeQuery();
            while (rs.next()) {
                return rs.getDouble("PhanTramGiamGia");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean getTrangThaiSanPham(int sanPhamIndex) {
        String sql = "SELECT TrangThai FROM SanPham WHERE ID_SanPham = ?";
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, sanPhamIndex);
            rs = ps.executeQuery();

            if (rs.next()) {
                // In giá trị trạng thái trước khi trả về
                boolean trangThai = rs.getBoolean("TrangThai");
                int trangThaiInt = rs.getInt("TrangThai"); // Dùng để kiểm tra vì ở sql giá trị là 1 or 0
                System.out.println("Trạng thái từ DB (boolean): " + trangThai);
                System.out.println("Trạng thái từ DB (int): " + trangThaiInt);
                return trangThai; // Trả về giá trị boolean
            } else {
                System.out.println("Không tìm thấy sản phẩm với ID: " + sanPhamIndex);
                return false;//không tìm thấy trạng thái của id
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Model_SPCTBanHang> searchSPBanHang(String tenSearch) {
        ArrayList<Model_SPCTBanHang> list = new ArrayList<>();
        try {
            conn = DBConnect.getConnection();
            StringBuilder sql = new StringBuilder("""
                                  select 
                                    spct.MaSanPhamChiTiet, spct.TenSanPham, spct.SoLuong, spct.Gia,
                                    	 m.TenMau, s.TenSize, c.TenChatLieu, d.TenDeGiay,
                                    	gg.PhanTramGiamGia
                                    from SanPhamChiTiet spct
                                    left join SanPham sp on spct.ID_SanPhamChiTiet = sp.ID_SanPham
                                    left join Mau M ON spct.ID_Mau = M.ID_Mau
                                    left join Size S on spct.ID_Size = S.ID_Size
                                    left join ChatLieu C  on spct.ID_ChatLieu = c.ID_ChatLieu
                                    left join DeGiay D  on spct.ID_DeGiay = D.ID_DeGiay
                                     left join GiamGia gg on spct.ID_GiamGia = gg.ID_GiamGia
                                      where spct.TrangThai = 1 and spct.TenSanPham like ? """);

            ps = conn.prepareStatement(sql.toString());
            ps.setString(1, "%" + tenSearch + "%");
            rs = ps.executeQuery();

            while (rs.next()) {
                String ma = rs.getString(1);
                String ten = rs.getString(2);
                int soLuong = rs.getInt(3);
                int gia = rs.getInt(4);
                String mau = rs.getString(5);
                String size = rs.getString(6);
                String chatlieu = rs.getString(7);
                String degiay = rs.getString(8);
                double phanTram = rs.getDouble(9);

                list.add(new Model_SPCTBanHang(ma, ten, soLuong, gia, mau, size, chatlieu, degiay, phanTram));
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean checkTrungBienTheSpct(String tenSP, String mau, String chatLieu, String deGiay, String Size) {

        sql = "	  SELECT 1 FROM SanPhamChiTiet spt \n"
                + "                          JOIN SanPham sp ON spt.ID_SanPham = sp.ID_SanPham \n"
                + "                          JOIN Mau m ON spt.ID_Mau = m.ID_Mau \n"
                + "						  JOIN ChatLieu cl on spt.ID_ChatLieu = cl.ID_ChatLieu\n"
                + "						  JOIN DeGiay dg on spt.ID_DeGiay = dg.ID_DeGiay\n"
                + "						  JOIN Size s on spt.ID_Size = s.ID_Size\n"
                + "                          WHERE sp.TenSanPham = ? AND m.TenMau = ? and cl.TenChatLieu = ? and dg.TenDeGiay = ? and s.TenSize = ?";
        try {
            ps = conn.prepareStatement(sql);
            ps.setObject(1, tenSP);
            ps.setObject(2, mau);
            ps.setObject(3, chatLieu);
            ps.setObject(4, deGiay);
            ps.setObject(5, Size);

            rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<Model_SanPhamChiTiet> timKiemChiTiet(String tenSP) {
        ArrayList lstsp = new ArrayList<>();
        sql = "select \n"
                + "                  	 spct.MaSanPhamChiTiet, spct.TenSanPham, spct.SoLuong, spct.Gia,\n"
                + "                  	m.TenMau, s.TenSize, c.TenChatLieu, d.TenDeGiay,\n"
                + "                  	spct.TrangThai,sp.TenSanPham, spct.ID_SanPhamChiTiet, sp.MaSanPham\n"
                + "                  from SanPhamChiTiet spct\n"
                + "                  left join SanPham sp on spct.ID_SanPham = sp.ID_SanPham\n"
                + "                  left join Mau M ON spct.ID_Mau = M.ID_Mau\n"
                + "                  left join Size S on spct.ID_Size = S.ID_Size\n"
                + "                  left join ChatLieu C  on spct.ID_ChatLieu = c.ID_ChatLieu\n"
                + "                  left join DeGiay D  on spct.ID_DeGiay = D.ID_DeGiay\n"
                + "				  where sp.TenSanPham like ?";
        try {
            ps = conn.prepareStatement(sql);
            ps.setObject(1, "%" + tenSP + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt(11);
                String ma = rs.getString(1);
                String ten = rs.getString(2);
                int soLuong = rs.getInt(3);
                int gia = rs.getInt(4);
                String mau = rs.getString(5);
                String size = rs.getString(6);
                String chatlieu = rs.getString(7);
                String degiay = rs.getString(8);
                boolean trangthai = rs.getBoolean(9);
                String tensanpham = rs.getString(10);
                String masanpham = rs.getString(12);

                Model_SanPhamChiTiet spct = new Model_SanPhamChiTiet(id, ma, ten, soLuong, gia, mau, size, chatlieu, degiay, trangthai, tensanpham, masanpham);
                lstsp.add(spct);
            }
            return lstsp;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
