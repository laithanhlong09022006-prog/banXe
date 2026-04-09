var token = localStorage.getItem("token");

const VND = new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
});

function formatmoney(money) {
    return VND.format(money);
}

// Hàm vẽ biểu đồ tổng quát
function drawChart(elementId, type, labels, data, labelText, nam) {
    // Xóa biểu đồ cũ
    document.getElementById(elementId).parentNode.innerHTML = `<canvas id="${elementId}"></canvas>`;

    const ctx = document.getElementById(elementId).getContext('2d');
    const myChart = new Chart(ctx, {
        type: type,
        data: {
            labels: labels,
            datasets: [{
                label: labelText,
                backgroundColor: 'rgba(161, 198, 247, 1)',
                borderColor: 'rgb(47, 128, 237)',
                data: data,
            }]
        },
        options: {
            scales: {
                yAxes: [{
                    ticks: {
                        callback: function(value) {
                            return formatmoney(value);
                        }
                    }
                }]
            }
        },
    });
}

// 1. THỐNG KÊ THEO NĂM (12 tháng) - Cập nhật ID
async function revenueYear(nam) {
    if (nam < 2000) {
        nam = new Date().getFullYear();
    }
    // Sử dụng API calTotalOrderValueByMonthAndYear qua /revenue-year (List 12 tháng)
    var url = 'http://localhost:8080/api/statistic/admin/revenue-year?year=' + nam;

    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({
            'Authorization': 'Bearer ' + token
        })
    });
    var list = await response.json();

    var data = list.map(item => item == null ? 0 : item);
    var labelText = 'Tổng giá trị đặt hàng năm ' + nam;
    var labels = ["tháng 1", "tháng 2", "tháng 3", "tháng 4",
        "tháng 5", "tháng 6", "tháng 7", "tháng 8", "tháng 9", "tháng 10", "tháng 11", "tháng 12"
    ];

    drawChart("chart-year", 'bar', labels, data, labelText, nam);
}

function loadByNam() {
    var nam = document.getElementById("nams").value;
    revenueYear(nam);
}

// 2. THỐNG KÊ THEO THÁNG + NĂM (Các ngày trong tháng)
async function revenueMonthYear(year, month) {
    if (month == null || year == null) {
        year = document.getElementById("select-year-month").value;
        month = document.getElementById("select-month").value;
    }

    // Sử dụng API calDailyTotalOrderValueByMonthAndYear
    var url = `http://localhost:8080/api/statistic/admin/daily-total-order-value-by-month-year?month=${month}&year=${year}`;

    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({
            'Authorization': 'Bearer ' + token
        })
    });
    var list = await response.json();

    // Dữ liệu từ API trả về List<DailyRevenueProjection> { createdDate, totalRevenue }
    var labels = list.map(item => {
        // Lấy ngày từ chuỗi yyyy-mm-dd
        return item.createdDate.split('-')[2];
    });
    var data = list.map(item => item.totalRevenue == null ? 0 : item.totalRevenue);
    var labelText = `Tổng giá trị đặt hàng tháng ${month} năm ${year}`;

    drawChart("chart-month-day", 'line', labels, data, labelText, year);
}

function loadByMonthYear() {
    revenueMonthYear(null, null); // Lấy giá trị từ dropdown
}


// 3. THỐNG KÊ THEO KHOẢNG NGÀY
async function revenueDateRange() {
    var fromDate = document.getElementById("date-from").value;
    var toDate = document.getElementById("date-to").value;

    if (!fromDate || !toDate) {
        toastr.error("Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.");
        return;
    }

    // Sử dụng API calDailyTotalOrderValueByDateRange
    var url = `http://localhost:8080/api/statistic/admin/daily-total-order-value-by-date-range?fromDate=${fromDate}&toDate=${toDate}`;

    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({
            'Authorization': 'Bearer ' + token
        })
    });
    var list = await response.json();

    if (list.length === 0) {
        toastr.warning("Không có đơn hàng nào trong khoảng thời gian này.");
        // Xóa biểu đồ cũ và hiển thị thông báo
        document.getElementById("chart-range").parentNode.innerHTML = `<p style="text-align: center; padding: 50px;">Không có dữ liệu để hiển thị.</p>`;
        return;
    }

    // Dữ liệu từ API chỉ trả về những ngày CÓ dữ liệu (List<DailyRevenueProjection>)
    var labels = list.map(item => item.createdDate);
    var data = list.map(item => item.totalRevenue);
    var labelText = `Giá trị đặt hàng từ ${fromDate} đến ${toDate}`;

    drawChart("chart-range", 'line', labels, data, labelText, null);
}

function loadByDateRange() {
    revenueDateRange();
}



// ... (Giữ nguyên các hàm formatmoney, drawChart, revenueYear, revenueMonthYear, revenueDateRange...)

