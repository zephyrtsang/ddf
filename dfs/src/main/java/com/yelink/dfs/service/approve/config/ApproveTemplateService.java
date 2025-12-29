package com.yelink.dfs.service.approve.config;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.approve.config.ApproveNodeConfigEntity;
import com.yelink.dfs.entity.approve.config.ApproveTemplateEntity;
import com.yelink.dfs.entity.approve.config.dto.ApproveOuterTemplateDTO;
import com.yelink.dfs.open.v1.approve.dto.SubmitApproveDTO;
import com.yelink.wechat.client.exception.ClientException;
import org.springframework.web.multipart.MultipartFile;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-11-16 15:49
 */
public interface ApproveTemplateService extends IService<ApproveTemplateEntity> {

    /**
     * 查询模板信息
     *
     * @param fullPathCode
     * @return
     */
    ApproveTemplateEntity getTemplateDetail(String fullPathCode);

    /**
     * 保存模板
     *
     * @param entity
     */
    void add(ApproveNodeConfigEntity entity);

    /**
     * 同步企微模板到系统
     *
     * @param dto
     */
    void syncTemplateFromWeChat(ApproveOuterTemplateDTO dto) throws ClientException;

    /**
     * 提交企微审批
     *
     * @param dto
     */
    String wechatApprove(SubmitApproveDTO dto);

    /**
     * 上传文件到企微
     * @param file
     * @param type
     * @return
     */
    String wechatUpload(MultipartFile file, String type);

    /**
     * 提交审批
     * @param dto
     * @return
     */
    String submitApprove(SubmitApproveDTO dto);
}
