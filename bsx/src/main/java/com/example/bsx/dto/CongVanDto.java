package com.example.bsx.dto;

import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CongVanDto {

    private String ngayTaoDon;

    private String ngayCv;

    private String tinh;

    private String soCongVan;

    private List<BienSoDto> bienSo;

    private String soPx;

    private String ngayGiao;
}