/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Date;

/**
 *
 * @author anhso
 */
public class Model_KhachHang {

    private String maKhachHang;
    private String tenKhachHang;
    private String soDienThoai;
    private String diaChi;
    private boolean trangThai;
    private boolean gioiTinh;
    private Date ngaySinh;

    public Model_KhachHang() {
    }

    public Model_KhachHang(String maKhachHang, String tenKhachHang, String soDienThoai, String diaChi, boolean gioiTinh, Date ngaySinh) {
        this.maKhachHang = maKhachHang;
        this.tenKhachHang = tenKhachHang;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
    }

    

    public Model_KhachHang(String maKhachHang, String tenKhachHang, String soDienThoai, String diaChi, boolean trangThai, boolean gioiTinh, Date ngaySinh) {
        this.maKhachHang = maKhachHang;
        this.tenKhachHang = tenKhachHang;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.trangThai = trangThai;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
    }

    public boolean isGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(boolean gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public Date getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(Date ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    

    public String getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(String maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
    }

    public Object[] toDaTaRow() {
        return new Object[]{this.maKhachHang, this.tenKhachHang, this.soDienThoai.isEmpty() ? "Không có" : this.soDienThoai, this.diaChi ==null ? "Không có địa chỉ": this.diaChi , this.trangThai ? "Đang hoạt động" : "Dừng hoạt động", this.gioiTinh ? "Nam" : "Nữ", this.ngaySinh ==null ? "Không có" : this.ngaySinh
        };
    }
    public Object[] toDataRow2() {
        return new Object[]{this.maKhachHang, this.tenKhachHang, this.soDienThoai, this.diaChi, this.gioiTinh ? "Nam" : "Nữ", this.ngaySinh
        };
    }
}
