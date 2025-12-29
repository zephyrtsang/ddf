package com.yelink.dfs.mapper.target;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yelink.dfs.entity.target.UnqualifiedImgEntity;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * UnqualifiedImgMapper
 *
 * @author Chen
 * @Date 2022-03-10
 */
@Repository
public interface UnqualifiedImgMapper extends BaseMapper<UnqualifiedImgEntity> {

    List<String> selectUrlList(Integer id);
}
