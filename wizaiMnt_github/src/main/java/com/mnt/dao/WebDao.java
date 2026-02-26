package com.mnt.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface WebDao {
    
    List<Map<String, Object>> selectNotRctDataList();
    
    List<Map<String, Object>> selectRctDataList();
    
    List<Map<String, Object>> selectRctGb();

    List<Map<String, Object>> selectRctDataWidgetTop3(Map<String, Object> param);

    List<Map<String, Object>> selectRctDataWidgetAll(Map<String, Object> param);
    
    List<Map<String, Object>> selectRctDataWidgetPivotTypes(Map<String, Object> param);

    List<Map<String, Object>> selectRctDataWidgetPivot(Map<String, Object> param);
}




