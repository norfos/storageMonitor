package com.mnt.service.impl;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mnt.dao.MetadataDao;
import com.mnt.dao.MonitorDao;
import com.mnt.service.MonitorService;
import com.mnt.util.CmdUtil;

@Service("monitorService")
public class MonitorServiceImpl implements MonitorService{
	
	private static final Logger log = LoggerFactory.getLogger(MonitorServiceImpl.class);
	
	private static final ZoneId ZONE_KST = ZoneId.of("Asia/Seoul");
    private static final ZoneId ZONE_UTC = ZoneOffset.UTC;

    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter HH = DateTimeFormatter.ofPattern("HH");
    private static final DateTimeFormatter MM = DateTimeFormatter.ofPattern("mm");
	
	@Autowired
	MetadataDao metaDao;
	
	@Autowired
	MonitorDao monitorDao;

	@Override
	public List<Map<String, Object>> reqItemList() throws Exception {
		return metaDao.itemList();
	}
	
	
	/**
     * itemList의 각 행에 대해 "KST 기준 다음날(00:00~23:59:59)" 하루치 resultList 생성
     * @param itemList  {tz_cd, data_cycle, data_del_time, file_path, file_ptn} 포함
     * @param runAtKst  이 로직이 실행된 시각(전일 23시 KST) - 테스트/운영 주입용
     */
	@Override
	public List<Map<String, Object>> createCheckList(List<Map<String, Object>> itemList) throws Exception {

        List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();

        // 기준: 현재 시각 → KST → 다음날 00:00
        ZonedDateTime startKst = ZonedDateTime.now(ZONE_KST).minusDays(1)		//test 오늘 데이터 만들기
        //ZonedDateTime startKst = ZonedDateTime.now(ZONE_KST).minusDays(1)
                .toLocalDate()
                .plusDays(1)
                .atStartOfDay(ZONE_KST);

        ZonedDateTime endExclusiveKst = startKst.plusDays(1); // 다음날 00:00 (exclusive)

        for (Map<String, Object> item : itemList) {
            String tzCd = String.valueOf(item.get("tz_cd")); // "KST" or "UTC"
            int cycleMin = toInt(item.get("data_cycle"));
            int delMin = toInt(item.get("data_del_time"));

            String filePathTpl = String.valueOf(item.get("file_path"));
            String filePtnTpl  = String.valueOf(item.get("file_ptn"));
            
            // data_i는 KST 기준으로 00:00부터 cycleMin 간격으로 생성
            for (ZonedDateTime dataI = startKst; dataI.isBefore(endExclusiveKst); dataI = dataI.plusMinutes(cycleMin)) {

                ZonedDateTime dataC = dataI.plusMinutes(delMin);

                // file_path, file_ptn에 들어갈 시간은 tz_cd에 따라 KST/UTC 결정
                ZonedDateTime fileTime = "UTC".equalsIgnoreCase(tzCd)
                        ? dataI.withZoneSameInstant(ZONE_UTC)
                        : dataI.withZoneSameInstant(ZONE_KST);

                String resolvedPath = applyTimeTokens(filePathTpl, fileTime);
                String resolvedFile = applyTimeTokens(filePtnTpl, fileTime);

                Map<String, Object> row = new HashMap<String, Object>();
                row.put("data_c_ymd", dataC.format(YMD));
                row.put("data_c_hour", dataC.format(HH));
                row.put("data_c_min", dataC.format(MM));

                row.put("data_i_ymd", dataI.format(YMD));
                row.put("data_i_hour", dataI.format(HH));
                row.put("data_i_min", dataI.format(MM));

                row.put("file_path", resolvedPath);
                row.put("file_ptn", resolvedFile);

                // 필요하면 원본 키도 넣어둘 수 있음
                row.put("tz_cd", tzCd);
                row.put("data_cycle", cycleMin);
                row.put("data_del_time", delMin);
                
                row.put("rct_yn", "N");
                row.put("rct_cd", "0");
                row.put("cat_lv1", String.valueOf(item.get("cat_lv1")));
                row.put("cat_lv2", String.valueOf(item.get("cat_lv2")));
                row.put("cat_lv3", String.valueOf(item.get("cat_lv3")));
                
                resultList.add(row);
            }
        }

        return resultList;
    }

