package com.yelink.dfs.service.furnace;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.furnace.ConfigDefValEntity;


/**
 * Service
 *
 * @author zhuang
 * @Date 2021-10-22 16:04
 */
public interface ConfigDefValService extends IService<ConfigDefValEntity> {

    /**
     * 获取工位出钢量缺省值
     *
     * @param
     * @return
     */
    ConfigDefValEntity getTappingCapacityDefVal(Integer fid);

    /**
     * 获取辅料绑定的缺省值
     *
     * @param
     * @return
     */
    ConfigDefValEntity getSecMaterialDefVal(Integer fid, String code);

    /**
     * 通过fid和code更新或新增
     * @param entity
     */
    void saveOrUpdateByFidCode(ConfigDefValEntity entity);

    /**
     * 通过fid更新或新增
     * @param entity
     */
    void saveOrUpdateByFid(ConfigDefValEntity entity);

    /**
     * 通过物料编号和code查询
     * @param materialCode
     * @param fid
     * @return
     */
    ConfigDefValEntity getByFidCode(String materialCode, Integer fid);
}
