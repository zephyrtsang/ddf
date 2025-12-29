package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.ModelStatConfigEntity;
import com.yelink.dfs.entity.target.dto.ModelStatConfigEditDTO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigPreviewVO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigVO;


/**
 *
 * @author shiqidi
 */
public interface ModelStatConfigService extends IService<ModelStatConfigEntity> {

    /**
     * 编辑配置
     * @param dto 入参
     */
    void edit(ModelStatConfigEditDTO dto);

    /**
     * 配置明细
     * @param modelId 模型id
     * @return 明细
     */
    ModelStatConfigVO detail(Integer modelId);

    /**
     * 查看总览
     * @return 总览明细
     */
    ModelStatConfigPreviewVO preview();


}
