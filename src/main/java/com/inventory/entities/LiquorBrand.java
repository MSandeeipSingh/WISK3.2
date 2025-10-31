package com.inventory.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Table(name="Liq_Brand_3.1")
public class LiquorBrand {
    @Id @GeneratedValue
    private Long id;
    @Column(name="BRAND_CODE")    
    private String brandCode;
    
    @Column(name="BRAND_NAME")
    private String name;    
   

    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.EAGER)
    private List<BrandSize> sizes= new ArrayList<>();

}

