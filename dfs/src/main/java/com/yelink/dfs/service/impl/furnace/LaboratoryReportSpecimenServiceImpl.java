package com.yelink.dfs.service.impl.furnace;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.furnace.LaboratoryReportSpecimenEntity;
import com.yelink.dfs.mapper.furnace.LaboratoryReportSpecimenMapper;
import com.yelink.dfs.service.furnace.LaboratoryReportSpecimenService;
import org.springframework.stereotype.Service;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-08-04 15:34
 */
@Service
public class LaboratoryReportSpecimenServiceImpl extends ServiceImpl<LaboratoryReportSpecimenMapper, LaboratoryReportSpecimenEntity> implements LaboratoryReportSpecimenService {


    @Override
    public LaboratoryReportSpecimenEntity get(String affirNumber) {
        QueryWrapper<LaboratoryReportSpecimenEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(LaboratoryReportSpecimenEntity::getNumber, affirNumber);
        return this.getOne(queryWrapper);
    }
}
