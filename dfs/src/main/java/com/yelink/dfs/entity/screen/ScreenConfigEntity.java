package com.yelink.dfs.entity.screen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhuangweiqin
 * @Date 2021-09-08 19:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_screen_config")
// @LogTag(bean = "screenConfigServiceImpl", method = "getById", param = "id")
public class ScreenConfigEntity extends Model<ScreenConfigEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;

    /**
     * 大屏名称
     */
	@TableField(value = "screen_name")
	private String screenName;

    /**
     * 是否显示在首页
     */
	@TableField(value = "is_show_home_page")
	private Boolean isShowHomePage;

    /**
     * 传输给前端的json
     */
	@TableField(value = "function_json")
	private String functionJson;

    /**
     * 创建时间
     */
	@TableField(value = "create_time")
	private Date createTime;

    /**
     * 修改时间
     */
	@TableField(value = "update_time")
	private Date updateTime;

    /**
     * 创建人
     */
	@TableField(value = "create_by")
	private String createBy;

    /**
     * 修改人
     */
	@TableField(value = "update_by")
	private String updateBy;


	@Override
	public Serializable pkVal() {
		return this.id;
	}

}
