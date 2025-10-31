package com.inventory.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter
@NoArgsConstructor 
@AllArgsConstructor
@Table(name="InventoryRecord_3.2")
public class InventoryRecord {

    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private BrandSize brandSize;

    private LocalDate date;

    private int openingStock;
    private int receivedStock;
    private int closingStock;

    private int sale;  // auto calculated: opening + received - closing
}

