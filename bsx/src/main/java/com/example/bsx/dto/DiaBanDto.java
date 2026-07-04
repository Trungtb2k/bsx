package com.example.bsx.dto;

import lombok.Data;

import java.util.List;

@Data
public class DiaBanDto {

    private String diaBan;

    private List<CongVanDto> congVan;

    private String tongTien;

}
