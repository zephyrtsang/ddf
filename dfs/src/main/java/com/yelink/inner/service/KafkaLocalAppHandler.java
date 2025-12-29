package com.yelink.inner.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.yelink.dfs.service.common.config.OrderPushDownConfigValueDictService;
import com.yelink.dfs.service.common.config.OrderPushDownConfigValueService;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueDictEntity;
import com.yelink.dfscommon.entity.dfs.OrderPushDownConfigValueEntity;
import com.yelink.inner.entity.dto.LocalAppDataDTO;
import com.yelink.inner.entity.dto.LocalAppMessageDTO;
import com.yelink.inner.entity.dto.LocalAppReleaseDTO;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

/**
 * 精制本地小程序生命周期消息处理器
 * 监听 jingzhi_local_app 主题，处理小程序生命周期变更事件
 * 主要关注 ADD_APP 和 BIND_APP 事件，用于更新单据下推配置的URL
 *
 * @author yelink
 */
@Slf4j
@Component
public class KafkaLocalAppHandler {

    /**
     * 操作类型常量
     */
    private static final String OPERATION_ADD_APP = "ADD_APP";
    private static final String OPERATION_BIND_APP = "BIND_APP";
    private static final String OPERATION_ADD_APP_RELEASE = "ADD_APP_RELEASE";

    /**
     * 小程序类型常量
     */
    private static final int APP_TYPE_OFFLINE_TO_ONLINE = 1;

    /**
     * URL匹配模式：匹配 /genieos/xxx/ 或 /miniapp/xxx/ 等格式的路径前缀
     * 用于替换 URL 中的前两段路径
     */
    private static final Pattern URL_PATH_PATTERN = Pattern.compile("^(/[^/]+/[^/]+/)");

    @Resource
    private OrderPushDownConfigValueDictService orderPushDownConfigValueDictService;

    @Resource
    private OrderPushDownConfigValueService orderPushDownConfigValueService;

    /**
     * 缓存：所有配置数据（懒加载，首次使用时初始化）
     */
    private List<OrderPushDownConfigValueDictEntity> cachedConfigList;

    /**
     * 缓存：需要关注的 applicationId 集合
     * 只有在这个集合中的 applicationId 才需要处理
     */
    private Set<String> watchedApplicationIds;

    /**
     * 缓存：applicationId -> configFullPathCode列表 的映射（一对多关系）
     */
    private Map<String, List<String>> applicationIdToConfigPathsMap;

    /**
     * 缓存是否已初始化的标志
     */
    private volatile boolean initialized = false;

    /**
     * 初始化缓存（懒加载）
     * 在首次需要使用时调用，避免启动时加载
     */
    private void initIfNeeded() {
        if (initialized) {
            return;
        }
        synchronized (this) {
            if (initialized) {
                return;
            }

            log.info("开始初始化 KafkaLocalAppHandler 缓存...");

            // 1. 加载所有配置数据
            cachedConfigList = orderPushDownConfigValueDictService.list();
            log.info("加载配置数据完成，共 {} 条记录", cachedConfigList.size());

            // 2. 构建 applicationId -> configFullPathCode列表 的映射（一对多关系）
            // 过滤出 valueCode = 'applicationId' 且 value 不为空的记录
            Map<String, List<String>> tempMap = new HashMap<>();
            cachedConfigList.stream()
                    .filter(entity -> "applicationId".equals(entity.getValueCode()))
                    .filter(entity -> StringUtils.isNotBlank(entity.getValue()))
                    .forEach(entity -> {
                        String cleanAppId = removeQuotes(entity.getValue());
                        if (StringUtils.isNotBlank(cleanAppId)) {
                            tempMap.computeIfAbsent(cleanAppId, k -> new ArrayList<>())
                                    .add(entity.getConfigFullPathCode());
                        }
                    });
            applicationIdToConfigPathsMap = Collections.unmodifiableMap(tempMap);

            // 3. 构建需要关注的 applicationId 集合
            watchedApplicationIds = Collections.unmodifiableSet(applicationIdToConfigPathsMap.keySet());

            initialized = true;

            log.info("KafkaLocalAppHandler 初始化完成，需要关注的 applicationId 数量：{}", watchedApplicationIds.size());
            log.info("关注的 applicationId 列表：{}", watchedApplicationIds);
        }
    }

