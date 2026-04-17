/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.swing.table.DefaultTableModel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import service.Service_HoaDon;
import model.Model_HoaDon02;
import org.jfree.chart.plot.CategoryPlot;

public class View_ThongKe extends javax.swing.JPanel {

    private Service_HoaDon svhd;
    
    public View_ThongKe() {
        initComponents();
        svhd = new Service_HoaDon();
        createChart();
        refreshChart();
        fillTextDoanhThu();
        fillTextSoDonHang();    
        addComboBoxListeners();
        loadComboBoxData();
        btnRefresh.addActionListener(e -> resetToDefault());
    }
    
    // Hàm định dạng số tiền với dấu phẩy
    public String formatTien(double soTien) {
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        decimalFormat.setParseBigDecimal(true); // Hỗ trợ số lớn
        return decimalFormat.format(soTien);
    }
    
    public void fillTextDoanhThu() {
    // Lấy danh sách hóa đơn từ Service_HoaDon
    ArrayList<Model_HoaDon02> data = svhd.fillCage();
    
    // Định dạng ngày để dễ dàng nhóm dữ liệu
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Tạo các biến lưu tổng doanh thu theo ngày, tháng, và năm
    double totalNgay = 0.0;
    double totalThang = 0.0;
    double totalNam = 0.0;

    // Lấy ngày hiện tại, tháng hiện tại, và năm hiện tại
    LocalDate today = LocalDate.now();
    String currentDate = today.format(formatter); // yyyy-MM-dd
    String currentMonth = today.getMonthValue() + "-" + today.getYear(); // MM-yyyy
    String currentYear = String.valueOf(today.getYear()); // yyyy

    if (data != null) {
        for (Model_HoaDon02 invoice : data) {
            // Lấy ngày tạo hóa đơn từ Model_HoaDon02
            String ngayTao = invoice.getNgayTao();
            LocalDate date = LocalDate.parse(ngayTao, formatter);

            // Tính toán tổng theo từng đơn vị thời gian
            if (ngayTao.equals(currentDate)) {
                totalNgay += invoice.getTongTienSauVch();
            }
            if (date.getMonthValue() == today.getMonthValue() && date.getYear() == today.getYear()) {
                totalThang += invoice.getTongTienSauVch();
            }
            if (date.getYear() == today.getYear()) {
                totalNam += invoice.getTongTienSauVch();
            }
        }
    }

    // Cập nhật các ô text tương ứng
    txtDoanhThuNgay.setText(formatTien(totalNgay)); // Tổng doanh thu ngày
    txtDoanhThuThang.setText(formatTien(totalThang)); // Tổng doanh thu tháng
    txtDoanhThuNam.setText(formatTien(totalNam)); // Tổng doanh thu năm
}
    
    public void fillTextSoDonHang() {
    // Lấy danh sách hóa đơn từ Service_HoaDon
    ArrayList<Model_HoaDon02> data = svhd.fillCage();

    // Định dạng ngày để dễ dàng nhóm dữ liệu
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Tạo các biến lưu số lượng đơn hàng theo ngày, tháng, và năm
    int countNgay = 0;
    int countThang = 0;
    int countNam = 0;

    // Lấy ngày hiện tại, tháng hiện tại, và năm hiện tại
    LocalDate today = LocalDate.now();
    String currentDate = today.format(formatter); // yyyy-MM-dd
    String currentMonth = today.getMonthValue() + "-" + today.getYear(); // MM-yyyy
    String currentYear = String.valueOf(today.getYear()); // yyyy

    if (data != null) {
        for (Model_HoaDon02 invoice : data) {
            // Lấy ngày tạo hóa đơn từ Model_HoaDon02
            String ngayTao = invoice.getNgayTao();
            LocalDate date = LocalDate.parse(ngayTao, formatter);

            // Đếm số lượng theo từng đơn vị thời gian
            if (ngayTao.equals(currentDate)) {
                countNgay++;
            }
            if (date.getMonthValue() == today.getMonthValue() && date.getYear() == today.getYear()) {
                countThang++;
            }
            if (date.getYear() == today.getYear()) {
                countNam++;
            }
        }
    }

    // Cập nhật các ô text tương ứng
    txtSoDonNgay.setText(String.valueOf(countNgay)); // Số đơn hàng ngày
    txtSoDonThang.setText(String.valueOf(countThang)); // Số đơn hàng tháng
    txtSoDonNam.setText(String.valueOf(countNam)); // Số đơn hàng năm
} 
    
