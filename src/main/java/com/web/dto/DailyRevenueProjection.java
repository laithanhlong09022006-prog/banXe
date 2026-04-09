package com.web.dto;

import java.sql.Date;

public interface DailyRevenueProjection {

    Date getCreatedDate();

    // Tên phương thức getTotalRevenue() khớp với cột 'total_revenue'
    Double getTotalRevenue();
}