    /**
     * 获取需要关注的 applicationId 集合
     * 可供外部调用，用于快速判断是否需要处理某个 applicationId
     *
     * @return 需要关注的 applicationId 集合（不可变）
     */
    public Set<String> getWatchedApplicationIds() {
        return watchedApplicationIds;
    }

    /**
     * 判断是否需要处理该 applicationId
     *
     * @param applicationId 应用程序ID
     * @return true 如果需要处理，false 如果不需要
     */
    public boolean shouldProcess(String applicationId) {
        // 懒加载：首次调用时初始化缓存
        initIfNeeded();
        return watchedApplicationIds != null && watchedApplicationIds.contains(applicationId);
    }

    /**
     * 处理本地小程序生命周期变更消息
     *
     * @param records Kafka消息记录列表
     */
    public void handleLocalAppMessages(List<ConsumerRecord<?, ?>> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        for (ConsumerRecord<?, ?> record : records) {
            try {
                String message = (String) record.value();
                // 解析消息
                LocalAppMessageDTO messageDTO = JSON.parseObject(message, LocalAppMessageDTO.class);

                String operation = messageDTO.getOperation();
                LocalAppDataDTO appData = messageDTO.getData();

                if (appData == null) {
                    log.warn("消息数据为空，跳过处理");
                    continue;
                }

                // 只处理 ADD_APP 和 BIND_APP 事件
                switch (operation) {
                    case OPERATION_ADD_APP:
                        handleAddApp(appData);
                        break;
                    case OPERATION_BIND_APP:
                        handleBindApp(appData);
                        break;
                    case OPERATION_ADD_APP_RELEASE:
                        // ADD_APP_RELEASE 事件暂不处理
                        log.debug("收到 ADD_APP_RELEASE 事件，暂不处理，applicationId: {}", appData.getApplicationId());
                        break;
                    default:
                        log.debug("未处理的操作类型：{}", operation);
                        break;
                }

            } catch (Exception e) {
                log.error("处理本地小程序消息失败，消息内容：{}", record.value(), e);
            }
        }
    }

    /**
     * 处理 ADD_APP 事件
     * 当新增小程序时，检查并更新单据下推配置的URL
     *
     * @param appData 小程序数据
     */
    private void handleAddApp(LocalAppDataDTO appData) {
        handleAppEvent(OPERATION_ADD_APP, appData);
    }

    /**
     * 处理 BIND_APP 事件
     * 当绑定小程序版本时，检查并更新单据下推配置的URL
     *
     * @param appData 小程序数据
     */
    private void handleBindApp(LocalAppDataDTO appData) {
        handleAppEvent(OPERATION_BIND_APP, appData);
    }

