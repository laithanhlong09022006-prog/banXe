package com.web.repository;

import com.web.dto.DailyRevenueDTO;
import com.web.dto.DailyRevenueProjection;
import com.web.entity.Category;
import com.web.entity.Invoice;
import com.web.enums.PayType;
import com.web.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice,Long> {

    @Modifying
    @Transactional
    @Query("update Invoice i set i.userAddress = null where i.userAddress.id = ?1")
    int setNull(Long userAdressId);

    @Query("select i from Invoice i where i.userAddress.user.id = ?1 order by i.id desc ")
    List<Invoice> findByUser(Long idUser);

    @Query("select i from Invoice i where i.createdDate >= ?1 and i.createdDate <= ?2")
    Page<Invoice> findByDate(Date from, Date to, Pageable pageable);


    @Query("select i from Invoice i where i.createdDate >= ?1 and i.createdDate <= ?2 and i.status = ?3")
    public Page<Invoice> findByDateAndStatus(Date from, Date to, Status status, Pageable pageable);

    @Query("select i from Invoice i where i.createdDate >= ?1 and i.createdDate <= ?2 and i.payType = ?3")
    public Page<Invoice> findByDateAndPaytype(Date from, Date to, PayType payType, Pageable pageable);

    @Query("select i from Invoice i where i.createdDate >= ?1 and i.createdDate <= ?2 and i.payType = ?3 and i.status = ?4")
    public Page<Invoice> findByDateAndPaytypeAndStatus(Date from, Date to, PayType payType,Status statusId, Pageable pageable);


    @Query(value = "select sum(i.total_amount) from invoice i where Month(i.created_date) = ?1 and Year(i.created_date) = ?2 and (i.pay_type != 1 or i.status = 3)", nativeQuery = true)
    public Double calDt(Integer thang, Integer month, Status status, PayType payType);

    @Query(value = "select sum(i.total_amount) from invoice i \n" +
            "WHERE (i.status = 3 or i.pay_type != 1 ) and i.created_date = ?1", nativeQuery = true)
    public Double revenueByDate(Date ngay, Status status, PayType payType);

    @Query(value = "select count(i.id) from invoice i\n" +
            "where i.status = 3 and i.created_date = ?1",nativeQuery = true)
    public Double numInvoiceToDay(Date ngay, Status status);

    // 1. Lấy danh sách tổng giá trị đặt hàng theo ngày trong một khoảng thời gian
    @Query(value = "SELECT i.created_date AS createdDate, SUM(i.total_amount) AS totalRevenue FROM invoice i " +
            "WHERE i.created_date BETWEEN ?1 AND ?2 " +
            "GROUP BY i.created_date " +
            "ORDER BY i.created_date ASC",
            nativeQuery = true)
    List<DailyRevenueProjection> calDailyTotalOrderValueByDateRange(Date fromDate, Date toDate);

    // 2. Lấy danh sách tổng giá trị đặt hàng theo ngày trong một tháng và năm cụ thể
    @Query(value = "SELECT i.created_date AS createdDate, SUM(i.total_amount) AS totalRevenue FROM invoice i " +
            "WHERE MONTH(i.created_date) = ?1 AND YEAR(i.created_date) = ?2 " +
            "GROUP BY i.created_date " +
            "ORDER BY i.created_date ASC",
            nativeQuery = true)
    List<DailyRevenueProjection> calDailyTotalOrderValueByMonthAndYear(Integer month, Integer year);

    // 3. Tính tổng giá trị đặt hàng của tháng/năm (cho API tổng quan/tóm tắt)
    @Query(value = "SELECT SUM(i.total_amount) FROM invoice i " +
            "WHERE MONTH(i.created_date) = ?1 AND YEAR(i.created_date) = ?2", nativeQuery = true)
    Double calTotalOrderValueByMonthAndYear(Integer month, Integer year);
}
