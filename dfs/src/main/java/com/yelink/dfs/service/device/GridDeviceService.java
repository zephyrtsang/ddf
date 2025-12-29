package com.yelink.dfs.service.device;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.device.GridDeviceEntity;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-03 17:24
 */
public interface GridDeviceService extends IService<GridDeviceEntity> {

    List<String> getDeviceIds(Integer gid);

}
