package com.qianyu.signal.entity;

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
 * 股票信号实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "stock_signal")
@JsonIgnoreProperties(ignoreUnknown = true)
public class StockSignal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("account_id")
    @Column(name = "account_id")
    private Long accountId;

    @JsonProperty("signal_date")
    @Column(name = "signal_date")
    private LocalDate signalDate;

    @JsonProperty("strategy_id")
    @Column(name = "strategy_id")
    private Long strategyId;

    @JsonProperty("code")
    @Column(name = "code", length = 20)
    private String code;

    @JsonProperty("name")
    @Column(name = "name", length = 50)
    private String name;

    @JsonProperty("action")
    @Column(name = "action", length = 20)
    private String action;

    @JsonProperty("ratio")
    @Column(name = "ratio", precision = 10, scale = 4)
    private BigDecimal ratio;

    @JsonProperty("reason")
    @Column(name = "reason", length = 200)
    private String reason;

    @JsonProperty("price_hint")
    @Column(name = "price_hint", precision = 10, scale = 4)
    private BigDecimal priceHint;

    @JsonProperty("score")
    @Column(name = "score", precision = 10, scale = 4)
    private BigDecimal score;

    @JsonProperty("created_time")
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @JsonProperty("deleted")
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;
}