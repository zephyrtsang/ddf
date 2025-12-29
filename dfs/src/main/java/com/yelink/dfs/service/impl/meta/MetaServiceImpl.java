package com.yelink.dfs.service.impl.meta;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Maps;
import com.yelink.dfs.entity.meta.MetaDefEntity;
import com.yelink.dfs.entity.meta.MetaTableDefEntity;
import com.yelink.dfs.entity.meta.MetaTableEntity;
import com.yelink.dfs.entity.meta.dto.AutoCheckedBoxDTO;
import com.yelink.dfs.entity.meta.vo.MateDoubleTable;
import com.yelink.dfs.entity.meta.vo.MetaPrepareData;
import com.yelink.dfs.entity.meta.vo.TruncateTaskProgressVO;
import com.yelink.dfs.service.meta.MetaDefService;
import com.yelink.dfs.service.meta.MetaService;
import com.yelink.dfs.service.meta.MetaTableDefService;
import com.yelink.dfs.service.meta.MetaTableService;
import com.yelink.dfscommon.common.service.MetaModule;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.TruncateTaskDTO;
import com.yelink.dfscommon.entity.TruncateTaskProgress;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Slf4j
@Service
public class MetaServiceImpl implements MetaService {
    /**
     * 初始化的时候将手动赋值
     */
    private Map<String, MetaModule> metaModuleMap;
    @Resource
    private Map<String, MetaModule> originMetaModuleMap;

    @Resource
    private MetaTableService metaTableService;
    @Resource
    private MetaDefService metaDefService;
    @Resource
    private MetaTableDefService metaTableDefService;

    private final ExecutorService threadPool = Executors.newFixedThreadPool(5);

    private static final List<String> IGNORE_LIST = Arrays.asList("config", "flyway_schema_history");

    /**
     * 该方案策略模式生成的originMetaModuleMap的key
     * 如果是@FeignClient生成的，则带有类的全路径名，因此需要一个转换
     * eg: com.yelink.dfs.AmsMetaInterface, 需要提取的目标值为：ams
     */
    @PostConstruct
    public void init(){
        metaModuleMap = originMetaModuleMap.keySet().stream().collect(Collectors.toMap(
                className -> {
                    String[] split = className.split("\\.");
                    if (split.length == 0) {
                        return "";
                    }
                    String lastWord = split[split.length - 1];
                    if(StringUtils.isEmpty(lastWord)) {
                        return "";
                    }
                    return lastWord.replace("MetaInterface", "").toLowerCase();
                },
                className -> originMetaModuleMap.get(className)
        ));

    }

    @Override
    public Map<String, List<MetaDefEntity>> groupList() {
        return metaDefService.list().stream().collect(Collectors.groupingBy(MetaDefEntity::getGroupName));
    }