// LƯU Ý: Đây là một hàm helper để tạo và tải file Excel, tránh lặp lại code
function createAndDownloadExcel(finalData, sheetName, fileName) {
    const ws = XLSX.utils.aoa_to_sheet(finalData);

    // Áp dụng Định dạng (Độ rộng cột và Tiêu đề)
    ws['!cols'] = [
        { wch: 20 }, // Cột 1: Thời gian (Năm/Ngày/Tháng)
        { wch: 30 } // Cột 2: Tổng giá trị đặt hàng
    ];

    const headerStyle = {
        font: { name: 'Times New Roman', sz: 14, bold: true },
        alignment: { horizontal: "center", vertical: "center" },
        fill: { fgColor: { rgb: "E9ECEF" } }
    };

    // Lấy phạm vi của tiêu đề (A1 đến B1)
    const range = XLSX.utils.decode_range(ws['!ref']);
    for (let C = range.s.c; C <= range.e.c; ++C) {
        const cell_address = XLSX.utils.encode_cell({ c: C, r: 0 });
        if (ws[cell_address]) {
            ws[cell_address].s = headerStyle;
        }
    }

    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, sheetName);
    XLSX.writeFile(wb, fileName + "_" + new Date().toISOString().slice(0, 10) + ".xlsx");
    toastr.success(`Xuất file Excel ${fileName} thành công!`);
}


// ----------------------------------------------------------------------------------
// HÀM XUẤT EXCEL 1: DOANH THU THEO NĂM (12 THÁNG)
// ----------------------------------------------------------------------------------
async function exportRevenueYear() {
    var nam = document.getElementById("nams").value;
    if (nam < 2000) {
        nam = new Date().getFullYear();
    }

    // 1. Gọi API để lấy dữ liệu 12 tháng
    var url = 'http://localhost:8080/api/statistic/admin/revenue-year?year=' + nam;
    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({ 'Authorization': 'Bearer ' + token })
    });

    if (!response.ok) {
        toastr.error("Không thể tải dữ liệu doanh thu năm.");
        return;
    }
    var list = await response.json();

    // 2. Chuẩn bị dữ liệu cho Worksheet
    const header = ['Tháng', 'Tổng giá trị đặt hàng (VND)'];
    const monthLabels = ["Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
        "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"];

    const data = list.map((revenue, index) => {
        return [
            monthLabels[index] + ' năm ' + nam,
            revenue || 0
        ];
    });

    const finalData = [header, ...data];

    // 3. Tạo và tải file Excel
    createAndDownloadExcel(finalData, "DoanhThuTheoNam", "DoanhThu_" + nam);
}


// ----------------------------------------------------------------------------------
// HÀM XUẤT EXCEL 2: DOANH THU THEO THÁNG + NĂM (Theo ngày)
// ----------------------------------------------------------------------------------
async function exportRevenueMonthYear() {
    var year = document.getElementById("select-year-month").value;
    var month = document.getElementById("select-month").value;

    if (!year || !month) {
        toastr.error("Vui lòng chọn đầy đủ Tháng và Năm.");
        return;
    }

    // 1. Gọi API để lấy dữ liệu theo ngày trong tháng/năm (bao gồm cả ngày = 0)
    var url = `http://localhost:8080/api/statistic/admin/daily-total-order-value-by-month-year?month=${month}&year=${year}`;
    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({ 'Authorization': 'Bearer ' + token })
    });

    if (!response.ok) {
        toastr.error("Không thể tải dữ liệu doanh thu tháng/năm.");
        return;
    }
    var list = await response.json();

    // 2. Chuẩn bị dữ liệu cho Worksheet
    const header = ['Ngày', 'Tổng giá trị đặt hàng (VND)'];

    // Dữ liệu trả về là List<DailyRevenueProjection> { createdDate, totalRevenue }
    const data = list.map(item => {
        return [
            item.createdDate, // Dữ liệu ngày dạng yyyy-mm-dd
            item.totalRevenue || 0
        ];
    });

    const finalData = [header, ...data];

    // 3. Tạo và tải file Excel
    createAndDownloadExcel(finalData, `DoanhThuT${month}N${year}`, `DoanhThu_Thang${month}_Nam${year}`);
}


// ----------------------------------------------------------------------------------
// HÀM XUẤT EXCEL 3: DOANH THU THEO KHOẢNG NGÀY
// ----------------------------------------------------------------------------------
async function exportRevenueDateRange() {
    var fromDate = document.getElementById("date-from").value;
    var toDate = document.getElementById("date-to").value;

    if (!fromDate || !toDate) {
        toastr.error("Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.");
        return;
    }

    // 1. Gọi API để lấy dữ liệu theo khoảng ngày
    var url = `http://localhost:8080/api/statistic/admin/daily-total-order-value-by-date-range?fromDate=${fromDate}&toDate=${toDate}`;
    const response = await fetch(url, {
        method: 'GET',
        headers: new Headers({ 'Authorization': 'Bearer ' + token })
    });

    if (!response.ok) {
        toastr.error("Không thể tải dữ liệu doanh thu theo khoảng ngày.");
        return;
    }
    var list = await response.json();

    // Nếu không có dữ liệu
    if (list.length === 0) {
        toastr.warning("Không có dữ liệu đơn hàng trong khoảng thời gian này để xuất Excel.");
        return;
    }

    // 2. Chuẩn bị dữ liệu cho Worksheet
    const header = ['Ngày', 'Tổng giá trị đặt hàng (VND)'];

    const data = list.map(item => {
        return [
            item.createdDate,
            item.totalRevenue || 0
        ];
    });

    const finalData = [header, ...data];

    // 3. Tạo và tải file Excel
    createAndDownloadExcel(finalData, "DoanhThuKhoangNgay", "DoanhThu_KhoangNgay");
}