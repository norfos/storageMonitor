package com.mnt.service;

import java.util.List;
import java.util.Map;

public interface MonitorService {
	
	public List<Map<String, Object>> reqItemList() throws Exception;
	
	public List<Map<String, Object>> createCheckList(List<Map<String, Object>> list) throws Exception;
	
	public int insertCheckList(List<Map<String, Object>> dataMapList) throws Exception;
	
	public List<Map<String, Object>> checkMonitor(List<Map<String, Object>> list) throws Exception;
	
	public void createFoldersAndFiles() throws Exception;
	
	public List<Map<String, Object>> selectCheckList() throws Exception;
	
	public int updateMonitor(List<Map<String, Object>> dataMapList) throws Exception;
	
	public List<Map<String, Object>> selectCheckListNotRct() throws Exception;
	
	public List<Map<String, Object>> checkMonitorStat(List<Map<String, Object>> list) throws Exception;
	
}
