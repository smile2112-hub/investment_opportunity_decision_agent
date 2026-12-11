package com.smartinvest.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;

/** Database representation of an investment opportunity. */
@Entity
@Table(name = "investment_opportunities")
public class InvestmentOpportunity {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer unitsLeft;

    @Column(nullable = false)
    private String expectedReturnPercent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel risk;

    @Column(nullable = false)
    private Integer lockInMonths;

    @Column(nullable = false, length = 1000)
    private String exit;

    public InvestmentOpportunity() {
    }

    public InvestmentOpportunity(String id, String name, BigDecimal unitPrice, Integer unitsLeft,
                                  String expectedReturnPercent, RiskLevel risk,
                                  Integer lockInMonths, String exit) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
        this.unitsLeft = unitsLeft;
        this.expectedReturnPercent = expectedReturnPercent;
        this.risk = risk;
        this.lockInMonths = lockInMonths;
        this.exit = exit;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Integer getUnitsLeft() { return unitsLeft; }
    public void setUnitsLeft(Integer unitsLeft) { this.unitsLeft = unitsLeft; }

    public String getExpectedReturnPercent() { return expectedReturnPercent; }
    public void setExpectedReturnPercent(String expectedReturnPercent) {
        this.expectedReturnPercent = expectedReturnPercent;
    }

    public RiskLevel getRisk() { return risk; }
    public void setRisk(RiskLevel risk) { this.risk = risk; }

    public Integer getLockInMonths() { return lockInMonths; }
    public void setLockInMonths(Integer lockInMonths) {
        this.lockInMonths = lockInMonths;
    }

    public String getExit() { return exit; }
    public void setExit(String exit) { this.exit = exit; }
}
