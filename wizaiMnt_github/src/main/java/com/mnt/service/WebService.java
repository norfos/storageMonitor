package com.mnt.service;

import java.util.Map;

public interface WebService {
	
	Map<String, Object> dataList() throws Exception;
	Map<String, Object> widgetData() throws Exception;
    Map<String, Object> widgetDetail(String dataSatellite) throws Exception;
    Map<String, Object> widgetPivot(String dataSatellite, String dataLvl) throws Exception;
	
}
