package com.yelink.inner.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 前后通讯数据格式
 *
 * @author shuang
 */
@Data
@NoArgsConstructor
@Slf4j
public class IotResponseData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     * 200：操作成功 300：操作失败 400：未登录
     */
    private String code;
    /**
     * 消息提示
     * 默认操作成功
     */
    private String message;
    /**
     * 消息提示
     * 默认操作成功
     */
    private String msg;
    /**
     * 当前服务器时间
     * 格式yyyy-MM-dd HH:mm:ss
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time = new Date();
    /**
     * 业务数据
     */
    private Object data;

    /**
     * 转换成dfs的ResponseData
     * @return
     */
    public ResponseData getResponseData(){
        String message = this.message;
        if (StringUtils.isBlank(message)) {
            message = this.msg;
        }
        if (!ResponseData.IOT_SUCCESS_CODE.equals(this.code)) {
            return ResponseData.fail(message);
        } else {
            return ResponseData.success(data);
        }
    }

}
