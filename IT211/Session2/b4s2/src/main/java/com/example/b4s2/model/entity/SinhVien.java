package com.example.b4s2.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SinhVien {
    private String maSV;
    private String hoTen;
    private double diemTB;
}
