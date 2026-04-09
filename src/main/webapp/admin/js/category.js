var token = localStorage.getItem("token");
async function loadCategory() {
    $('#example').DataTable().destroy();
    var url = 'http://localhost:8080/api/category/public/all-category';
    const response = await fetch(url, {
        method: 'GET'
    });
    var list = await response.json();
    var main = '';
    for (i = 0; i < list.length; i++) {
        main += `<tr>
                    <td>${list[i].id}</td>
                    <td>${list[i].name} ${list[i].isPrimary==true?'<span class="dmchinh"> <i class="fa fa-check-circle"></i> danh mục chính</span>':''}</td>
                    <td>${list[i].categoryParentName == null?'':list[i].categoryParentName}</td>
                    <td class="sticky-col">
                        <i onclick="deleteCategory(${list[i].id})" class="fa fa-trash-alt iconaction"></i>
                        <a href="/admin/addcategory?id=${list[i].id}"><i class="fa fa-edit iconaction"></i></a>
                    </td>
                </tr>`
    }
    document.getElementById("listcategory").innerHTML = main
    $('#example').DataTable();
}


function clearData(){
    document.getElementById("idcm").value = ""
    document.getElementById("tencm").value = ""
}


async function loadACategory() {
    var uls = new URL(document.URL)
    var id = uls.searchParams.get("id");
    if (id != null) {
        var url = 'http://localhost:8080/api/category/admin/findById?id=' + id;
        const response = await fetch(url, {
            method: 'GET',
            headers: new Headers({
                'Authorization': 'Bearer ' + token
            })
        });
        var result = await response.json();
        document.getElementById("catename").value = result.name
        result.isPrimary == true ? document.getElementById("primaryCate").checked = true : false;
        if (result.categoryParentId != null) {
            await loadAllCategory();
            document.getElementById("listdpar").value = result.categoryParentId
            document.getElementById("select2-listdpar-container").innerText = result.categoryParentName
        }
    }
}

async function saveCategory() {
    var uls = new URL(document.URL)
    var id = uls.searchParams.get("id");
    var cateparent = document.getElementById("listdpar").value

    var url = 'http://localhost:8080/api/category/admin/create';
    var payload = {
        "id": id,
        "name": document.getElementById("catename").value,
        "isPrimary": document.getElementById("primaryCate").checked,
        "category": {
            "id": document.getElementById("listdpar").value
        }
    }
    if (cateparent == -1) {
        payload.category = null
    }
    const response = await fetch(url, {
        method: 'POST',
        headers: new Headers({
            'Authorization': 'Bearer ' + token,
            'Content-Type': 'application/json'
        }),
        body: JSON.stringify(payload)
    });
    if (response.status < 300) {
        swal({
                title: "Thông báo",
                text: "thêm/sửa danh mục thành công!",
                type: "success"
            },
            function() {
                window.location.href = 'danhmuc'
            });
    }
    if (response.status == exceptionCode) {
        var result = await response.json()
        toastr.warning(result.defaultMessage);
    }
}

async function deleteCategory(id) {
    var con = confirm("Bạn chắc chắn muốn xóa danh mục này?");
    if (con == false) {
        return;
    }
    var url = 'http://localhost:8080/api/category/admin/delete?id=' + id;
    const response = await fetch(url, {
        method: 'DELETE',
        headers: new Headers({
            'Authorization': 'Bearer ' + token
        })
    });
    if (response.status < 300) {
        toastr.success("xóa danh mục thành công!");
        loadCategory();
    }
    if (response.status == exceptionCode) {
        var result = await response.json()
        toastr.warning(result.defaultMessage);
    }
}



async function loadCategoryAddProduct() {
    var url = 'http://localhost:8080/api/category/public/all-category';
    const response = await fetch(url, {
        method: 'GET'
    });
    var list = await response.json();
    var main = '';
    for (i = 0; i < list.length; i++) {
        main += `<option value="${list[i].id}">${list[i].name}</option>`
    }
    document.getElementById("listcategory").innerHTML = main
}

async function loadAllCategoryPrimary() {
    var uls = new URL(document.URL)
    var id = uls.searchParams.get("id");
    var url = 'http://localhost:8080/api/category/public/findPrimaryCategory';
    const response = await fetch(url, {
        method: 'GET'
    });
    var list = await response.json();
    var main = '<option value="-1">Chọn danh mục cha</option>';
    for (i = 0; i < list.length; i++) {
        if (list[i].id != id) {
            main += `<option value="${list[i].id}">${list[i].name}</option>`
        }
    }
    document.getElementById("listdpar").innerHTML = main
    const ser = $("#listdpar");
    ser.select2({
        placeholder: "Chọn danh mục cha",
    });
}
