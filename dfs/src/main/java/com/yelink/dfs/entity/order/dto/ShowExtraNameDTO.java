package com.yelink.dfs.entity.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ShowExtraNameDTO {

    private Boolean line;

    private Boolean device;

    private Boolean team;

    private Boolean procedure;

    private Boolean craft;

    private Boolean workCenterType;

    private Boolean material;

    private Boolean relevanceResource;
}
