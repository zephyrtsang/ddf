package com.yelink.dfs.entity.common;

import com.yelink.dfs.constant.model.VersionModelIdEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 变更记录
 *
 * @author idea*/
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class VersionChangeDTO  {


    /**
     * 模型类型枚举
     */
    private VersionModelIdEnum relateType;

    /**
     * 关联的id，必填
     */
    private Integer relateId;
    /**
     * 最原始的版本, 选填
     * 不填时的生成规则：1. 取上一条的firstId 2. 没有上一条取relateId
     */
    private Integer firstId;

    /**
     * 本次的版本
     */
    private String versionCurrent;

    /**
     * 选填,没有则从当前请求的线程中获取
     */
    private String editor;

    /**
     * 描述: 后面会用到
     */
    private String description;

    /**
     * 变更的时候需填
     */
    private ChangeDTO change;


    /**
     * 变更明细
     */
    @Data
    @Builder
    @ToString
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangeDTO {

        private Integer lastId;
        /**
         * 上一次的版本
         */
        private String lastVersion;

    }
}
