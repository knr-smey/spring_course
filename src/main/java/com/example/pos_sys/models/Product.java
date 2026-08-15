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

// @Data របស់ Lombok៖ បង្កើត getter, setter, toString, equals, hashCode ដោយស្វ័យប្រវត្តិ
@Data
// កំណត់ថា class នេះជា Entity (តារាងក្នុងមូលដ្ឋានទិន្នន័យ)
@Entity
// កំណត់ឈ្មោះតារាងក្នុងមូលដ្ឋានទិន្នន័យថា "tb_products"
@jakarta.persistence.Table(name = "tb_products")
public class Product {

    // Primary Key របស់តារាង (លេខសម្គាល់ផលិតផល)
    @Id
    // ឲ្យលេខ id កើនឡើងដោយស្វ័យប្រវត្តិ (Auto Increment) ដោយខ្លួនមូលដ្ឋានទិន្នន័យ
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // ជួរឈ្មោះផលិតផលក្នុងតារាង៖ column ឈ្មោះ "product_name", មិនអនុញ្ញាតឲ្យទទេ, កំណត់ប្រវែងអតិបរមា 100 តួអក្សរ
    // (validation ត្រូវបានពិនិត្យរួចហើយនៅ ProductRequestDTO មុននឹងចូលដល់ entity នេះ)
    @Column(name = "product_name",nullable = false, length = 100)
    private String product_name;

    // ទំនាក់ទំនង Many-to-One ជាមួយ Category (ផលិតផលច្រើនអាចមានប្រភេទតែមួយ), fetch ជា LAZY ដើម្បីមិនទាញយកទិន្នន័យភ្លាមៗ
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // column សម្រាប់ foreign key តភ្ជាប់ទៅ category
    @JoinColumn(name = "category_id", nullable = false)
    // មិនរួមបញ្ចូល category ក្នុង method toString() ដើម្បីជៀសវាង loop គ្មានទីបញ្ចប់
    @ToString.Exclude
    // មិនរួមបញ្ចូល category ក្នុងការគណនា equals()/hashCode()
    @EqualsAndHashCode.Exclude
    private Category category;

    // ជួរតម្លៃផលិតផល៖ មិនអនុញ្ញាតឲ្យទទេ, precision=12 (ចំនួនខ្ទង់សរុប), scale=2 (ខ្ទង់ក្រោយក្បៀស)
    // (validation ដូចជា > 0 ត្រូវបានពិនិត្យរួចហើយនៅ ProductRequestDTO)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    // ជួររូបភាពផលិតផល៖ ផ្ទុក URL ឬផ្លូវឯកសាររូបភាព (អាចទទេ)
    @Column(name = "image", length = 255)
    private String image;

    // name image

    // folder image option
    // 

}
