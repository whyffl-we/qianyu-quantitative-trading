package com.qianyu.account.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 当前持仓实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "position")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("account_id")
    @Column(name = "account_id")
    private Long accountId;

    @JsonProperty("code")
    @Column(name = "code")
    private String code;

    @JsonProperty("name")
    @Column(name = "name")
    private String name;

    @JsonProperty("volume")
    @Column(name = "volume")
    private Integer volume;

    @JsonProperty("cost_price")
    @Column(name = "cost_price")
    private BigDecimal costPrice;

    @JsonProperty("cost_amount")
    @Column(name = "cost_amount")
    private BigDecimal costAmount;

    @JsonProperty("updated_time")
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;

    @JsonProperty("deleted")
    @Column(name = "deleted", nullable = false)
    private Integer deleted = 0;
}