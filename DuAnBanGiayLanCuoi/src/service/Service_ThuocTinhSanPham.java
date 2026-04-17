/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import model.Model_ThuocTinhSanPham;
import java.sql.*;
import java.util.ArrayList;
import util.DBConnect;

/**
 *
 * @author ADMIN
 */
public class Service_ThuocTinhSanPham {

    private static Connection con = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;
    private String sql = null;

    public Service_ThuocTinhSanPham() {
        con = DBConnect.getConnection();
    }

    public ArrayList<Model_ThuocTinhSanPham> getAllNhaCungCap() {
        sql = "select MaNhaCungCap,TenNhaCungCap from NhaCungCap";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Model_ThuocTinhSanPham> getAllChatLieu() {
        sql = "select MaChatLieu,TenChatLieu from ChatLieu";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Model_ThuocTinhSanPham> getAllMau() {
        sql = "select MaMau,TenMau from Mau";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Model_ThuocTinhSanPham> getAllDeGiay() {
        sql = "select MaDeGiay,TenDeGiay from DeGiay";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<Model_ThuocTinhSanPham> getAllSize() {
        sql = "select MaSize,TenSize from Size";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public ArrayList<Model_ThuocTinhSanPham> getAllDanhMuc() {
        sql = "select MaDanhMuc,TenDanhMuc from DanhMucSanPham";
        ArrayList<Model_ThuocTinhSanPham> listtt = new ArrayList<>();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                Model_ThuocTinhSanPham ttsp = new Model_ThuocTinhSanPham(ma, ten);
                listtt.add(ttsp);
            }
            return listtt;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int themNhaCungCap(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into NhaCungCap(TenNhaCungCap) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1, ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int themChatLieu(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into ChatLieu(TenChatLieu) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1,   ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int themMau(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into Mau(TenMau) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1, ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int themDeGiay(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into DeGiay(TenDeGiay) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1, ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int themsize(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into Size(TenSize) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1, ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int themDanhMuc(Model_ThuocTinhSanPham ttsp) {
        sql = "insert into DanhMucSanPham(TenDanhMuc) values(?)";
        try {
            ps = con.prepareStatement(sql);
//            ps.setObject(1, ttsp.getMaThuocTinh());
            ps.setObject(1, ttsp.getTenThuocTinh());
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public Model_ThuocTinhSanPham checkMaNhaCungCap(String matr) {
        sql = "select MaNhaCungCap,TenNhaCungCap from NhaCungCap where MaNhaCungCap = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public Model_ThuocTinhSanPham checkMaChatLieu(String matr) {
        sql = "select MaChatLieu,TenChatLieu from ChatLieu where MaChatLieu = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public Model_ThuocTinhSanPham checkMaMau(String matr) {
        sql = "select MaMau,TenMau from Mau where MaMau = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public Model_ThuocTinhSanPham checkMaDeGiay(String matr) {
        sql = "select MaDeGiay,TenDeGiay from DeGiay where MaDeGiay = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public Model_ThuocTinhSanPham checkMaSize(String matr) {
        sql = "select MaSize,TenSize from Size where MaSize = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public Model_ThuocTinhSanPham checkMaDanhMuc(String matr) {
        sql = "select MaDanhMuc,TenDanhMuc from DanhMucSanPham where MaDanhMuc = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, matr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public ArrayList<String> getMau() {
        sql = "select TenMau from Mau";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String temmau = rs.getString(1);
                list.add(temmau);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ArrayList<String> getSize() {
        sql = "select TenSize from Size";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String tensize = rs.getString(1);
                list.add(tensize);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ArrayList<String> getChatLieu() {
        sql = "select TenChatLieu from ChatLieu";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String tencl = rs.getString(1);
                list.add(tencl);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ArrayList<String> getDeGiay() {
        sql = "select TenDeGiay from DeGiay";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String dg = rs.getString(1);
                list.add(dg);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ArrayList<String> getNhaCungCap() {
        sql = "select TenNhaCungCap from NhaCungCap";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ncc = rs.getString(1);
                list.add(ncc);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ArrayList<String> getDanhMuc() {
        sql = "select TenDanhMuc from DanhMucSanPham";
        ArrayList list = new ArrayList();
        try {
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                String dm = rs.getString(1);
                list.add(dm);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public int SuaNCC(String mancc, Model_ThuocTinhSanPham ttspnew){
        sql = "update NhaCungCap set TenNhaCungCap = ? where MaNhaCungCap = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, mancc);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int SuaMau(String mamau, Model_ThuocTinhSanPham ttspnew){
        sql = "update Mau set TenMau = ? where MaMau = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, mamau);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int SuaCL(String macl, Model_ThuocTinhSanPham ttspnew){
        sql = "update ChatLieu set TenChatLieu = ? where MaChatLieu = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, macl);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int SuaSize(String masize, Model_ThuocTinhSanPham ttspnew){
        sql = "update Size set TenSize = ? where MaSize = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, masize);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int SuaDG(String madg, Model_ThuocTinhSanPham ttspnew){
        sql = "update DeGiay set TenDeGiay = ? where MaDeGiay = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, madg);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    public int SuaDM(String madm, Model_ThuocTinhSanPham ttspnew){
        sql = "update DanhMucSanPham set TenDanhMuc = ? where MaDanhMuc = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, ttspnew.getTenThuocTinh());
            ps.setObject(2, madm);
            return ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public Model_ThuocTinhSanPham ckeckTenDanhMuc(String tentr) {
        sql = "select MaDanhMuc,TenDanhMuc from DanhMucSanPham where TenDanhMuc = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public Model_ThuocTinhSanPham ckeckTenSize(String tentr) {
        sql = "select MaSize,TenSize from Size where TenSize = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public Model_ThuocTinhSanPham ckeckTenDeGiay(String tentr) {
        sql = "select MaDeGiay,TenDeGiay from DeGiay where TenDeGiay = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public Model_ThuocTinhSanPham ckeckTenMau(String tentr) {
        sql = "select MaMau,TenMau from Mau where TenMau = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public Model_ThuocTinhSanPham checkTenChatLieu(String tentr) {
        sql = "select MaChatLieu,TenChatLieu from ChatLieu where TenChatLieu = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1,tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public Model_ThuocTinhSanPham checkTenNhaCungCap(String tentr) {
        sql = "select MaNhaCungCap,TenNhaCungCap from NhaCungCap where TenNhaCungCap = ?";
        Model_ThuocTinhSanPham ttsp = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setObject(1, tentr);
            rs = ps.executeQuery();
            while (rs.next()) {
                String ma, ten;
                ma = rs.getString(1);
                ten = rs.getString(2);
                ttsp = new Model_ThuocTinhSanPham(ma, ten);
            }
            return ttsp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
