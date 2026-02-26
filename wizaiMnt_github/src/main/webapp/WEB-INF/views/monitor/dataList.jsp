<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8" />
    <title>데이터 목록</title>

    <link rel="stylesheet" href="<c:url value='/resources/css/dataList.css'/>" />
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>

<body>
<div class="page">
    <div class="hint">
        <span class="hint-star">*</span> 행(데이터) 클릭시 상세화면 이동
    </div>

    <h3 class="section-title">미표출건</h3>
    <div class="pager" id="pagerNotRct">
        <button type="button" class="btn" data-act="prev">이전</button>
        <span class="page-info"></span>
        <button type="button" class="btn" data-act="next">다음</button>
    </div>
    <div class="table-wrap notrct">
        <table class="data-table" id="tblNotRct">
            <thead>
            <tr>
                <th>cat_lv1</th><th>cat_lv2</th><th>cat_lv3</th><th>FILE_PATH</th><th>FILE_NAME</th><th>CYCLE</th><th>DEL_TIME</th>
            </tr>
            </thead>
            <tbody>
            <tr><td class="empty" colspan="7">로딩중...</td></tr>
            </tbody>
        </table>
    </div>
    

    <h3 class="section-title">정상표출건</h3>
    <div class="pager" id="pagerRct">
        <button type="button" class="btn" data-act="prev">이전</button>
        <span class="page-info"></span>
        <button type="button" class="btn" data-act="next">다음</button>
    </div>
    <div class="table-wrap rct">
        <table class="data-table" id="tblRct">
            <thead>
            <tr>
                <th>cat_lv1</th><th>cat_lv2</th><th>cat_lv3</th><th>FILE_PATH</th><th>FILE_NAME</th><th>CYCLE</th><th>DEL_TIME</th>
            </tr>
            </thead>
            <tbody>
            <tr><td class="empty" colspan="7">로딩중...</td></tr>
            </tbody>
        </table>
    </div>
    
</div>

<script>
    const PAGE_SIZE = 50;

    // ✅ JSP는 URL 문자열만 내려주고, esc는 JS 함수로만 사용
    const API_URL = "<c:url value='/monitor/dataList'/>";
    const DETAIL_URL = "<c:url value='/monitor/dataDetailView'/>"; // 필요시 변경

    const state = {
        notRct: { list: [], page: 1, totalPages: 1 },
        rct:    { list: [], page: 1, totalPages: 1 }
    };

    // ✅ HTML escape (JS용)
    function esc(v) {
        if (v === null || v === undefined) return "";
        return String(v)
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    // ✅ querystring 만들기 (JS용)
    function buildQuery(params) {
        const parts = [];
        for (const k in params) {
            if (!params.hasOwnProperty(k)) continue;
            const val = params[k] == null ? "" : String(params[k]);
            parts.push(encodeURIComponent(k) + "=" + encodeURIComponent(val));
        }
        return parts.join("&");
    }

    function mapRow(row) {
        return {
        	cat_lv1: row.cat_lv1,
        	cat_lv2: row.cat_lv2,
        	cat_lv3: row.cat_lv3,
            filePath: row.file_path,
            fileName: row.file_ptn,
            cycle: row.data_cycle,
            delTime: row.data_del_time,
            raw: row
        };
    }

    function buildRowHtml(mapped) {
        const qs = buildQuery({
        	cat_lv1: mapped.cat_lv1,
        	cat_lv2: mapped.cat_lv2,
        	cat_lv3: mapped.cat_lv3,
            fileName: mapped.fileName,
            cycle: mapped.cycle
        });

        const detail = DETAIL_URL + "?" + qs;

        return (
            '<tr class="clickable" data-detail="' + esc(detail) + '">' +
                '<td>' + esc(mapped.cat_lv1) + '</td>' +
                '<td>' + esc(mapped.cat_lv2) + '</td>' +
                '<td>' + esc(mapped.cat_lv3) + '</td>' +
                '<td class="td-path" title="' + esc(mapped.filePath) + '">' + esc(mapped.filePath) + '</td>' +
                '<td class="td-name" title="' + esc(mapped.fileName) + '">' + esc(mapped.fileName) + '</td>' +
                '<td>' + esc(mapped.cycle) + '</td>' +
                '<td>' + esc(mapped.delTime) + '</td>' +
            '</tr>'
        );
    }

    function renderTable(kind) {
        const tableId = (kind === "notRct") ? "#tblNotRct" : "#tblRct";
        const pagerId = (kind === "notRct") ? "#pagerNotRct" : "#pagerRct";
        const st = state[kind];

        const total = st.list.length;
        st.totalPages = Math.max(1, Math.ceil(total / PAGE_SIZE));
        st.page = Math.min(Math.max(st.page, 1), st.totalPages);

        const start = (st.page - 1) * PAGE_SIZE;
        const end = Math.min(start + PAGE_SIZE, total);
        const slice = st.list.slice(start, end);

        const $tbody = $(tableId + " tbody");
        if (slice.length === 0) {
            $tbody.html('<tr><td class="empty" colspan="7">데이터가 없습니다.</td></tr>');
        } else {
            let html = "";
            for (let i = 0; i < slice.length; i++) {
                html += buildRowHtml(mapRow(slice[i]));
            }
            $tbody.html(html);
        }

        const $pager = $(pagerId);
        $pager.find(".page-info").text("Page " + st.page + " / " + st.totalPages + " (총 " + total + "건)");
        $pager.find('[data-act="prev"]').prop("disabled", st.page <= 1);
        $pager.find('[data-act="next"]').prop("disabled", st.page >= st.totalPages);
    }

    function bindEvents() {
        $("#pagerNotRct .btn").on("click", function () {
            const act = $(this).data("act");
            if (act === "prev") state.notRct.page--;
            if (act === "next") state.notRct.page++;
            renderTable("notRct");
        });

        $("#pagerRct .btn").on("click", function () {
            const act = $(this).data("act");
            if (act === "prev") state.rct.page--;
            if (act === "next") state.rct.page++;
            renderTable("rct");
        });

        $(document).on("click", "tr.clickable", function () {
            const url = $(this).attr("data-detail");
            if (url) window.location.href = url;
        });
    }

    function loadData() {
        $.ajax({
            url: API_URL,
            method: "GET",
            dataType: "json"
        }).done(function (res) {
            state.notRct.list = Array.isArray(res.notRct) ? res.notRct : [];
            state.rct.list = Array.isArray(res.rct) ? res.rct : [];

            state.notRct.page = 1;
            state.rct.page = 1;

            renderTable("notRct");
            renderTable("rct");
        }).fail(function () {
            $("#tblNotRct tbody").html('<tr><td class="empty" colspan="7">조회 실패</td></tr>');
            $("#tblRct tbody").html('<tr><td class="empty" colspan="7">조회 실패</td></tr>');
        });
    }

    $(function () {
        bindEvents();
        loadData();
    });
</script>
</body>
</html>