    @Override
    public void flushNoCheckedMetaTable(List<Integer> defIdList) {
        // 0. 判断是否已有任务正在进行
        TruncateTaskProgressVO taskProcess = this.getTaskProcess();
        if(!CollectionUtil.isEmpty(taskProcess.getRunList())) {
            // 尚未完成的
            List<TruncateTaskProgress> runningTaskList = taskProcess.getRunList().stream().filter(e -> !e.getFinished()).collect(Collectors.toList());
            if(!CollectionUtil.isEmpty(runningTaskList)) {
                String moduleNameList = runningTaskList.stream().map(TruncateTaskProgress::getModule).collect(Collectors.joining(", "));
                throw new ResponseException("模块【"+ moduleNameList +"】正在执行清理，当前进度"+ taskProcess.getFinishRate()+"。请稍后！");
            }
        }

        // 1. 校验, 并计算出最终保留项
        Set<Integer> checkedTableIdSet = verifyAndGetCheckedTableId(defIdList);

        // 2. 与各个模块进行通讯操作
        // 各个模块 需要保留的元数据表 map
        List<MetaTableEntity> checkedTableList = metaTableService.list(Wrappers.lambdaQuery(MetaTableEntity.class).in(MetaTableEntity::getId, checkedTableIdSet));
        Map<String, List<MetaTableEntity>> moduleCheckedGroup = checkedTableList.stream().collect(Collectors.groupingBy(MetaTableEntity::getModuleBelong));

        // 由于没有分布式事务。这里先将需要的模块逐个ping通，再将各个模块的需要操作的数据清空
        doLoop((moduleName, metaModule) -> {
            try {
                ResponseData ping = metaModule.ping();
                if(!ResponseData.SUCCESS_CODE.equals(ping.getCode())) {{
                    throw new ResponseException("模块"+ moduleName +"通讯失败, 操作中止");
                }}
            }catch (Exception e) {
                log.error(e.getMessage());
                throw new ResponseException("模块"+ moduleName +"通讯失败, 操作中止");
            }
        });

        // 各个模块 需要截断的表 map
        Map<String, List<String>> moduleTruncateTableMap = Maps.newHashMap();
        doLoop((moduleName, metaModule) -> {
            // 当前模块 所有的表
            List<String> allTable = JacksonUtil.getResponseArray(metaModule.getModuleTableList(), String.class);
            // 当前模块 元数据表（需保留）
            List<String> checkedMetaTable = Optional.ofNullable(moduleCheckedGroup.get(moduleName)).orElse(Collections.emptyList())
                    .stream().map(MetaTableEntity::getName).collect(Collectors.toList());
            // 单差集(所有 - 需保留)
            List<String> subtract = CollectionUtil.subtract(allTable, checkedMetaTable).stream()
                    // 将 1.为空 2.带有需要特殊的 过滤掉
                    .filter(tableName -> !StringUtils.isEmpty(tableName) && IGNORE_LIST.stream().noneMatch(e -> tableName.toLowerCase().contains(e)))
                    .collect(Collectors.toList());
            moduleTruncateTableMap.put(moduleName, subtract);
        });

        // 各个模块 操作截断表
        doLoop((moduleName, metaModule) -> {
            List<String> tableList = moduleTruncateTableMap.get(moduleName);
            log.warn("模块{}, 共需要截断的表有{}张, 表名分别：{}", moduleName, tableList.size(), tableList);
            threadPool.submit(() -> {
                metaModule.truncateTable(TruncateTaskDTO.builder().module(moduleName).tableList(tableList).build());
            });
        });


    }

    /**
     * 校验勾选的数据是否可清除
     * @param defIdList 功能点id集合
     * @return 需要保留的元数据表id集合
     *
     *
        单个关系类型：
        condition1:
            清除：主表-dict
            保留：主表-user  附属表-dict
            结果：不可操作

        condition2:
            清除：主表-dict
            保留：主表-dict  附属表-dict_xx
            结果：不可操作

        condition3:
            清除：主表-user  附属表-dict
            保留：主表-dict  附属表-type
            结果：可操作。 保留 dict, type

        condition4：
            清除：主表-user  附属表-user_role
            保留：主表-role  附属表-user_role, role_permission
            结果：可操作。 保留 role, role_permission

        结论：
            判断时: 清除用主表，保留用所有表。是否有交集；
            保留时：求'保留'附属表 与 '清除'附属表 的单差集 + '保留'主表
             *单差集：subtract([1,2,3,4],[2,3,4,5]) -》 [1]
     */
    private Set<Integer> verifyAndGetCheckedTableId(List<Integer> defIdList) {
        MetaPrepareData metaPrepareData = verifyAndPrepareData(defIdList);
        Map<Integer, MetaDefEntity> defId2DefMap = metaPrepareData.getDefId2DefMap();
        // 关联表，数据量不多，这里直接全量查出来
        List<MetaTableDefEntity> tableDefList = metaTableDefService.list();
        // 清理项， 合并各个模块
        Set<MetaTableDefEntity> cleanTableDefSet = tableDefList.stream().filter(e -> metaPrepareData.getCleanDefIdSet().contains(e.getDefId())).collect(Collectors.toSet());
        MateDoubleTable cleanDoubleTable = combineDoubleTable(cleanTableDefSet);
        // 保留项， 合并各个模块
        Set<MetaTableDefEntity> checkedTableDefSet = tableDefList.stream().filter(e -> metaPrepareData.getCheckedDefIdSet().contains(e.getDefId())).collect(Collectors.toSet());
        MateDoubleTable checkedDoubleTable = combineDoubleTable(checkedTableDefSet);

        // 判断输入值的正确性, 清除用主表，保留用所有表, 交集不为空则有问题
        Set<Integer> flagTableIdSet = CollectionUtil.intersectionDistinct(cleanDoubleTable.getMainSet(), checkedDoubleTable.getAllSet());
        if(flagTableIdSet.size() > 0) {
            Integer errTableId = flagTableIdSet.stream().findAny().get();
            MetaTableEntity errTable = metaTableService.getById(errTableId);
            if(errTable == null) {
                throw new ResponseException("错误，未找到元数据表id:" + errTableId);
            }
            // 找出里面任意一张冲突的表 -> 找到任意冲突的模块。 这里是从上面集合过滤的，一定会找到
            Integer errCleanDefId = cleanTableDefSet.stream().filter(e -> !e.getAttached() && errTableId.equals(e.getTableId())).map(MetaTableDefEntity::getDefId).findAny().get();
            Integer errCheckedDefId = checkedTableDefSet.stream().filter(e -> errTableId.equals(e.getTableId())).map(MetaTableDefEntity::getDefId).findAny().get();
            throw new ResponseException("由于清除功能点【" + defId2DefMap.get(errCleanDefId).getName() + "】 与 " +
                    "保留功能点【" + defId2DefMap.get(errCheckedDefId).getName() + "】存在交集【"+ errTable.getName() +"】，因此不可执行次操作。");
        }
        // 需要保留的表： '保留'附属表 与 '清除'附属表 的单差集 与 '保留'主表 的并集
        Collection<Integer> subtract = CollectionUtil.subtract(checkedDoubleTable.getAttachedSet(), cleanDoubleTable.getAttachedSet());
        return CollectionUtil.unionDistinct(subtract, checkedDoubleTable.getMainSet());

    }

