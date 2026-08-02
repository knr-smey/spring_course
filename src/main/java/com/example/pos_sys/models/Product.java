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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Column(name = "product_name",nullable = false, length = 100)
    // មិនអនុញ្ញាតឲ្យ field នេះទទេ ឬមានតែ whitespace
    @NotBlank(message = "Product Name is required")
    // កំណត់ប្រវែងអតិបរមារបស់ឈ្មោះផលិតផលមិនឲ្យលើសពី 100 តួអក្សរ
    @Size(max = 100, message = "Product name must be under 100 character")
    private String product_name;

    // Category មិនអនុញ្ញាតឲ្យទទេ (ផលិតផលមួយត្រូវតែមានប្រភេទ)
    @NotNull(message = "category is required")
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
    @Column(nullable = false, precision = 12, scale = 2)
    // តម្លៃត្រូវតែធំជាង 0.0
    @DecimalMin(value = "0.0",inclusive = false)
    // inclusive = false: price > 0   → 0.00 ត្រូវបានបដិសេធ (rejected)
    // inclusive = true : price >= 0   → 0.00 ត្រូវបានទទួលយក (accepted)

    // កំណត់ថាតម្លៃអាចមានខ្ទង់លេខមុនក្បៀសអតិបរមា 10 ខ្ទង់ និងក្រោយក្បៀស 2 ខ្ទង់
    @Digits(integer = 10, fraction = 2)
    // តម្លៃមិនអនុញ្ញាតឲ្យទទេ (null)
    @NotNull(message = "Price is required")
    private BigDecimal price;

}
