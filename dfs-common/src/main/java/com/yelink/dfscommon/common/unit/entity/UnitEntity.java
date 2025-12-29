package com.yelink.dfscommon.common.unit.entity;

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
@NoArgsConstructor
@AllArgsConstructor
public class UnitEntity {

    private Integer accuracy;

    private String roundingType;
}
