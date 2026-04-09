package com.web.api;

import com.web.dto.DailyRevenueProjection;
import com.web.entity.Product;
import com.web.enums.PayType;
import com.web.enums.Status;
import com.web.repository.InvoiceRepository;
import com.web.repository.ProductRepository;
import com.web.repository.UserRepository;
import com.web.utils.Contains;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistic")
@CrossOrigin
public class StatiticsApi {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/admin/revenue-this-month")
    public Double doanhThuThangNay(){
        Date date = new Date(System.currentTimeMillis());
        String[] str = date.toString().split("-");
        Integer year = Integer.valueOf(str[0]);
        Integer month = Integer.valueOf(str[1]);
        return invoiceRepository.calDt(month, year, Status.DA_NHAN, PayType.PAYMENT_MOMO);
    }

    @GetMapping("/admin/revenue-today")
    public Double revenueByDate(){
        Date date = new Date(System.currentTimeMillis());
        return invoiceRepository.revenueByDate(date,Status.DA_NHAN, PayType.PAYMENT_MOMO);
    }

    @GetMapping("/admin/number-invoice-today-finish")
    public Double numInvoiceToDay(){
        Date date = new Date(System.currentTimeMillis());
        return invoiceRepository.numInvoiceToDay(date,Status.DA_NHAN);
    }

    @GetMapping("/admin/number-admin")
    public Double numberAdmin(){
        return userRepository.countAdmin(Contains.ROLE_EMPLOYEE);
    }

    @GetMapping("/admin/number-user")
    public Double numberUser(){
        return userRepository.countAdmin(Contains.ROLE_USER);
    }

    @GetMapping("/admin/number-product")
    public Long numberProduct(){
        return productRepository.count();
    }

    @GetMapping("/admin/revenue-year")
    public List<Double> doanhThu(@RequestParam("year") Integer year){
        List<Double> list = new ArrayList<>();
        for(int i=1; i< 13; i++){
            Double sum = invoiceRepository.calDt(i, year, Status.DA_NHAN, PayType.PAYMENT_MOMO);
            if(sum == null){
                sum = 0D;
            }
            list.add(sum);
        }
        return list;
    }

    @GetMapping("/admin/sp-ban-chay")
    public List<Product> spBanChay(){
        List<Product> list = productRepository.sanPhamBanChay();
        return list;
    }


    // 1. API TÍNH TỔNG GIÁ TRỊ ĐẶT HÀNG THÁNG HIỆN TẠI (Đơn giản)
    @GetMapping("/admin/total-order-value-this-month")
    public Double totalOrderValueThisMonth(){
        Date date = new Date(System.currentTimeMillis());
        String[] str = date.toString().split("-");
        Integer year = Integer.valueOf(str[0]);
        Integer month = Integer.valueOf(str[1]);
        Double sum = invoiceRepository.calTotalOrderValueByMonthAndYear(month, year);
        return sum != null ? sum : 0D;
    }

    // 2. API DANH SÁCH GIÁ TRỊ ĐẶT HÀNG THEO NGÀY (Trong khoảng A đến B)
    // Thay đổi kiểu trả về sang List<DailyRevenueProjection>
    @GetMapping("/admin/daily-total-order-value-by-date-range")
    public List<DailyRevenueProjection> getDailyTotalOrderValueByDateRange(@RequestParam("fromDate") Date fromDate, @RequestParam("toDate") Date toDate) {
        return invoiceRepository.calDailyTotalOrderValueByDateRange(fromDate, toDate);
    }

    // 3. API DANH SÁCH GIÁ TRỊ ĐẶT HÀNG THEO NGÀY (Trong tháng/năm, bao gồm ngày = 0)
    // Thay đổi kiểu trả về và xử lý dữ liệu để sử dụng DailyRevenueProjection
    @GetMapping("/admin/daily-total-order-value-by-month-year")
    public List<DailyRevenueProjection> getDailyTotalOrderValueByMonthAndYear(@RequestParam("month") Integer month, @RequestParam("year") Integer year) {

        // 1. Lấy dữ liệu doanh thu thực tế (chỉ những ngày có hóa đơn)
        List<DailyRevenueProjection> actualRevenue = invoiceRepository.calDailyTotalOrderValueByMonthAndYear(month, year);

        // 2. Tạo Map để tra cứu nhanh doanh thu theo ngày
        // LƯU Ý: Sử dụng getCreatedDate() và getTotalRevenue() của interface
        Map<Date, Double> revenueMap = actualRevenue.stream()
                .collect(Collectors.toMap(
                        DailyRevenueProjection::getCreatedDate,
                        DailyRevenueProjection::getTotalRevenue
                ));

        // 3. Chuẩn bị danh sách kết quả đầy đủ
        List<DailyRevenueProjection> fullRevenueList = new ArrayList<>();

        // Lấy số ngày trong tháng đó
        YearMonth yearMonth = YearMonth.of(year, month);
        int daysInMonth = yearMonth.lengthOfMonth();

        // 4. Lặp qua tất cả các ngày trong tháng và điền dữ liệu (0 nếu không có)
        for (int day = 1; day <= daysInMonth; day++) {
            java.time.LocalDate localDate = yearMonth.atDay(day);
            Date currentDate = Date.valueOf(localDate);

            Double revenue = revenueMap.getOrDefault(currentDate, 0D);

            // Thêm một implementation đơn giản của interface
            fullRevenueList.add(new DailyRevenueProjection() {
                @Override
                public Date getCreatedDate() {
                    return currentDate;
                }

                @Override
                public Double getTotalRevenue() {
                    return revenue;
                }
            });
        }

        return fullRevenueList;
    }
}
