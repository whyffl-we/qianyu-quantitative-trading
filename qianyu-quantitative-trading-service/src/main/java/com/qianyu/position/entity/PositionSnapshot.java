package com.qianyu.position.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 持仓快照实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "position_snapshot")
public class PositionSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("account_id")
    private Long accountId;

    @JsonProperty("snapshot_date")
    private LocalDate snapshotDate;

    @JsonProperty("code")
    private String code;

    @JsonProperty("name")
    private String name;

    @JsonProperty("volume")
    private Integer volume;

    @JsonProperty("cost_price")
    private BigDecimal costPrice;

    @JsonProperty("market_price")
    private BigDecimal marketPrice;

    @JsonProperty("market_value")
    private BigDecimal marketValue;

    @JsonProperty("created_time")
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @JsonProperty("deleted")
    @Column(nullable = false)
    private Integer deleted = 0;
}