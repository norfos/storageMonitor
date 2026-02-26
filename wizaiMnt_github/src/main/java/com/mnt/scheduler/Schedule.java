package com.mnt.scheduler;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.mnt.controller.MonitorController;

@Component
public class Schedule {
	
	private static final Logger log = LoggerFactory.getLogger(Schedule.class);
	
	@Resource(name = "monitorController")
	private MonitorController monitorController;
	
	@Value("${schedule.zone}")
	private String scheduleZone;

	@Value("${schedule.cron}")
	private String scheduleCron;
	
//	@Scheduled(cron = "${schedule.cron}", zone = "${schedule.zone}")
	public void scheTest() {
	    log.info("active schedule.cron={}, schedule.zone={}, systemDefaultZone={}",
	    		scheduleCron, scheduleZone, java.time.ZoneId.systemDefault());
	    System.out.println("sche02 test!!!!!");
	}
	
	/**
	 * 스케쥴 설정 변경 방법
	 * Application.java Run as > Run Coufiguration > VM arguments 에 -Dspring.profiles.active=localtest 입력시
	 * src/main/resources/application-localtest.yml 설정 값 적용
	 */
	//체크리스트 생성(전일 23시 실행)
//	@Scheduled(cron = "0 0 23 * * *", zone = "${schedule.zone}")
    public void sche01 () {
		try {
			log.info("###체크리스트 생성");
			monitorController.createCheckList();
		} catch (Exception e) {
			e.printStackTrace();
		}
    }
    
    //모니터 체크(1분마다 실행)
//  	@Scheduled(cron = "0 * * * * *")
  	public void sche02 () {
  		try {
  			System.out.println("모니터 체크(1분마다 실행)");
  			
  			monitorController.chkMonitor();
  			monitorController.chkMonitorNotRct();
  		} catch (Exception e) {
  			e.printStackTrace();
  		}
  	}
	
	
}
