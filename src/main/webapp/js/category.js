async function loadCategoryIndex() {
    var url = 'http://localhost:8080/api/category/public/findAllList';
    const response = await fetch(url, {});
    var list = await response.json();
    console.log(list)
    var main = `<div class="listdmindex owl-2-style"><div class="owl-carousel owl-2" id="listcategoryindex">`
    for (i = 0; i < list.length; i++) {
        main += `<div class="media-29101">
                    <a href="product?category=${list[i].id}"><img src="${list[i].imageBanner}" alt="Image" class="img-fluid"></a>
                    <h3><a href="product?category=${list[i].id}">${list[i].name}</a></h3>
                </div>`;
    }
    main += `</div></div>`
    document.getElementById("dsmh_index").innerHTML = main;
    loadCou();
}

async function outstandingCategory() {
    var url = 'http://localhost:8080/api/category/public/outstanding';
    const response = await fetch(url, {});
    var list = await response.json();
    console.log(list)
    var main = ``
    for (i = 0; i < list.length; i++) {
        main += `<div class="col-lg-3 col-md-3 col-sm-6 col-6">
                    <a href="product?category=${list[i].id}">
                        <div class="singledmpro">
                            <img src="${list[i].imageBanner}" class="imgcatepro">
                            <span class="namedmpro">${list[i].name}</span>
                        </div>
                    </a>
                </div>`;
    }
    document.getElementById("listdmproduct").innerHTML = main;
}


async function loadCategorySub() {
    var uls = new URL(document.URL);
    var danhmuc = uls.searchParams.get("danhmuc");
    var url = `http://localhost:8080/api/category/public/sub-category?parentCategory=${danhmuc}`;
    const response = await fetch(url, {});
    var list = await response.json();
    var main = '';

    // Lấy ID của Category cha (luôn là phần tử đầu tiên)
    const parentId = list[0].id;

    for (let i = 0; i < list.length; i++) {
        const category = list[i];
        let extraClass = '';
        let isChecked = '';
        let onClickHandler = '';
        if(list[i].id == danhmuc){
            isChecked = 'checked';          // Mặc định checked
        }

        // Kiểm tra xem đây có phải là danh mục cha hay không (i=0)
        if (i === 0) {
            extraClass = 'parent-category'; // Class cho CSS và JS
            // Hàm xử lý khi click vào danh mục cha
            onClickHandler = `onclick="toggleChildren(this, ${parentId})"`;
        }
        else {
            extraClass = 'child-category'; // Class cho CSS (tạo thụt lề)
        }

        // Thêm data-parent-id cho tất cả các input con (và cả cha)
        main += `
            <div class="singlelistmenu">
                <label class="checkbox-custom ${extraClass}">
                    ${category.name}
                    <input 
                        value="${category.id}" 
                        name="categoryIds" 
                        class="inputcheck" 
                        type="checkbox" 
                        ${isChecked} 
                        data-parent-id="${parentId}"
                        ${onClickHandler}
                    >
                    <span class="checkmark-checkbox"></span>
                </label>
            </div>`;
    }

    document.getElementById("listsearchCategory").innerHTML = main;

    // Đảm bảo rằng khi load xong, nếu cha được checked thì con cũng phải checked
    // (Mặc định i=0 đã checked, nên hàm này không cần thiết lắm nếu không có logic phức tạp hơn)
    // Nhưng bạn có thể gọi hàm sau để áp dụng lần đầu nếu cần:
    // document.querySelector('.parent-category .inputcheck').checked = true;
    // toggleChildren(document.querySelector('.parent-category .inputcheck'), parentId);
}


/**
 * Khi click vào checkbox danh mục cha, chọn/bỏ chọn tất cả danh mục con.
 * * @param {HTMLInputElement} parentCheckbox - Checkbox của danh mục cha vừa được click.
 * @param {number} parentId - ID của danh mục cha.
 */
function toggleChildren(parentCheckbox, parentId) {
    // Lấy trạng thái hiện tại của checkbox cha
    const isChecked = parentCheckbox.checked;

    // Tìm tất cả các checkbox có thuộc tính data-parent-id trùng với parentId
    // và KHÔNG phải là chính nó (tránh lặp lại không cần thiết)
    const childCheckboxes = document.querySelectorAll(`
        .inputcheck[data-parent-id="${parentId}"]:not(.parent-category .inputcheck)
    `);

    // Thiết lập trạng thái checked cho tất cả danh mục con
    childCheckboxes.forEach(function(childCheckbox) {
        childCheckbox.checked = isChecked;
    });
}

async function loadThuongHieuSub() {
    var url = 'http://localhost:8080/api/trademark/public/all-trademark';
    const response = await fetch(url, {});
    var list = await response.json();
    var main = ''
    for (i = 0; i < list.length; i++) {
        main += `<div class="singlelistmenu">
                <label class="checkbox-custom cateparent">${list[i].name}</i>
                    <input value="${list[i].id}" name="trademarkIds" class="thuonghieucheck" type="checkbox">
                    <span class="checkmark-checkbox"></span>
                </label>
            </div>`
    }
    document.getElementById("listthuonghieu").innerHTML = main;
}
