package com.inventory.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="BrandSize_3v3")
public class BrandSize {
    @Id @GeneratedValue
    private Long id;

    private String size; // Example: 180ml, 375ml, 750ml

    @Column(name="ISSUE_PRICE")
    private Double issueprice;
    
    @Column(name="MRP_ROUNDOFF")
    private Float mrpround;
    
    @Column(name="SPL_MARGIN")
    private Float splmargin;
    
    @Column(name="TDS")
    private Float tds;
    
    @Column(name="TOTAL_PRICE")
    private Double totalPrice;
    
    @Column(name="NoOfBottles")
    private int noOfBottles;
    
    @Column(name = "PURCHASE_PRICE", nullable = false)
    private Float issueMRP;
    
    @Column(name = "MRP_PER_BOTTLE")
    private Double mrPrice;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private LiquorBrand brand;
}

