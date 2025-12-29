package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.DeviceResumeEditDTO;
import com.yelink.dfs.entity.device.dto.DeviceResumeSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceResumeVO;
import com.yelink.dfs.entity.target.record.RecordDeviceResumeDailyEntity;


/**
 * @author shiqidi
 */
public interface RecordDeviceResumeDailyService extends IService<RecordDeviceResumeDailyEntity> {

    /**
     * 处理设备每日的履历
     * @param entity 设备
     * @param oldState 旧状态
     * @param curState 新状态
     */
    void handleDeviceResumeDaily(DeviceEntity entity, Integer oldState, Integer curState);

    /**
     * 设备履历分页查询
     * @param dto 入参
     * @return 分页出参
     */
    Page<DeviceResumeVO> getPage(DeviceResumeSelectDTO dto);

    /**
     * 设备履历编辑查询
     * @param dto 入参
     */
    void edit(DeviceResumeEditDTO dto);
}
