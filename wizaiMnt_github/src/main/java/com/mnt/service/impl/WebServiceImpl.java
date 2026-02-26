package com.mnt.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mnt.dao.WebDao;
import com.mnt.service.WebService;

@Service("webService")
public class WebServiceImpl implements WebService{
	
	@Autowired
	WebDao webDao;
	
	@Override
	public Map<String, Object> dataList() throws Exception {

        // 1) DAO에서 각각 조회
        List<Map<String, Object>> notRctList = webDao.selectNotRctDataList();
        List<Map<String, Object>> rctList    = webDao.selectRctDataList();

        // 2) Map으로 묶기
        Map<String, Object> result = new HashMap<>();
        result.put("notRct", notRctList);
        result.put("rct", rctList);

        return result;
    }
	
	@Override
    public Map<String, Object> widgetData() throws Exception {
        List<Map<String, Object>> gbList = webDao.selectRctGb();

        List<Map<String, Object>> widgets = new ArrayList<>();

        for (Map<String, Object> gb : gbList) {
            String cat_lv1 = String.valueOf(gb.get("cat_lv1"));

            Map<String, Object> p = new HashMap<>();
            p.put("cat_lv1", cat_lv1);

            List<Map<String, Object>> top3 = webDao.selectRctDataWidgetTop3(p);

            Map<String, Object> widget = new HashMap<>();
            widget.put("cat_lv1", cat_lv1);
            List<Map<String, Object>> all = webDao.selectRctDataWidgetAll(p);

            widget.put("top3", top3);
            widget.put("allCount", (all == null ? 0 : all.size()));

            widgets.add(widget);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("widgets", widgets);
        return result;
    }
	
	@Override
    public Map<String, Object> widgetDetail(String cat_lv1) throws Exception {
        Map<String, Object> p = new HashMap<>();
        p.put("cat_lv1", cat_lv1);

        List<Map<String, Object>> all = webDao.selectRctDataWidgetAll(p);

        Map<String, Object> result = new HashMap<>();
        result.put("cat_lv1", cat_lv1);
        result.put("list", all);
        return result;
    }
	
	@Override
    public Map<String, Object> widgetPivot(String cat_lv1, String cat_lv2) throws Exception {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("cat_lv1", cat_lv1);
        p.put("cat_lv2", cat_lv2);

        List<Map<String, Object>> types = webDao.selectRctDataWidgetPivotTypes(p);
        List<Map<String, Object>> cells = webDao.selectRctDataWidgetPivot(p);

        Map<String, Object> res = new HashMap<String, Object>();
        res.put("cat_lv1", cat_lv1);
        res.put("cat_lv2", cat_lv2);
        res.put("types", types);
        res.put("cells", cells);

        return res;
    }
	
	
	
	
	
}
