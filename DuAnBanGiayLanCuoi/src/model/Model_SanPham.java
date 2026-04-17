/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author anhso
 */
public class Model_SanPham {

    private String masanpham;
    private String tenSanPham;
    private String danhmuc;
    private int soLuong;
    private String nhacungcap;
    private boolean trangthai;
    private int id;
    
    private int idNhaCungCap;
    private int id_DanhMucSanPham;

    public int getIdNhaCungCap() {
        return idNhaCungCap;
    }

    public void setIdNhaCungCap(int idNhaCungCap) {
        this.idNhaCungCap = idNhaCungCap;
    }

    public int getId_DanhMucSanPham() {
        return id_DanhMucSanPham;
    }

    public void setId_DanhMucSanPham(int id_DanhMucSanPham) {
        this.id_DanhMucSanPham = id_DanhMucSanPham;
    }

    public Model_SanPham(String tensanpham, int idNhaCungCap, int id_DanhMucSanPham) {
        this.tenSanPham = tensanpham;
        this.idNhaCungCap = idNhaCungCap;
        this.id_DanhMucSanPham = id_DanhMucSanPham;
    }
    
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Model_SanPham(int id, String tensanpham) {
        this.id = id;
        this.tenSanPham = tensanpham;
    }
    
    @Override
    public String toString() {
        return tenSanPham; //trả về tên sản phẩm khi hiển thị lên combobox
    }

    public Model_SanPham(String masanpham, String tensanpham, String danhmuc, String ncc, int id) {
        this.masanpham = masanpham;
        this.tenSanPham = tensanpham;
        this.danhmuc = danhmuc;
        this.nhacungcap = ncc;
        this.id = id;
    }

    public Model_SanPham() {
    }

    public Model_SanPham(String masanpham, String tensanpham, String danhmuc, String nhacungcap, boolean trangthai) {
        this.masanpham = masanpham;
        this.tenSanPham = tensanpham;
        this.danhmuc = danhmuc;
        this.nhacungcap = nhacungcap;
        this.trangthai = trangthai;
    }

    public Model_SanPham(String masanpham, String tensanpham, String danhmuc, int soLuong, String nhacungcap, boolean trangthai) {
        this.masanpham = masanpham;
        this.tenSanPham = tensanpham;
        this.danhmuc = danhmuc;
        this.soLuong = soLuong;
        this.nhacungcap = nhacungcap;
        this.trangthai = trangthai;
    }
    
    public Model_SanPham(String masanpham, String tensanpham, String danhmuc, int soLuong, String nhacungcap, boolean trangthai, int id) {
        this.masanpham = masanpham;
        this.tenSanPham = tensanpham;
        this.danhmuc = danhmuc;
        this.soLuong = soLuong;
        this.nhacungcap = nhacungcap;
        this.trangthai = trangthai;
        this.id = id;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public String getMasanpham() {
        return masanpham;
    }

    public void setMasanpham(String masanpham) {
        this.masanpham = masanpham;
    }

    public String getTensanpham() {
        return tenSanPham;
    }

    public void setTensanpham(String tensanpham) {
        this.tenSanPham = tensanpham;
    }

    public String getDanhmuc() {
        return danhmuc;
    }

    public void setDanhmuc(String danhmuc) {
        this.danhmuc = danhmuc;
    }

    public String getNhacungcap() {
        return nhacungcap;
    }

    public void setNhacungcap(String nhacungcap) {
        this.nhacungcap = nhacungcap;
    }

    public boolean isTrangthai() {
        return trangthai;
    }

    public void setTrangthai(boolean trangthai) {
        this.trangthai = trangthai;
    }

    public Object[] toRowData(int i) {
        return new Object[]{i, this.masanpham, this.tenSanPham, this.danhmuc, this.nhacungcap, this.trangthai ? "Đang hoạt động" : "Dừng hoạt động"};
    }

    public Object[] toRowData2(int i) {
        return new Object[]{i, this.masanpham, this.tenSanPham, this.danhmuc, this.soLuong, this.nhacungcap, this.trangthai ? "Đang hoạt động" : "Dừng hoạt động"};

    }

    public Object[] toRowData3(int i) {
        return new Object[]{
            i, this.masanpham, this.tenSanPham, this.danhmuc,this.nhacungcap, this.id
        };
    }

}
