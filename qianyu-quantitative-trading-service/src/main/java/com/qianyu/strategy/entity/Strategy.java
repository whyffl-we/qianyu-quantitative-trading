package com.qianyu.strategy.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 策略实体类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "strategy")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Strategy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("account_id")
    @Column(name = "account_id")
    private Long accountId;

    @JsonProperty("name")
    @Column(name = "name", length = 100)
    private String name;

    @JsonProperty("type")
    @Column(name = "type", length = 50)
    private String type;

    @JsonProperty("config")
    @Column(name = "config", columnDefinition = "JSON")
    private String config;

    @JsonProperty("description")
    @Column(name = "description", length = 500)
    private String description;

    @JsonProperty("status")
    @Column(name = "status")
    private Integer status;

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