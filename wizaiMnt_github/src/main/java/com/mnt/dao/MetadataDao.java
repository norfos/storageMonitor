package com.mnt.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

@Mapper
@Repository
public interface MetadataDao {
	
	public List<Map<String, Object>> itemList();
	
}



