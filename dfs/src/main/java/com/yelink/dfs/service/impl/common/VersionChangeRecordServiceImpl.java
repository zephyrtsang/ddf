package com.yelink.dfs.service.impl.common;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.model.VersionModelIdEnum;
import com.yelink.dfs.entity.common.VersionChangeCraftProcedureDTO;
import com.yelink.dfs.entity.common.VersionChangeDTO;
import com.yelink.dfs.entity.common.VersionChangeRecordEntity;
import com.yelink.dfs.entity.common.VersionChangeRecordSelectDTO;
import com.yelink.dfs.entity.product.CraftEntity;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.mapper.common.VersionChangeRecordMapper;
import com.yelink.dfs.mapper.product.CraftMapper;
import com.yelink.dfs.mapper.product.CraftProcedureMapper;
import com.yelink.dfs.service.common.VersionChangeRecordService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 * @author idea
 */
@Slf4j
@Service
public class VersionChangeRecordServiceImpl extends ServiceImpl<VersionChangeRecordMapper, VersionChangeRecordEntity> implements VersionChangeRecordService {

    @Resource
    private UserAuthenService userAuthenService;
    @Resource
    private SysUserService userService;
    @Resource
    private CraftProcedureMapper craftProcedureMapper;
    @Resource
    private CraftMapper craftMapper;
    @Override
    public void changeVersion(VersionChangeDTO dto) {
        if(dto.getRelateId() == null || dto.getRelateType() == null) {
            log.warn("关联的id和类型为空, 本次跳过");
            return;
        }
        // 获取编辑人
        if(StringUtils.isEmpty(dto.getEditor())) {
            dto.setEditor(userAuthenService.getUsername());
        }
        // 是否变更版本
        VersionChangeDTO.ChangeDTO changeDTO = dto.getChange();
        boolean change = changeDTO != null;
        // 上一条数据
        Integer lastRecordRelateId = change ? changeDTO.getLastId() : dto.getRelateId();
        VersionChangeRecordEntity lastVersionChange= this.lambdaQuery()
                .eq(VersionChangeRecordEntity::getRelateType, dto.getRelateType())
                .eq(VersionChangeRecordEntity::getRelateId, lastRecordRelateId)
                .orderByDesc(VersionChangeRecordEntity::getId)
                .last("limit 1")
                .one();

        VersionChangeRecordEntity currentVersionRecord = VersionChangeRecordEntity.builder()
                .relateType(dto.getRelateType())
                .relateId(dto.getRelateId())
                .firstId(dto.getFirstId())
                .versionCurrent(dto.getVersionCurrent())
                .editor(dto.getEditor())
                .changeTime(new Date())
                // 首次插入需要记录, 不然没有开始的节点, 此时认为 次数 = 0
                .changeCount(0)
                .changeLog(dto.getDescription())
                .build();
        // 之前有, 则覆盖一些值
        if(lastVersionChange != null) {
            // 修订次数的算法: 在所有分支最大的基础上继续累加
            VersionChangeRecordEntity lastAllVersionChange= this.lambdaQuery()
                    .eq(VersionChangeRecordEntity::getRelateType, dto.getRelateType())
                    .eq(VersionChangeRecordEntity::getFirstId, lastVersionChange.getFirstId())
                    .orderByDesc(VersionChangeRecordEntity::getId)
                    .last("limit 1")
                    .one();

            // 当前版本没有传， 则引用之前的
            if(StringUtils.isEmpty(currentVersionRecord.getVersionCurrent())) {
                currentVersionRecord.setVersionCurrent(lastVersionChange.getVersionCurrent());
            }
            // 有变更
            if(change) {
                currentVersionRecord.setVersionLast(changeDTO.getLastVersion());
                currentVersionRecord.setLinkId(lastVersionChange.getLinkId() + Constant.SEP + currentVersionRecord.getRelateId());
            }else {
                currentVersionRecord.setVersionLast(lastVersionChange.getVersionCurrent());
                currentVersionRecord.setLinkId(lastVersionChange.getLinkId());
            }
            currentVersionRecord.setChangeCount(lastAllVersionChange.getChangeCount() + 1);

            if(currentVersionRecord.getFirstId() == null) {
                currentVersionRecord.setFirstId(lastVersionChange.getFirstId());
            }
        }else {
            currentVersionRecord.setLinkId(currentVersionRecord.getRelateId().toString());
            if(currentVersionRecord.getFirstId() == null) {
                currentVersionRecord.setFirstId(currentVersionRecord.getRelateId());
            }
        }
        this.save(currentVersionRecord);
    }

    @Override
    public void changeVersionCraftProcedure(VersionChangeCraftProcedureDTO dto) {
        if(dto.getCraftProcedureId() == null) {
            log.warn("工艺工序的id, 本次跳过");
            return;
        }
        CraftProcedureEntity craftProcedure = craftProcedureMapper.selectById(dto.getCraftProcedureId());
        if(craftProcedure == null) {
            log.warn("工艺工序为空, 本次跳过");
            return;
        }
        CraftEntity craft = craftMapper.selectById(craftProcedure.getCraftId());
        if(craft == null) {
            log.warn("工艺为空, 本次跳过");
            return;
        }
        this.changeVersion(VersionChangeDTO.builder()
                .relateType(VersionModelIdEnum.CRAFT)
                .description("工艺工序[" + craftProcedure.getProcedureName() + "]:" + dto.getDescription())
                .relateId(craftProcedure.getCraftId())
                .versionCurrent(craft.getCraftVersion())
                .build()
        );
    }

    @Override
    public Page<VersionChangeRecordEntity> selectPage(VersionChangeRecordSelectDTO dto) {
        Page<VersionChangeRecordEntity> page = dto.buildPage();
        if(dto.getShowAll()) {
            VersionChangeRecordEntity one = getOne(dto.buildWrapper().last("limit 1"));
            if(one == null) {
                return page;
            }
            this.page(page, Wrappers.lambdaQuery(VersionChangeRecordEntity.class)
                    .eq(VersionChangeRecordEntity::getRelateType, dto.getRelateType())
                    .eq(VersionChangeRecordEntity::getFirstId, one.getFirstId())
                    .orderByDesc(VersionChangeRecordEntity::getId)
            );
        }else {
            this.page(page, dto.buildWrapper());
        }
        // 查询一些名称
        List<VersionChangeRecordEntity> records = page.getRecords();
        List<String> editors = records.stream().map(VersionChangeRecordEntity::getEditor).collect(Collectors.toList());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(editors);
        for (VersionChangeRecordEntity record : records) {
            record.setEditorName(userNameNickMap.get(record.getEditor()));
        }
        return page;
    }

    @Override
    public Integer getLatestVersionRevision(VersionChangeRecordSelectDTO dto) {
        VersionChangeRecordEntity record = getOne(dto.buildWrapper().last("limit 1"));
        if (record == null) {
            return 0;
        }
        return this.baseMapper.getMaxChangeCount(record.getRelateType().name(), record.getFirstId());
    }
}
