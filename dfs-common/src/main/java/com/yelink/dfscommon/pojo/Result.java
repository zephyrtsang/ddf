package com.yelink.dfscommon.pojo;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.FieldError;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 前后通讯数据格式
 *
 * @author shuang
 */
@Data
@NoArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String SUCCESS_CODE = "200";
    public static final String JZ_SUCCESS_CODE = "0";
    public static final String IOT_SUCCESS_CODE = "0";
    public static final String FAIL_CODE = "300";

    /**
     * 状态码
     * 200：操作成功，300：操作失败，400：未登录，1008：参数异常
     */
    @Schema(description = "状态码 200：操作成功，300：操作失败，400：未登录，1008：参数异常")
    private String code;
    /**
     * 消息提示
     * 默认操作成功
     */
    @Schema(description = "消息提示 默认操作成功")
    private String message;
    /**
     * 格式yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "格式yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time = new Date();
    /**
     * 业务数据
     */
    @Schema(description = "业务数据")
    private T data;


    /**
     * 构造操作成功数据包   *
     *
     * @param data    业务数据
     * @param message 提示消息
     * @return
     */
    public static <T> Result<T> success(T data, String message) {
        Result<T> responseData = new Result<>();
        responseData.setData(data);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage(message);
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @param data
     * @return
     */
    public static <T> Result<T> success(ResponseData data) {
        if (data == null) {
            return fail();
        }
        Result responseData = new Result();
        responseData.setData(data.getData());
        responseData.setCode(data.getCode());
        responseData.setMessage(data.getMessage());
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @param data
     * @return
     */
    public static <T> Result<PageResult<T>> success(Page<T> data) {
        Result responseData = new Result();
        if (data != null) {
            responseData.setData(new PageResult<T>(data));
        } else {
            responseData.setData(null);
        }
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造操作成功数据包
     * Page<Entity> -> PageResult<DTO>
     *
     * @param data
     * @return
     */
    public static <T, R> Result<PageResult<T>> success(Page<R> data, Class<T> clazz) {
        Result responseData = new Result();
        if (data != null) {
            responseData.setData(new PageResult<T>(JacksonUtil.convertPage(data, clazz)));
        } else {
            responseData.setData(null);
        }
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     *  将 Page<T> -> PageResult<R>
     *      eg: T为Entity, R为Dto
     * @param page 要转化的分页目标
     * @param fn Record类型由T->R
     * @param <T> 原始Record
     * @param <R> 输出Record
     */
    public static<T, R> Result <PageResult<R>> covertPageSuccess(Page<T> page, Function<T, R> fn) {
        Page<R> dtoPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<R> dtoList = Optional.ofNullable(page.getRecords()).orElse(Collections.emptyList())
                .stream().map(fn).collect(Collectors.toList());
        dtoPage.setRecords(dtoList);
        return Result.success(dtoPage);
    }

    /**
     * 构造操作成功数据包
     *
     * @param data
     * @return
     */
    public static <T> Result<T> success(T data) {
        Result responseData = new Result();
        responseData.setData(data);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @param data
     * @return
     */
    public static <T, R> Result<T> success(R data, Class<T> clazz) {
        Result<T> responseData = new Result<T>();
        responseData.setData(JacksonUtil.convertObject(data, clazz));
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @param data
     * @return
     */
    public static <T, R> Result<List<T>> success(List<R> data, Class<T> clazz) {
        Result responseData = new Result();
        if (data != null) {
            responseData.setData(new ArrayList<>(JacksonUtil.convertArray(data, clazz)));
        } else {
            responseData.setData(null);
        }
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @param messsage
     * @return
     */
    public static Result success(String messsage) {
        Result responseData = new Result();
        responseData.setData(messsage);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage(messsage);
        return responseData;
    }

    /**
     * 构造操作成功数据包
     *
     * @return
     */
    public static Result success() {
        Result responseData = new Result();
        responseData.setData(null);
        responseData.setCode(SUCCESS_CODE);
        responseData.setMessage("操作成功");
        return responseData;
    }


    /**
     * 构造操作失败数据包
     *
     * @param fieldErrors
     * @return
     */
    public static Result fail(List<FieldError> fieldErrors) {
        FieldError fieldError = fieldErrors.get(0);
        String errorMsg = Optional.ofNullable(fieldError).map(u -> fieldError.getDefaultMessage()).orElse("数据格式不合法");
        return fail(errorMsg);
    }


    /**
     * 构造操作失败数据包
     *
     * @return
     */
    public static Result fail(String message) {
        Result responseData = new Result();
        responseData.setData(null);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage(message);
        return responseData;
    }

    /**
     * 构造操作失败数据包
     *
     * @return
     */
    public static Result fail() {
        Result responseData = new Result();
        responseData.setData(null);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage("操作失败");
        return responseData;
    }


    /**
     * 构造失败数据包
     *
     * @param data
     * @return
     */
    public static <T> Result<T> fail(T data) {
        Result responseData = new Result();
        responseData.setData(data);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage("操作失败");
        return responseData;
    }


    public static Result fail(RespCodeEnum respCode) {
        Result responseData = new Result();
        responseData.setData(null);
        responseData.setCode(respCode.getMsgCode());
        responseData.setMessage(respCode.getMsgDes());
        return responseData;
    }

    public static <T> Result<T> fail(RespCodeEnum respCode, T data) {
        Result responseData = new Result();
        responseData.setData(data);
        responseData.setCode(respCode.getMsgCode());
        responseData.setMessage(respCode.getMsgDes());
        return responseData;
    }

    public static <T> Result<T> fail(String message, T data) {
        Result responseData = new Result();
        responseData.setData(data);
        responseData.setCode(FAIL_CODE);
        responseData.setMessage(message);
        return responseData;
    }

}
