package com.qianyu.account.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
 * 模拟账户实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "account")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("name")
    @Column(name = "name", length = 100)
    private String name;

    @JsonProperty("date")
    @Column(name = "date")
    private LocalDate date;

    @JsonProperty("cash")
    @Column(name = "cash", precision = 18, scale = 2)
    private BigDecimal cash;

    @JsonProperty("market_value")
    @Column(name = "market_value", precision = 18, scale = 2)
    private BigDecimal marketValue;

    @JsonProperty("total_asset")
    @Column(name = "total_asset", precision = 18, scale = 2)
    private BigDecimal totalAsset;

    @JsonProperty("profit_loss")
    @Column(name = "profit_loss", precision = 18, scale = 2)
    private BigDecimal profitLoss;

    @JsonProperty("profit_rate")
    @Column(name = "profit_rate", precision = 10, scale = 4)
    private BigDecimal profitRate;

    @JsonProperty("deleted")
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;

    @JsonProperty("created_time")
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @JsonProperty("updated_time")
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
}