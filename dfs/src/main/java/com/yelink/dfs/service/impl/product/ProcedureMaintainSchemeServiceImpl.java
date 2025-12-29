package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.product.ProcedureMaintainSchemeEntity;
import com.yelink.dfs.mapper.product.ProcedureMaintainSchemeMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.product.ProcedureMaintainSchemeService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author shenzm
 * @Date 2022-09-20 10:40
 */
@Service
public class ProcedureMaintainSchemeServiceImpl extends ServiceImpl<ProcedureMaintainSchemeMapper, ProcedureMaintainSchemeEntity> implements ProcedureMaintainSchemeService {

    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    /**
     * 根据工序id获取工序质检信息
     * @return
     */
    @Override
    public List<ProcedureMaintainSchemeEntity> getListById(Integer id) {
        LambdaQueryWrapper<ProcedureMaintainSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaintainSchemeEntity::getProcedureId, id);
        return this.list(wrapper);
    }

    /**
     * 根据工序id获取唯一工序质检信息
     * @return
     */
    @Override
    public  ProcedureMaintainSchemeEntity getOneById(Integer id) {
        LambdaQueryWrapper<ProcedureMaintainSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaintainSchemeEntity::getProcedureId, id);
        return this.getOne(wrapper);
    }

    /**
     * 根据工序id删除对应工序质检信息
     *
     * @return
     */
    @Override
    public boolean deleteByProcedureId(Integer id) {
        LambdaQueryWrapper<ProcedureMaintainSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaintainSchemeEntity::getProcedureId, id);
        return this.remove(wrapper);
    }

    @Override
    public boolean insertOrDelete(ProcedureMaintainSchemeEntity entity) {
        LambdaQueryWrapper<ProcedureMaintainSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureMaintainSchemeEntity::getProcedureId, entity.getProcedureId());
        ProcedureMaintainSchemeEntity one = this.getOne(wrapper);
        boolean save = false;
        if (one == null) {
            if (entity.getMaintainName() != null) {
                save = this.save(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("维修 - 新增")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            }
        }else {
            if (entity.getId() != null && entity.getMaintainName()!=null && !entity.getMaintainName().isEmpty()) {
                save = this.updateById(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("维修 - 更新")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            } else{
                save =  this.removeById(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("维修 - 删除")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            }
        }
        return save;
    }
}
