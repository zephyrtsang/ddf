package com.yelink.dfs.service.sys;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.sys.SysProvinceEntity;

import java.util.List;

/**
 * 省份表(SysProvince)表服务接口
 *
 * @author makejava
 * @since 2024-01-04 09:13:49
 */
public interface SysProvinceService extends IService<SysProvinceEntity> {

    /**
     * 获取省、市、区全量数据
     *
     * @return
     */
    List<SysProvinceEntity> listProvinceCityArea();

}

