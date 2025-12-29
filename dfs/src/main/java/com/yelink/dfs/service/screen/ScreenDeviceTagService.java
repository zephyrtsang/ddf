package com.yelink.dfs.service.screen;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;

import java.util.List;


/**
 * Service
 *
 * @author yijunxiong
 * @Date 2021-09-25 14:17
 */
public interface ScreenDeviceTagService extends IService<ScreenDeviceTagEntity> {
    /**
     * 添加tag和tag下边的设备
     * @param tagEntityList
     */
    void addTagDevice(List<ScreenDeviceTagEntity> tagEntityList,Integer screenId) throws Exception;

    /**
     * 修改tag和tag下边的河北
     * @param tagEntityList
     */
    void updateTagDevice(List<ScreenDeviceTagEntity> tagEntityList,Integer screenId) throws Exception;

    void addRelationTagDevices(String tagName, List<Integer> deviceIds, Integer screenId);

    void deleteRelationScreenTagDevices(Integer screenId);

}
