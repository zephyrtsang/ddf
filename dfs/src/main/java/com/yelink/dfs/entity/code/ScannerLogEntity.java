package com.yelink.dfs.entity.code;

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

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_scanner_log")
public class ScannerLogEntity extends Model<ScannerLogEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;


    /**
     * 请求方法
     */
    @TableField(value = "method ")
    private String method ;


    /**
     * 请求URI
     */
    @TableField(value = "uri")
    private String uri;
    /**
     * 耗时
     */
    @TableField(value = "time")
    private Long time;

    /**
     * 请求参数
     */
    @TableField(value = "req_param")
    private String reqParam;

    /**
     * 返回参数
     */
    @TableField(value = "resp_param")
    private String respParam;


    /**
     * 操作人账号
     */
    @TableField(value = "username")
    private String username;

    /**
     * 异常信息
     */
    @TableField(value = "exc_message")
    private String excMessage;

    /**
     * 创建时间
     */
    @TableField(value = "request_time")
    private Date requestTime;
}