    /**
     * 把所有模块一个大的模块
     * @param targetTableDefSet 清除/保留 的tableDefSet
     * @return 各模块合并后, 关于 主表，附表，所有表的 集合
     */
    private MateDoubleTable combineDoubleTable(Set<MetaTableDefEntity> targetTableDefSet) {
        Set<Integer> targetMainTableIdSet = targetTableDefSet.stream().filter(e -> !e.getAttached()).map(MetaTableDefEntity::getTableId).collect(Collectors.toSet());
        Set<Integer> targetAttachedTableIdSet = targetTableDefSet.stream().filter(MetaTableDefEntity::getAttached).map(MetaTableDefEntity::getTableId).collect(Collectors.toSet());
        // 合并之后 主表/附表 有重合， 则 附表等级提升 -> 从附表集合中剔除
        Set<Integer> duplicateTableIdSet = CollectionUtil.intersectionDistinct(targetMainTableIdSet, targetAttachedTableIdSet);
        targetAttachedTableIdSet.removeAll(duplicateTableIdSet);
        return new MateDoubleTable(targetMainTableIdSet, targetAttachedTableIdSet);
    }

    private void doLoop(BiConsumer<String, MetaModule> consumer) {
        for (String moduleName: metaModuleMap.keySet()) {
            MetaModule metaModule = metaModuleMap.get(moduleName);
            // 避免有空的情况
            if(metaModule != null) {
                consumer.accept(moduleName, metaModule);
            }
        }
    }


    private MetaPrepareData verifyAndPrepareData(List<Integer> defIdList) {
        List<MetaDefEntity> defList = metaDefService.list();
        if(CollectionUtil.isEmpty(defList)) {
            throw new ResponseException("元数据配置表异常");
        }
        Map<Integer, MetaDefEntity> defId2DefMap = defList.stream().collect(Collectors.toMap(MetaDefEntity::getId, Function.identity()));
        if(!defId2DefMap.keySet().containsAll(defIdList)) {
            throw new ResponseException("所勾选功能的配置数据不存在");
        }
        // 前端未勾选(即 想要清除的)的功能点
        List<MetaDefEntity> cleanDefList = defList.stream().filter(e -> !defIdList.contains(e.getId())).collect(Collectors.toList());
        // 校验默认是否可清除
        cleanDefList.forEach(e -> {
            if(!e.getCleanable()) {
                throw new ResponseException(e.getName() + " 功能点为不可清除项");
            }
        });
        // 各自对应的defId集合
        Set<Integer> cleanDefIdSet = cleanDefList.stream().map(MetaDefEntity::getId).collect(Collectors.toSet());
        // 勾选项, 要保留的
        Set<Integer> checkedDefIdSet = defList.stream().map(MetaDefEntity::getId).filter(defIdList::contains).collect(Collectors.toSet());
        return new MetaPrepareData(defId2DefMap, cleanDefIdSet, checkedDefIdSet);
    }

