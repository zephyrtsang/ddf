package com.yelink.dfs.service.impl.customization;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.customization.CustomComponentConfigEntity;
import com.yelink.dfs.mapper.customization.CustomComponentConfigMapper;
import com.yelink.dfs.service.customization.CustomComponentConfigService;
import com.yelink.dfs.service.model.FacilitiesService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-12-23 10:24
 */
@Service
@AllArgsConstructor
public class CustomComponentConfigServiceImpl extends ServiceImpl<CustomComponentConfigMapper, CustomComponentConfigEntity> implements CustomComponentConfigService {

    private FacilitiesService facilitiesService;

    /**
     * 获取组件名字
     *
     * @param locationMarkerName 位置标识名
     * @param fid                工位id
     * @return
     */
    @Override
    public String getComponent(String locationMarkerName, Integer fid) {
        switch (locationMarkerName) {
            case "stationPadLowerRight":
                //获取工位pad右下角组件名字
                return getStationPadLowerRightComponentName(locationMarkerName, fid);
            default:
                //没有特殊逻辑默认直接查询数据库组件名字
                return getComponentNameByLocationMarker(locationMarkerName);
        }
    }

    /**
     * 获取工位pad右下角组件名字
     *
     * @param fid
     * @return
     */
    private String getStationPadLowerRightComponentName(String locationMarkerName, Integer fid) {
        LambdaQueryWrapper<CustomComponentConfigEntity> customComponentConfigQueryWrapper = new LambdaQueryWrapper<>();
        customComponentConfigQueryWrapper.eq(CustomComponentConfigEntity::getSupplementaryData, locationMarkerName);
        List<CustomComponentConfigEntity> list = this.list(customComponentConfigQueryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        //拿到工位所属modleId
        Integer modelId = facilitiesService.getById(fid).getModelId();
        //返回该工位的modelId有配置的组件名字
        for (CustomComponentConfigEntity customComponentConfigEntity : list) {
            String supplementaryData = customComponentConfigEntity.getSupplementaryData();
            if (StringUtils.isEmpty(supplementaryData)) {
                return null;
            }
            List<String> modelIdList = Arrays.asList(supplementaryData.split(","));
            if (modelIdList.contains(modelId.toString())) {
                return customComponentConfigEntity.getComponentName();
            }
        }
        return null;
    }

    /**
     * 根据位置标识名查询组件名字
     *
     * @param locationMarkerName
     * @return
     */
    private String getComponentNameByLocationMarker(String locationMarkerName) {
        LambdaQueryWrapper<CustomComponentConfigEntity> customComponentConfigQueryWrapper = new LambdaQueryWrapper<>();
        customComponentConfigQueryWrapper.eq(CustomComponentConfigEntity::getLocationMarkerName, locationMarkerName);
        CustomComponentConfigEntity customComponentConfigEntity = this.getOne(customComponentConfigQueryWrapper);
        return customComponentConfigEntity == null ? null : customComponentConfigEntity.getComponentName();
    }
}
