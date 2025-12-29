package com.yelink.dfscommon.entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @description: dfs消息接口标准接口
 * @author: shuang
 * @time: 2022/2/16
 */
@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DfsStandardMessageEntity {

    private final static String LATEST_CONTENT = "latestContent";
    private final static String OLD_CONTENT = "oldContent";
    private final static String CHANGE_CONTENT = "changeContent";

    /**
     * 消息发送唯一跟踪key
     */
    private String id;

    /**
     * 消息模块.类型（如workOrder.update，表示工单更新消息）
     */
    private String method;

    /**
     * 变化前消息内容
     */
    private Object params;

    /**
     * 发送时间
     */
    private String date;

    /**
     * 消息版本
     */
    private String version;

    @JSONField(serialize = false)
    public String getMessageModel() {
        String[] model = method.split("\\.");
        if (model.length > 0) {
            return model[0];
        }
        return null;
    }

    @JSONField(serialize = false)
    public String getMessageType() {
        String[] model = method.split("\\.");
        if (model.length > 1) {
            return model[1];
        }
        return null;
    }

    @JSONField(serialize = false)
    public Object getChangeAfterContent() {
        JSONObject object = JSONObject.parseObject(JSON.toJSONString(params));
        return object.get(LATEST_CONTENT);
    }

    @JSONField(serialize = false)
    public Object getChangeBeforeContent() {
        JSONObject object = JSONObject.parseObject(JSON.toJSONString(params));
        return object.get(OLD_CONTENT);
    }

    @JSONField(serialize = false)
    public Object getChangeContent() {
        JSONObject object = JSONObject.parseObject(JSON.toJSONString(params));
        return object.get(CHANGE_CONTENT);
    }

}
