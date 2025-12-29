package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.DeviceOperateLogEntity;
import com.yelink.dfs.entity.device.dto.DeviceOperateLogDTO;
import com.yelink.dfs.entity.device.dto.DeviceOperateLogSelectDTO;
import com.yelink.dfs.entity.device.vo.DeviceOperateLogVO;


/**
 * @author shiqidi
 */
public interface DeviceOperateLogService extends IService<DeviceOperateLogEntity> {

    /**
     * 插入设备操作记录
     * @param dto 入参
     */
    void insertOperateLog(DeviceOperateLogDTO dto);

    /**
     * 分页查询
     * @param dto 入参
     * @return 分页结果
     */
    Page<DeviceOperateLogVO> getPage(DeviceOperateLogSelectDTO dto);
}
