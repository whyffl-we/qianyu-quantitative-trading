package com.qianyu.simulation.entity;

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
 * 模拟交易记录实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "simulation_record")
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("account_id")
    @Column(name = "account_id")
    private Long accountId;

    @JsonProperty("trade_date")
    @Column(name = "trade_date")
    private LocalDate tradeDate;

    @JsonProperty("code")
    @Column(name = "code")
    private String code;

    @JsonProperty("name")
    @Column(name = "name")
    private String name;

    @JsonProperty("direction")
    @Column(name = "direction")
    private String direction;

    @JsonProperty("price")
    @Column(name = "price", precision = 10, scale = 4)
    private BigDecimal price;

    @JsonProperty("volume")
    @Column(name = "volume")
    private Integer volume;

    @JsonProperty("amount")
    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

    @JsonProperty("realized_profit")
    @Column(name = "realized_profit", precision = 18, scale = 2)
    private BigDecimal realizedProfit;

    @JsonProperty("remark")
    @Column(name = "remark", length = 200)
    private String remark;

    @JsonProperty("created_time")
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @JsonProperty("deleted")
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;
}