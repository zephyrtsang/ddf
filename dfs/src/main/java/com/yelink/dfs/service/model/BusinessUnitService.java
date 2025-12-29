package com.yelink.dfs.service.model;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.model.BusinessUnitEntity;
import com.yelink.dfs.entity.model.dto.BusinessUnitAddDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitSelectDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitUpdateDTO;
import com.yelink.dfs.entity.model.vo.BusinessUnitVO;

import java.util.List;

/**
 * @author idea
 */
public interface BusinessUnitService extends IService<BusinessUnitEntity> {

    /**
     * 新增
     * @param dto 入参
     */
    void add(BusinessUnitAddDTO dto);

    /**
     * 更新
     * @param dto 入参
     */
    void update(BusinessUnitUpdateDTO dto);

    /**
     * 删除
     * @param id 入参
     */
    void delete(Integer id);

    /**
     * 查询列表
     * @param dto 入参
     * @return 列表
     */
    List<BusinessUnitVO> selectList(BusinessUnitSelectDTO dto);

    /**
     * 查询分页
     * @param dto 入参
     * @return 分页
     */
    Page<BusinessUnitVO> selectPage(BusinessUnitSelectDTO dto);
}
