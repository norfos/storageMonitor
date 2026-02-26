<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8" />
    <title>Widget Board</title>

    <link rel="stylesheet" href="<c:url value='/resources/css/dataWidget.css'/>" />
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
</head>
<body>

<div class="widget-page">
    <div class="widget-grid" id="widgetGrid">
        <!-- widgets injected -->
    </div>

    <!-- 펼치기 패널(오른쪽/왼쪽에 붙는 floating panel) -->
    <div class="widget-panel" id="widgetPanel" style="display:none;">
        <div class="panel-header">
            <div class="panel-title" id="panelTitle">-</div>
            <button type="button" class="panel-close" id="panelClose">닫기</button>
        </div>
        <div class="panel-body">
            <table class="panel-table">
                <thead>
                <tr>
                    <th style="width:50%;">TYPE</th>
                    <th style="width:50%;">TOT/SUC/FAIL</th>
                </tr>
                </thead>
                <tbody id="panelTbody">
                <tr><td colspan="2" class="empty">로딩중...</td></tr>
                </tbody>
            </table>
        </div>
    </div>
    
    <!-- ✅ 행 클릭 모달(팝업) -->
    <div class="modal-dim" id="rowModalDim" style="display:none;"></div>
    <div class="modal" id="rowModal" style="display:none;">
	  	<div class="modal-head">
	    	<div class="modal-title" id="rowModalTitle">상세</div>
	    	<button type="button" class="modal-close" id="rowModalClose">X</button>
	  	</div>
	  	<div class="modal-body">
	    	<table class="modal-table pivot-table">
		      	<thead id="rowModalThead">
		        	<tr><th colspan="3">로딩중...</th></tr>
		      	</thead>
	      		<tbody id="rowModalTbody">
	        		<tr><td colspan="3" class="empty">로딩중...</td></tr>
	      		</tbody>
	    	</table>
	  	</div>
	</div>

</div>

