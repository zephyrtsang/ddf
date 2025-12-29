package com.yelink.dfs.mapper.common;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.common.ImportDataRecordVO;
import com.yelink.dfs.entity.common.ImportDataSelectDTO;
import org.apache.ibatis.annotations.Param;

/**
 * ImportDataRecordMapper
 *
 * @author xiong
 * @Date 2022-03-15 16:21
 */
public interface ImportDataRecordMapper extends BaseMapper<ImportDataRecordEntity> {

    /**
     * 联合分页
     * @param page
     * @param dto
     * @return
     */
    IPage<ImportDataRecordVO> unionPage(IPage<ImportDataRecordVO> page, @Param("dto") ImportDataSelectDTO dto);

}
