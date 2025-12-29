package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.target.UnqualifiedImgEntity;
import com.yelink.dfs.mapper.target.UnqualifiedImgMapper;
import com.yelink.dfs.service.target.UnqualifiedImgService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/25 10:46
 */
@Service
public class UnqualifiedImgServiceImpl extends ServiceImpl<UnqualifiedImgMapper, UnqualifiedImgEntity> implements UnqualifiedImgService {
    @Override
    public String[] getImgByReportLineId(Integer id) {
        LambdaQueryWrapper<UnqualifiedImgEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UnqualifiedImgEntity::getReportId, id);
        List<UnqualifiedImgEntity> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.stream().map(UnqualifiedImgEntity::getUrl).toArray(String[]::new);
    }
}
