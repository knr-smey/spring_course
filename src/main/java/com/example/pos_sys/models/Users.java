package com.example.pos_sys.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

// @Data របស់ Lombok៖ បង្កើត getter, setter, toString, equals, hashCode ដោយស្វ័យប្រវត្តិ
@Data
// កំណត់ថា class នេះជា Entity (តារាងក្នុងមូលដ្ឋានទិន្នន័យ)
@Entity
// កំណត់ឈ្មោះតារាងក្នុងមូលដ្ឋានទិន្នន័យថា "tb_users"
@Table(name = "tb_users")
public class Users {

    // Primary Key របស់តារាង (លេខសម្គាល់អ្នកប្រើប្រាស់)
    @Id
    // ឲ្យលេខ id កើនឡើងដោយស្វ័យប្រវត្តិ (Auto Increment) ដោយខ្លួនមូលដ្ឋានទិន្នន័យ
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ជួរអ៊ីម៉ែល៖ column ឈ្មោះ "email", មិនអនុញ្ញាតឲ្យទទេ, មិនឲ្យមានស្ទួន (unique), កំណត់ប្រវែងអតិបរមា 100 តួអក្សរ
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    // ជួរពាក្យសម្ងាត់៖ រក្សាទុកតែតម្លៃ BCrypt hash ប៉ុណ្ណោះ (មិនដែលរក្សាទុកជា plaintext)
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    // ជួរតួនាទីអ្នកប្រើប្រាស់៖ ឧ. "cashier", "admin" (កំណត់ default នៅ UserMapper)
    @Column(name = "roles", nullable = false, length = 50)
    private String roles;

    // @Transient៖ column នេះមិនត្រូវបានរក្សាទុកក្នុងតារាង DB ទេ (ប្រើសម្រាប់ពិនិត្យតែប៉ុណ្ណោះ)
    @Transient
    private String confirmPassword;

}
