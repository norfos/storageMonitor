package com.mnt.web;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.mnt.service.WebService;

@Controller
public class WebController {
	
	private static final Logger log = LoggerFactory.getLogger(WebController.class);
	
	@Autowired
    private WebService webService;
	
	@GetMapping({"/monitor/dataListView"})
    public String dataListView(@RequestParam Map<String, Object> paramMap, Model model, HttpServletRequest req) throws Exception {
		return "monitor/dataList";
	}

    @GetMapping("/monitor/dataList")
    @ResponseBody
    public Map<String, Object> dataList() throws Exception {
        return webService.dataList();
    }
    
    @GetMapping({"/monitor/dataWidgetView"})
    public String dataWidgetView() {
        return "monitor/dataWidget";
    }
    
    @GetMapping("/monitor/dataWidget")
    @ResponseBody
    public Map<String, Object> dataWidget() throws Exception {
        return webService.widgetData();
    }
    
    @GetMapping("/monitor/dataWidgetDetail")
    @ResponseBody
    public Map<String, Object> dataWidgetDetail(@RequestParam("cat_lv1") String cat_lv1) throws Exception {
        return webService.widgetDetail(cat_lv1);
    }
    
    @GetMapping("/monitor/dataWidgetPivot")
    @ResponseBody
    public Map<String, Object> widgetPivot(@RequestParam("cat_lv1") String cat_lv1, @RequestParam("cat_lv2") String cat_lv2) throws Exception {
        return webService.widgetPivot(cat_lv1, cat_lv2);
    }
    
    
}