    private void createChart(){
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Model_HoaDon02 md2 = new Model_HoaDon02();
        int tienTruocVch = md2.getTongTienSauVch();
        int tienSauVch = md2.getTongTienSauVch();
        int tienFill = 0;
        if(tienSauVch < tienTruocVch || tienSauVch > tienTruocVch){
            tienFill = tienSauVch;
        }else {
            tienFill = tienTruocVch;
        }
           
        ArrayList<Model_HoaDon02> data = svhd.fillCage();
        if (data != null) {
            for (Model_HoaDon02 a : data){
                dataset.addValue(tienFill, "Giá Trị", a.getNgayTao());
            }
        }
        
        
        JFreeChart chart = ChartFactory.createBarChart("Thống Kê Doanh Thu Cửa Hàng", "Doanh Thu Cửa Hàng", "Doanh Thu", dataset);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new java.awt.Dimension(1000,600));
        
        this.PanelBieuDo.removeAll();
        this.PanelBieuDo.setLayout(new java.awt.BorderLayout()); // Đặt bố cục BorderLayout
        this.PanelBieuDo.add(chartPanel, java.awt.BorderLayout.CENTER);
        this.PanelBieuDo.revalidate();
        this.PanelBieuDo.repaint(); 
        
    }
    
    public void refreshChart() {
    // Xóa dữ liệu cũ
    this.PanelBieuDo.removeAll();

    // Lấy dữ liệu mới từ dịch vụ
    ArrayList<Model_HoaDon02> data = svhd.fillCage();

    // Tạo dataset mới
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    // Sử dụng Map để nhóm và cộng dồn giá trị
        Map<String, Double> totalByDate = new HashMap<>();

    if (data != null) {
        for (Model_HoaDon02 invoice : data) {
            String date = invoice.getNgayTao(); // Giả sử đây là chuỗi biểu diễn ngày
            double value = invoice.getTongTienSauVch();

            // Cộng dồn giá trị theo ngày
            totalByDate.put(date, totalByDate.getOrDefault(date, 0.0) + value);
        }
        
        // Sắp xếp Map theo thứ tự ngày tăng dần
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Double> sortedTotalByDate = totalByDate.entrySet().stream()
            .sorted((entry1, entry2) -> LocalDate.parse(entry1.getKey(), formatter)
                                                .compareTo(LocalDate.parse(entry2.getKey(), formatter)))
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                        LinkedHashMap::new
            ));

        // Thêm dữ liệu vào dataset từ Map
        for (Map.Entry<String, Double> entry : sortedTotalByDate.entrySet()) {
            dataset.addValue(entry.getValue(), "Tháng", entry.getKey());
        }
    }

    // Tạo biểu đồ mới
    JFreeChart chart = ChartFactory.createBarChart("Thống Kê Doanh Thu Cửa Hàng", "Tháng", "Doanh Thu", dataset);
    
    // Tạo và thêm ChartPanel
    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setPreferredSize(new java.awt.Dimension(1000, 600));

    this.PanelBieuDo.setLayout(new java.awt.BorderLayout());
    this.PanelBieuDo.add(chartPanel, java.awt.BorderLayout.CENTER);
    this.PanelBieuDo.revalidate();
    this.PanelBieuDo.repaint(); // Cập nhật giao diện
}
    
    // Phương thức để cập nhật biểu đồ dựa trên lựa chọn từ combobox
