package com.yelink.dfs.entity.settings;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @Description:白牌配置实体类
 * @Author: SQ
 * @Date: 2022/3/17 18:08
 * @Version:1.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_white_card_settings")
public class WhiteCardSettingsEntity extends Model<WhiteCardSettingsEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 登录名称
     */
    @TableField(value = "login_name")
    private String loginName;
    /**
     * 大屏名称
     */
    @TableField(value = "screen_name")
    private String screenName;
    /**
     * 大屏名称
     */
    @TableField(value = "screen_english_name")
    private String screenEnglishName;
    /**
     * 大屏logo地址
     */
    @TableField(value = "screen_logo_url")
    private String screenLogoUrl;
    /**
     * 后台名称
     */
    @TableField(value = "backstage_name")
    private String backstageName;
    /**
     * 后台logo地址
     */
    @TableField(value = "backstage_logo_url")
    private String backstageLogoUrl;
    /**
     * 扩展字段
     */
    @TableField(value = "extend")
    private String extend;
    /**
     * 是否关闭白牌
     */
    @TableField(value = "configure")
    private Boolean configure;

    /**
     * 更新人
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 创建人
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 生效配置（0-全局生效 1-个人生效）
     */
    @TableField(value = "effective_config")
    private Integer effectiveConfig;

}