    /**
     * 统一处理 ADD_APP 和 BIND_APP 事件
     * 检查并更新单据下推配置的URL
     *
     * @param operation 操作类型（ADD_APP 或 BIND_APP）
     * @param appData   小程序数据
     */
    private void handleAppEvent(String operation, LocalAppDataDTO appData) {
        String applicationId = appData.getApplicationId();
        
        // 快速过滤：只处理在关注列表中的 applicationId
        if (!shouldProcess(applicationId)) {
            log.debug("{} 事件：applicationId: {} 不在关注列表中，跳过处理", operation, applicationId);
            return;
        }
        
        // 获取发布版本信息
        LocalAppReleaseDTO release = getEffectiveRelease(appData);
        if (release == null) {
            log.warn("{} 事件缺少有效的发布版本信息，applicationId: {}", operation, applicationId);
            return;
        }

        // 获取访问路径
        String accessPath = release.getAccessPath();
        if (StringUtils.isBlank(accessPath)) {
            log.error("{} 事件缺少访问路径，applicationId: {}", operation, applicationId);
            return;
        }

        // 判断是否是离线转在线的小程序
        // 离线转在线需要 /#/ 格式的 hash 路径，在线小程序则不需要
        boolean isOfflineToOnline = isOfflineToOnlineApp(release);
        
        // 标准化 accessPath：去除末尾的斜杠
        accessPath = StringUtils.stripEnd(accessPath, "/");

        // 更新单据下推配置的URL
        updateBillPushConfigUrl(applicationId, accessPath, isOfflineToOnline);

        // 记录处理完成日志（BIND_APP 额外记录版本信息）
        if (OPERATION_BIND_APP.equals(operation)) {
            log.info("{} 事件处理完成，applicationId: {}, accessPath: {}, version: {}, versionCode: {}", 
                    operation, applicationId, accessPath, release.getVersion(), release.getVersionCode());
        } else {
            log.info("{} 事件处理完成，applicationId: {}, accessPath: {}", 
                    operation, applicationId, accessPath);
        }
    }

    /**
     * 获取有效的发布版本信息
     * 优先使用 currentBindRelease，如果不存在则使用 targetRelease
     *
     * @param appData 小程序数据
     * @return 发布版本信息，如果都不存在则返回 null
     */
    private LocalAppReleaseDTO getEffectiveRelease(LocalAppDataDTO appData) {
        if (appData.getCurrentBindRelease() != null) {
            return appData.getCurrentBindRelease();
        }
        return appData.getTargetRelease();
    }

    /**
     * 判断是否是离线转在线的小程序
     * 根据 release 的 type 字段判断，type = 1 表示离线转在线
     * 如果 type 为 null，则回退到通过 accessPath 判断（/miniapp 开头表示离线转在线）
     *
     * @param release 发布版本信息
     * @return true 如果是离线转在线的小程序，false 否则
     */
    private boolean isOfflineToOnlineApp(LocalAppReleaseDTO release) {
        if (release == null) {
            return false;
        }
        // 优先使用 type 字段判断
        if (release.getType() != null) {
            return APP_TYPE_OFFLINE_TO_ONLINE == release.getType();
        }
        // type 为 null 时，回退到通过 accessPath 判断
        String accessPath = release.getAccessPath();
        return StringUtils.isNotBlank(accessPath) && accessPath.startsWith("/miniapp");
    }

    /**
     * 更新单据下推配置的URL
     * 根据 applicationId 查找对应的单据下推配置，并更新其URL部分
     *
     * @param applicationId    应用程序ID
     * @param accessPath       访问路径，例如 /miniapp/e85f9df787154181b667a7ce4a4ab73a
     * @param isOfflineToOnline 是否是离线转在线的小程序，true 则需要 /#/ 路径，false 则不需要
     */
    private void updateBillPushConfigUrl(String applicationId, String accessPath, boolean isOfflineToOnline) {
        // 1. 从缓存中获取所有关联的 configFullPathCode 列表
        List<String> configFullPathCodes = applicationIdToConfigPathsMap.get(applicationId);
        if (configFullPathCodes == null || configFullPathCodes.isEmpty()) {
            log.warn("未找到与 applicationId: {} 匹配的单据下推配置", applicationId);
            return;
        }

        // 2. 收集需要更新的 URL 配置
        List<OrderPushDownConfigValueDictEntity> toUpdateList = new ArrayList<>();
        for (String configFullPathCode : configFullPathCodes) {
            OrderPushDownConfigValueDictEntity urlEntity = prepareUrlUpdate(configFullPathCode, accessPath, isOfflineToOnline);
            if (urlEntity != null) {
                toUpdateList.add(urlEntity);
            }
        }

        // 3. 批量更新 Dict 表
        if (!toUpdateList.isEmpty()) {
            batchUpdateUrlConfigs(toUpdateList);
        } else {
            log.info("ConfigValue Dict 表中 applicationId: {} 没有需要更新的 URL 配置", applicationId);
        }

        // 4. 更新 Value 表（实时查询，因为该表可在运行时修改）
        updateConfigValueUrl(applicationId, accessPath, isOfflineToOnline);
    }

