package com.yelink.dfscommon.pojo;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.RespCodeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 前后通讯数据格式
 *
 * @author shuang
 */
@Data
@NoArgsConstructor
@Slf4j
public class ResponseNewData<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String SUCCESS_CODE = "200";
    public static final String IOT_SUCCESS_CODE = "0";
    public static final String FAIL_CODE = "300";

    /**
     * 状态码
     * 200：操作成 300：操作失败 400：未登录
     */
    private String code;
    /**
     * 消息提示
     * 默认操作成功
     */
    private String message;
    /**
     * 当前服务器时间
     * 格式yyyy-MM-dd HH:mm:ss
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time = new Date();
    /**
     * 业务数据
     */
    private T data;


    /**
     * 构造操作成功数据包
     * @param data
     * @param message
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> success(T data, String message) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(data);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage(message);
        return responseData;
    }

    /**
     * 构造操作成功数据包
     * @param data
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> success(T data) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(data);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造操作成功数据包
     * @param messsage
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> success(String messsage) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage(messsage);
        return responseData;
    }

    /**
     * 构造操作成功数据包
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> success() {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造未操作默认数据包
     * @param method
     * @param cause
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> interfaceFallbackResponse(String method, Throwable cause) {
        String message = "调用其他服务异常，执行容错方法，返回默认值";
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setCode(FAIL_CODE);
        responseData.setMessage(message);
        log.error(message + "，方法为：{}", method);
        return responseData;
    }

    /**
     * 构造未操作默认数据包
     * @param method
     * @param data
     * @param cause
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> interfaceFallbackResponse(String method, T data, Throwable cause) {
        String message = "调用其他服务异常，执行容错方法，返回默认值";
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(data);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage(message);
        log.error(message + "，方法为：{}", method);
        return responseData;
    }

    /**
     * 构造操作失败数据包
     * @param fieldErrors
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(List<FieldError> fieldErrors) {
        FieldError fieldError = fieldErrors.get(0);
        String errorMsg = Optional.ofNullable(fieldError).map(u -> fieldError.getDefaultMessage()).orElse("数据格式不合法");
        return fail(errorMsg);
    }


    /**
     * 构造操作失败数据包
     * @param message
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(String message) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setCode(FAIL_CODE);
        responseData.setMessage(message);
        return responseData;
    }

    /**
     * 构造操作失败数据包
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail() {
        ResponseNewData<T> responseData = new ResponseNewData<T>();
        responseData.setData(null);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage("操作失败");
        return responseData;
    }


    /**
     * 构造失败数据包
     * @param data
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(T data) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(data);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage("操作失败");
        return responseData;
    }


    /**
     * 构造失败数据包
     * @param respCode
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(RespCodeEnum respCode) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(null);
        responseData.setCode(respCode.getMsgCode());
        responseData.setMessage(respCode.getMsgDes());
        return responseData;
    }

    /**
     * 构造失败数据包
     * @param respCode
     * @param data
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(RespCodeEnum respCode, T data) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setData(data);
        responseData.setCode(respCode.getMsgCode());
        responseData.setMessage(respCode.getMsgDes());
        return responseData;
    }

    /**
     * 构造失败数据包
     * @param code
     * @param message
     * @param <T>
     * @return
     */
    public static <T> ResponseNewData<T> fail(String code,String message) {
        ResponseNewData<T> responseData = new ResponseNewData<>();
        responseData.setCode(code);
        responseData.setMessage(message);
        return responseData;
    }
}
