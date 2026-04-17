/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ADMIN
 */
public class Model_ThuocTinhSanPham {
    private String maThuocTinh;
    private String tenThuocTinh;

    public Model_ThuocTinhSanPham() {
    }

    public Model_ThuocTinhSanPham(String maThuocTinh, String tenThuocTinh) {
        this.maThuocTinh = maThuocTinh;
        this.tenThuocTinh = tenThuocTinh;
    }

    public String getMaThuocTinh() {
        return maThuocTinh;
    }

    public void setMaThuocTinh(String maThuocTinh) {
        this.maThuocTinh = maThuocTinh;
    }

    public String getTenThuocTinh() {
        return tenThuocTinh;
    }

    public void setTenThuocTinh(String tenThuocTinh) {
        this.tenThuocTinh = tenThuocTinh;
    }
    public Object[] toDaTaRow(){
        return new Object[]{
            this.maThuocTinh,this.tenThuocTinh
        };
    }
    
      public Object[] toDaTaRowSize(){
        return new Object[]{
            this.maThuocTinh,"Size " + this.tenThuocTinh
        };
    }
}
