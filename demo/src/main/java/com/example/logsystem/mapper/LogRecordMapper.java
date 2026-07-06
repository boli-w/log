package com.example.logsystem.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.logsystem.entity.LogRecord;

@Mapper
public interface LogRecordMapper extends BaseMapper<LogRecord> {
    
    //日志级别
    @Select("SELECT level, COUNT(*) as count FROM log_record GROUP BY level")
    List<Map<String, Object>> countByLevel();
    
    //来源
    @Select("SELECT source, COUNT(*) as count FROM log_record GROUP BY source ORDER BY count DESC")
    List<Map<String, Object>> countBySource();
    
    //查询最近错误
    @Select("SELECT * FROM log_record WHERE level = 'ERROR' ORDER BY create_time DESC LIMIT #{limit}")
    List<LogRecord> findRecentErrors(int limit);
    
    //按时间顺序处理
    @Select("SELECT * FROM log_record WHERE create_time BETWEEN #{startTime} AND #{endTime}")
    List<LogRecord> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
}