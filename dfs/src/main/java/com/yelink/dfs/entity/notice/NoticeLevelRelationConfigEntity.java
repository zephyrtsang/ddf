package com.yelink.dfs.entity.notice;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 *
 * 流转通知配置表
 * @author yejiarun1
 * @Date 2022-05-10 18:06
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_config_notice_level_relation")
public class NoticeLevelRelationConfigEntity extends Model<NoticeLevelRelationConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 消息类型编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 消息类型名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 可配置的占位符
     */
    @TableField(value = "configurable_placeholder")
    private String configurablePlaceholder;

    /**
     * 可配置的第三方占位符
     */
    @TableField(value = "third_party_conf_placeholder")
    private String thirdPartyConfPlaceholder;

    /**
     * 父类型编码
     */
    @TableField(value = "parent_code")
    private String parentCode;

    /**
     * 通知的小程序id
     */
    @TableField(value = "application_id")
    private String applicationId;

    /**
     * 子类型
     */
    @TableField(exist = false)
    private List<NoticeLevelRelationConfigEntity> children;

}
