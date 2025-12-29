package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.CapacityLabelEntity;
import com.yelink.dfs.entity.model.dto.CapacityLabelSelectDTO;
import com.yelink.dfs.entity.model.vo.CapacityLabelResourceVO;

import java.util.List;

/**
 * 能力标签定义表Service接口
 */
public interface CapacityLabelService extends IService<CapacityLabelEntity> {

    /**
     * 根据标签编码查询标签信息
     * @param labelCode 标签编码
     * @return 标签信息
     */
    CapacityLabelEntity getByLabelCode(String labelCode);

    /**
     * 新增标签
     * @param entity 标签信息
     * @return 是否成功
     */
    void add(CapacityLabelEntity entity);

    /**
     * 修改标签
     * @param entity 标签信息
     * @return 是否成功
     */
    void update(CapacityLabelEntity entity);

    /**
     * 删除标签
     * @param id 标签ID
     * @return 是否成功
     */
    void delete(Integer id);

    Page<CapacityLabelEntity> getList(CapacityLabelSelectDTO selectDTO);
    /**
     * 获取生产资源列表（设备、制造单元、班组）
     * @return
     */
    List<CapacityLabelResourceVO> productResourceList();
}