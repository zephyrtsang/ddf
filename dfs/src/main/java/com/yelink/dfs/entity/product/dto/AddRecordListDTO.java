package com.yelink.dfs.entity.product.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AddRecordListDTO extends CommSelectPageDTO {
    /**
     * 工位id
     */
   private Integer fid;
    /**
     * 工艺工序id
     */
    private Integer craftProcedureId;

    /**
     * 添加记录条码
     */
    private List<String>  codeList;

    private String userName;

    /**
     * 是否补报
     */
    private Boolean supplementaryReport;
 }
