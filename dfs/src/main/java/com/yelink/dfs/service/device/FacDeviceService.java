package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.FacDeviceEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 14:53
 */
public interface FacDeviceService extends IService<FacDeviceEntity> {

    List<String> getDeviceIds(Integer fid);

}
