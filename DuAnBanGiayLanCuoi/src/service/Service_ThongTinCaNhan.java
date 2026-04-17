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
import model.Model_ThongTinCaNhan;
import util.DBConnect;

/**
 *
 * @author NGUYEN DOAN
 */
public class Service_ThongTinCaNhan {
    
    private Connection con = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;
    private String sql = null;
    
    
    public ArrayList<Model_ThongTinCaNhan> getAll(String tenDangNhap) {
        sql = "select MaNhanVien,TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,ChucVu,TrangThai,GioiTinh,NgaySinh from NhanVien where TenDangNhap = ?";
        ArrayList<Model_ThongTinCaNhan> list = new ArrayList<>();
        try {
            con = DBConnect.getConnection();
            ps = con.prepareStatement(sql);
            ps.setObject(1, tenDangNhap);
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
                Model_ThongTinCaNhan nv = new Model_ThongTinCaNhan(ma, ten, tk, mk, email, sdt, cv, tt, gt, ns);
                list.add(nv);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    
}
