package com.mnt.controller;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.mnt.scheduler.Schedule;
import com.mnt.service.MonitorService;

@Component("monitorController")
public class MonitorController {
	
	private static final Logger log = LoggerFactory.getLogger(MonitorController.class);

	@Resource(name = "monitorService")
	private MonitorService monitorService;
	
	
	public void createCheckList() throws Exception {

		//아이템리스트 가져오기
		List<Map<String, Object>> itemList = monitorService.reqItemList();
		
		for (Map<String, Object> item : itemList) {
		    System.out.println(item);
		}
		
		//주기(분)별 체크리스트 만들기
		List<Map<String, Object>> checkList = monitorService.createCheckList(itemList);
		
		//메모리 sqllist 등록(1시간후 TODO리스트)
		int inserted = monitorService.insertCheckList(checkList);
		if( inserted >= 0 ) {
			log.info(String.format("createCheckList.insertCheckList 데이터 입력 성공: %d건", inserted));
        } else {
        	log.info("createCheckList.insertCheckList 데이터 입력 실패");
        }
		
	}
	
	public void createFoldersAndFiles() throws Exception {
		monitorService.createFoldersAndFiles();
	}
	
	public void chkMonitor() throws Exception {
		System.out.println("chkMonitor");
		long start = System.currentTimeMillis();
		
		//1. 체크리스트 조회(UTC기준 현재 년월일시분으로 검색)
		List<Map<String, Object>> itemList = monitorService.selectCheckList();
		
		if(itemList.size() > 0) {
			//2. stat ctime 검색
			List<Map<String, Object>> monitorChkList = monitorService.checkMonitor(itemList);
			
			//3. 모니터결과 체크리스트 업데이트
			int updateed = monitorService.updateMonitor(monitorChkList);
			if( updateed >= 0 ) {
				System.out.println(String.format("chkMonitor.updateMonitor 데이터 업데이트 성공: %d건", updateed));
			} else {
				System.out.println("chkMonitor.updateMonitor 데이터 업데이트 실패");
			}
			
		}
		long end = System.currentTimeMillis();
		System.out.println("###execute time : "+(end-start)/1000.0+"sec");
		
	}
	
	public void chkMonitorNotRct() throws Exception {
		System.out.println("chkMonitorNotRct");
		long start = System.currentTimeMillis();
		
		//1 미수신 체크리스트 다시 체크 
		// - 체크리스트 조회(5분전 미수신(RCT_CD 2))
		// - 체크 결과값 체크리스트 업데이트, 히스토리 업데이트
		List<Map<String, Object>> itemList = monitorService.selectCheckListNotRct();
		
		if(itemList.size() > 0) {
			//2. stat ctime 검색
			List<Map<String, Object>> monitorChkList = monitorService.checkMonitorStat(itemList);
			
			//3. 모니터결과 체크리스트 업데이트
			int updateedMonitor = monitorService.updateMonitor(monitorChkList);
			if( updateedMonitor >= 0 ) {
	            System.out.println(String.format("chkMonitorNotRct.updateMonitor 성공: %d건", updateedMonitor));
	        } else {
	            System.out.println("chkMonitorNotRct.updateMonitor 데이터 업데이트 실패");
	        }
			
		}
		long end = System.currentTimeMillis();
		System.out.println("###execute time : "+(end-start)/1000.0+"sec");
	}
}
