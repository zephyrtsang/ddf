package com.yelink.dfs.mapper.code;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.code.CodeReportEntity;
import com.yelink.dfs.entity.reporter.dto.CodeReportAccessDTO;
import com.yelink.dfs.entity.reporter.dto.CodeReportGroupVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * CodeTargetRecordMapper
 *
 * @author huangxiaocheng
 * @Date 2022-04-11 10:43
 */
public interface CodeReportMapper extends BaseMapper<CodeReportEntity> {

    List<CodeReportGroupVO> accessQuantityMap(@Param("dto") CodeReportAccessDTO dto);

}
