package com.yelink.dfs.service.common.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.asyncexcel.core.exporter.DataExportParam;
import com.asyncexcel.core.model.ExcelTask;
import com.asyncexcel.springboot.ExcelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.OperationType;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.common.OperationLogMapper;
import com.yelink.dfs.open.v1.common.dto.OperationLogExportDTO;
import com.yelink.dfs.open.v1.common.dto.OperationLogPageDTO;
import com.yelink.dfs.service.common.OperationLogService;
import com.yelink.dfs.service.common.OrderChangeLogService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.dfscommon.common.excel.BusinessCodeEnum;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.OperationLogEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.IpUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import javassist.ClassClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.bytecode.CodeAttribute;
import javassist.bytecode.LocalVariableAttribute;
import javassist.bytecode.MethodInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.multipart.MultipartFile;
import ua_parser.Client;
import ua_parser.OS;
import ua_parser.Parser;
import ua_parser.UserAgent;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
@Slf4j
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity> implements OperationLogService {

    private final Parser uap = new Parser();

    private static final String PREFIX = "#{";
    private static final String SUFFIX = "}";
    private static final String USERNAME = ColumnUtil.getField(SysUserEntity::getUsername);
    private static final String NICKNAME = ColumnUtil.getField(SysUserEntity::getNickname);
    private static final String DATA_KEY = ColumnUtil.getField(ResponseData::getData);
    private static final String CODE_KEY = ColumnUtil.getField(ResponseData::getCode);
    private static final String REFRESH_TOKEN_KEY = "refresh_token";

    private static final String OPERATION_FAIL = RespCodeEnum.OPERATION_FAILED.getMsgDes();
    private static final String MESSAGE_CODE = "message";
    public static final String YELINK_ONCALL = "yelinkoncall";
    @Resource
    public SysUserService sysUserService;
    @Resource
    protected UserAuthenService userAuthenService;
    @Resource
    protected OrderChangeLogService orderChangeLogService;
    @Resource
    protected ExcelService excelService;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    SpringUtil springUtil;

    // 敏感参数名集合（可配置化）
    private static final Set<String> SENSITIVE_PARAMS = Stream.of("password", "file", "token").collect(Collectors.toSet());

    // 参数名缓存：key为 "类名#方法名:参数个数"
    private static final Map<String, List<String>> PARAM_NAME_CACHE = new ConcurrentHashMap<>();

    // Spring参数名发现器（备用方案）
    private static final ParameterNameDiscoverer PARAMETER_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    @Async
    @Override
    public void dealLog(JoinPoint joinPoint, Object keys, String remoteIp, String requestUri) {
        OperationLogEntity logEntity = new OperationLogEntity();
        try {
            // 从切面织入点处通过反射机制获取织入点处的方法
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            // 获取切入点所在的方法
            Method method = signature.getMethod();
            // 获取操作
            setLogInfo(logEntity, method);
            // 获取请求的类名
            String className = joinPoint.getTarget().getClass().getName();
            // 获取请求的方法名
            String methodName = method.getName();
            // 请求方法
            logEntity.setMethod(className + "." + methodName);

            // 请求参数
            Map<String, Object> nameAndArgs = getReqParamMap(joinPoint);
            try {
                logEntity.setReqParam(JSON.toJSONString(nameAndArgs));
            } catch (Exception ex) {
                log.error("入参转换json异常：", ex);
            }

            // 返回结果
            String keyJsonString = JSON.toJSONString(keys);
            logEntity.setRespParam(keyJsonString);
            //解析描述中的占位符
            JSONObject keyJsonObject = JSON.parseObject(keyJsonString).getJSONObject(DATA_KEY);
            if (keyJsonObject != null) {
                for (Map.Entry<String, Object> entry : keyJsonObject.entrySet()) {
                    String des = logEntity.getDes();
                    String key = PREFIX + entry.getKey() + SUFFIX;
                    if (des.contains(key)) {
                        des = des.replace(key, entry.getValue().toString());
                        logEntity.setDes(des);
                    }
                }
            }

            // 请求用户ID
            logEntity.setUsername((String) nameAndArgs.get(USERNAME));
            // 请求用户名称
            logEntity.setNickname((String) nameAndArgs.get(NICKNAME));
            // 请求IP
            logEntity.setIp(remoteIp);
            // 请求URI
            logEntity.setUri(requestUri);
            // 创建时间
            logEntity.setCreateTime(new Date());
            save(logEntity);

        } catch (Exception e) {
            log.error("记录日志有误", e);
        }
    }

    @Async
    @Override
    public void dealExceptionLog(JoinPoint joinPoint, Throwable e, String remoteIp, String requestUri, String ua) {
        OperationLogEntity logEntity = new OperationLogEntity();
        try {
            // 从切面织入点处通过反射机制获取织入点处的方法
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            // 获取切入点所在的方法
            Method method = signature.getMethod();
            setLogInfo(logEntity, method);
            String des = getFailDes(e);
            logEntity.setDes(des);
            // 获取请求的类名
            String className = joinPoint.getTarget().getClass().getName();
            // 获取请求的方法名
            String methodName = method.getName();
            // 请求参数
            Map<String, Object> nameAndArgs = getReqParamMap(joinPoint);
            try {
                logEntity.setReqParam(JSON.toJSONString(nameAndArgs));
            } catch (Exception ex) {
                log.error("入参转换json异常：", ex);
            }

            // 请求方法名
            logEntity.setMethod(className + "." + methodName);
            // 异常名称
            logEntity.setExcName(e.getClass().getName());
            // 异常信息
            logEntity.setExcMessage(stackTraceToString(e.getClass().getName(), e.getMessage(), e.getStackTrace()));
            // 操作员ID
            logEntity.setUsername((String) nameAndArgs.get(USERNAME));
            // 操作员名称
            logEntity.setNickname((String) nameAndArgs.get(NICKNAME));
            // 操作URI
            logEntity.setUri(requestUri);
            // 操作员IP
            logEntity.setIp(remoteIp);
            // 发生异常时间
            logEntity.setCreateTime(new Date());
            handleUserAgent(ua, logEntity);
            save(logEntity);
        } catch (Exception e2) {
            log.error("记录日志有误", e2);
        }
    }

    /**
     * 获取失败描述
     *
     * @param e
     * @return
     */
    private String getFailDes(Throwable e) {
        String message = OPERATION_FAIL;

        if (e == null) {
            return message;
        }
        if (e instanceof ResponseException) {
            ResponseException responseException = (ResponseException) e;
            message = message + ",原因：" + responseException.getMessage();
        } else if (e instanceof ParamException) {
            ParamException paramException = (ParamException) e;
            message = message + ",原因：" + paramException.getMessage();
        } else if (e instanceof NullPointerException) {
            message = message + ",原因：系统发生异常";
        } else if (e instanceof DataAccessException) {
            message = message + ",原因：数据库异常";
        }

        return message;
    }

    @Override
    public Page<OperationLogEntity> logList(OperationLogPageDTO dto) {
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(dto.getStartDate()) && StringUtils.isNotBlank(dto.getEndDate())) {
            wrapper.between(OperationLogEntity::getCreateTime, dto.getStartDate(), dto.getEndDate());
        }
        wrapper.like(StringUtils.isNotBlank(dto.getNickname()), OperationLogEntity::getNickname, dto.getNickname());
        wrapper.like(StringUtils.isNotBlank(dto.getModule()), OperationLogEntity::getModule, dto.getModule());
        wrapper.like(StringUtils.isNotBlank(dto.getType()), OperationLogEntity::getType, dto.getType());
        wrapper.like(StringUtils.isNotBlank(dto.getDes()), OperationLogEntity::getDes, dto.getDes());
        wrapper.like(StringUtils.isNotBlank(dto.getIp()), OperationLogEntity::getIp, dto.getIp());
        wrapper.like(StringUtils.isNotBlank(dto.getUri()), OperationLogEntity::getUri, dto.getUri());
        wrapper.like(StringUtils.isNotBlank(dto.getMethod()), OperationLogEntity::getMethod, dto.getMethod());
        //过滤掉用户名为yelinkoncall的操作记录
        wrapper.and(o -> o.ne(OperationLogEntity::getUsername, YELINK_ONCALL).or().isNull(OperationLogEntity::getUsername));
        wrapper.eq(StringUtils.isNotBlank(dto.getRelationType()), OperationLogEntity::getRelationType, dto.getRelationType())
                .eq(StringUtils.isNotBlank(dto.getRelationNumber()), OperationLogEntity::getRelationNumber, dto.getRelationNumber());
        wrapper.orderByDesc(OperationLogEntity::getId);
        Page<OperationLogEntity> operationLogPage = this.page(dto.limitPage(OperationLogEntity.class), wrapper);
        List<OperationLogEntity> list = operationLogPage.getRecords();
        //将更改记录转为list
        list.forEach(e -> {
            String changes = e.getChanges();
            if (StringUtils.isNotBlank(changes)) {
                String[] split = changes.split(Constant.CN_FULL_POINT);
                List<String> changeList = new ArrayList<>();
                for (String s : split) {
                    changeList.add(s + Constant.CN_FULL_POINT);
                }
                e.setChangesList(changeList);
            }
            // 屏蔽出入参数信息，防止密码泄露
            e.setReqParam(null);
            e.setRespParam(null);
        });
        return operationLogPage;
    }

    @Async
    @Override
    public void dealLoginLog(String requestJson, String respJson, String remoteIp, String requestUri, String ua, String username) {
        //不记录刷新token的请求
        if (requestJson.contains(REFRESH_TOKEN_KEY)) {
            return;
        }
        SysUserEntity user = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, username).one();
        String nickname = null;
        if (user != null) {
            nickname = user.getNickname();
        }

        JSONObject response = JSONObject.parseObject(respJson);
        String code = response.getString(CODE_KEY);
        String message = response.getString(MESSAGE_CODE);
        String des;
        if (!code.equals(ResponseData.SUCCESS_CODE)) {
            des = OPERATION_FAIL + "," + message;
        } else {
            des = "登录成功";
        }
        OperationLogEntity logEntity = OperationLogEntity.builder()
                .module("基础管理")
                .type(OperationType.LOGIN)
                .des(des)
                .reqParam(requestJson)
                .respParam(respJson)
                .username(username)
                .nickname(nickname)
                .ip(remoteIp)
                .uri(requestUri)
                .createTime(new Date())
                .build();
        handleUserAgent(ua, logEntity);
        save(logEntity);

    }

    private void setLogInfo(OperationLogEntity logEntity, Method method) {
        OperLog opLog = method.getAnnotation(OperLog.class);
        // 操作模块
        logEntity.setModule(opLog.module());
        // 操作类型
        logEntity.setType(opLog.type());
        // 操作描述
        logEntity.setDes(opLog.desc());
    }

    /**
     * 转换异常信息为字符串
     *
     * @param exceptionName    异常名称
     * @param exceptionMessage 异常信息
     * @param elements         堆栈信息
     */
    public String stackTraceToString(String exceptionName, String exceptionMessage, StackTraceElement[] elements) {
        StringBuilder strbuff = new StringBuilder();
        for (StackTraceElement stet : elements) {
            strbuff.append(stet).append("\n");
        }
        return exceptionName + ":" + exceptionMessage + "\n\t" + strbuff.toString();

    }


    @Override
    public Object beforeProceed(ProceedingJoinPoint joinPoint, OperationLogEntity logEntity) throws Exception {
        Object oldValue = null;
        // 获取RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        // 从获取RequestAttributes中获取HttpServletRequest的信息
        HttpServletRequest request = (HttpServletRequest) requestAttributes
                .resolveReference(RequestAttributes.REFERENCE_REQUEST);
        String remoteIp = IpUtil.getRemoteIp(request);
        String requestUri = request.getRequestURI();
        String ua = request.getHeader(Constant.HEADER_USER_AGENT);
        handleUserAgent(ua, logEntity);
        // 请求IP
        logEntity.setIp(remoteIp);
        // 请求URI
        logEntity.setUri(requestUri);
        // 从切面织入点处通过反射机制获取织入点处的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 获取切入点所在的方法
        Method method = signature.getMethod();
        // 获取操作
        OperLog opLog = method.getAnnotation(OperLog.class);
        // 操作模块
        logEntity.setModule(opLog.module());
        // 操作类型
        logEntity.setType(opLog.type());
        // 操作描述
        logEntity.setDes(opLog.desc());
        // 获取请求的类名
        String className = joinPoint.getTarget().getClass().getName();
        // 获取请求的方法名
        String methodName = method.getName();
        // 请求方法
        logEntity.setMethod(className + "." + methodName);
        // 请求参数
        Map<String, Object> nameAndArgs = getReqParamMap(joinPoint);

        if (nameAndArgs != null) {
            try {
                logEntity.setReqParam(JSON.toJSONString(nameAndArgs));
            } catch (Exception ex) {
                log.error("入参转换json异常：", ex);
            }
            // 请求用户ID
            logEntity.setUsername((String) nameAndArgs.get(ColumnUtil.getField(SysUserEntity::getUsername)));
            // 请求用户名称
            logEntity.setNickname((String) nameAndArgs.get(ColumnUtil.getField(SysUserEntity::getNickname)));

            // 创建时间
            logEntity.setCreateTime(new Date());
            if (opLog.type().equals(OperationType.UPDATE)) {
                Collection<Object> values = nameAndArgs.values();
                for (Object object : values) {
                    //获取对象类上的注解，如果没有则不是比对对象
                    LogTag logTag = object.getClass().getAnnotation(LogTag.class);
                    if (logTag == null) {
                        continue;
                    }
                    oldValue = getObject(object, logTag);
                }
            }
        }
        return oldValue;
    }

    @Async
    @Override
    public void afterProceed(OperationLogEntity logEntity, Object oldValue, Object proceed) {
        StringBuilder sb = new StringBuilder();
        String des = logEntity.getDes();

        // 返回结果
        String keyJsonString = this.toJSONString(proceed);
        logEntity.setRespParam(keyJsonString);
        JSONObject jsonObject = JSON.parseObject(keyJsonString);
        Object dataObj = jsonObject.get(DATA_KEY);
        //JSONObject keyJsonObject = JSON.parseObject(keyJsonString).getJSONObject(DATA_KEY);
        //判断对象或者数组
        JSONObject keyJsonObject = null;
        if (dataObj instanceof JSONObject) {
            keyJsonObject = jsonObject.getJSONObject(DATA_KEY);
        } else if (dataObj instanceof JSONArray) {
            // 日志批量更新
            JSONArray jsonArray = jsonObject.getJSONArray(DATA_KEY);
            // 解析描述中的占位符
            for (int i = 0; i < jsonArray.size(); i++) {
                String arrayDes = logEntity.getDes();
                JSONObject object = jsonArray.getJSONObject(i);
                parsePlaceholders(sb, arrayDes, object);
            }
        } else {
            parsePlaceholders(sb, des, dataObj);
        }

        if (keyJsonObject != null) {
            //解析描述中的占位符
            parsePlaceholders(sb, des, keyJsonObject);
        }
        logEntity.setDes(sb.length() == 0 ? logEntity.getDes() : sb.toString());
        //新旧值对比
        if (logEntity.getType().equals(OperationType.UPDATE) && oldValue != null) {
            LogTag logTag = oldValue.getClass().getAnnotation(LogTag.class);
            //获取新值
            Object newValue = getObject(oldValue, logTag);
            String compareResult = compileTwoObjects(oldValue, newValue);
            //生成单据操作记录
            orderChangeLogService.saveOrderChangeLog(logEntity, oldValue, newValue, proceed);
            logEntity.setChanges(compareResult);
        }
        if (logEntity.getModule().equals(Constant.PRODUCTION_LINE_REPORT) && logEntity.getType().equals(OperationType.ADD)) {
            // 产线报工日志单独处理
            orderChangeLogService.saveLineReportLog(logEntity, proceed);
        }
        if (logEntity.getModule().equals(Constant.WORKORDER_STATUS_CHANGE) && logEntity.getType().equals(OperationType.ADD)) {
            // 工单状态变更 （会有批量状态变更）
            orderChangeLogService.saveOrderStateChangeLog(logEntity, proceed);
        }
        save(logEntity);
    }

    /**
     * 使用jackson，解决内存泄漏问题
     */
    public String toJSONString(Object bean) {
        try {
            return objectMapper.writeValueAsString(bean);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Long exportTask(OperationLogPageDTO dto, String username) {

        DataExportParam<OperationLogPageDTO> dataExportParam = new DataExportParam<>();
        dataExportParam.setExportFileName(BusinessCodeEnum.OPERATION_LOG_RECORD.getCodeName());
        dataExportParam.setLimit(10000);
        dataExportParam.setBusinessCode(BusinessCodeEnum.OPERATION_LOG_RECORD.name());
        dataExportParam.setCreateUserCode(username);
        dto.setTemplateSheetName("数据源");
        Map<String, Object> parameters = new HashMap<>();
        parameters.put(OperationLogPageDTO.class.getName(), dto);
        dataExportParam.setParameters(parameters);
        return excelService.doExport(dataExportParam, OperationLogExportHandler.class);
    }

    @Override
    public IPage<ExcelTask> taskPage(Integer current, Integer size) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setBusinessCode(BusinessCodeEnum.OPERATION_LOG_RECORD.name());
        return excelService.listPage(excelTask, current, size);
    }

    @Override
    public ExcelTask taskById(Long taskId) {
        ExcelTask excelTask = new ExcelTask();
        excelTask.setId(taskId);
        excelTask.setBusinessCode(BusinessCodeEnum.OPERATION_LOG_RECORD.name());
        IPage<ExcelTask> excelTaskIPage = excelService.listPage(excelTask, 1, 1);
        List<ExcelTask> records = excelTaskIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            throw new ResponseException("没有查询到对应的导出任务详情");
        }
        return records.get(0);
    }

    @Override
    public List<OperationLogExportDTO> convertToOperationLogExportDTO(List<OperationLogEntity> records) {
        List<OperationLogExportDTO> operationLogExportDTOS = new ArrayList<>();
        for (OperationLogEntity record : records) {
            OperationLogExportDTO build = OperationLogExportDTO.builder()
                    .module(record.getModule())
                    .ip(record.getIp())
                    .username(record.getUsername())
                    .uri(record.getUri())
                    .createTime(record.getCreateTime())
                    .nickname(record.getNickname())
                    .type(record.getType())
                    .des(record.getDes())
                    .method(record.getMethod())
                    .build();
            operationLogExportDTOS.add(build);
        }
        return operationLogExportDTOS;
    }

    /**
     * 解析描述中的占位符
     *
     * @param sb
     * @param des
     * @param keyJsonObject
     */
    private void parsePlaceholders(StringBuilder sb, String des, JSONObject keyJsonObject) {
        for (Map.Entry<String, Object> entry : keyJsonObject.entrySet()) {
            String key = PREFIX + entry.getKey() + SUFFIX;
            if (!(entry.getValue() instanceof JSONObject)) {
                if (des.contains(key)) {
                    des = des.replace(key, entry.getValue().toString());
                }
            } else {
                JSONObject jsonObject = (JSONObject) entry.getValue();
                for (Map.Entry<String, Object> stringObjectEntry : jsonObject.entrySet()) {
                    key = PREFIX + stringObjectEntry.getKey() + SUFFIX;
                    if (des.contains(key)) {
                        des = des.replace(key, stringObjectEntry.getValue().toString());
                    }
                }
            }
        }
        sb.append(des).append(Constant.CN_FULL_POINT);
    }

    //data内不是对象的时候，替换所有占位符
    //如返回数据data:{1},新增了工单id为#{workOrderId}的工单 -》 新增了工单id为1的工单
    private void parsePlaceholders(StringBuilder sb, String des, Object dataObj) {
        String value = JacksonUtil.toJSONString(dataObj);

        String pattern  = "\\#\\{.*?\\}";
        Pattern regex = Pattern.compile(pattern);
        Matcher matcher = regex.matcher(des);

        while (matcher.find()) {
            String match = matcher.group();
            des = des.replace(match,value);
        }

        sb.append(des).append(Constant.CN_FULL_POINT);
    }



    private Object getObject(Object value, LogTag logTag) {
        Object result = null;
        try {
            if ((StringUtils.isNotBlank(logTag.bean()) || logTag.interfaceClass() != Object.class)
                    && StringUtils.isNotBlank(logTag.method())
                    && StringUtils.isNotBlank(logTag.param())
            ) {
                JSONObject parse = JSON.parseObject(JSONObject.toJSONString(value));
                Object param = parse.get(logTag.param());
                Object bean = getBeanByLogTag(logTag);
                Method mh = ReflectionUtils.findMethod(bean.getClass(), logTag.method(), param.getClass());
                if (mh != null) {
                    result = ReflectionUtils.invokeMethod(mh, bean, param);
                }
            } else if (value instanceof Model) {
                Model model = (Model) value;
                result = model.selectById();
            }
        } catch (Exception e) {
            log.error("获取新旧值异常", e);
        }

        return result;
    }

    /**
     * 比较两个对象内属性值，返回变更详情
     * 标记了自定义注解的属性，才进行比较
     *
     * @param oldDb 旧实体类
     * @param newDb 新实体类
     * @return 变更详情
     */
    private String compileTwoObjects(Object oldDb, Object newDb) {
        StringBuilder sb = new StringBuilder();
        //旧实体转为类
        Class<Object> oldClass = (Class<Object>) oldDb.getClass();
        //新实体转为类
        Class<Object> newClass = (Class<Object>) newDb.getClass();
        //获取实体类内属性列表(需要比较的两个对象，应该是类相同，或者对象内字段一致，不然比较无意义)
        //获得某个类的所有声明的字段，即包括public、private和proteced，但是不包括父类的申明字段
        Field[] oldFiles = oldClass.getDeclaredFields();

        //遍历属性-比较差异
        for (Field field : oldFiles) {
            //获取属性上自定义注解
            LogTag logTag = field.getAnnotation(LogTag.class);
            //属性上有注解，才需要进行比较
            if (logTag == null) {
                continue;
            }

            //获取属性的get方法名称
            String getMethodName = "get"
                    + field.getName().substring(0, 1).toUpperCase()
                    + field.getName().substring(1);
            try {
                //通过方法名称获取旧实体类对应方法
                Method oldMeth = oldClass.getMethod(getMethodName);
                //通过方法名称获取新实体类对应方法
                Method newMeth = newClass.getMethod(getMethodName);

                try {

                    //注解-属性名称
                    String name = logTag.name();
                    //对象-旧属性值
                    Object oldValObj = oldMeth.invoke(oldDb);
                    //对象-新属性值
                    Object newValObj = newMeth.invoke(newDb);
                    // 判断对象是否为List对象
                    if (newValObj instanceof List && oldValObj instanceof List) {
                        if (CollectionUtils.isEmpty(((List) newValObj))) {
                            continue;
                        }
                        // 将新List对象进行分组
                        Object sub = ((List) newValObj).get(0);
                        Class<Object> subClass = (Class<Object>) sub.getClass();
                        Field[] subFiles = subClass.getDeclaredFields();
                        Field keyField = null;
                        String subName = null;
                        for (Field subField : subFiles) {
                            //获取属性上自定义注解
                            LogTag subLogTag = subField.getAnnotation(LogTag.class);
                            if (subLogTag != null && subLogTag.isKey()) {
                                keyField = subField;
                                subName = subLogTag.name();
                            }
                        }
                        Map<Object, Object> map = new HashMap<>();

                        // 填充map，key为唯一标识字段的值，value为对象
                        for (int i = 0; i < ((List) newValObj).size(); i++) {
                            Object o = ((List) newValObj).get(i);
                            JSONObject object = JSONObject.parseObject(JSON.toJSONString(o));
                            Object key = object.get(keyField.getName());
                            map.put(key, o);
                        }

                        for (int j = 0; j < ((List<Object>) oldValObj).size(); j++) {
                            Object o = ((List<Object>) oldValObj).get(j);
                            JSONObject object = JSONObject.parseObject(JSON.toJSONString(o));
                            Object key = object.get(keyField.getName());
                            // 如map存在数据，判断字段更新
                            if (map.containsKey(key)) {
                                Object newEntity = map.get(key);
                                String result = compileTwoObjects(o, newEntity);
                                if (StringUtils.isNotBlank(result)) {
                                    String[] split = result.split(Constant.CN_FULL_POINT);
                                    StringBuilder convert = new StringBuilder();
                                    for (String s : split) {
                                        convert.append(s).append(Constant.CN_DUN_HAO);
                                    }
                                    convert.deleteCharAt(convert.length() - 1).append(Constant.CN_FULL_POINT);
                                    sb.append("修改了").append(name).append("中").append(subName).append("为：").append(key).append("的记录，").append(convert.toString());
                                }
                                // 移除存在该map的对象
                                map.remove(key);
                            }
                            // 如果map不存在对应数据，则代表删除了数据
                            else {
                                sb.append("删除了").append(subName).append("为").append("\"").append(key).append("\"").append("的").append(name).append(Constant.CN_FULL_POINT);
                            }
                        }
                        // 获取移除后现存的对象集合，现存的对象代表新增
                        for (Object existObject : map.values()) {
                            JSONObject object = JSONObject.parseObject(JSON.toJSONString(existObject));
                            Object key = object.get(keyField.getName());
                            sb.append("新增了").append(subName).append("为").append("\"").append(key).append("\"").append("的").append(name).append(Constant.CN_FULL_POINT);
                        }
                    } else {
                        //比较
                        //字符串可以处理Null
                        String oldVal = String.valueOf(oldValObj);
                        String newVal = String.valueOf(newValObj);
                        if (!oldVal.equals(newVal)) {
                            sb.append("修改了").append("\"").append(name).append("\"").append(Constant.CN_COMMA);
                            if (StringUtils.isNotBlank(logTag.bean())) {
                                Object bean = getBeanByLogTag(logTag);
                                Method mh = ReflectionUtils.findMethod(bean.getClass(), logTag.method(), oldValObj.getClass());

                                oldVal = (String) ReflectionUtils.invokeMethod(mh, bean, oldValObj);
                                newVal = (String) ReflectionUtils.invokeMethod(mh, bean, newValObj);
                            }
                            sb.append("旧值为").append("\"").append(oldVal).append("\"").append(Constant.CN_COMMA);
                            sb.append("新值为").append("\"").append(newVal).append("\"").append(Constant.CN_FULL_POINT);
                        }
                    }
                } catch (IllegalAccessException e) {
                    log.debug("private修饰的成员（变量和方法）,可以通过setAccessible（true）暴力获取");
                } catch (IllegalArgumentException e) {
                    log.debug("无法转换类型导致 java.lang.IllegalArgumentException（注意：反射获取或者修改一个变量的值时，编译器不会进行自动装/拆箱，所以int 和Integer需手动修改）");
                } catch (InvocationTargetException e) {
                    log.debug("由Method.invoke(obj, args...)方法抛出.当被调用的方法的内部抛出了异常而没有被捕获时，将由此异常接收");
                }
            } catch (NoSuchMethodException e) {
                log.debug("由getMethod(String name, Class<?>... parameterTypes)方法抛出.没有这个方法可显示调用");
            } catch (SecurityException e) {
                log.debug("安全异常");
            }
        }
        return sb.toString();
    }

    private Object getBeanByLogTag(LogTag logTag) {
        Object bean = null;
        if (StringUtils.isNotBlank(logTag.bean())) {
            bean = SpringUtil.getBean(logTag.bean());
        }
        if (bean == null && logTag.interfaceClass() != Object.class) {
            bean = SpringUtil.getBean(logTag.interfaceClass());
        }
        return bean;
    }

    private void handleUserAgent(String userAgent, OperationLogEntity logEntity) {
        if(StringUtils.isEmpty(userAgent)) {
            return ;
        }
        // 设备
        Client client = uap.parse(userAgent);
        logEntity.setDevice(client.device.family);
        // 操作系统
        OS os = client.os;
        StringBuilder osBuilder = new StringBuilder(os.family);
        if(StringUtils.isNotEmpty(os.major)) {
            osBuilder.append(".").append(os.major);
            if(StringUtils.isNotEmpty(os.minor)) {
                osBuilder.append(".").append(os.minor);
                if(StringUtils.isNotEmpty(os.patch)) {
                    osBuilder.append(".").append(os.patch);
                    if(StringUtils.isNotEmpty(os.patchMinor)) {
                        osBuilder.append(".").append(os.patchMinor);
                    }
                }
            }
        }
        logEntity.setOs(osBuilder.toString());
        // user-agent
        UserAgent ua = client.userAgent;
        StringBuilder uaBuilder = new StringBuilder(ua.family);
        if(StringUtils.isNotEmpty(ua.major)) {
            uaBuilder.append(".").append(ua.major);
            if(StringUtils.isNotEmpty(ua.minor)) {
                uaBuilder.append(".").append(ua.minor);
                if(StringUtils.isNotEmpty(ua.patch)) {
                    uaBuilder.append(".").append(ua.patch);
                }
            }
        }
        logEntity.setUa(uaBuilder.toString());
    }
    @Override
    public void manualInsert(OperationLogEntity logEntity) {
        setBaseAttributes(logEntity);
        this.save(logEntity);
    }
    @Override
    public OperationLogEntity manualBuild() {
        OperationLogEntity logEntity = new OperationLogEntity();
        setBaseAttributes(logEntity);
        return logEntity;
    }

    private void setBaseAttributes(OperationLogEntity logEntity) {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            // 从获取RequestAttributes中获取HttpServletRequest的信息
            if(requestAttributes != null) {
                Object requestW = requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
                if(requestW != null) {
                    HttpServletRequest request = (HttpServletRequest)requestW;
                    String remoteIp = IpUtil.getRemoteIp(request);
                    String requestUri = request.getRequestURI();
                    logEntity.setIp(remoteIp);
                    logEntity.setUri(requestUri);
                    String ua = request.getHeader(Constant.HEADER_USER_AGENT);
                    handleUserAgent(ua, logEntity);
                }
            }
            if(logEntity.getUsername() == null) {
                String username = userAuthenService.getUsername();
                MyAuthenticationUserDetail userInfo = userAuthenService.getUserInfo();
                logEntity.setUsername(username);
                logEntity.setNickname(userInfo == null ? null : userInfo.getNickname());
            }
            if(logEntity.getCreateTime() == null) {
                logEntity.setCreateTime(new Date());
            }
        }catch (Exception e) {
            log.warn("尝试获取请求信息遇到错误, msg:{}", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getReqParamMap(JoinPoint joinPoint) {
        Map<String, Object> map = new LinkedHashMap<>();
        // 获取请求的类
        Class<?> cls = joinPoint.getTarget().getClass();
        // 获取切入点所在的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        try {
            // 请求参数
            Object[] args = joinPoint.getArgs();
            // 1. 获取参数名（优先从缓存读取）
            List<String> paramNames = getCachedParameterNames(joinPoint);
            // 2. 处理参数过滤和映射
            processParameters(args, paramNames, map);
        } catch (Exception e) {
            log.error("Failed to process parameters for {}.{}", cls.getName(), method.getName(), e);
        }
        // 3. 添加用户信息
        addUserInfo(map);
        return map;
    }

    private List<String> getCachedParameterNames(JoinPoint joinPoint) {
        // 获取请求的类
        Class<?> cls = joinPoint.getTarget().getClass();
        String clazzName = cls.getName();
        // 获取切入点所在的方法
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = method.getName();

        // 缓存键
        String paramTypes = Arrays.stream(method.getParameterTypes()).map(Class::getSimpleName).collect(Collectors.joining(","));
        String cacheKey = String.format("%s#%s:%s", clazzName, methodName, paramTypes);
        return PARAM_NAME_CACHE.computeIfAbsent(cacheKey, k -> {
            try {
                // 双重检查锁确保线程安全
                synchronized (this) {
                    if (PARAM_NAME_CACHE.containsKey(cacheKey)) {
                        return PARAM_NAME_CACHE.get(cacheKey);
                    }

                    // 优先使用Spring的机制获取参数名
                    String[] springNames = PARAMETER_NAME_DISCOVERER.getParameterNames(method);
                    if (springNames != null) {
                        log.info("使用Spring的机制获取参数名成功");
                        return Arrays.asList(springNames);
                    }

                    // 降级使用Javassist解析
                    log.info("降级使用使用Javassist获取参数名");
                    return parseViaJavassist(clazzName, methodName);
                }
            } catch (Exception e) {
                log.warn("Failed to get parameter names", e);
                return Collections.emptyList();
            }
        });
    }

    private List<String> parseViaJavassist(String clazzName, String methodName) throws Exception {
        ClassPool pool = new ClassPool(true);
        CtClass cc = null;
        try {
            // 使用独立ClassPool避免污染
            pool.insertClassPath(new ClassClassPath(this.getClass()));
            cc = pool.get(clazzName);

            CtMethod cm = cc.getDeclaredMethod(methodName);
            CtClass[] parameterTypes = cm.getParameterTypes();
            List<String> names = new ArrayList<>(parameterTypes.length);

            MethodInfo methodInfo = cm.getMethodInfo();
            CodeAttribute codeAttribute = methodInfo.getCodeAttribute();

            if (codeAttribute == null) {
                log.error("No code attribute found");
                return names;
            }

            LocalVariableAttribute attr = (LocalVariableAttribute) codeAttribute.getAttribute(LocalVariableAttribute.tag);
            if (attr == null) {
                log.error("No local variable table");
                return names;
            }

            int pos = Modifier.isStatic(cm.getModifiers()) ? 0 : 1;
            for (int i = 0; i < parameterTypes.length; i++) {
                names.add(attr.variableName(i + pos));
            }
            return names;
        } finally {
            if (cc != null) {
                cc.detach(); // 释放资源
            }
        }
    }

    private void processParameters(Object[] args, List<String> paramNames, Map<String, Object> map) {
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (shouldSkipParameter(arg, paramNames.get(i))) {
                continue;
            }
            map.put(paramNames.get(i), arg);
        }
    }

    private boolean shouldSkipParameter(Object arg, String paramName) {
        // 根据类型过滤
        if (arg instanceof BindingResult ||
                arg instanceof HttpServletRequest ||
                arg instanceof HttpServletResponse ||
                arg instanceof MultipartFile) {
            return true;
        }

        // 根据参数名过滤
        return SENSITIVE_PARAMS.contains(paramName.toLowerCase());
    }

    private void addUserInfo(Map<String, Object> map) {
        String username = userAuthenService.getUsername();
        if (StringUtils.isBlank(username)) {
            return;
        }
        MyAuthenticationUserDetail userInfo = userAuthenService.getUserInfo();
        map.put(USERNAME, username);
        map.put(NICKNAME, userInfo == null ? null : userInfo.getNickname());
    }
}