public void updateChart() {
    // Lấy giá trị đã chọn từ combobox
    String selectedNgay = chonNgay.getSelectedItem().toString();
    String selectedThang = chonThang.getSelectedItem().toString();

    // Tạo dataset mới
    DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    // Lấy dữ liệu từ Service_HoaDon
    ArrayList<Model_HoaDon02> data = svhd.fillCage();

    // Lưu các ngày hiển thị trong biểu đồ
    Set<String> displayDates = new TreeSet<>();

    if (data != null) {
        for (Model_HoaDon02 invoice : data) {
            String ngayTao = invoice.getNgayTao();
            LocalDate date = LocalDate.parse(ngayTao, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            boolean isAdd = false;

            // Logic hiển thị dữ liệu
            if ("Tất cả".equals(selectedNgay) && "Tất cả".equals(selectedThang)) {
                isAdd = true; // Hiển thị toàn bộ dữ liệu
            } else if (!"Tất cả".equals(selectedNgay) && !"Tất cả".equals(selectedThang)) {
                // Lọc theo cả ngày và tháng
                String[] thangNam = selectedThang.split("-");
                int thang = Integer.parseInt(thangNam[0]);
                int nam = Integer.parseInt(thangNam[1]);
                isAdd = date.equals(LocalDate.parse(selectedNgay, DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                        && date.getMonthValue() == thang
                        && date.getYear() == nam;
            } else if (!"Tất cả".equals(selectedNgay)) {
                // Lọc theo ngày
                isAdd = date.equals(LocalDate.parse(selectedNgay, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } else if (!"Tất cả".equals(selectedThang)) {
                // Lọc theo tháng
                String[] thangNam = selectedThang.split("-");
                int thang = Integer.parseInt(thangNam[0]);
                int nam = Integer.parseInt(thangNam[1]);
                isAdd = date.getMonthValue() == thang && date.getYear() == nam;
            }

            if (isAdd) {
                dataset.addValue(invoice.getTongTienSauVch(), "Doanh Thu", ngayTao);
                displayDates.add(ngayTao);
            }
        }
    }

    // Thêm khoảng trống nếu chỉ có một ngày
    // Thêm nhiều khoảng trống xung quanh nếu chỉ có một ngày
    if (displayDates.size() == 1) {
        LocalDate singleDate = LocalDate.parse(displayDates.iterator().next(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // Thêm 3 ngày trước và 3 ngày sau làm khoảng trống
        for (int i = 1; i <= 3; i++) {
            dataset.addValue(0, "Doanh Thu", singleDate.minusDays(i).toString());
            dataset.addValue(0, "Doanh Thu", singleDate.plusDays(i).toString());
        }
    }
    // Tạo biểu đồ mới
    JFreeChart chart = ChartFactory.createBarChart("Thống Kê Doanh Thu", "Ngày/Tháng", "Doanh Thu", dataset);

    // Thiết lập khoảng cách giữa các cột
    CategoryPlot plot = chart.getCategoryPlot();
    plot.setDomainGridlinesVisible(true);
    plot.getDomainAxis().setCategoryMargin(0.2); // Điều chỉnh khoảng cách giữa các cột

    // Thêm vào giao diện
    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setPreferredSize(new java.awt.Dimension(1000, 600));

    PanelBieuDo.removeAll();
    PanelBieuDo.setLayout(new java.awt.BorderLayout());
    PanelBieuDo.add(chartPanel, java.awt.BorderLayout.CENTER);
    PanelBieuDo.revalidate();
    PanelBieuDo.repaint();
}



// Thêm sự kiện cho combobox
private void addComboBoxListeners() {
    chonNgay.addActionListener(e -> updateChart());
    chonThang.addActionListener(e -> updateChart());
}
public void loadComboBoxData() {
    ArrayList<Model_HoaDon02> data = svhd.fillCage();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    Set<String> ngaySet = new TreeSet<>();
    Set<String> thangSet = new TreeSet<>();

    if (data != null) {
        for (Model_HoaDon02 invoice : data) {
            LocalDate date = LocalDate.parse(invoice.getNgayTao(), formatter);

            ngaySet.add(date.format(formatter)); // Thêm ngày vào tập hợp
            thangSet.add(date.getMonthValue() + "-" + date.getYear()); // Thêm tháng vào tập hợp
        }
    }

    for (String ngay : ngaySet) {
        chonNgay.addItem(ngay);
    }

    for (String thang : thangSet) {
        chonThang.addItem(thang);
    }
}

private void resetToDefault() {
    // Đặt combobox về giá trị mặc định
    chonNgay.setSelectedItem("Tất cả");
    chonThang.setSelectedItem("Tất cả");

    // Làm mới biểu đồ với toàn bộ dữ liệu
    updateChart();
}



    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        PanelBieuDo = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        txtSoDonNgay = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtDoanhThuNgay = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        txtSoDonThang = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtDoanhThuThang = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        txtSoDonNam = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtDoanhThuNam = new javax.swing.JTextField();
        chonThang = new javax.swing.JComboBox<>();
        chonNgay = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        btnRefresh = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Thống Kê");

        javax.swing.GroupLayout PanelBieuDoLayout = new javax.swing.GroupLayout(PanelBieuDo);
        PanelBieuDo.setLayout(PanelBieuDoLayout);
        PanelBieuDoLayout.setHorizontalGroup(
            PanelBieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        PanelBieuDoLayout.setVerticalGroup(
            PanelBieuDoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        jPanel2.setBackground(new java.awt.Color(102, 204, 255));

        txtSoDonNgay.setBackground(new java.awt.Color(51, 51, 51));
        txtSoDonNgay.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSoDonNgay.setEnabled(false);
        txtSoDonNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSoDonNgayActionPerformed(evt);
            }
        });

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Số Đơn Hàng:");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Doanh Thu Ngày:");

        txtDoanhThuNgay.setBackground(new java.awt.Color(51, 51, 51));
        txtDoanhThuNgay.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDoanhThuNgay.setForeground(new java.awt.Color(204, 0, 204));
        txtDoanhThuNgay.setEnabled(false);
        txtDoanhThuNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDoanhThuNgayActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addGap(18, 18, 18)
                                .addComponent(txtSoDonNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel5)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(txtDoanhThuNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(14, 14, 14)
                .addComponent(txtDoanhThuNgay)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSoDonNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(15, 15, 15))
        );

        jPanel4.setBackground(new java.awt.Color(102, 204, 255));

        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Số Đơn Hàng:");

        txtSoDonThang.setBackground(new java.awt.Color(51, 51, 51));
        txtSoDonThang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSoDonThang.setEnabled(false);
        txtSoDonThang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSoDonThangActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Doanh Thu Tháng:");

        txtDoanhThuThang.setBackground(new java.awt.Color(51, 51, 51));
        txtDoanhThuThang.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDoanhThuThang.setForeground(new java.awt.Color(204, 0, 0));
        txtDoanhThuThang.setEnabled(false);
        txtDoanhThuThang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDoanhThuThangActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(26, 26, 26)
                                .addComponent(txtSoDonThang, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(txtDoanhThuThang, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(25, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(15, 15, 15)
                .addComponent(txtDoanhThuThang)
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtSoDonThang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(14, 14, 14))
        );

        jPanel6.setBackground(new java.awt.Color(102, 204, 255));

        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Số Đơn Hàng:");

        txtSoDonNam.setBackground(new java.awt.Color(51, 51, 51));
        txtSoDonNam.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtSoDonNam.setEnabled(false);
        txtSoDonNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSoDonNamActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Doanh Thu Năm:");

        txtDoanhThuNam.setBackground(new java.awt.Color(51, 51, 51));
        txtDoanhThuNam.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtDoanhThuNam.setForeground(new java.awt.Color(204, 204, 0));
        txtDoanhThuNam.setEnabled(false);
        txtDoanhThuNam.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtDoanhThuNamActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(18, 18, 18)
                        .addComponent(txtSoDonNam, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(24, Short.MAX_VALUE)
                .addComponent(txtDoanhThuNam, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addGap(16, 16, 16)
                .addComponent(txtDoanhThuNam, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtSoDonNam, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(57, 57, 57)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 61, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        chonThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        chonThang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chonThangActionPerformed(evt);
            }
        });

        chonNgay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả" }));
        chonNgay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chonNgayActionPerformed(evt);
            }
        });

        jLabel8.setText("Lọc Theo Ngày:");

        jLabel9.setText("Lọc Theo Tháng:");

        btnRefresh.setBackground(new java.awt.Color(102, 204, 255));
        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelBieuDo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(chonNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(46, 46, 46)
                                .addComponent(jLabel1))
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chonThang, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnRefresh, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(8, 8, 8)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chonThang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chonNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(btnRefresh))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(PanelBieuDo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtSoDonThangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoDonThangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoDonThangActionPerformed

    private void txtDoanhThuNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDoanhThuNgayActionPerformed
        // TODO add your handling code here:  
    }//GEN-LAST:event_txtDoanhThuNgayActionPerformed

    private void txtDoanhThuThangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDoanhThuThangActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_txtDoanhThuThangActionPerformed

    private void txtDoanhThuNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDoanhThuNamActionPerformed
        // TODO add your handling code here:
        
    }//GEN-LAST:event_txtDoanhThuNamActionPerformed

    private void txtSoDonNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoDonNgayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoDonNgayActionPerformed

    private void txtSoDonNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoDonNamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoDonNamActionPerformed

    private void chonNgayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chonNgayActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chonNgayActionPerformed

    private void chonThangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chonThangActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chonThangActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        btnRefresh.addActionListener(e -> resetToDefault());

    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel PanelBieuDo;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> chonNgay;
    private javax.swing.JComboBox<String> chonThang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JTextField txtDoanhThuNam;
    private javax.swing.JTextField txtDoanhThuNgay;
    private javax.swing.JTextField txtDoanhThuThang;
    private javax.swing.JTextField txtSoDonNam;
    private javax.swing.JTextField txtSoDonNgay;
    private javax.swing.JTextField txtSoDonThang;
    // End of variables declaration//GEN-END:variables
}