<script>
    const API_LIST = "<c:url value='/monitor/dataWidget'/>";
    const API_DETAIL = "<c:url value='/monitor/dataWidgetDetail'/>";
    const API_PIVOT = "<c:url value='/monitor/dataWidgetPivot'/>";

    function esc(v) {
        if (v === null || v === undefined) return "";
        return String(v)
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    // fail_cnt > 0 이면 빨강 표시
    function rowClass(failCnt) {
	    const n = Number(failCnt || 0);
	    return (n > 0) ? "bad" : "";
	}
	
	function buildRow(cat_lv1, r) {
	    const cat_lv2 = r.cat_lv2 || "";
	    const tot  = r.tot_cnt  || 0;
	    const suc  = r.suc_cnt  || 0;
	    const fail = r.fail_cnt || 0;
	
	    return ''
		    + '<tr class="click-row ' + rowClass(fail) + '" cat_lv1="' + esc(cat_lv1) + '" cat_lv2="' + esc(cat_lv2) + '">'
	        +   '<td>' + esc(cat_lv2) + '</td>'
	        +   '<td class="cnt">' + esc(tot) + '/' + esc(suc) + '/' + esc(fail) + '</td>'
	        + '</tr>';
	}
	
	function buildTop3Rows(cat_lv1, top3) {
	    if (!top3 || top3.length === 0) {
	        return '<tr><td colspan="2" class="empty">데이터 없음</td></tr>';
	    }
	    let html = '';
	    for (let i = 0; i < top3.length; i++) {
	        html += buildRow(cat_lv1, top3[i]);
	    }
	    return html;
	}


	function buildWidgetCard(w) {
	    var cat_lv1 = w.cat_lv1;
	    var top3 = w.top3;
	    var allCount = Number(w.allCount || 0);

	    var html = '';
	    html += '<div class="widget-card" data-cat-lv1="' + esc(cat_lv1) + '">';
	    html +=   '<div class="widget-head">' + esc(cat_lv1) + '</div>';
	    html +=   '<table class="widget-table"><tbody>';
	    html +=     buildTop3Rows(cat_lv1, top3);

	    // ✅ 3건 초과일 때만 펼치기 표시
	    if (allCount > 3) {
	        html += '<tr><td colspan="2" class="more"><a href="javascript:void(0)" class="btn-more">(펼치기)</a></td></tr>';
	    }

	    html +=   '</tbody></table>';
	    html += '</div>';
	    return html;
	}



	function loadWidgets() {
        $.ajax({
            url: API_LIST,
            method: "GET",
            dataType: "json"
        }).done(function(res){
            var widgets = (res && Array.isArray(res.widgets)) ? res.widgets : [];
            if (widgets.length === 0) {
                $("#widgetGrid").html('<div class="empty-box">표시할 위젯이 없습니다.</div>');
                return;
            }

            var html = '';
            for (var i=0; i<widgets.length; i++) html += buildWidgetCard(widgets[i]);
            $("#widgetGrid").html(html);
        }).fail(function(){
            $("#widgetGrid").html('<div class="empty-box">위젯 조회 실패</div>');
        });
    }

    // 클릭한 카드 위치 기준으로 패널을 좌/우 중 넓은 곳으로 배치
    function positionPanelNear($card) {
        const panel = $("#widgetPanel");
        const cardOffset = $card.offset();
        const cardW = $card.outerWidth();
        const cardH = $card.outerHeight();

        const winW = $(window).width();
        const panelW = panel.outerWidth() || 520;

        const spaceLeft = cardOffset.left;
        const spaceRight = winW - (cardOffset.left + cardW);

        // 기본은 오른쪽, 공간 부족하면 왼쪽
        let left;
        if (spaceRight >= panelW || spaceRight >= spaceLeft) {
            left = cardOffset.left + cardW + 14; // 오른쪽
        } else {
            left = cardOffset.left - panelW - 14; // 왼쪽
        }

        // 화면 벗어나지 않게 보정
        if (left < 10) left = 10;
        if (left + panelW > winW - 10) left = winW - panelW - 10;

        // 세로는 카드 상단에 맞추되, 너무 위/아래 벗어나면 보정
        let top = cardOffset.top;
        const winH = $(window).height();
        const scrollTop = $(window).scrollTop();
        const panelH = panel.outerHeight() || 520;

        const minTop = scrollTop + 10;
        const maxTop = scrollTop + winH - panelH - 10;

        if (top < minTop) top = minTop;
        if (top > maxTop) top = Math.max(minTop, maxTop);

        panel.css({ left: left + "px", top: top + "px" });
    }

    function loadPanel(cat_lv1, $card) {
    	console.log("loadPanel cat_lv1 =", cat_lv1, "type=", typeof cat_lv1);
        $("#panelTitle").text(cat_lv1);
        $("#panelTbody").html('<tr><td colspan="2" class="empty">로딩중...</td></tr>');
        $("#widgetPanel").show();
        positionPanelNear($card);

        $.ajax({
            url: API_DETAIL,
            method: "GET",
            data: { cat_lv1: cat_lv1 },
            dataType: "json"
        }).done(function (res) {
            var list = (res && Array.isArray(res.list)) ? res.list : [];
            if (list.length === 0) {
                $("#panelTbody").html('<tr><td colspan="2" class="empty">데이터 없음</td></tr>');
                return;
            }

            var html = "";
            for (var i = 0; i < list.length; i++) {
                var r = list[i];

                var cat_lv2 = (r.cat_lv2 != null) ? r.cat_lv2 : "";
                var tot  = (r.tot_cnt  != null) ? r.tot_cnt  : 0;
                var suc  = (r.suc_cnt  != null) ? r.suc_cnt  : 0;
                var fail = (r.fail_cnt != null) ? r.fail_cnt : 0;

                html += ''
                    + '<tr class="click-row ' + rowClass(fail) + '" cat_lv1="' + esc(cat_lv1) + '" cat_lv2="' + esc(cat_lv2) + '">'
                    +   '<td>' + esc(cat_lv2) + '</td>'
                    +   '<td class="cnt">' + esc(tot) + '/' + esc(suc) + '/' + esc(fail) + '</td>'
                    + '</tr>';
            }

            $("#panelTbody").html(html);
        }).fail(function () {
            $("#panelTbody").html('<tr><td colspan="2" class="empty">조회 실패</td></tr>');
        });
    }
    
    // ====== ✅ 피벗 모달 ======
    function openPivotModal(cat_lv1, cat_lv2) {
        $("#rowModalTitle").text(cat_lv1 + " / " + cat_lv2);
        $("#rowModalDim").show();
        $("#rowModal").show();

        // 로딩 상태
        $("#rowModalThead").html('<tr><th colspan="3">로딩중...</th></tr>');
        $("#rowModalTbody").html('<tr><td colspan="3" class="empty">로딩중...</td></tr>');

        $.ajax({
            url: API_PIVOT,
            method: "GET",
            data: { cat_lv1: cat_lv1, cat_lv2: cat_lv2 },
            dataType: "json"
        }).done(function(res){
            var typesArr = (res && Array.isArray(res.types)) ? res.types : [];
            var cellsArr = (res && Array.isArray(res.cells)) ? res.cells : [];

            // types: ["AI","DRY",...]
            var types = [];
            for (var i=0; i<typesArr.length; i++) {
                var t = typesArr[i].cat_lv3;
                if (t != null) types.push(String(t));
            }

            // 헤더 생성: I_TIME, C_TIME, (data_type들...)
            var theadHtml = '<tr>'
                + '<th style="width:160px;">기준 시간</th>'
                + '<th style="width:160px;">체크 시간</th>';

            for (var k=0; k<types.length; k++) {
                theadHtml += '<th>' + esc(types[k]) + '</th>';
            }
            theadHtml += '</tr>';
            $("#rowModalThead").html(theadHtml);

            if (cellsArr.length === 0) {
                $("#rowModalTbody").html('<tr><td colspan="' + (2+types.length) + '" class="empty">데이터 없음</td></tr>');
                return;
            }

            // cells를 (i_time + c_time) 기준으로 row map 구성
            // rowKey = i_time + '||' + c_time
            var rowMap = {};   // key -> {i, c, colMap{type:result}}
            var rowKeys = [];  // 순서 유지

            for (var j=0; j<cellsArr.length; j++) {
                var c = cellsArr[j];
                var it = c.data_i_time || "";
                var ct = c.data_c_time || "";
                var dt = c.cat_lv3 || "";
                var val = c.cat_lv3_result || "";

                var key = it + "||" + ct;
                if (!rowMap[key]) {
                    rowMap[key] = { i: it, c: ct, col: {} };
                    rowKeys.push(key);
                }
                rowMap[key].col[String(dt)] = String(val);
            }

            // 바디 생성
            var tbodyHtml = '';
            for (var r=0; r<rowKeys.length; r++) {
                var key2 = rowKeys[r];
                var obj = rowMap[key2];

                tbodyHtml += '<tr>'
                    + '<td>' + esc(obj.i) + '</td>'
                    + '<td>' + esc(obj.c) + '</td>';

                for (var x=0; x<types.length; x++) {
                    var typeName = types[x];
                    var cellVal = obj.col[typeName] ? obj.col[typeName] : '-';
                    tbodyHtml += '<td class="pivot-cell">' + esc(cellVal) + '</td>';
                }
                tbodyHtml += '</tr>';
            }

            $("#rowModalTbody").html(tbodyHtml);

        }).fail(function(){
            $("#rowModalThead").html('<tr><th colspan="3">오류</th></tr>');
            $("#rowModalTbody").html('<tr><td colspan="3" class="empty">조회 실패</td></tr>');
        });
    }


    function closeRowModal() {
        $("#rowModalDim").hide();
        $("#rowModal").hide();
    }


    $(function () {
        loadWidgets();

        // 펼치기 클릭
        $(document).on("click", ".btn-more", function () {
            const $card = $(this).closest(".widget-card");
            const cat_lv1 = $card.data("catLv1");
            loadPanel(cat_lv1, $card);
        });

        // 패널 닫기
        $("#panelClose").on("click", function () {
            $("#widgetPanel").hide();
        });

        // 스크롤/리사이즈 시 열려있으면 위치 재계산
        $(window).on("resize scroll", function () {
            const panel = $("#widgetPanel");
            if (panel.is(":visible")) {
                const cat_lv1 = $("#panelTitle").text();
                const $card = $(".widget-card[cat_lv1='" + cat_lv1 + "']");
                if ($card.length) positionPanelNear($card);
            }
        });
        
     	// ✅ 위젯 목록/패널 행 클릭 (둘 다 class=click-row)
        $(document).on("click", "tr.click-row", function(){
            var cat_lv1 = $(this).attr("cat_lv1");
            var cat_lv2 = $(this).attr("cat_lv2");
            if (cat_lv1 && cat_lv2) openPivotModal(cat_lv1, cat_lv2);
        });
        
        $("#rowModalClose").on("click", closeRowModal);
        $("#rowModalDim").on("click", closeRowModal);
        
     	// 모달/패널 외부 클릭 시 닫기
        $(document).on("mousedown", function (e) {
            var $target = $(e.target);

            // 모달
            if ($("#rowModal").is(":visible")) {
                if ($target.closest("#rowModal").length === 0) closeRowModal();
                return;
            }

            // 패널
            if ($("#widgetPanel").is(":visible")) {
                if ($target.closest("#widgetPanel").length === 0 && $target.closest(".btn-more").length === 0) {
                    $("#widgetPanel").hide();
                }
            }
        });


    });
</script>
</body>
</html>