    @Override
    public Set<Integer> autoCheckBox(AutoCheckedBoxDTO autoCheckedBoxDTO) {
        // 获取勾选状态、勾选后的数据、及选择的数据
        boolean checkedStatus = autoCheckedBoxDTO.getCheckedStatus();
        List<Integer> calDefIdList = autoCheckedBoxDTO.getCalDefIdList();
        Set<Integer> selectDefIdSet = autoCheckedBoxDTO.getSelectDefIdSet();

        MetaPrepareData metaPrepareData = verifyAndPrepareData(calDefIdList);

        Map<Integer, MetaDefEntity> defId2DefMap = metaPrepareData.getDefId2DefMap();
        if(!defId2DefMap.keySet().containsAll(selectDefIdSet)) {
            throw new ResponseException("所勾选的数据不在配置表中");
        }

        // 关联表
        Map<Integer, List<MetaTableDefEntity>> defId2TableDefListMap = metaTableDefService.list().stream().collect(Collectors.groupingBy(MetaTableDefEntity::getDefId));
        Map<Integer, MateDoubleTable> defId2DoubleTableMap = defId2TableDefListMap.keySet().stream().collect(Collectors.toMap(
                Function.identity(),
                // 转换成 defId - (主表idSet + 附属表idSet) 的map
                defId -> {
                    List<MetaTableDefEntity> innerTableDefList = defId2TableDefListMap.get(defId);
                    Set<Integer> attachedList = innerTableDefList.stream().filter(MetaTableDefEntity::getAttached).map(MetaTableDefEntity::getTableId).collect(Collectors.toSet());
                    Set<Integer> mainList = innerTableDefList.stream().filter(e -> !e.getAttached()).map(MetaTableDefEntity::getTableId).collect(Collectors.toSet());
                    return new MateDoubleTable(mainList, attachedList);
                }
        ));
        // 复制并过滤
        Set<Integer> cleanDefIdSet = metaPrepareData.getCleanDefIdSet().stream().filter(defId2TableDefListMap::containsKey).collect(Collectors.toSet());
        Set<Integer> checkedDefIdSet = metaPrepareData.getCheckedDefIdSet().stream().filter(defId2TableDefListMap::containsKey).collect(Collectors.toSet());
        // 本次递归中，被 选中/取消 的集合
        Set<Integer> curSelectDefIdSet = new HashSet<>(selectDefIdSet);
        // 最终返回的集合
        Set<Integer> collectDefIdSet = new HashSet<>(selectDefIdSet);
        // 递归处理
        collectRelateDefId(checkedStatus, curSelectDefIdSet, cleanDefIdSet, checkedDefIdSet, collectDefIdSet, defId2DoubleTableMap, defId2DefMap);
        return checkedDefIdSet;
    }