    /**
     * 准备 URL 更新数据
     * 检查是否需要更新，如果需要则返回更新后的实体，否则返回 null
     *
     * @param configFullPathCode  配置全路径编码
     * @param accessPath          新的访问路径
     * @param isOfflineToOnline   是否是离线转在线的小程序
     * @return 需要更新的实体（已设置新值），如果不需要更新则返回 null
     */
    private OrderPushDownConfigValueDictEntity prepareUrlUpdate(String configFullPathCode, String accessPath, boolean isOfflineToOnline) {
        // 从缓存中查找 valueCode = 'url' 的配置
        OrderPushDownConfigValueDictEntity urlConfig = cachedConfigList.stream()
                .filter(entity -> configFullPathCode.equals(entity.getConfigFullPathCode()))
                .filter(entity -> "url".equals(entity.getValueCode()))
                .findFirst()
                .orElse(null);

        if (urlConfig == null) {
            log.warn("未找到 configFullPathCode: {} 对应的 URL 配置", configFullPathCode);
            return null;
        }

        // 计算新的 URL 值
        String newValue = computeNewUrlValue(urlConfig.getValue(), accessPath, isOfflineToOnline, 
                "Dict " + configFullPathCode);
        if (newValue == null) {
            return null;
        }

        // 创建更新实体
        OrderPushDownConfigValueDictEntity updateEntity = new OrderPushDownConfigValueDictEntity();
        updateEntity.setId(urlConfig.getId());
        updateEntity.setValue(newValue);
        
        return updateEntity;
    }

    /**
     * 计算新的 URL 值
     * 公共方法，用于 Dict 表和 Value 表的 URL 更新
     *
     * @param currentUrl        当前 URL 值（可能带引号）
     * @param accessPath        新的访问路径
     * @param isOfflineToOnline 是否是离线转在线的小程序
     * @param logPrefix         日志前缀，用于区分调用来源
     * @return 新的 URL 值（保留原有引号格式），如果不需要更新则返回 null
     */
    private String computeNewUrlValue(String currentUrl, String accessPath, boolean isOfflineToOnline, String logPrefix) {
        if (StringUtils.isBlank(currentUrl)) {
            log.warn("{} 的 URL 值为空，跳过更新", logPrefix);
            return null;
        }

        // 去除引号
        String cleanUrl = removeQuotes(currentUrl);

        // 替换 URL 中的路径部分（会根据 isOfflineToOnline 决定是否添加或移除 /#/）
        String newUrl = replaceUrlPath(cleanUrl, accessPath, isOfflineToOnline);

        if (newUrl.equals(cleanUrl)) {
            log.debug("{} 的 URL 替换后无变化，跳过更新", logPrefix);
            return null;
        }

        // 保留原有的引号格式
        String newValue = currentUrl.startsWith("\"") ? "\"" + newUrl + "\"" : newUrl;
        
        log.info("准备更新 {}, 旧URL: {}, 新URL: {}", logPrefix, currentUrl, newValue);
        
        return newValue;
    }

    /**
     * 批量更新 URL 配置
     *
     * @param toUpdateList 需要更新的实体列表
     */
    private void batchUpdateUrlConfigs(List<OrderPushDownConfigValueDictEntity> toUpdateList) {
        try {
            // 使用 MyBatis-Plus 的批量更新
            boolean success = orderPushDownConfigValueDictService.updateBatchById(toUpdateList);
            
            if (success) {
                log.info("ConfigValue Dict 表批量更新成功，共更新 {} 条 URL 配置", toUpdateList.size());
                // 打印更新详情
                toUpdateList.forEach(entity -> 
                    log.info("已更新 ID: {}, 新值: {}", entity.getId(), entity.getValue())
                );
                // 刷新缓存：从数据库全量重新加载
                refreshCache();
            } else {
                log.error("ConfigValue Dict 表批量更新失败");
            }
        } catch (Exception e) {
            log.error("ConfigValue Dict 表批量更新异常", e);
        }
    }

