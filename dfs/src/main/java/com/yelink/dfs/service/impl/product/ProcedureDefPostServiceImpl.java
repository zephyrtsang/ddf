package com.yelink.dfs.service.impl.product;

import cn.hutool.core.collection.CollUtil;
import com.yelink.dfs.entity.product.ProcedureDefPostEntity;
import com.yelink.dfs.mapper.product.ProcedureDefPostMapper;
import com.yelink.dfs.service.product.ProcedureDefPostService;
import com.yelink.dfs.service.user.SysPostService;
import com.yelink.dfscommon.entity.dfs.SysPostEntity;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author shiqidi
 */
@Service
public class ProcedureDefPostServiceImpl extends BaseProcedureDefServiceImpl<ProcedureDefPostMapper, ProcedureDefPostEntity> implements ProcedureDefPostService {

    @Resource
    private SysPostService postService;
    @Override
    public void saveListByProcedure(List<ProcedureDefPostEntity> defModels, String procedureCode) {
        formatDefs(defModels);
        super.saveListByProcedure(defModels,procedureCode);
    }

    @Override
    public void updateListByProcedure(List<ProcedureDefPostEntity> defModels, String procedureCode) {
        formatDefs(defModels);
        super.updateListByProcedure(defModels,procedureCode);
    }
    private void formatDefs(List<ProcedureDefPostEntity> defModels) {
        if(CollUtil.isEmpty(defModels)) {
            return;
        }
        List<String> postCodes = defModels.stream().map(ProcedureDefPostEntity::getPostCode).distinct().collect(Collectors.toList());
        List<SysPostEntity> posts = postService.lambdaQuery().in(SysPostEntity::getPostCode, postCodes).list();
        Map<String, SysPostEntity> postMap = posts.stream().collect(Collectors.toMap(SysPostEntity::getPostCode, Function.identity(), (v1, v2) -> v1));
        for (ProcedureDefPostEntity defModel : defModels) {
            SysPostEntity post = postMap.get(defModel.getPostCode());
            if (post != null) {
                defModel.setPostId(post.getId());
                defModel.setPostLevel(post.getPostLevel());
                defModel.setPostName(post.getPostName());
            }
        }
    }
}
