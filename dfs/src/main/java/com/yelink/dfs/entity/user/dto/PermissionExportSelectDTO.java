package com.yelink.dfs.entity.user.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Builder
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class PermissionExportSelectDTO {

	/**
	 * 角色ID
	 */
	@ExcelProperty(value = "角色ID")
	private String roleIds;

}