    private static int toInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        return Integer.parseInt(String.valueOf(v).trim());
    }

    /**
     * file_path / file_ptn 템플릿의 %Y%m%d%H%M 등 토큰을 ZonedDateTime으로 치환
     * 지원 토큰:
     *  %Y, %m, %d, %H, %M
     * 예) /.../%Y%m/%d/%H/  -> /.../202601/26/00/
     *     test_%Y%m%d%H%M.png -> test_202601260000.png
     */
    private static String applyTimeTokens(String template, ZonedDateTime zdt) {
        if (template == null) return null;

        // 간단 치환: 순서 중요 (겹침 방지)
        String s = template;
        s = s.replace("%Y", zdt.format(DateTimeFormatter.ofPattern("yyyy")));
        s = s.replace("%m", zdt.format(DateTimeFormatter.ofPattern("MM")));
        s = s.replace("%d", zdt.format(DateTimeFormatter.ofPattern("dd")));
        s = s.replace("%H", zdt.format(DateTimeFormatter.ofPattern("HH")));
        s = s.replace("%M", zdt.format(DateTimeFormatter.ofPattern("mm")));
        return s;
    }
    
    @Override
	@Transactional
	public int insertCheckList(List<Map<String, Object>> dataMapList) throws Exception {

        if (dataMapList == null || dataMapList.isEmpty()) {
            return 0;
        }

        // null 요소 체크
        for (int i = 0; i < dataMapList.size(); i++) {
            if (dataMapList.get(i) == null) {
                throw new IllegalArgumentException("dataMapList[" + i + "] is null");
            }
        }

        // DAO null 체크(이것도 151번 줄에서 자주 터짐)
        if (monitorDao == null) {
            throw new IllegalStateException("monitorDao is null (DI failed)");
        }

        return monitorDao.insertCheckList(dataMapList);
    }
    
    @Override
	public List<Map<String, Object>> checkMonitor(List<Map<String, Object>> list) throws Exception{
		//- 수신 : RCT_YN Y, RCT_CD 1 체크리스트 업데이트
		// - 미수신 : RCT_YN N, RCT_CD 2 체크리스트 업데이트
		// - 결과 히스토리 등록 (체크리스트와 동일)
		String RCT_YN = "";
		List<Map<String, Object>> mtList = new ArrayList<Map<String, Object>>();
		for(Map<String, Object> map:list) {
			RCT_YN = CmdUtil.cmdExecute(String.valueOf(map.get("file_path")),String.valueOf(map.get("file_ptn")));
			map.put("rct_yn",RCT_YN);
			if("Y".equals(RCT_YN)) {
				map.put("rct_cd","1");
			}else {
				map.put("rct_cd","2");
			}
			mtList.add(map);
		}
		return mtList;
	}
    
    @Override
    public void createFoldersAndFiles() throws Exception {
        List<Map<String, Object>> list = monitorDao.selectFileMakeList();
        log.info("list.size() : "+list.size());
        int cnt = 0;
        for (int i = 0; i < list.size(); i++) {
            Map row = list.get(i);
            String filePath = (String) row.get("file_path"); // postgres는 보통 컬럼명 그대로
            String filePtn  = (String) row.get("file_ptn");

            File dir = new File(filePath);
            if (!dir.exists()) dir.mkdirs();

            File f = new File(dir, filePtn);
            if (!f.exists()) f.createNewFile();
            cnt = i;
        }
        log.info("실행건수 : "+(cnt+1));
    }
    
    @Override
    public List<Map<String, Object>> selectCheckList() throws Exception{
    	//date setting
		Date nowDate = new Date(); 
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
		String now = sdf.format(nowDate);
		String yyyy = now.substring(0,4);
		String MM = now.substring(4,6);
		String dd = now.substring(6,8);
		String HH = now.substring(8,10);
		String mm = now.substring(10,12);
		
        // 조회 데이터 조건 매핑
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("data_c_ymd", yyyy+MM+dd);
		param.put("data_c_hour", HH);
		param.put("data_c_min", mm);
		
		return monitorDao.selectCheckList(param);
		
    }
    
    @Override
	@Transactional
	public int updateMonitor(List<Map<String, Object>> dataMapList) throws Exception{
    	return monitorDao.updateMonitor(dataMapList);
    }

    @Override
    public List<Map<String, Object>> selectCheckListNotRct() throws Exception{
    	//date setting
		Date nowDate = new Date(); 
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmm");
		
		// 10분전
	    Calendar cal = Calendar.getInstance();
	    cal.setTime(nowDate);
	    cal.add(Calendar.MINUTE, -10);
	    String preTime = sdf.format(cal.getTime());
		
		// 5분전
	    Calendar cal2 = Calendar.getInstance();
	    cal2.setTime(nowDate);
	    cal2.add(Calendar.MINUTE, -5);
	    String nextTime = sdf.format(cal2.getTime());
	    
	    // 조회 데이터 조건 매핑
	 	Map<String, Object> param = new HashMap<String, Object>();
	    param.put("preTime", preTime);
		param.put("nextTime", nextTime);
		
		return monitorDao.selectCheckListNotRct(param);
    }
    
    @Override
	public List<Map<String, Object>> checkMonitorStat(List<Map<String, Object>> list) throws Exception{
		//- 수신 : RCT_YN Y, RCT_CD 1 체크리스트 업데이트
		// - 미수신 : RCT_YN N, RCT_CD 2 체크리스트 업데이트
		// - 결과 히스토리 등록 (체크리스트와 동일)
		String RCT_YN = "";
		List<Map<String, Object>> mtList = new ArrayList<Map<String, Object>>();
		for(Map<String, Object> map:list) {
			RCT_YN = CmdUtil.cmdExecute(String.valueOf(map.get("file_path")),String.valueOf(map.get("file_ptn")));
			map.put("rct_yn",RCT_YN);
			if("Y".equals(RCT_YN)) {
				map.put("rct_cd","3");
			}else {
				map.put("rct_cd","4");
			}
			mtList.add(map);
		}
		return mtList;
	}
	
}
