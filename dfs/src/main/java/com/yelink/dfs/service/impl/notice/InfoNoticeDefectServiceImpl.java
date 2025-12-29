package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.notice.InfoNoticeDefectEntity;
import com.yelink.dfs.mapper.defect.DefectDefineMapper;
import com.yelink.dfs.mapper.notice.InfoNoticeDefectMapper;
import com.yelink.dfs.service.notice.InfoNoticeDefectService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Service
@AllArgsConstructor
public class InfoNoticeDefectServiceImpl extends ServiceImpl<InfoNoticeDefectMapper, InfoNoticeDefectEntity> implements InfoNoticeDefectService {

    @Resource
    private DefectDefineMapper defectDefineMapper;

    @Override
    public void addDefects(Integer configId, List<InfoNoticeDefectEntity> defects) {
        if (CollectionUtils.isEmpty(defects)) {
            return;
        }
        for (InfoNoticeDefectEntity defect : defects) {
            defect.setConfigId(configId);
        }
        this.saveBatch(defects);
    }


    @Override
    public void removeByConfigId(Integer configId) {
        LambdaQueryWrapper<InfoNoticeDefectEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeDefectEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    /**
     * 获取关联产线
     *
     * @param id
     * @return
     */
    @Override
    public List<InfoNoticeDefectEntity> getByConfigId(Integer id) {
        if (id == null) {
            return new ArrayList<>();
        }
        List<InfoNoticeDefectEntity> result = this.lambdaQuery().eq(InfoNoticeDefectEntity::getConfigId, id).list();
        if (result.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer,String> defectMap = new HashMap();
        List<DefectDefineEntity> defineEntityList = defectDefineMapper.selectList(new LambdaQueryWrapper<DefectDefineEntity>().in(DefectDefineEntity::getDefectId,result.stream().map(InfoNoticeDefectEntity::getDefectId).collect(Collectors.toList())));
        if (defineEntityList.isEmpty()) {
            return new ArrayList<>();
        }
        for(DefectDefineEntity defineEntity : defineEntityList) {
            defectMap.put(defineEntity.getDefectId(),defineEntity.getDefectName());
        }
        for(InfoNoticeDefectEntity resultItem : result) {
            resultItem.setDefectName(defectMap.get(resultItem.getDefectId()));
        }

        return result;
    }
}