    /**
     * 刷新缓存
     * 从数据库全量重新加载配置数据，确保缓存与数据库一致
     */
    private void refreshCache() {
        log.info("开始刷新 KafkaLocalAppHandler 缓存...");
        cachedConfigList = orderPushDownConfigValueDictService.list();
        log.info("缓存刷新完成，共 {} 条记录", cachedConfigList.size());
    }

    /**
     * 替换 URL 中的路径部分
     * 将 /genieos/xxx/... 或 /miniapp/xxx/... 格式的 URL 中，
     * 第一个路径段和第二个路径段（如 /genieos/oldAppId/）替换为新的 accessPath
     * 
     * 同时处理 hash 路径 (/#/)：
     * - 如果是离线转在线 (isOfflineToOnline=true)：确保 URL 包含且仅包含一个 /#/
     * - 如果是在线小程序 (isOfflineToOnline=false)：确保 URL 不包含 /#/
     *
     * @param url               原 URL
     * @param accessPath        新的访问路径，例如 /miniapp/e85f9df787154181b667a7ce4a4ab73a
     * @param isOfflineToOnline 是否是离线转在线的小程序
     * @return 替换后的 URL
     */
    private String replaceUrlPath(String url, String accessPath, boolean isOfflineToOnline) {
        if (StringUtils.isBlank(url)) {
            return url;
        }

        // 使用正则匹配 /xxx/yyy/ 格式的前缀路径
        Matcher matcher = URL_PATH_PATTERN.matcher(url);
        if (matcher.find()) {
            // 获取匹配到的路径前缀
            String oldPathPrefix = matcher.group(1);
            // 获取路径后面的部分
            String suffix = url.substring(oldPathPrefix.length());
            
            // 先清理掉 suffix 开头所有的 #/（可能有多个累积的情况）
            while (suffix.startsWith("#/")) {
                suffix = suffix.substring(2);
            }
            
            // 根据 isOfflineToOnline 决定是否添加 #/
            if (isOfflineToOnline) {
                // 离线转在线：需要且仅需要一个 #/
                suffix = "#/" + suffix;
            }
            // 在线小程序：不需要 #/，已经在上面的 while 循环中移除了
            
            // 拼接新的 URL：accessPath + / + suffix
            return accessPath + "/" + suffix;
        }

        // 如果没有匹配到，直接返回原 URL
        log.warn("URL 格式不符合预期，无法替换路径：{}", url);
        return url;
    }

