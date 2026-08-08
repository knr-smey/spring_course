package com.example.pos_sys.models;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

// OrderDetail (tb_order_details): មួយជួរតំណាងឲ្យផលិតផលមួយប្រភេទក្នុងការកម្មង់មួយ (order)
@Data
@Entity
@jakarta.persistence.Table(name = "tb_order_details")
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ការកម្មង់ដែល item នេះជាកម្មសិទ្ធិ (តែងតែត្រូវមាន)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Order order;

    // ផលិតផលដែលបានកម្មង់ (តែងតែត្រូវមាន)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Product product;

    @Column(nullable = false)
    private Integer qty = 1;

    // ថ្លៃឯកតានៅពេលកម្មង់ (ចម្លងពី Product.price ដើម្បីរក្សាតម្លៃប្រវត្តិសាស្ត្រ បើតម្លៃផលិតផលប្តូរនៅពេលក្រោយ)
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    // total = unit_price * qty * (1 - discount_percent/100)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

}
