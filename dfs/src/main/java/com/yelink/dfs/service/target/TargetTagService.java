package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.TargetTagEntity;
import com.yelink.dfs.entity.target.dto.TargetTagInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetTagUpdateDTO;

import java.util.List;
import java.util.Map;


/**
 * 指标标签
 * @author shiqidi
 */
public interface TargetTagService extends IService<TargetTagEntity> {

    /**
     * 新增
     * @param dto 入参
     */
    void add(TargetTagInsertDTO dto);

    /**
     * 更新
     * @param dto 入参
     */
    void update(TargetTagUpdateDTO dto);

    /**
     * 删除
     * @param id id
     */
    void delete(Integer id);

    /**
     * 获取 编码-名称 map
     * @param codes 编码集合
     * @return map
     */
    Map<String, TargetTagEntity> codeMap(List<String> codes);
}
