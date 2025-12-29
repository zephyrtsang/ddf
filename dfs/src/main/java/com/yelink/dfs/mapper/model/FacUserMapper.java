package com.yelink.dfs.mapper.model;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.model.FacUserEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * FacUserMapper
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:05
 */
@Repository
public interface FacUserMapper extends BaseMapper<FacUserEntity> {

    /**
     * 通过用户名查询绑定的对应的工位
     *
     * @param username
     * @param typeOneCode
     * @return
     */
    List<FacilitiesEntity> getFacByUsername(String username, Integer typeOneCode);
}
