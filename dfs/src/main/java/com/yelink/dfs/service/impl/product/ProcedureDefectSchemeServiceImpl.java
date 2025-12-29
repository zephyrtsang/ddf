package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.product.ProcedureDefectSchemeEntity;
import com.yelink.dfs.mapper.product.ProcedureDefectSchemeMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.product.ProcedureDefectSchemeService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author shenzm
 * @Date 2022-09-20 10:40
 */
@Service
public class ProcedureDefectSchemeServiceImpl extends ServiceImpl<ProcedureDefectSchemeMapper, ProcedureDefectSchemeEntity> implements ProcedureDefectSchemeService {

    @Resource
    private VersionChangeRecordService versionChangeRecordService;
    /**
     * 根据工序id获取工序质检信息
     *
     * @return
     */
    @Override
    public List<ProcedureDefectSchemeEntity> getListById(Integer id) {
        LambdaQueryWrapper<ProcedureDefectSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefectSchemeEntity::getProcedureId, id);
        return this.list(wrapper);
    }

    /**
     * 根据工序id获取唯一工序质检信息
     *
     * @return
     */
    @Override
    public ProcedureDefectSchemeEntity getOneById(Integer id) {
        LambdaQueryWrapper<ProcedureDefectSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefectSchemeEntity::getProcedureId, id);
        return this.getOne(wrapper);
    }

    /**
     * 根据工序id删除对应工序质检信息
     *
     * @return
     */
    @Override
    public boolean deleteByProcedureId(Integer id) {
        LambdaQueryWrapper<ProcedureDefectSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefectSchemeEntity::getProcedureId, id);
        return this.remove(wrapper);
    }

    /**
     * 新增、修改、删除工序质检信息
     *
     * @return
     */
    @Override
    public boolean insertOrDelete(ProcedureDefectSchemeEntity entity) {
        LambdaQueryWrapper<ProcedureDefectSchemeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProcedureDefectSchemeEntity::getProcedureId, entity.getProcedureId());
        ProcedureDefectSchemeEntity one = this.getOne(wrapper);
        boolean save = false;
        if (one == null) {
            if (entity.getSchemeName() != null) {
                save = this.save(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("质检 - 新增")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            }
        } else {
            if (entity.getId() != null && entity.getSchemeName() != null && !entity.getSchemeName().isEmpty()) {
                save = this.updateById(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("质检 - 更新")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            } else {
                save = this.removeById(entity);
                versionChangeRecordService.changeVersionCraftProcedure(VersionChangeCraftProcedureDTO.builder()
                        .description("质检 - 删除")
                        .craftProcedureId(entity.getProcedureId())
                        .build()
                );
            }
        }
        return save;
    }
}
