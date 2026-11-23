package com.xingtu.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xingtu.workshop.entity.WorkRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface WorkRecordMapper extends BaseMapper<WorkRecord> {

    @Select("SELECT COALESCE(SUM(good_count),0) FROM work_records WHERE batch_id = #{batchId} AND process_id = #{processId}")
    Integer sumGoodByBatchAndProcess(@Param("batchId") Integer batchId, @Param("processId") Integer processId);

    @Select("""
            SELECT COALESCE(SUM(good_count),0) AS totalGood,
                   COALESCE(SUM(bad_count),0) AS totalBad,
                   COALESCE(SUM(total_price),0) AS totalPrice
            FROM work_records
            WHERE worker_id = #{workerId}
              AND work_date >= #{start}
              AND work_date <= #{end}
            """)
    Map<String, Object> sumByWorkerAndDate(@Param("workerId") Integer workerId,
                                           @Param("start") LocalDate start,
                                           @Param("end") LocalDate end);

    @Select("""
            SELECT process_id AS processId,
                   process_name_snapshot AS processName,
                   COALESCE(SUM(good_count),0) AS totalGood,
                   COALESCE(SUM(bad_count),0) AS totalBad,
                   COALESCE(SUM(total_price),0) AS totalPrice
            FROM work_records
            WHERE worker_id = #{workerId}
              AND work_date >= #{start}
              AND work_date <= #{end}
            GROUP BY process_id, process_name_snapshot
            ORDER BY totalPrice DESC
            """)
    List<Map<String, Object>> groupByProcess(@Param("workerId") Integer workerId,
                                             @Param("start") LocalDate start,
                                             @Param("end") LocalDate end);

    @Select("""
            SELECT work_date AS workDate,
                   COALESCE(SUM(good_count),0) AS totalGood,
                   COALESCE(SUM(bad_count),0) AS totalBad,
                   COALESCE(SUM(total_price),0) AS totalPrice
            FROM work_records
            WHERE worker_id = #{workerId}
              AND work_date >= #{start}
              AND work_date <= #{end}
            GROUP BY work_date
            ORDER BY work_date DESC
            """)
    List<Map<String, Object>> groupByDate(@Param("workerId") Integer workerId,
                                          @Param("start") LocalDate start,
                                          @Param("end") LocalDate end);

    @Select("""
            SELECT COALESCE(SUM(good_count),0) AS totalGood,
                   COALESCE(SUM(bad_count),0) AS totalBad,
                   COALESCE(SUM(total_price),0) AS totalPrice,
                   COUNT(*) AS recordCount
            FROM work_records
            WHERE work_date >= #{start}
              AND work_date <= #{end}
            """)
    Map<String, Object> sumAll(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
