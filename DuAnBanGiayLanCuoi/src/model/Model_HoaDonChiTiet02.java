/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.text.DecimalFormat;

/**
 *
 * @author lcinu
 */
public class Model_HoaDonChiTiet02 {
    private int id;
    private String maSp;
    private String tenSp;
    private int soLuong;
    private int gia;
    private int giaSaukm;
    private int thanhTien;

    public Model_HoaDonChiTiet02() {
    }

    public Model_HoaDonChiTiet02(int id, String maSp, String tenSp, int soLuong, int gia, int giaSaukm, int thanhTien) {
        this.id = id;
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.soLuong = soLuong;
        this.gia = gia;
        this.giaSaukm = giaSaukm;
        this.thanhTien = thanhTien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaSp() {
        return maSp;
    }

    public void setMaSp(String maSp) {
        this.maSp = maSp;
    }

    public String getTenSp() {
        return tenSp;
    }

    public void setTenSp(String tenSp) {
        this.tenSp = tenSp;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public int getGia() {
        return gia;
    }

    public void setGia(int gia) {
        this.gia = gia;
    }

    public int getGiaSaukm() {
        return giaSaukm;
    }

    public void setGiaSaukm(int giaSaukm) {
        this.giaSaukm = giaSaukm;
    }

    public int getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(int thanhTien) {
        this.thanhTien = thanhTien;
    }

    // Hàm định dạng số tiền với dấu phẩy
    public String formatTien(double soTien) {
        DecimalFormat decimalFormat = new DecimalFormat("#,###.###");
        return decimalFormat.format(soTien);
    }
    
    public Object[] toDataRow() {
        return new Object[] {"HDCT"+getId(), getMaSp(), getTenSp(), getSoLuong(), formatTien(getGia()),formatTien(getGiaSaukm()), formatTien(getSoLuong() * getGiaSaukm())};
    }
}
