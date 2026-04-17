/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Date;

/**
 *
 * @author NGUYEN DOAN
 */
public class Model_NhanVien {

    private String maNhanVien;
    private String tenNhanVien;
    private String tenDangNhap;
    private String matKhau;
    private String email;
    private String soDienThoai;
    private String chucVu;
    private boolean trangThai;
    private boolean gioiTinh;
    private Date ngaySinh;
    private Model_KhachHang kh;

    public Model_NhanVien(Model_KhachHang kh) {
        this.kh = kh;
    }

    public Model_KhachHang getKh() {
        return kh;
    }

    public void setKh(Model_KhachHang kh) {
        this.kh = kh;
    }
    

    

    public Model_NhanVien() {
    }

    public Model_NhanVien(String maNhanVien, String tenNhanVien, String tenDangNhap, String matKhau, String email, String soDienThoai, String chucVu, boolean trangThai, boolean gioiTinh, Date ngaySinh) {
        this.maNhanVien = maNhanVien;
        this.tenNhanVien = tenNhanVien;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.chucVu = chucVu;
        this.trangThai = trangThai;
        this.gioiTinh = gioiTinh;
        this.ngaySinh = ngaySinh;
    }

    public String getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(String maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public String getTenNhanVien() {
        return tenNhanVien;
    }

    public void setTenNhanVien(String tenNhanVien) {
        this.tenNhanVien = tenNhanVien;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getChucVu() {
        return chucVu;
    }

    public void setChucVu(String chucVu) {
        this.chucVu = chucVu;
    }

    public boolean isTrangThai() {
        return trangThai;
    }

    public void setTrangThai(boolean trangThai) {
        this.trangThai = trangThai;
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

    public Object[] todataRow() {
        return new Object[]{
            this.maNhanVien, this.tenNhanVien, this.tenDangNhap, this.email, this.soDienThoai, this.chucVu, this.trangThai ? "Đang làm" : "Nghỉ làm", this.gioiTinh ? "Nam" : "Nữ", this.ngaySinh
        };
    }

    public Object[] todataRow2() {
        return new Object[]{
            this.maNhanVien, this.tenNhanVien, this.soDienThoai, this.gioiTinh ? "Nam" : "Nữ"
        };
    }
}
