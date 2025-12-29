package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;
import com.yelink.dfs.open.v2.code.dto.ScanCodeRuleQueryDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleResolverDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleSelectDTO;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface ScanCodeRuleService extends IService<ScanCodeRuleEntity> {


    /**
     * 获取扫码规则列表
     *
     * @param scanCodeRuleSelectDTO
     * @return
     */
    Page<ScanCodeRuleEntity> list(ScanCodeRuleSelectDTO scanCodeRuleSelectDTO);


    /**
     * 增加扫码规则
     *
     * @param scanCodeRuleEntity
     */
    void add(ScanCodeRuleEntity scanCodeRuleEntity);


    /**
     * 修改扫码规则
     *
     * @param scanCodeRuleEntity
     */
    void edit(ScanCodeRuleEntity scanCodeRuleEntity);


    /**
     * 获取解码逻辑
     *
     * @param scanCodeRuleGetDTO
     * @return
     */
   ScanCodeRuleEntity getByCode(ScanCodeRuleGetDTO scanCodeRuleGetDTO);

    Object resolver(ScanCodeRuleResolverDTO dto);

    Object resolverTest(ScanCodeRuleEntity scanCodeRuleEntity);

    ScanCodeRuleEntity detailById(Integer id);

    Page<ScanCodeRuleEntity> list2(ScanCodeRuleQueryDTO dto);
}