    /**
     * 去除字符串两端的引号
     *
     * @param value 原字符串
     * @return 去除引号后的字符串
     */
    private String removeQuotes(String value) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        // 去除首尾的双引号
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() > 1) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    // ==================== OrderPushDownConfigValue 表更新逻辑（实时查询） ====================

    /**
     * 更新 OrderPushDownConfigValue 表中的 URL 配置
     * 该表可在运行时修改，因此需要实时查询数据库
     *
     * @param applicationId    应用程序ID
     * @param accessPath       新的访问路径
     * @param isOfflineToOnline 是否是离线转在线的小程序
     */
    private void updateConfigValueUrl(String applicationId, String accessPath, boolean isOfflineToOnline) {
        // 1. 实时查询 valueCode = 'applicationId' 且值匹配的记录
        List<OrderPushDownConfigValueEntity> appIdConfigs = orderPushDownConfigValueService.lambdaQuery()
                .eq(OrderPushDownConfigValueEntity::getValueCode, "applicationId")
                .isNotNull(OrderPushDownConfigValueEntity::getValue)
                .list();

        // 2. 过滤出匹配当前 applicationId 的 configFullPathCode 列表
        List<String> matchedConfigPaths = new ArrayList<>();
        for (OrderPushDownConfigValueEntity config : appIdConfigs) {
            String cleanAppId = removeQuotes(config.getValue());
            if (applicationId.equals(cleanAppId)) {
                matchedConfigPaths.add(config.getConfigFullPathCode());
            }
        }

        if (matchedConfigPaths.isEmpty()) {
            log.info("ConfigValue 表中未找到与 applicationId: {} 匹配的配置", applicationId);
            return;
        }

        // 3. 查询这些 configFullPathCode 对应的 url 配置
        List<OrderPushDownConfigValueEntity> urlConfigs = orderPushDownConfigValueService.lambdaQuery()
                .in(OrderPushDownConfigValueEntity::getConfigFullPathCode, matchedConfigPaths)
                .eq(OrderPushDownConfigValueEntity::getValueCode, "url")
                .list();

        if (urlConfigs.isEmpty()) {
            log.warn("ConfigValue 表中未找到对应的 URL 配置");
            return;
        }

        // 4. 准备需要更新的数据
        List<OrderPushDownConfigValueEntity> toUpdateList = new ArrayList<>();
        for (OrderPushDownConfigValueEntity urlConfig : urlConfigs) {
            OrderPushDownConfigValueEntity updateEntity = prepareConfigValueUrlUpdate(urlConfig, accessPath, isOfflineToOnline);
            if (updateEntity != null) {
                toUpdateList.add(updateEntity);
            }
        }

        // 5. 批量更新
        if (!toUpdateList.isEmpty()) {
            batchUpdateConfigValueUrls(toUpdateList);
        } else {
            log.info("ConfigValue 表中 applicationId: {} 没有需要更新的 URL 配置", applicationId);
        }
    }

    /**
     * 准备 ConfigValue 表 URL 更新数据
     *
     * @param urlConfig         URL 配置实体
     * @param accessPath        新的访问路径
     * @param isOfflineToOnline 是否是离线转在线的小程序
     * @return 需要更新的实体，如果不需要更新则返回 null
     */
    private OrderPushDownConfigValueEntity prepareConfigValueUrlUpdate(OrderPushDownConfigValueEntity urlConfig, 
                                                                        String accessPath, boolean isOfflineToOnline) {
        // 计算新的 URL 值
        String newValue = computeNewUrlValue(urlConfig.getValue(), accessPath, isOfflineToOnline, 
                "ConfigValue " + urlConfig.getConfigFullPathCode());
        if (newValue == null) {
            return null;
        }

        // 创建更新实体
        OrderPushDownConfigValueEntity updateEntity = new OrderPushDownConfigValueEntity();
        updateEntity.setId(urlConfig.getId());
        updateEntity.setValue(newValue);

        return updateEntity;
    }

    /**
     * 批量更新 ConfigValue 表 URL 配置
     *
     * @param toUpdateList 需要更新的实体列表
     */
    private void batchUpdateConfigValueUrls(List<OrderPushDownConfigValueEntity> toUpdateList) {
        log.info("开始批量更新 ConfigValue 表 {} 条 URL 配置", toUpdateList.size());

        try {
            boolean success = orderPushDownConfigValueService.updateBatchById(toUpdateList);

            if (success) {
                log.info("ConfigValue 表批量更新成功，共更新 {} 条 URL 配置", toUpdateList.size());
                toUpdateList.forEach(entity -> 
                    log.info("ConfigValue 已更新 ID: {}, 新值: {}", entity.getId(), entity.getValue())
                );
            } else {
                log.error("ConfigValue 表批量更新 URL 配置失败");
            }
        } catch (Exception e) {
            log.error("ConfigValue 表批量更新 URL 配置异常", e);
        }
    }
}
