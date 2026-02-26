package com.mnt.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface MonitorDao {
    int insertCheckList(List<Map<String, Object>> dataMapList);
    
    List<Map<String, Object>> selectFileMakeList();
    
    List<Map<String, Object>> selectCheckList(Map<String, Object> param);
    
    int updateMonitor(List<Map<String, Object>> checkList);
    
    List<Map<String, Object>> selectCheckListNotRct(Map<String, Object> param);
}




