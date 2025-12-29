package com.yelink.dfscommon.common;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.github.tobato.fastdfs.exception.FdfsServerException;
import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.request.lock.response.RepeatRequestException;
import feign.FeignException;
import feign.codec.DecodeException;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;


/**
 * @Description: 全局异常捕捉处理
 * @Author: zhengfu
 * @Date: 2020/11/20
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.servlet.multipart.max-request-size:500MB}")
    private String maxSize;

    @ExceptionHandler(value = Exception.class)
    public ResponseEntity<ResponseData> errorHandler(Exception e) {
        log.error("异常消息：", e);
        if (e instanceof ResponseException) {
            ResponseException responseException = (ResponseException) e;
            RespCodeEnum respCodeEnum = responseException.getRespCodeEnum();
            if (respCodeEnum != null) {
                return ResponseEntity.ok(ResponseData.fail(respCodeEnum));
            } else {
                if (StringUtils.isNotBlank(responseException.getCode())) {
                    return ResponseEntity.ok(ResponseData.failCode(responseException.getMessage(), responseException.getCode()));
                }
                return ResponseEntity.ok(ResponseData.fail(responseException.getMessage()));
            }
        }
        if (e instanceof DecodeException) {
            ResponseData responseData = JacksonUtil.parseObject(e.getMessage(), ResponseData.class);
            return ResponseEntity.ok().body(responseData);
        }

        if (e instanceof ParamException) {
            return ResponseEntity.ok(ResponseData.fail(e.getMessage()));
        }
        if (e instanceof MaxUploadSizeExceededException) {
            return ResponseEntity.ok(ResponseData.fail("上传文件过大,请限制在" + maxSize + "以内"));
        }
        if (e instanceof HttpRequestMethodNotSupportedException) {
            return ResponseEntity.ok(ResponseData.fail("请求方式有误"));
        }
        if (e instanceof MissingServletRequestParameterException) {
            return ResponseEntity.ok(ResponseData.fail("缺少了必要的请求参数"));
        }
        if (e instanceof HttpMessageNotReadableException) {
            ResponseEntity<ResponseData> responseEntity = dealInvalidFormatException(e);
            if (responseEntity != null) {
                return responseEntity;
            }
            return ResponseEntity.ok(ResponseData.fail("请求参数错误"));
        }
        if (e instanceof DataIntegrityViolationException) {
            if (e.getCause() instanceof MysqlDataTruncation) {
                return ResponseEntity.ok(ResponseData.fail("存在数据过长的字段"));
            }
            return ResponseEntity.ok(ResponseData.fail("请求参数不合法"));
        }
        if (e instanceof InvalidPropertyException) {
            return ResponseEntity.ok(ResponseData.fail("请求参数格式不合法"));
        }
        if (e instanceof MethodArgumentTypeMismatchException) {
            return ResponseEntity.ok(ResponseData.fail("请求参数类型错误"));
        }
        if (e instanceof FeignException.Unauthorized) {
            return ResponseEntity.ok(ResponseData.fail("登录信息已过期"));
        }
        if (e instanceof FeignException) {
            return ResponseEntity.ok(ResponseData.fail("请求服务未启动"));
        }
        if (e instanceof FdfsServerException) {
            return ResponseEntity.ok(ResponseData.fail("文件服务器未启动"));
        }
        if (e instanceof RepeatRequestException) {
            return ResponseEntity.ok(ResponseData.fail(RespCodeEnum.REPEAT_REQUEST_EXCEPTION));
        }
        if (e instanceof HttpMediaTypeNotSupportedException) {
            return ResponseEntity.ok(ResponseData.fail("请求头有误：" + e.getMessage()));
        }
        if (e instanceof ConstraintViolationException) {
            Set<ConstraintViolation<?>> violations = ((ConstraintViolationException) e).getConstraintViolations();
            StringBuilder builder = new StringBuilder();
            for (ConstraintViolation violation : violations) {
                builder.append(violation.getMessage());
                break;
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseData.failCode(builder.toString(), RespCodeEnum.PARAM_EXCEPTION.getMsgCode()));
        }
        if (e instanceof BatchOperationException) {
            BatchOperationException batchException = (BatchOperationException) e;
            // 返回批量操作的详细结果，包含成功和失败的详情
            return ResponseEntity.ok(ResponseData.success(batchException.getOperationResult(), batchException.getMessage()));
        }
        return ResponseEntity.ok().body(ResponseData.fail("服务器繁忙，请联系开发人员定位处理"));
    }

    /**
     * 格式转换错误，返回详细提示
     *
     * @param e
     * @return
     */
    private ResponseEntity<ResponseData> dealInvalidFormatException(Exception e) {
        if (e.getCause() instanceof InvalidFormatException) {
            InvalidFormatException formatException = (InvalidFormatException) e.getCause();
            List<JsonMappingException.Reference> path = formatException.getPath();
            Object value = formatException.getValue();
            Optional<JsonMappingException.Reference> optionalReference = path.stream().filter(o -> AnnotationUtils.isCandidateClass(o.getFrom().getClass(), Schema.class)).findFirst();
            if (optionalReference.isPresent()) {
                JsonMappingException.Reference reference = optionalReference.get();
                Object object = reference.getFrom();
                String fieldName = reference.getFieldName();

                Field field = ReflectionUtils.findField(object.getClass(), fieldName);

                String fieldDesc = fieldName;
                Schema annotation = field.getAnnotation(Schema.class);
                if (Objects.nonNull(annotation)) {
                    fieldDesc = annotation.description() + "(" + fieldName + ")";
                }
                StringBuilder errorMsg = new StringBuilder();
                errorMsg.append("请求参数格式有误，").append(fieldDesc).append(":").append(value);
                JsonFormat jsonFormatAnnotation = field.getAnnotation(JsonFormat.class);
                String pattern = null;
                if (jsonFormatAnnotation != null) {
                    pattern = jsonFormatAnnotation.pattern();
                }
                if (StringUtils.isNotBlank(pattern)) {
                    errorMsg.append("，正确格式：").append(pattern);
                }

                return ResponseEntity.ok(ResponseData.fail(errorMsg.toString()));
            }
        }
        return null;
    }

    /**
     * 重复键异常
     */
    @ExceptionHandler(value = DuplicateKeyException.class)
    public ResponseEntity<ResponseData> duplicateKeyExceptionHandler(Exception e) {
        log.error("异常消息：", e);
        return ResponseEntity.ok().body(ResponseData.fail("键值已存在,数据重复插入"));
    }

    /**
     * 统一处理@validation校验参数异常
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseData> illegalArgumentExceptionHandler(MethodArgumentNotValidException e) {
        log.error("异常消息：", e);
        BindingResult bindingResult = e.getBindingResult();
        String message = e.getMessage();
        if (bindingResult.hasErrors()) {
            FieldError fieldError = bindingResult.getFieldErrors().get(0);
            message = Optional.ofNullable(fieldError).map(u -> String.format("%s.%s%s", fieldError.getObjectName(), fieldError.getField(), fieldError.getDefaultMessage())).orElse("数据格式不合法");
        }
        return ResponseEntity.ok(ResponseData.fail(message));
    }

    /**
     * Spring Assert断言异常
     */
    @ExceptionHandler(value = IllegalArgumentException.class)
    public ResponseEntity<ResponseData> illegalArgumentExceptionHandler(Exception e) {
        log.error("异常消息：", e);
        return ResponseEntity.ok(ResponseData.fail(e.getMessage()));
    }

}
