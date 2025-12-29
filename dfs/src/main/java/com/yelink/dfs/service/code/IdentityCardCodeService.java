package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfscommon.entity.dfs.productFlowCode.IdentityCardCodeEntity;
import com.yelink.dfscommon.dto.dfs.IdentityCardCodeDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.IdentityCardCodeOpenSelectDTO;


/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
public interface IdentityCardCodeService extends IService<IdentityCardCodeEntity> {

    /**
     * 根据身份牌查询关联条码
     * @param identityCard
     * @return
     */
    String getCode(String identityCard);

    /**
     * 条码扫码检验
     * @param dto
     */
    void scannerCheckCode(IdentityCardCodeDTO dto);

    /**
     * 绑定
     * @param dto
     */
    void bind(IdentityCardCodeDTO dto);

    /**
     * 解绑
     * @param dto
     */
    void unbind(IdentityCardCodeDTO dto);

    /**
     * 身份牌列表
     * @param dto
     * @return
     */
    Page<IdentityCardCodeEntity> getList(IdentityCardCodeOpenSelectDTO dto);

    /**
     * 身份牌扫码检验
     * @param identityCard
     */
    void scannerCheckIdentityCard(String identityCard);

    String getIdentityCard(String code);
}
