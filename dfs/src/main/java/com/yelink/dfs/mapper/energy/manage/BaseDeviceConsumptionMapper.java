package com.yelink.dfs.mapper.energy.manage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.energy.manage.dto.ConsumptionPageDTO;
import com.yelink.dfs.entity.energy.manage.vo.ConsumptionVO;
import org.apache.ibatis.annotations.Param;

/**
 * 通用的能耗mapper
 * @author idea
 */
public interface BaseDeviceConsumptionMapper {

    /**
     * 能耗分页, 按月分组
     * @param dto 入参
     * @return 分页
     */
    Page<ConsumptionVO> consumptionMonthPage(@Param("dto")ConsumptionPageDTO dto, Page<ConsumptionVO> page);
}