    /**
     * 递归，收集所有关联的defId
     * @param checkedStatus 对checkedBox的操作状态， true-变成保留， false-取消保留
     * @param curSelectDefIdSet 当前勾选的功能项。第一个由于是用户操作的，所以只有一个。后一轮的值 = 前一轮统计_需要改变的def
     * @param cleanDefIdSet 当前轮中，剩余需要清理的项
     * @param checkedDefIdSet 当前轮中，剩余需要保留的项
     * @param collectDefIdSet 所有通过自动匹配关联到的项
     * @param defId2DoubleTableMap 所有defId-doubleTable的map
     * @param defId2DefMap 所有defId-def的map
     */
    private void collectRelateDefId(boolean checkedStatus,
                                    Set<Integer> curSelectDefIdSet,
                                    Set<Integer> cleanDefIdSet,
                                    Set<Integer> checkedDefIdSet,
                                    Set<Integer> collectDefIdSet,
                                    Map<Integer, MateDoubleTable> defId2DoubleTableMap,
                                    Map<Integer, MetaDefEntity> defId2DefMap
    ) {
        // 对立面接。与当前curDef对应： 勾选的时候，对立面为清除集合； 取消勾选，对里面保留集合
        Set<Integer> oppositeDefIdSet = checkedStatus? cleanDefIdSet : checkedDefIdSet;
        // 本次遍历由于勾选导致需要改变的集合
        Set<Integer> changeDefIdSet = new HashSet<>();
        for (Integer curSelectDefId: curSelectDefIdSet) {
            for(Integer oppositeDefId: oppositeDefIdSet) {
                // 获取需要用来判定的：清除集合，保留的集合
                Integer checkedDefId = checkedStatus? curSelectDefId : oppositeDefId;
                Integer cleanDefId = checkedStatus? oppositeDefId : curSelectDefId;
                MateDoubleTable checkedDoubleTable = defId2DoubleTableMap.get(checkedDefId);
                MateDoubleTable cleanDoubleTable = defId2DoubleTableMap.get(cleanDefId);
                // 根据状态，拿curDef 与 它的对立面进行对比， 如果存在 集合A(某个功能:清除的主表), 集合B(某个功能:保留的所有) 即 A ∩ B != ∅， 则将这个对立面置于相同的状态，并以此递推。
                Set<Integer> flagTableIdSet = CollectionUtil.intersectionDistinct(cleanDoubleTable.getMainSet(), checkedDoubleTable.getAllSet());
                // 有交集， 改变状态
                if(!flagTableIdSet.isEmpty()) {
                    // 取消勾选的时候，需要看这个def的定义原本能不能清除
                    if(!checkedStatus) {
                        MetaDefEntity metaDefEntity = defId2DefMap.get(oppositeDefId);
                        if(!metaDefEntity.getCleanable()) {
                            throw new ResponseException("有关联的功能点【" + metaDefEntity.getName() + "】不能取消勾选，本次操作无效");
                        }
                    }
                    changeDefIdSet.add(oppositeDefId);
                }
            }
        }
        //需要联动的集合
        if(!changeDefIdSet.isEmpty()) {
            // 改变用来判定
            if(checkedStatus) {
                checkedDefIdSet.addAll(changeDefIdSet);
                cleanDefIdSet.removeAll(changeDefIdSet);
            }else {
                cleanDefIdSet.addAll(changeDefIdSet);
                checkedDefIdSet.removeAll(changeDefIdSet);
            }
            collectDefIdSet.addAll(changeDefIdSet);
            this.collectRelateDefId(checkedStatus, changeDefIdSet, cleanDefIdSet, checkedDefIdSet, collectDefIdSet, defId2DoubleTableMap, defId2DefMap);
        }
    }

    @Override
    public TruncateTaskProgressVO getTaskProcess() {
        List<TruncateTaskProgress> runList= new ArrayList<>();
        List<TruncateTaskProgress> unExecutedList= new ArrayList<>();
        doLoop((moduleName, metaModule) -> {
            try {
                ResponseData r = metaModule.getTruncateTaskProgress(moduleName);
                TruncateTaskProgress progress = JacksonUtil.getResponseObject(r, TruncateTaskProgress.class);
                if(progress != null) {
                    runList.add(progress);
                }else {
                    unExecutedList.add(TruncateTaskProgress.builder().module(moduleName).build());
                }
            }catch (Exception e) {
                log.error(e.getMessage());
                throw new ResponseException("模块"+ moduleName +"通讯失败, 操作中止");
            }
        });
        Integer totalNum = runList.stream().map(TruncateTaskProgress::getTotalNum).reduce(Integer::sum).orElse(0);
        Integer curNum = runList.stream().map(TruncateTaskProgress::getCurNum).reduce(Integer::sum).orElse(0);

        return TruncateTaskProgressVO.builder()
                .runList(runList)
                .unExecutedList(unExecutedList)
                .totalNum(totalNum)
                .curNum(curNum)
                .build();
    }
}
