package com.personalfinance.prp.model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Investment {
    private String key;
    private String id;
    private String userId;
    private String name;
    private Double investmentValue;
    private Double currentValue;
    private AssetType assetType;
    private Timestamp createdAt;
    private Timestamp updatedAt;



}
