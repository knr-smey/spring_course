package com.example.pos_sys.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

// Order (tb_orders): កំណត់ត្រាការកម្មង់មួយសម្រាប់តុមួយ (រួមមានមុខម្ហូបជាច្រើននៅក្នុង items)
@Data
@Entity
@jakarta.persistence.Table(name = "tb_orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // តុ អាចទទេបាន (ឧ. កម្មង់សម្រាប់យកទៅវិញ មិនអង្គុយតុ)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Table table;

    // គ្មាន Entity សម្រាប់ Cashier ទេ (គ្រប់គ្រងដោយ CashiersController តាម JdbcTemplate)
    // ដូច្នេះរក្សាទុកគ្រាន់តែជា id ធម្មតា
    @Column(name = "cashier_id")
    private Long cashierId;

    @Column(name = "queue_no")
    private Integer queueNo;

    @Column(name = "time_in", nullable = false)
    private LocalDateTime timeIn = LocalDateTime.now();

    @Column(name = "time_out")
    private LocalDateTime timeOut;

    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    // សរុបនៃ order details ទាំងអស់ (គណនាដោយស្វ័យប្រវត្តិនៅ OrderMapper)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    // មុខម្ហូបនីមួយៗក្នុងការកម្មង់នេះ (cascade ទាំងអស់ព្រោះ item ជាកម្មសិទ្ធិផ្តាច់មុខរបស់ order)
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<OrderDetail> items = new ArrayList<>();

}
