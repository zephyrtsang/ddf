package com.yelink.dfs.entity.product;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.WorkOrderEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderReportRemarkEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.ProcedureInspectionConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag(bean = "craftProcedureServiceImpl", method = "getCraftRouteProcedureById", param = "id")
@TableName("dfs_craft_procedure")
public class CraftProcedureEntity extends Model<CraftProcedureEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "工艺工序id")
    @TableId(value = "id", type = IdType.AUTO)
    @OpLogField(name = "工艺工序id", isKey = true)
    private Integer id;

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    @TableField(value = "craft_id")
    private Integer craftId;

    /**
     * 工序ID
     */
    @Schema(description = "工序ID")
    @TableField(value = "procedure_id")
    private Integer procedureId;

    /**
     * 颜色状态
     */
    @Schema(description = "颜色状态")
    @TableField(exist = false)
    private Integer colorState;

    /**
     * 工序下是否有投产工单
     */
    @Schema(description = "工序下是否有投产工单")
    @TableField(exist = false)
    private Boolean inProduction;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(value = "procedure_name")
    @OpLogField(name = "工序名称", isKey = true)
    private String procedureName;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    @TableField(value = "alias")
    // @LogTag(name = "工序别名")
    @OpLogField(name = "工序别名")
    private String alias;

    /**
     * 上级工序ID
     */
    @Schema(description = "上级工序ID")
    @TableField(value = "sup_procedure_id")
    private String supProcedureId;

    /**
     * 上级工序名称
     */
    @Schema(description = "上级工序名称")
    @TableField(value = "sup_procedure_name")
    // @LogTag(name = "上级工序")
    @OpLogField(name = "上级工序")
    private String supProcedureName;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    @TableField(value = "is_last_procedure")
    @OpLogField(name = "是否为最后一道工序（0-否 1-是）")
    private String isLastProcedure;

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    @TableField(value = "fac_type")
    // @LogTag(name = "工位类型")
    @OpLogField(name = "工位类型")
    private String facType;

    /**
     * 附件url（无用）
     */
    @Schema(description = "附件url（无用）")
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 附件名称(无用)
     */
    @Schema(description = "附件名称(无用)")
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 附件文件
     */
    @Schema(description = "附件文件")
    @TableField(exist = false)
    @OpLogField(name = "附件文件")
    private List<ProcedureFileEntity> fileList;

    /**
     * 工序用料列表
     */
    @Schema(description = "工序用料列表")
    @TableField(exist = false)
    @OpLogField(name = "工序用料列表")
    private List<ProcedureMaterialUsedEntity> procedureMaterialUsedList;

    /**
     * 工序物料列表
     */
    @Schema(description = "工序物料列表")
    @TableField(exist = false)
    @OpLogField(name = "工序物料列表")
    private List<ProcedureMaterialEntity> procedureMaterialList;

    /**
     * 设备类型列表
     */
    @Schema(description = "设备类型列表")
    @TableField(exist = false)
    @OpLogField(name = "设备类型列表")
    private List<ProcedureDeviceTypeEntity> deviceTypeList;

    /**
     * 工序工时列表(标准调试工时等3个)
     */
    @Schema(description = "工序工时列表(标准调试工时等3个)")
    @TableField(exist = false)
    @OpLogField(name = "工序工时列表(标准调试工时等3个)")
    private List<ProcedureRelationWorkHoursEntity> procedureWorkHoursList;

    /**
     * 是否导入（false-否 true-是）
     *
     * @param
     * @return
     */
    @Schema(description = "是否导入（false-否 true-是）")
    @TableField(value = "is_import")
    private Boolean whetherImport;

    /**
     * 子节点
     *
     * @param
     * @return
     */
    @Schema(description = "子节点")
    @TableField(exist = false)
    private List<CraftProcedureEntity> children;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    @TableField(exist = false)
    // @LogTag(name = "是否为最后一道工序")
    @OpLogField(name = "是否为最后一道工序")
    private String isLastProcedureName;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(exist = false)
    private Integer craftProcedureId;

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称")
    @TableField(exist = false)
    private String craftName;

    /**
     * 物料编码(关联的工艺物料编码)
     */
    @ExcelProperty(value = "物料编码(关联的工艺物料编码)")
    @TableField(exist = false)
    private String materialCode;

    /**
     * 关联的制造单元模型ID
     */
    @Schema(description = "关联的制造单元模型ID")
    @TableField(value = "line_model_id")
    private Integer lineModelId;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    @TableField(value = "line_model_name")
    private String lineModelName;

    /**
     * {@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum}
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否)")
    @TableField(value = "is_sub_contracting_operation")
    @OpLogField(name = "是否为委外工序(默认为否)")
    private Integer isSubContractingOperation;


    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    @TableField(value = "out_sourcing_supplier")
    @OpLogField(name = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     */
    @Schema(description = "委外供应商编码")
    @TableField(value = "out_sourcing_supplier_code")
    @OpLogField(name = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    @TableField(value = "is_inspection_operation")
    @OpLogField(name = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;
    /**
     * 附件列表
     */
    @Schema(description = "附件列表")
    @TableField(exist = false)
    @OpLogField(name = "附件列表")
    private List<AppendixEntity> appendixEntities;

    /**
     * 工序组(使用UUID作为组标识)
     */
    @Schema(description = "工序组(使用UUID作为组标识)")
    @TableField(value = "craft_procedure_group")
    private String craftProcedureGroup;


    /**
     * 工序工单计划工时
     */
    @Schema(description = "工序工单计划工时")
    @TableField(exist = false)
    private Double plannedWorkingHourSum;

    /**
     * 工序工单实际工时
     */
    @Schema(description = "工序工单实际工时")
    @TableField(exist = false)
    private Double actualWorkingHourSum;

    /**
     * 工序工单计划数量
     */
    @Schema(description = "工序工单计划数量")
    @TableField(exist = false)
    private Double planQuantitySum;

    /**
     * 工序工单完成数量
     */
    @Schema(description = "工序工单完成数量")
    @TableField(exist = false)
    private Double finishCountSum;

    /**
     * 工序工单不合格数量
     */
    @Schema(description = "工序工单不合格数量")
    @TableField(exist = false)
    private Double unqualifiedSum;

    /**
     * 不良描述
     *
     * @param
     * @return
     */
    @Schema(description = "不良描述")
    @TableField(exist = false)
    private String defectDesc;

    /**
     * 不良描述
     *
     * @param
     * @return
     */
    @Schema(description = "不良描述")
    @TableField(exist = false)
    private List<String> picUrls;

    /**
     * 工单列表
     */
    @Schema(description = "工单列表")
    @TableField(exist = false)
    private List<WorkOrderEntity> workOrderEntities;

    /**
     * 订单报工 生产说明
     */
    @TableField(exist = false)
    private List<ProductOrderReportRemarkEntity> productOrderReportRemarkEntities;


    /**
     * 工序检验配置列表
     */
    @Schema(description = "工序检验配置列表")
    @TableField(exist = false)
    @OpLogField(name = "工序检验配置列表")
    private List<ProcedureInspectionConfigEntity> procedureInspectionConfigEntityList;

    /**
     * 下级工序ID
     */
    @Schema(description = "下级工序ID")
    @TableField(value = "next_procedure_id")
    @OpLogField(name = "下级工序ID")
    private String nextProcedureId;

    /**
     * 下级工序名称
     */
    @Schema(description = "下级工序名称")
    @TableField(value = "next_procedure_name")
    // @LogTag(name = "下级工序")
    @OpLogField(name = "下级工序")
    private String nextProcedureName;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)")
    @TableField(value = "is_maintenance_procedure")
    @OpLogField(name = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    @TableField(value = "is_quality_process")
    @OpLogField(name = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    @TableField(value = "type")
    @OpLogField(name = "基本生产单元类型")
    private String type;

    /**
     * 生成工单时关联工序
     */
    @TableField(exist = false)
    private String craftProcedureIds;

    /**
     * 特征参数skuId
     */
    @TableField(exist = false)
    private Integer skuId;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    @TableField(value = "work_center_ids")
    private String workCenterIds;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    @TableField(value = "work_center_names")
    @OpLogField(name = "工作中心名称")
    private String workCenterNames;

    /**
     * 工序装配数据列表
     */
    @Schema(description = "工序装配数据列表")
    @TableField(exist = false)
    @OpLogField(name = "工序装配数据列表")
    private List<ProcedureProcessAssemblyEntity> procedureProcessAssemblyEntities;

    /**
     * 工序人力数据列表
     */
    @Schema(description = "工序人力数据列表")
    @TableField(exist = false)
    @OpLogField(name = "工序人力数据列表")
    private List<ProcedurePostEntity> procedurePostEntities;

    /**
     * 工序质检数据列表
     */
    @Schema(description = "工序质检数据列表")
    @TableField(exist = false)
    @OpLogField(name = "工序质检数据列表")
    private List<ProcedureDefectSchemeEntity> procedureDefectSchemeEntities;

    /**
     * 工序维修数据列表
     */
    @Schema(description = "工序维修数据列表")
    @TableField(exist = false)
    @OpLogField(name = "工序维修数据列表")
    private List<ProcedureMaintainSchemeEntity> ProcedureMaintainSchemeEntity;

    /**
     * 工序控制配置表
     */
    @Schema(description = "工序控制配置表")
    @TableField(exist = false)
    @OpLogField(name = "工序控制配置表")
    private ProcedureControllerConfigEntity procedureControllerConfigEntity;

    /**
     * 工序设备指标参考值表
     */
    @Schema(description = "工序设备指标参考值表")
    @TableField(exist = false)
    @OpLogField(name = "工序设备指标参考值表")
    private List<ProcedureDeviceTargetReferenceEntity> procedureDeviceTargetReferenceEntities;

    /**
     * 工序工艺参数配置表
     */
    @Schema(description = "工序工艺参数配置表")
    @TableField(exist = false)
    @OpLogField(name = "工序工艺参数配置表")
    private List<ProcessParameterConfigEntity> procedureParameterConfigEntities;

    /**
     * 工序检验方案配置表
     */
    @Schema(description = "工序检验方案配置表")
    @TableField(exist = false)
    @OpLogField(name = "工序检验方案配置表")
    private List<CraftProcedureInspectControllerEntity> procedureInspectControllerEntities;

    /**
     * 工艺工序扩展字段
     */
    @Schema(description = "工艺工序扩展字段")
    @TableField(value = "extend")
    @OpLogField(name = "工艺工序扩展字段")
    private String extend;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 工序编码
     */
    @Schema(description = "工序编码")
    @TableField(exist = false)
    private String procedureCode;

    /**
     * 关键工序
     */
    @Schema(description = "关键工序")
    @TableField(exist = false)
    private Boolean jumpStationCheck;

    /**
     * 换算系数
     */
    @TableField(exist = false)
    private Double conversionFactor;

    @Schema(description = "是否内部操作")
    @TableField(exist = false)
    private Boolean innerOperate;

    @Schema(description = "下游自动连接上游")
    @TableField(exist = false)
    private Boolean autoFixNode;
    public Boolean getInnerOperate() {
        return Optional.ofNullable(innerOperate).orElse(true);
    }
    public Boolean getAutoFixNode() {
        return Optional.ofNullable(autoFixNode).orElse(false);
    }


    @Schema(description = "辨别标识")
    @TableField(value = "identify_code")
    private String identifyCode;


    @Schema(description = "上级辨别标识")
    @TableField(exist = false)
    private List<String> supIdentifyCodes;

    /**
     * 报工系数
     */
    @TableField(exist = false)
    private Double coefficient;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

    /**
     * 工序集合拓扑排序
     * 串行顺序保证，并行元素顺序随意
     * @param procedures 工序列表
     */
    public static List<CraftProcedureEntity> sortProcedures(List<CraftProcedureEntity> procedures) {
        if (procedures == null || procedures.isEmpty()) {
            return procedures;
        }

        // 1. 创建数据结构
        Map<String, CraftProcedureEntity> idToEntity = new HashMap<>();
        //    邻接表：key -> 后继节点ID列表
        Map<String, List<String>> graph = new HashMap<>();
        //    节点ID -> 入度
        Map<String, Integer> inDegree = new HashMap<>();

        // 2. 初始化数据结构
        for (CraftProcedureEntity entity : procedures) {
            String id = String.valueOf(entity.getId());
            idToEntity.put(id, entity);
            graph.putIfAbsent(id, new ArrayList<>());
            // 初始化入度为0
            inDegree.putIfAbsent(id, 0);
        }

        // 3. 构建图
        for (CraftProcedureEntity entity : procedures) {
            String currentId = String.valueOf(entity.getId());
            String supIds = entity.getSupProcedureId();

            if (supIds != null && !supIds.trim().isEmpty()) {
                String[] parentIds = supIds.split(",");
                for (String parentId : parentIds) {
                    parentId = parentId.trim();
                    if (idToEntity.containsKey(parentId)) {
                        // 添加边：parentId -> currentId
                        graph.computeIfAbsent(parentId, k -> new ArrayList<>()).add(currentId);
                        // 增加当前节点的入度
                        inDegree.put(currentId, inDegree.get(currentId) + 1);
                    }
                }
            }
        }

        // 4. 拓扑排序
        Queue<String> queue = new LinkedList<>();
        //    将所有入度为0的节点加入队列
        for (String id : inDegree.keySet()) {
            if (inDegree.get(id) == 0) {
                queue.offer(id);
            }
        }

        List<CraftProcedureEntity> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String id = queue.poll();
            result.add(idToEntity.get(id));
            // 处理所有后继节点
            for (String nextId : graph.getOrDefault(id, Collections.emptyList())) {
                int newDegree = inDegree.get(nextId) - 1;
                inDegree.put(nextId, newDegree);
                if (newDegree == 0) {
                    queue.offer(nextId);
                }
            }
        }
        // 5. 检查环
        if (result.size() != procedures.size()) {
            throw new ResponseException("工序依赖中存在环，无法排序");
        }
        return result;
    }

    /**
     * 工序集合拓扑排序Plus
     * 同一支线相邻，串行顺序保证，并行元素顺序随意
     * @param procedures 工序列表
     */
    public static List<CraftProcedureEntity> sortNearProcedures(List<CraftProcedureEntity> procedures) {
        if (procedures == null || procedures.isEmpty()) {
            return procedures;
        }

        // 1. 构建数据结构
        Map<String, CraftProcedureEntity> idToEntity = new HashMap<>();
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // 初始化数据结构
        for (CraftProcedureEntity entity : procedures) {
            String id = String.valueOf(entity.getId());
            idToEntity.put(id, entity);
            graph.put(id, new ArrayList<>());
            inDegree.put(id, 0);
        }

        // 2. 构建图关系
        for (CraftProcedureEntity entity : procedures) {
            String currentId = String.valueOf(entity.getId());
            String supIds = entity.getSupProcedureId();

            if (supIds != null && !supIds.trim().isEmpty()) {
                String[] parentIds = supIds.split(",");
                for (String parentId : parentIds) {
                    parentId = parentId.trim();
                    if (idToEntity.containsKey(parentId)) {
                        graph.get(parentId).add(currentId);
                        inDegree.put(currentId, inDegree.get(currentId) + 1);
                    }
                }
            }
        }

        // 3. 支线管理数据结构
        // 节点ID -> 支线ID
        Map<String, String> branchMap = new HashMap<>();
        // 支线ID -> 节点栈（使用栈实现深度优先）
        Map<String, Deque<String>> branchQueues = new HashMap<>();
        // 待处理的支线ID
        Deque<String> branchKeys = new ArrayDeque<>();

        // 4. 初始化根节点
        for (String id : inDegree.keySet()) {
            if (inDegree.get(id) == 0) {
                branchMap.put(id, id);
                Deque<String> stack = new ArrayDeque<>();
                stack.push(id);
                branchQueues.put(id, stack);
                branchKeys.add(id);
            }
        }

        List<String> sortedIds = new ArrayList<>();

        while (!branchKeys.isEmpty()) {
            String currentBranch = branchKeys.pollFirst();
            Deque<String> currentStack = branchQueues.get(currentBranch);

            // 处理当前支线的所有节点（深度优先）
            while (!currentStack.isEmpty()) {
                String node = currentStack.pop();
                sortedIds.add(node);

                // 获取后继节点并按ID排序（确保顺序稳定）
                List<String> successors = new ArrayList<>(graph.getOrDefault(node, Collections.emptyList()));
                Collections.sort(successors);

                // 处理后继节点
                for (String next : successors) {
                    int newDegree = inDegree.get(next) - 1;
                    inDegree.put(next, newDegree);

                    if (newDegree == 0) {
                        // 为新节点创建新支线（使用节点ID作为支线ID）
                        branchMap.put(next, next);

                        // 创建新支线的栈
                        Deque<String> nextStack = new ArrayDeque<>();
                        nextStack.push(next);
                        branchQueues.put(next, nextStack);

                        // 将新支线添加到队列头部（立即处理）
                        branchKeys.addFirst(next);
                    }
                }

                // 将当前节点的直接后继节点添加到当前支线栈中（深度优先）
                List<String> directSuccessors = new ArrayList<>(graph.getOrDefault(node, Collections.emptyList()));
                Collections.sort(directSuccessors);
                for (String next : directSuccessors) {
                    if (inDegree.get(next) > 0) {
                        // 只处理入度尚未归零的节点
                        continue;
                    }
                    // 如果后继节点尚未分配支线，则加入当前支线
                    if (!branchMap.containsKey(next)) {
                        branchMap.put(next, currentBranch);
                        currentStack.push(next);
                    }
                }
            }

            // 当前支线处理完成后，从branchQueues中移除
            branchQueues.remove(currentBranch);
        }

        // 5. 检查未处理节点
        if (sortedIds.size() != procedures.size()) {
            Set<String> unprocessed = new HashSet<>(idToEntity.keySet());
            sortedIds.forEach(unprocessed::remove);
            throw new ResponseException("存在环或未连接的节点。未处理节点: " + unprocessed);
        }

        return sortedIds.stream()
                .map(idToEntity::get)
                .collect(Collectors.toList());
    }


    // 将前序节点字符串转换为Set
    public Set<String> buildSupProcedureNameSet() {
        if (supProcedureName == null || supProcedureName.trim().isEmpty()) {  // 使用新字段名
            return new HashSet<>();
        }
        return Arrays.stream(supProcedureName.split(","))  // 使用新字段名
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * 判断两个工艺路线图是否一致
     * @param list1 第一个路线图列表
     * @param list2 第二个路线图列表
     * @return true如果路线图一致，false否则
     */
    public static boolean isRouteMapConsistent(List<CraftProcedureEntity> list1,
                                               List<CraftProcedureEntity> list2) {
        // 如果两个列表都为null或空，认为一致
        if ((list1 == null || list1.isEmpty()) && (list2 == null || list2.isEmpty())) {
            return true;
        }

        // 如果只有一个为null或空，认为不一致
        if (list1 == null || list2 == null || list1.isEmpty() || list2.isEmpty()) {
            return false;
        }

        // 按工序名称分组
        Map<String, List<CraftProcedureEntity>> group1 = list1.stream()
                .collect(Collectors.groupingBy(CraftProcedureEntity::getProcedureName));

        Map<String, List<CraftProcedureEntity>> group2 = list2.stream()
                .collect(Collectors.groupingBy(CraftProcedureEntity::getProcedureName));

        // 检查所有工序名称是否一致
        if (!group1.keySet().equals(group2.keySet())) {
            return false;
        }

        // 对每个工序名称，检查其所有实例的前序节点是否匹配
        for (String procedureName : group1.keySet()) {
            List<CraftProcedureEntity> entities1 = group1.get(procedureName);
            List<CraftProcedureEntity> entities2 = group2.get(procedureName);

            // 如果同名元素数量不同，直接返回false
            if (entities1.size() != entities2.size()) {
                return false;
            }

            // 对同名元素进行最佳匹配比较
            if (!compareSimilarEntities(entities1, entities2)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 比较两个同名工序实体列表，寻找最佳匹配
     */
    private static boolean compareSimilarEntities(List<CraftProcedureEntity> entities1,
                                                  List<CraftProcedureEntity> entities2) {
        // 如果只有一个元素，直接比较
        if (entities1.size() == 1) {
            return entities1.get(0).buildSupProcedureNameSet()
                    .equals(entities2.get(0).buildSupProcedureNameSet());
        }

        // 创建副本用于匹配
        List<CraftProcedureEntity> list1 = new ArrayList<>(entities1);
        List<CraftProcedureEntity> list2 = new ArrayList<>(entities2);

        // 尝试为list1中的每个元素在list2中寻找最佳匹配
        for (int i = 0; i < list1.size(); i++) {
            CraftProcedureEntity entity1 = list1.get(i);
            int bestMatchIndex = findBestMatchIndex(entity1, list2);

            if (bestMatchIndex == -1) {
                return false; // 没有找到匹配项
            }

            // 检查前序节点是否一致
            CraftProcedureEntity matchedEntity = list2.get(bestMatchIndex);
            if (!entity1.buildSupProcedureNameSet().equals(matchedEntity.buildSupProcedureNameSet())) {
                return false;
            }

            // 移除已匹配的元素
            list2.remove(bestMatchIndex);
        }

        return true;
    }

    /**
     * 为给定实体在候选列表中寻找最佳匹配索引
     */
    private static int findBestMatchIndex(CraftProcedureEntity target,
                                          List<CraftProcedureEntity> candidates) {
        int bestIndex = -1;
        int maxSimilarity = -1;

        for (int i = 0; i < candidates.size(); i++) {
            CraftProcedureEntity candidate = candidates.get(i);

            // 计算相似度：前序节点集合的交集大小
            Set<String> targetSupSet = target.buildSupProcedureNameSet();
            Set<String> candidateSupSet = candidate.buildSupProcedureNameSet();

            Set<String> intersection = new HashSet<>(targetSupSet);
            intersection.retainAll(candidateSupSet);
            int similarity = intersection.size();

            // 如果找到完全匹配，直接返回
            if (similarity == targetSupSet.size() && similarity == candidateSupSet.size()) {
                return i;
            }

            // 更新最佳匹配
            if (similarity > maxSimilarity) {
                maxSimilarity = similarity;
                bestIndex = i;
            }
        }

        return bestIndex;
    }
}
