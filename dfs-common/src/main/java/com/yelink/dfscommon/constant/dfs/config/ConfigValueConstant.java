package com.yelink.dfscommon.constant.dfs.config;

/**
 * @author sunwu
 * @Date 2022/9/21 12:02
 */
public class ConfigValueConstant {

    public static final String VER_MATERIAL_ENABLE = "verMaterialEnable";

    public static final String CODE_TYPE = "codeType";

    public static final String AUTO_INVESTMENT = "autoInvestment";

    public static final String AUTO_FINISHED = "autoFinished";

    public static final String ENABLE = "enable";
    /**
     * 工单不良数来源：[1: 产线报工, 2:质检]
     * !多选，同时选择将会相互覆盖!
     * @see com.yelink.dfs.constant.defect.WorkOrderUnqualifiedSourceEnum
     */
    public static final String WORK_ORDER_UNQUALIFIED_SOURCE = "workOrderUnqualifiedSource";

    public static final String PRODUCT_FLOW_CODE_TYPE = "productFlowCodeType";

    public static final String ORDER_APPROVE_SIGNATURE = "orderApproveSignature";


    public static final String SELECT_BY_FID = "selectByFid";

    public static final String SELECT_BY_UNQUALIFIED_RECORD = "selectByUnqualifiedRecord";

    public static final String SELECT_ALL = "selectAll";

    public static final String CHECK_LINE_AND_FAC = "checkLineAndFac";

}
