/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import java.awt.CardLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Properties;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.swing.JOptionPane;
import model.Model_NhanVien;
import service.Service_NhanVien;
import util.DBConnect;

/**
 *
 * @author NGUYEN DOAN
 */
public class View_Login extends javax.swing.JFrame implements ActionListener, MouseListener {

    private Connection c = null;
    private PreparedStatement ps = null;
    private ResultSet rs = null;

    public View_Login() {
        initComponents();
        this.setLocationRelativeTo(null);

        loadLoginInfo();

    }

    private String timChucVu(String TenDangNhap, String MatKhau) {
        try {
            String sql = "select ChucVu from NhanVien where TenDangNhap = ? and MatKhau = ?";
            c = DBConnect.getConnection();
            ps = c.prepareStatement(sql);
            ps.setString(1, TenDangNhap);
            ps.setString(2, MatKhau);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("ChucVu");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // check trạng thái nhân viên có đang làm hay không
    private boolean isNhanVienDangLamViec(String tenDangNhap, String matKhau) {
        try {
            String sql = "SELECT TrangThai FROM NhanVien WHERE TenDangNhap = ? AND MatKhau = ?";
            c = DBConnect.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("TrangThai");  // Trả về trạng thái nhân viên
            } else {
                System.out.println("không phận sự");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;  // Mặc định trả về false nếu không tìm thấy hoặc có lỗi
    }

    //check tài khoản mật khẩu có khớp trong database không
    private boolean checkAccount(String tenDangNhap, String matKhau) {
        try {
            c = DBConnect.getConnection();
            String sql = "SELECT * FROM NhanVien WHERE TenDangNhap = ? AND MatKhau = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;  // Mặc định trả về false nếu không tìm thấy hoặc có lỗi
    }

    //Check trung Tai Khoan
    public boolean checkTK(String UserName, String Email) {
        // Chuỗi truy vấn SQL để kiểm tra tên đăng nhập và Email
        String query = "select * from NhanVien where tenDangNhap=? and Email=?";
        try {
            c = DBConnect.getConnection();
            // Tạo đối tượng PreparedStatement để thực hiện truy vấn với tham số
            PreparedStatement ps = c.prepareStatement(query);
            // Đặt giá trị của tham số đầu tiên là tên đăng nhập
            ps.setString(1, UserName);

            // Đặt giá trị của tham số thứ 2 là tên Email
            ps.setString(2, Email);

            // Thực hiện truy vấn và lấy kết quả trả về trong đối tượng ResultSet
            ResultSet rs = ps.executeQuery();
            // Nếu có dữ liệu trả về thì trả về !true (false) --> tenDangNhap and Email tồn tại
            return !rs.next();

        } catch (Exception e) {
            // In ra thông báo lỗi nếu có lỗi xảy ra trong quá trình thực hiện truy vấn
            System.out.println("check TK SQL " + e);
        }
        return false;
    }

    //check trống đăng nhập
    public boolean isValidate() {
        c = DBConnect.getConnection();
        String TenDangNhap = this.txtTenDangNhap.getText().trim();
        String MatKhau = this.txtMatKhau.getText().trim();
        if (TenDangNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bạn chưa nhập tên đăng nhập");
            txtTenDangNhap.requestFocus();
            return false;
        }
        if (MatKhau.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bạn chưa nhập mật khẩu");
            txtMatKhau.requestFocus();
            return false;
        }
        return true;
    }

    //quên password
    private static String ten;

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    private static String generatedCode;

    public String getGeneratedCode() {
        return generatedCode;
    }

    public void setGeneratedCode(String generatedCode) {
        this.generatedCode = generatedCode;
    }

    //check email có tồn tại trong db không
//    public boolean checkEmail(String email) throws Exception {
//        c = DBConnect.getConnection();
//        String sqlCheck = "select \n"
//                + "	email\n"
//                + "from NhanVien\n"
//                + "	where email = ?";
//        PreparedStatement ps = c.prepareStatement(sqlCheck);
//
//        ps.setString(1, email);
//
//        ResultSet rs = ps.executeQuery();
//
//        while (rs.next()) {
//            model.Model_NhanVien nv = new Model_NhanVien();
//
//            nv.setEmail(rs.getString(1));
//
//            return rs.next(); //trả về true nếu email đã tồn tại
//        }
//        return false;
//    }
    public boolean checkEmail(String email) throws Exception {
        // Kết nối cơ sở dữ liệu
        c = DBConnect.getConnection();
        String sqlCheck = "SELECT email FROM NhanVien WHERE email = ?";
        PreparedStatement ps = c.prepareStatement(sqlCheck);

        // Đặt giá trị cho tham số
        ps.setString(1, email);

        // Thực thi truy vấn và kiểm tra kết quả
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return true; // Email đã tồn tại
        }
        return false; // Email chưa tồn tại
    }

    public boolean checkTrungUsers(String user) {
        c = DBConnect.getConnection();
        String sql = "select TenDangNhap from NhanVien where TenDangNhap = ?";
        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, user);
            rs = ps.executeQuery();

            return rs.next();
        } catch (Exception e) {
            System.out.println("Lỗi validate trùng tài khoản");
        }
        return false;
    }

    private void DangKi(Model_NhanVien nv) {
        String sql = "insert into NhanVien (TenNhanVien,TenDangNhap,MatKhau,Email,SoDienThoai,GioiTinh,NgaySinh) values (?,?,?,?,?,?,?)";
        c = DBConnect.getConnection();
        try {
            ps = c.prepareStatement(sql);
            ps.setString(1, txtHoVaTen.getText());
            ps.setString(2, txtUserDK.getText());
            ps.setString(3, String.valueOf(txtPassDK.getPassword()));
            ps.setString(4, txtEmail.getText());
            ps.setString(5, txtSDT.getText());
            ps.setBoolean(6, rboNam.isSelected() ? true : false);
            if (JdateNgaySinhDK.getDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String dateString = sdf.format(JdateNgaySinhDK.getDate());
                ps.setString(7, dateString);
            } else {
                ps.setString(7, null); // hoặc xử lý khi không có ngày được chọn
            }

            ps.execute();

        } catch (Exception e) {
            System.out.println("Lỗi đăng kí" + e);
        }
    }

    private static final String LOGIN_FILE = "login.txt";

    private void saveLoginInfo(String username, String password) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOGIN_FILE))) {
            writer.write(username);
            writer.newLine();
            writer.write(password);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void clearLoginInfo() {
        File file = new File(LOGIN_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    private void loadLoginInfo() {
        File file = new File(LOGIN_FILE);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String username = reader.readLine();
                String password = reader.readLine();
                txtTenDangNhap.setText(username);
                txtMatKhau.setText(password);
                chkRememberMe.setSelected(true);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //check trống email && check email có tồn tại không
    public boolean checkEmail() throws Exception {
        if (txtSearch.getText().isEmpty()) {
            JOptionPane.showMessageDialog(rootPane, "Không được bỏ trống Email !!!");
            return false;
        }
        if (checkEmail(txtSearch.getText().trim())) {
            return true;
        } else {
            JOptionPane.showMessageDialog(rootPane, "Emai không tồn tại !!!");
        }
        return false;
    }

    //tìm kiếm email trong database
    public ArrayList<Model_NhanVien> findbyEmai(String email) throws Exception {
        ArrayList<Model_NhanVien> ArrayMD = new ArrayList<>();
        String sqlFindby = "select \n"
                + "	email\n"
                + "from NhanVien\n"
                + "	where email = ?";
        PreparedStatement ps = c.prepareStatement(sqlFindby);

        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Model_NhanVien nv = new Model_NhanVien();

            nv.setEmail(rs.getString(1));

            ArrayMD.add(nv);
        }

        return ArrayMD;
    }

    public void sendMaill() throws UnsupportedEncodingException {
        // Thông tin tài khoản email của bạn
//        Admin quản lý StepMan
        String toaAn = "StepMan Store Administrator 👟 ";
//        String username = "duccuongkun@gmail.com";
        String username = "nguyenbadoan.qc2005@gmail.com";
//        String password = "qiue vcpu egys zyii";
        String password = "fskj cyqf mpna iwti";
        generatedCode = generateVerificationCode(); //set giá trị
        System.out.println(generatedCode);

// Cài đặt cấu hình cho mail server
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

// Tạo đối tượng Session để thiết lập kết nối với mail server
        Session session;
        session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {

            Message message = new MimeMessage(session); // Tạo đối tượng MimeMessage

            message.setFrom(new InternetAddress(username, toaAn)); // Đặt thông tin người gửi

            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(getTen()));// Đặt thông tin người nhận

            System.out.println(getTen());

            message.setSubject("Mã xác minh của bạn"); // Đặt chủ đề

            message.setText("Mã xác minh của bạn là: " + generatedCode); // Đặt nội dung email

            javax.mail.Transport.send(message);

            JOptionPane.showMessageDialog(rootPane, "Gửi thành công !!!");

            System.out.println("Gửi email thành công.");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Phương thức tạo mã xác minh ngẫu nhiên
    private String generateVerificationCode() {
        Random random = new Random();
        int code = random.nextInt(999999); // Tạo số ngẫu nhiên từ 0 đến 999999
        return String.format("%06d", code); // Định dạng số thành chuỗi 6 chữ số
    }

    public void updateMK(Model_NhanVien UD) throws Exception {
        String sqlUpdate = "update NhanVien\n"
                + "set MatKhau = ?\n"
                + "where email = ?";
        PreparedStatement ps = c.prepareStatement(sqlUpdate);

        ps.setString(1, UD.getMatKhau());
        ps.setString(2, UD.getEmail());

        ps.execute();

    }

    public static String formatName(String name) {
        // Loại bỏ khoảng trắng thừa ở đầu và cuối, chuyển toàn bộ về chữ thường
        String[] words = name.trim().toLowerCase().split("\\s+");
        StringBuilder formattedName = new StringBuilder();

        // Viết hoa chữ cái đầu mỗi từ
        for (String word : words) {
            if (!word.isEmpty()) {
                formattedName.append(Character.toUpperCase(word.charAt(0))) // Chữ cái đầu viết hoa
                        .append(word.substring(1)) // Phần còn lại giữ nguyên
                        .append(" "); // Thêm khoảng trắng sau từ
            }
        }

        // Trả về chuỗi đã được format (loại bỏ khoảng trắng thừa ở cuối)
        return formattedName.toString().trim();
    }

    public static String formatUsername(String username) {
        // Loại bỏ khoảng trắng ở đầu và cuối
        username = username.trim();

        // Kiểm tra nếu chứa khoảng trắng
        if (username.contains(" ")) {
            JOptionPane.showMessageDialog(null, "UseName không được chứa khoảng trắng!");
            throw new IllegalArgumentException("Tên tài khoản không được chứa khoảng trắng!");
        }

        // Trả về tên tài khoản đã format
        return username;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        Login = new javax.swing.JPanel();
        Right = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        jLabel44 = new javax.swing.JLabel();
        jTabbedPane14 = new javax.swing.JTabbedPane();
        Left13 = new javax.swing.JPanel();
        jLabel71 = new javax.swing.JLabel();
        jLabel72 = new javax.swing.JLabel();
        jLabel73 = new javax.swing.JLabel();
        txtTenDangNhap = new javax.swing.JTextField();
        txtMatKhau = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();
        btnCancel1 = new javax.swing.JButton();
        btnQuenPass = new javax.swing.JLabel();
        chkRememberMe = new javax.swing.JCheckBox();
        jPanel7 = new javax.swing.JPanel();
        jLabel75 = new javax.swing.JLabel();
        jLabel76 = new javax.swing.JLabel();
        txtUserDK = new javax.swing.JTextField();
        jLabel77 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        btnDangKi = new javax.swing.JButton();
        jSeparator3 = new javax.swing.JSeparator();
        txtPassDK = new javax.swing.JPasswordField();
        jLabel78 = new javax.swing.JLabel();
        txtHoVaTen = new javax.swing.JTextField();
        txtSDT = new javax.swing.JTextField();
        jLabel79 = new javax.swing.JLabel();
        jLabel80 = new javax.swing.JLabel();
        rboNam = new javax.swing.JRadioButton();
        rboNu = new javax.swing.JRadioButton();
        jLabel81 = new javax.swing.JLabel();
        jLabel82 = new javax.swing.JLabel();
        JdateNgaySinhDK = new com.toedter.calendar.JDateChooser();
        View_ForgorPassword = new javax.swing.JPanel();
        tim = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnCancel = new javax.swing.JButton();
        btnSearch = new javax.swing.JButton();
        View_ResetPassword = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel47 = new javax.swing.JLabel();
        jLabel48 = new javax.swing.JLabel();
        rdoGuiMaEmail = new javax.swing.JRadioButton();
        rdoNhapDeDangNhap = new javax.swing.JRadioButton();
        btnNotYou = new javax.swing.JButton();
        btnContinue = new javax.swing.JButton();
        View_VerificationCode = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        txtMaXacNhan1 = new javax.swing.JTextField();
        btnContinue3 = new javax.swing.JButton();
        btnCannel1 = new javax.swing.JButton();
        View_ChangePassword = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel51 = new javax.swing.JLabel();
        jLabel53 = new javax.swing.JLabel();
        txtDoiMatKhau = new javax.swing.JPasswordField();
        txtXacNhanMK = new javax.swing.JPasswordField();
        jLabel52 = new javax.swing.JLabel();
        btnHuy = new javax.swing.JButton();
        btnTiepTuc = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Login");
        setAutoRequestFocus(false);
        setBackground(new java.awt.Color(255, 255, 255));
        setUndecorated(true);
        getContentPane().setLayout(new java.awt.CardLayout());

        Login.setBackground(new java.awt.Color(255, 255, 255));
        Login.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        Right.setBackground(new java.awt.Color(102, 204, 255));
        Right.setPreferredSize(new java.awt.Dimension(300, 400));

        jLabel43.setFont(new java.awt.Font("Snap ITC", 1, 36)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(255, 255, 255));
        jLabel43.setText("StepMan");

        jLabel44.setFont(new java.awt.Font("Script MT Bold", 0, 24)); // NOI18N
        jLabel44.setForeground(new java.awt.Color(204, 204, 204));
        jLabel44.setText("Sneaker");

        javax.swing.GroupLayout RightLayout = new javax.swing.GroupLayout(Right);
        Right.setLayout(RightLayout);
        RightLayout.setHorizontalGroup(
            RightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(RightLayout.createSequentialGroup()
                .addGap(122, 122, 122)
                .addComponent(jLabel44, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(121, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RightLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel43, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58))
        );
        RightLayout.setVerticalGroup(
            RightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(RightLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel43)
                .addGap(118, 118, 118)
                .addComponent(jLabel44)
                .addGap(87, 87, 87))
        );

        jTabbedPane14.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane14.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        Left13.setBackground(new java.awt.Color(255, 255, 255));
        Left13.setMinimumSize(new java.awt.Dimension(300, 400));

        jLabel71.setBackground(new java.awt.Color(102, 204, 255));
        jLabel71.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel71.setForeground(new java.awt.Color(102, 204, 255));
        jLabel71.setText("LOGIN");

        jLabel72.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel72.setText("Account");

        jLabel73.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel73.setText("Password");

        txtTenDangNhap.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtTenDangNhap.addActionListener(this);

        txtMatKhau.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnLogin.setBackground(new java.awt.Color(102, 204, 255));
        btnLogin.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("Login");
        btnLogin.addActionListener(this);

        btnCancel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancel1.setForeground(new java.awt.Color(255, 51, 51));
        btnCancel1.setText("Cancel");
        btnCancel1.addActionListener(this);

        btnQuenPass.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        btnQuenPass.setForeground(new java.awt.Color(255, 51, 51));
        btnQuenPass.setText("Quên mật khẩu?");
        btnQuenPass.addMouseListener(this);

        chkRememberMe.setText("Remember?");
        chkRememberMe.addActionListener(this);

        javax.swing.GroupLayout Left13Layout = new javax.swing.GroupLayout(Left13);
        Left13.setLayout(Left13Layout);
        Left13Layout.setHorizontalGroup(
            Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Left13Layout.createSequentialGroup()
                .addGap(107, 107, 107)
                .addGroup(Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel72, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel73)
                    .addGroup(Left13Layout.createSequentialGroup()
                        .addGap(64, 64, 64)
                        .addGroup(Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, Left13Layout.createSequentialGroup()
                                    .addComponent(chkRememberMe)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnCancel1))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtTenDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnQuenPass)))))
                    .addGroup(Left13Layout.createSequentialGroup()
                        .addGap(147, 147, 147)
                        .addComponent(jLabel71)))
                .addContainerGap())
        );
        Left13Layout.setVerticalGroup(
            Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Left13Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel71)
                .addGap(38, 38, 38)
                .addComponent(jLabel72)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtTenDangNhap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(Left13Layout.createSequentialGroup()
                        .addComponent(jLabel73)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35)
                        .addGroup(Left13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnQuenPass))
                        .addGap(18, 18, 18)
                        .addComponent(chkRememberMe))
                    .addComponent(btnCancel1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(71, Short.MAX_VALUE))
        );

        jTabbedPane14.addTab("Đăng nhập", Left13);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        jLabel75.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel75.setText("User name:");

        jLabel76.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel76.setText("Mật khẩu:");

        jLabel77.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel77.setText("Email:");

        btnDangKi.setBackground(new java.awt.Color(51, 204, 255));
        btnDangKi.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnDangKi.setForeground(new java.awt.Color(255, 255, 255));
        btnDangKi.setText("Đăng Kí");
        btnDangKi.addActionListener(this);

        jLabel78.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel78.setText("Họ và tên:");

        txtHoVaTen.addActionListener(this);

        jLabel79.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel79.setText("Số điện thoại:");

        jLabel80.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel80.setForeground(new java.awt.Color(51, 204, 255));
        jLabel80.setText("Đăng ký");

        rboNam.setSelected(true);
        rboNam.setText("Nam");

        rboNu.setText("Nữ");
        rboNu.addActionListener(this);

        jLabel81.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel81.setText("Giới tính:");

        jLabel82.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel82.setText("Ngày sinh:");

        JdateNgaySinhDK.setDateFormatString("yyyy-MM-dd");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator3))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel7Layout.createSequentialGroup()
                                        .addGap(43, 43, 43)
                                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel75, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel77, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(50, 50, 50))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                                        .addContainerGap()
                                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel81, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel82, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(36, 36, 36)))
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtPassDK, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(txtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(txtUserDK, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(txtHoVaTen)
                                    .addComponent(txtSDT, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                                    .addComponent(btnDangKi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(jPanel7Layout.createSequentialGroup()
                                        .addComponent(rboNam, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(rboNu, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(JdateNgaySinhDK, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(255, 255, 255)
                                .addComponent(jLabel80)))
                        .addGap(0, 248, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel80)
                .addGap(29, 29, 29)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtHoVaTen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel78))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel75)
                    .addComponent(txtUserDK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel76)
                    .addComponent(txtPassDK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel77))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel79))
                .addGap(25, 25, 25)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rboNam)
                    .addComponent(rboNu)
                    .addComponent(jLabel81))
                .addGap(18, 18, 18)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel82)
                    .addComponent(JdateNgaySinhDK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(btnDangKi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        jTabbedPane14.addTab("Đăng Ký", jPanel7);

        javax.swing.GroupLayout LoginLayout = new javax.swing.GroupLayout(Login);
        Login.setLayout(LoginLayout);
        LoginLayout.setHorizontalGroup(
            LoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LoginLayout.createSequentialGroup()
                .addComponent(Right, javax.swing.GroupLayout.PREFERRED_SIZE, 321, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane14, javax.swing.GroupLayout.PREFERRED_SIZE, 682, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        LoginLayout.setVerticalGroup(
            LoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Right, javax.swing.GroupLayout.DEFAULT_SIZE, 478, Short.MAX_VALUE)
            .addComponent(jTabbedPane14)
        );

        getContentPane().add(Login, "cardLogin");

        View_ForgorPassword.setBackground(new java.awt.Color(102, 204, 255));

        tim.setBackground(new java.awt.Color(102, 204, 255));

        jLabel45.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(255, 0, 0));
        jLabel45.setText("TÌM TÀI KHOẢN CỦA BẠN");

        jLabel46.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel46.setText("Vui lòng nhập địa chỉ email để tìm kiếm tài khoản của bạn.");

        txtSearch.addActionListener(this);

        btnCancel.setBackground(new java.awt.Color(0, 0, 255));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("CANCEL");
        btnCancel.addActionListener(this);

        btnSearch.setBackground(new java.awt.Color(0, 255, 0));
        btnSearch.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setText("SEARCH");
        btnSearch.addActionListener(this);

        javax.swing.GroupLayout timLayout = new javax.swing.GroupLayout(tim);
        tim.setLayout(timLayout);
        timLayout.setHorizontalGroup(
            timLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(timLayout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(timLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(timLayout.createSequentialGroup()
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel45)
                    .addComponent(jLabel46, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSearch))
                .addContainerGap(112, Short.MAX_VALUE))
        );
        timLayout.setVerticalGroup(
            timLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(timLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(jLabel45)
                .addGap(36, 36, 36)
                .addComponent(jLabel46)
                .addGap(40, 40, 40)
                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(71, 71, 71)
                .addGroup(timLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSearch)
                    .addComponent(btnCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(113, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout View_ForgorPasswordLayout = new javax.swing.GroupLayout(View_ForgorPassword);
        View_ForgorPassword.setLayout(View_ForgorPasswordLayout);
        View_ForgorPasswordLayout.setHorizontalGroup(
            View_ForgorPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, View_ForgorPasswordLayout.createSequentialGroup()
                .addContainerGap(199, Short.MAX_VALUE)
                .addComponent(tim, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(191, 191, 191))
        );
        View_ForgorPasswordLayout.setVerticalGroup(
            View_ForgorPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_ForgorPasswordLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(View_ForgorPassword, "cardForgotPassword");

        View_ResetPassword.setBackground(new java.awt.Color(102, 204, 255));
        View_ResetPassword.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        View_ResetPassword.setPreferredSize(new java.awt.Dimension(1015, 483));

        jPanel8.setBackground(new java.awt.Color(102, 204, 255));
        jPanel8.setPreferredSize(new java.awt.Dimension(498, 454));

        jLabel47.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(255, 0, 0));
        jLabel47.setText("ĐẶT LẠI MẬT KHẨU");

        jLabel48.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel48.setText(" Bạn muốn nhận mã đặt lại mật khẩu bằng cách nào?");

        buttonGroup1.add(rdoGuiMaEmail);
        rdoGuiMaEmail.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rdoGuiMaEmail.setSelected(true);
        rdoGuiMaEmail.setText("Gửi mã qua email");

        buttonGroup1.add(rdoNhapDeDangNhap);
        rdoNhapDeDangNhap.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rdoNhapDeDangNhap.setText("Nhập mật khẩu để đăng nhập");
        rdoNhapDeDangNhap.addActionListener(this);

        btnNotYou.setBackground(new java.awt.Color(255, 0, 0));
        btnNotYou.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnNotYou.setForeground(new java.awt.Color(255, 255, 255));
        btnNotYou.setText("Không phải bạn?");
        btnNotYou.addActionListener(this);

        btnContinue.setBackground(new java.awt.Color(0, 255, 0));
        btnContinue.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnContinue.setForeground(new java.awt.Color(255, 255, 255));
        btnContinue.setText("CONTINUE");
        btnContinue.addActionListener(this);

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel8Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel48)
                            .addComponent(rdoGuiMaEmail)
                            .addComponent(rdoNhapDeDangNhap)
                            .addGroup(jPanel8Layout.createSequentialGroup()
                                .addGap(92, 92, 92)
                                .addComponent(jLabel47))))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnNotYou)
                        .addGap(68, 68, 68)
                        .addComponent(btnContinue)
                        .addGap(52, 52, 52)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel47)
                .addGap(43, 43, 43)
                .addComponent(jLabel48)
                .addGap(49, 49, 49)
                .addComponent(rdoGuiMaEmail)
                .addGap(38, 38, 38)
                .addComponent(rdoNhapDeDangNhap)
                .addGap(46, 46, 46)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNotYou)
                    .addComponent(btnContinue, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(102, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout View_ResetPasswordLayout = new javax.swing.GroupLayout(View_ResetPassword);
        View_ResetPassword.setLayout(View_ResetPasswordLayout);
        View_ResetPasswordLayout.setHorizontalGroup(
            View_ResetPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_ResetPasswordLayout.createSequentialGroup()
                .addGap(253, 253, 253)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, 526, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(236, Short.MAX_VALUE))
        );
        View_ResetPasswordLayout.setVerticalGroup(
            View_ResetPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_ResetPasswordLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(View_ResetPassword, "cardResetPassword");

        View_VerificationCode.setBackground(new java.awt.Color(102, 204, 255));
        View_VerificationCode.setPreferredSize(new java.awt.Dimension(1015, 483));

        jPanel9.setBackground(new java.awt.Color(102, 204, 255));

        jLabel49.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(255, 0, 0));
        jLabel49.setText("NHẬP MÃ BẢO MẬT");

        jLabel50.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel50.setText("Vui lòng kiểm tra email của bạn để biết tin nhắn có mã của bạn. Mã của bạn gồm 6 số.");

        txtMaXacNhan1.addActionListener(this);

        btnContinue3.setBackground(new java.awt.Color(0, 255, 0));
        btnContinue3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnContinue3.setForeground(new java.awt.Color(255, 255, 255));
        btnContinue3.setText("CONTINUE");
        btnContinue3.addActionListener(this);

        btnCannel1.setBackground(new java.awt.Color(0, 0, 255));
        btnCannel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnCannel1.setForeground(new java.awt.Color(255, 255, 255));
        btnCannel1.setText("CANCEL");
        btnCannel1.addActionListener(this);

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel49)
                    .addComponent(jLabel50)
                    .addComponent(txtMaXacNhan1, javax.swing.GroupLayout.PREFERRED_SIZE, 437, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCannel1)
                .addGap(120, 120, 120)
                .addComponent(btnContinue3)
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel49)
                .addGap(29, 29, 29)
                .addComponent(jLabel50)
                .addGap(18, 18, 18)
                .addComponent(txtMaXacNhan1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnContinue3)
                    .addComponent(btnCannel1))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout View_VerificationCodeLayout = new javax.swing.GroupLayout(View_VerificationCode);
        View_VerificationCode.setLayout(View_VerificationCodeLayout);
        View_VerificationCodeLayout.setHorizontalGroup(
            View_VerificationCodeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_VerificationCodeLayout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(258, Short.MAX_VALUE))
        );
        View_VerificationCodeLayout.setVerticalGroup(
            View_VerificationCodeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_VerificationCodeLayout.createSequentialGroup()
                .addGap(109, 109, 109)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(147, Short.MAX_VALUE))
        );

        getContentPane().add(View_VerificationCode, "cardVerificationPassword");

        View_ChangePassword.setBackground(new java.awt.Color(102, 204, 255));

        jPanel19.setBackground(new java.awt.Color(102, 204, 255));
        jPanel19.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel20.setBackground(new java.awt.Color(153, 204, 255));
        jPanel20.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel51.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel51.setText("Tạo mật khẩu mới dài ít nhất 6 ký tự. Mật khẩu mạnh là mật khẩu kết hợp giữa chữ cái, chữ số, ít nhất 1 chữ hoa và ký tự ");

        jLabel53.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel53.setText("Xác nhận mật khẩu:");

        txtDoiMatKhau.addActionListener(this);

        txtXacNhanMK.addActionListener(this);

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtXacNhanMK, javax.swing.GroupLayout.PREFERRED_SIZE, 423, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDoiMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 423, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel53)
                    .addComponent(jLabel51))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel20Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel51)
                .addGap(14, 14, 14)
                .addComponent(txtDoiMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel53)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtXacNhanMK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jLabel52.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel52.setText("Tạo một mật khẩu mới");

        btnHuy.setBackground(new java.awt.Color(255, 153, 153));
        btnHuy.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHuy.setText("CANCEL");
        btnHuy.addActionListener(this);

        btnTiepTuc.setBackground(new java.awt.Color(153, 255, 153));
        btnTiepTuc.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTiepTuc.setText("CONTINUE");
        btnTiepTuc.addActionListener(this);

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(jLabel52))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGap(471, 471, 471)
                        .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addComponent(btnTiepTuc, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel52)
                .addGap(50, 50, 50)
                .addComponent(jPanel20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52)
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTiepTuc, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(71, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout View_ChangePasswordLayout = new javax.swing.GroupLayout(View_ChangePassword);
        View_ChangePassword.setLayout(View_ChangePasswordLayout);
        View_ChangePasswordLayout.setHorizontalGroup(
            View_ChangePasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_ChangePasswordLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );
        View_ChangePasswordLayout.setVerticalGroup(
            View_ChangePasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(View_ChangePasswordLayout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(View_ChangePassword, "cardChangePassword");

        pack();
    }

    // Code for dispatching events from components to event handlers.

    public void actionPerformed(java.awt.event.ActionEvent evt) {
        if (evt.getSource() == txtTenDangNhap) {
            View_Login.this.txtTenDangNhap5txtTenDangNhapActionPerformed(evt);
        }
        else if (evt.getSource() == btnLogin) {
            View_Login.this.btnLogin5btnLoginbtnLoginActionPerformed(evt);
        }
        else if (evt.getSource() == btnCancel1) {
            View_Login.this.btnCancel6btnCancel1btnCancelActionPerformed(evt);
        }
        else if (evt.getSource() == chkRememberMe) {
            View_Login.this.chkRememberMe5chkRememberMeActionPerformed(evt);
        }
        else if (evt.getSource() == btnDangKi) {
            View_Login.this.btnDangKiActionPerformed(evt);
        }
        else if (evt.getSource() == txtHoVaTen) {
            View_Login.this.txtHoVaTenActionPerformed(evt);
        }
        else if (evt.getSource() == rboNu) {
            View_Login.this.rboNuActionPerformed(evt);
        }
        else if (evt.getSource() == txtSearch) {
            View_Login.this.txtSearchActionPerformed(evt);
        }
        else if (evt.getSource() == btnCancel) {
            View_Login.this.btnCancelActionPerformed(evt);
        }
        else if (evt.getSource() == btnSearch) {
            View_Login.this.btnSearchActionPerformed(evt);
        }
        else if (evt.getSource() == rdoNhapDeDangNhap) {
            View_Login.this.rdoNhapDeDangNhapActionPerformed(evt);
        }
        else if (evt.getSource() == btnNotYou) {
            View_Login.this.btnNotYouActionPerformed(evt);
        }
        else if (evt.getSource() == btnContinue) {
            View_Login.this.btnContinueActionPerformed(evt);
        }
        else if (evt.getSource() == txtMaXacNhan1) {
            View_Login.this.txtMaXacNhan1ActionPerformed(evt);
        }
        else if (evt.getSource() == btnContinue3) {
            View_Login.this.btnContinue3ActionPerformed(evt);
        }
        else if (evt.getSource() == btnCannel1) {
            View_Login.this.btnCannel1ActionPerformed(evt);
        }
        else if (evt.getSource() == txtDoiMatKhau) {
            View_Login.this.txtDoiMatKhauActionPerformed(evt);
        }
        else if (evt.getSource() == txtXacNhanMK) {
            View_Login.this.txtXacNhanMKActionPerformed(evt);
        }
        else if (evt.getSource() == btnHuy) {
            View_Login.this.btnHuyActionPerformed(evt);
        }
        else if (evt.getSource() == btnTiepTuc) {
            View_Login.this.btnTiepTucActionPerformed(evt);
        }
    }

    public void mouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getSource() == btnQuenPass) {
            View_Login.this.jLabel21btnQuenPassMouseClicked(evt);
        }
    }

    public void mouseEntered(java.awt.event.MouseEvent evt) {
    }

    public void mouseExited(java.awt.event.MouseEvent evt) {
    }

    public void mousePressed(java.awt.event.MouseEvent evt) {
    }

    public void mouseReleased(java.awt.event.MouseEvent evt) {
    }// </editor-fold>//GEN-END:initComponents

    private void txtTenDangNhap5txtTenDangNhapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTenDangNhap5txtTenDangNhapActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTenDangNhap5txtTenDangNhapActionPerformed

    private String tenDangNhap;
    private View_ThongTinCaNhan caNhan;
    private void btnLogin5btnLoginbtnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogin5btnLoginbtnLoginActionPerformed

        String TenDangNhap = this.txtTenDangNhap.getText().trim();
        String MatKhau = this.txtMatKhau.getText().trim();
        String ChucVu = timChucVu(TenDangNhap, MatKhau);

        if (isValidate()) {
            if (checkAccount(TenDangNhap, MatKhau) == true) {
                
                this.tenDangNhap = TenDangNhap;
                // Khởi tạo View_ThongTinCaNhan 
                if (caNhan == null) {
                    caNhan = new View_ThongTinCaNhan();
                }
                caNhan.setTenDangNhap(this.tenDangNhap);
                
                if (isNhanVienDangLamViec(TenDangNhap, MatKhau)) {  // Kiểm tra trạng thái nhân viên
                    if (ChucVu != null) {
                        if (ChucVu.equals("Quản lý")) {
                            View_TrangChu_QuanLy view_BanHang = new View_TrangChu_QuanLy();
                            JOptionPane.showMessageDialog(this, "Bạn đăng nhập với vai trò Quản Lý");
                            view_BanHang.setVisible(true);
                            //rememberMe
                            if (chkRememberMe.isSelected()) {
                                saveLoginInfo(txtTenDangNhap.getText(), String.valueOf(txtMatKhau.getPassword()));
                            } else {
                                clearLoginInfo();
                            }
                            dispose();

                        } else if (ChucVu.contains("Nhân viên")) {
                            JOptionPane.showMessageDialog(this, "Bạn đăng nhập với vai trò Nhân viên");
                            View_TrangChu_NhanVien view_BanHang = new View_TrangChu_NhanVien();
                            view_BanHang.setVisible(true);
                            //rememberMe
                            if (chkRememberMe.isSelected()) {
                                saveLoginInfo(txtTenDangNhap.getText(), String.valueOf(txtMatKhau.getPassword()));
                            } else {
                                clearLoginInfo();
                            }
                            dispose();
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Nhân viên đã nghỉ làm không thể đăng nhập!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                System.out.println("username or password fail");
                JOptionPane.showMessageDialog(this, "Tên đăng nhập hoặc mật khẩu không hợp lệ", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnLogin5btnLoginbtnLoginActionPerformed

    private void btnCancel6btnCancel1btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancel6btnCancel1btnCancelActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnCancel6btnCancel1btnCancelActionPerformed

    private void jLabel21btnQuenPassMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel21btnQuenPassMouseClicked
        // TODO add your handling code here:
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), "cardForgotPassword");
    }//GEN-LAST:event_jLabel21btnQuenPassMouseClicked

    private void chkRememberMe5chkRememberMeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkRememberMe5chkRememberMeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkRememberMe5chkRememberMeActionPerformed

    //hàm validate định dạng khi người dùng nhập mà ko chọn jcelandar
    public Date getNgaySinhFromInput() {
        // Tạo định dạng ngày mong muốn
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false); // Cấm ngày không hợp lệ, ví dụ như 30/02

        // Lấy ngày từ JDateChooser
        Date ngaySinh = JdateNgaySinhDK.getDate();

        // Kiểm tra xem ngày có được chọn hay không
        if (ngaySinh == null) {
            JOptionPane.showMessageDialog(null, "Vui lòng không để trống ngày sinh và điền đúng định dạng yyyy-MM-dd", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Chuyển ngày thành chuỗi theo định dạng yyyy-MM-dd để kiểm tra
        String inputDate = dateFormat.format(ngaySinh);

        // Kiểm tra định dạng ngày (yyyy-MM-dd)
        if (inputDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            // Chia chuỗi ngày thành các phần: năm, tháng, ngày
            String[] parts = inputDate.split("-");

            // Kiểm tra tính hợp lệ của tháng và ngày
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day = Integer.parseInt(parts[2]);

            // Kiểm tra tháng (từ 1 đến 12) và ngày hợp lệ trong tháng
            if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
                Date currentDate = new Date(); // Lấy ngày hiện tại
                if (ngaySinh.after(currentDate)) {
                    JOptionPane.showMessageDialog(null, "Ngày sinh không thể là ngày trong tương lai.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return null;
                }

                // Nếu mọi thứ hợp lệ, trả về ngày
                return ngaySinh;
            } else {
                // Nếu ngày hoặc tháng không hợp lệ
                JOptionPane.showMessageDialog(null, "Ngày hoặc tháng không hợp lệ. Vui lòng kiểm tra lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        } else {
            // Nếu định dạng không hợp lệ
            JOptionPane.showMessageDialog(null, "Vui lòng nhập ngày theo định dạng yyyy-MM-dd", "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    private void btnDangKiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDangKiActionPerformed
        if (txtHoVaTen.getText().isEmpty() || txtUserDK.getText().isEmpty() || String.valueOf(txtPassDK.getPassword()).isEmpty() || txtEmail.getText().isEmpty() || txtSDT.getText().isEmpty() || JdateNgaySinhDK.getDate() == null || buttonGroup1 == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng không bỏ trống trường nào !");
            return; // Thoát khỏi phương thức nếu dữ liệu không hợp lệ
        }

        try {
            String email = txtEmail.getText();
            String emailRegex = "^[\\w_.+-]+@[\\w-]+(\\.[\\w-]+)*\\.([a-zA-Z]{2,})$";
            Pattern pattern = Pattern.compile(emailRegex);
            Matcher matcher = pattern.matcher(email);
            if (!matcher.matches()) {
                JOptionPane.showMessageDialog(rootPane, "Email không hợp lệ định dạng @gmail.com");
                return;// thoát khỏi phương thức Email nếu không hợp lệ
            }

            String phone = txtSDT.getText();
            String phoneRegex = "0\\d{9}";
            Pattern patternPhone = Pattern.compile(phoneRegex);
            Matcher matcherPhone = patternPhone.matcher(phone);
            if (!matcherPhone.matches()) {
                JOptionPane.showMessageDialog(rootPane, "Số điện thoại không hợp lệ(Bắt đầu bằng 0 và dủ 10 số)");
                return; // thoát khỏi phương thức nếu số điện thoại không hợp lệ
            }

            Date ngaySinh = getNgaySinhFromInput();

            //validate mật khẩu đăng kí
            String password = String.valueOf(txtPassDK.getPassword());
            String MkRegex = "^(?=.*[a-zA-Z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*(),.?\":{}|<>])[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]{6,}$";
            Pattern patternDK = Pattern.compile(MkRegex);
            Matcher matcherDK = patternDK.matcher(password);

            // Kiểm tra mật khẩu với regex
            if (!matcherDK.matches()) {
                JOptionPane.showMessageDialog(rootPane, "Mật khẩu không hợp lệ. Vui lòng nhập mật khẩu có ít nhất một chữ cái, một chữ hoa, một chữ số, một ký tự đặc biệt và độ dài tối thiểu là 6 ký tự.");
                txtDoiMatKhau.requestFocus();
                return;
            }

//            if (serNv.checkTrungSoDienThoai(checkSdt) == false) {
//            JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại");
//            }
            // check trùng
            boolean checkTK = checkTK(txtUserDK.getText().trim(), txtEmail.getText().trim()); // bỏ

            service.Service_NhanVien serNv = new Service_NhanVien();
            String checkSdt = txtSDT.getText().trim();
            boolean sdtTonTai = serNv.checkTrungSoDienThoai(checkSdt);

//            if (checkTK == false) {
//                JOptionPane.showMessageDialog(rootPane, "Tài khoản hoặc email đã tồn tại");
//            } else 
            if (checkTrungUsers(txtUserDK.getText().trim()) == true) {
                JOptionPane.showMessageDialog(this, "Tài khoản đã được sử dụng");
            } else if (checkEmail(txtEmail.getText().trim()) == true) {
                JOptionPane.showMessageDialog(this, "Email đã tồn tại");
            } else if (sdtTonTai == true) {
                JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại");
            } else if (ngaySinh == null) {

            } else {
                Model_NhanVien DangKi = new Model_NhanVien();
                String tenFormat = formatName(txtHoVaTen.getText().trim());
                DangKi.setTenNhanVien(tenFormat);
                String userFormat = formatUsername(txtUserDK.getText().trim());
                DangKi.setTenDangNhap(userFormat);
                DangKi.setMatKhau(new String(txtPassDK.getPassword()).trim());
                DangKi.setEmail(txtEmail.getText().trim());
                DangKi.setSoDienThoai(txtSDT.getText().trim());
                DangKi.setGioiTinh(rboNam.isSelected());
//                if (rboNam.isSelected()) {
//                    DangKi.setGioiTinh(true);
//                } else {
//                    DangKi.setGioiTinh(false);
//                }
                DangKi.setNgaySinh(JdateNgaySinhDK.getDate());
                DangKi(DangKi);
                JOptionPane.showMessageDialog(rootPane, "Đăng kí thành công, vui long đợi admin phê duyệt tài khoản của bạn");
//                CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
//                cardLayout.show(getContentPane(), "cardLogin");
            }

        } catch (Exception e) {
            System.out.println("Đăng kí Jrame" + e);
        }
    }//GEN-LAST:event_btnDangKiActionPerformed

    private void txtHoVaTenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoVaTenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoVaTenActionPerformed

    private void rboNuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rboNuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rboNuActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        // TODO add your handling code here:
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), "cardLogin");
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        ten = txtSearch.getText();
        //        setTen(ten);

        System.out.println(ten);

        try {
            if (checkEmail()) {
                findbyEmai(ten);
                CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
                cardLayout.show(getContentPane(), "cardResetPassword");
            }
        } catch (Exception e) {
            System.out.println("ForgotPassword" + e.getMessage());
        }
    }//GEN-LAST:event_btnSearchActionPerformed

    private void rdoNhapDeDangNhapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoNhapDeDangNhapActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdoNhapDeDangNhapActionPerformed

    private void btnNotYouActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotYouActionPerformed
        // TODO add your handling code here:
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), "cardLogin");
        JOptionPane.showMessageDialog(rootPane, "Vui lòng liên hệ quản lý để được hỗ trợ!");
    }//GEN-LAST:event_btnNotYouActionPerformed

    private void btnContinueActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContinueActionPerformed
        // TODO add your handling code here:
        if (rdoGuiMaEmail.isSelected()) {
            try {
                sendMaill();
            } catch (Exception e) {
                System.out.println("sendMaill" + e.getMessage());
            }
            CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
            cardLayout.show(getContentPane(), "cardVerificationPassword");
        } else {
            CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
            cardLayout.show(getContentPane(), "cardLogin");
        }
    }//GEN-LAST:event_btnContinueActionPerformed

    private void txtMaXacNhan1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMaXacNhan1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMaXacNhan1ActionPerformed

    private void btnContinue3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnContinue3ActionPerformed

        if (txtMaXacNhan1.getText().equals(getGeneratedCode())) {
            JOptionPane.showMessageDialog(null, "Mã xác nhận chính xác!");
            CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
            cardLayout.show(getContentPane(), "cardChangePassword");
        } else {
            JOptionPane.showMessageDialog(null, "Mã xác nhận không chính xác. Vui lòng thử lại.");
        }
    }//GEN-LAST:event_btnContinue3ActionPerformed

    private void btnCannel1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCannel1ActionPerformed
        // TODO add your handling code here:
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), "cardResetPassword");
    }//GEN-LAST:event_btnCannel1ActionPerformed

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        // TODO add your handling code here:
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), "cardResetPassword");
    }//GEN-LAST:event_btnHuyActionPerformed

    private void btnTiepTucActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTiepTucActionPerformed
        // TODO add your handling code here:

        String mk = String.valueOf(txtDoiMatKhau.getPassword());
        String mkXacNhan = String.valueOf(txtXacNhanMK.getPassword()); // Lấy mật khẩu xác nhận
        String MkRegex = "^(?=.*[a-zA-Z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*(),.?\":{}|<>])[A-Za-z\\d!@#$%^&*(),.?\":{}|<>]{6,}$";
        Pattern pattern = Pattern.compile(MkRegex);
        Matcher matcher = pattern.matcher(mk);

        // Kiểm tra mật khẩu với regex
        if (!matcher.matches()) {
            JOptionPane.showMessageDialog(rootPane, "Mật khẩu không hợp lệ. Vui lòng nhập mật khẩu có ít nhất một chữ cái, một chữ hoa, một chữ số, một ký tự đặc biệt và độ dài tối thiểu là 6 ký tự.");
            txtDoiMatKhau.requestFocus();
            return;
        }

        // Kiểm tra xem mật khẩu và mật khẩu xác nhận có trùng nhau không
        if (!mk.equals(mkXacNhan)) {
            JOptionPane.showMessageDialog(rootPane, "Mật khẩu xác nhận không khớp. Vui lòng nhập lại.");
            txtXacNhanMK.requestFocus();
            return;
        }

        Model_NhanVien dung = new Model_NhanVien();
        String Email = getTen();

        System.out.println(Email + " Email forgot");

        dung.setMatKhau(mk);
        dung.setEmail(Email);

        System.out.println(dung.getEmail() + " Email Model");

        try {
            updateMK(dung);
            JOptionPane.showMessageDialog(rootPane, "Đổi mật khẩu thành công !!!");
            CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
            cardLayout.show(getContentPane(), "cardLogin");
        } catch (Exception e) {
            System.out.println("Đổi mật khẩu" + e.getMessage());
        }
    }//GEN-LAST:event_btnTiepTucActionPerformed

    private void txtDoiMatKhauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDoiMatKhauActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDoiMatKhauActionPerformed

    private void txtXacNhanMKActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtXacNhanMKActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtXacNhanMKActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(View_Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(View_Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(View_Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(View_Login.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new View_Login().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.toedter.calendar.JDateChooser JdateNgaySinhDK;
    private javax.swing.JPanel Left13;
    private javax.swing.JPanel Login;
    private javax.swing.JPanel Right;
    private javax.swing.JPanel View_ChangePassword;
    private javax.swing.JPanel View_ForgorPassword;
    private javax.swing.JPanel View_ResetPassword;
    private javax.swing.JPanel View_VerificationCode;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnCancel1;
    private javax.swing.JButton btnCannel1;
    private javax.swing.JButton btnContinue;
    private javax.swing.JButton btnContinue3;
    private javax.swing.JButton btnDangKi;
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnNotYou;
    private javax.swing.JLabel btnQuenPass;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnTiepTuc;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JCheckBox chkRememberMe;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JTabbedPane jTabbedPane14;
    private javax.swing.JRadioButton rboNam;
    private javax.swing.JRadioButton rboNu;
    private javax.swing.JRadioButton rdoGuiMaEmail;
    private javax.swing.JRadioButton rdoNhapDeDangNhap;
    private javax.swing.JPanel tim;
    private javax.swing.JPasswordField txtDoiMatKhau;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoVaTen;
    private javax.swing.JTextField txtMaXacNhan1;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JPasswordField txtPassDK;
    private javax.swing.JTextField txtSDT;
    private javax.swing.JTextField txtSearch;
    public javax.swing.JTextField txtTenDangNhap;
    private javax.swing.JTextField txtUserDK;
    private javax.swing.JPasswordField txtXacNhanMK;
    // End of variables declaration//GEN-END:variables
}
