package com.example.bsx.service;

import com.example.bsx.dto.BienSoDto;
import com.example.bsx.dto.CongVanDto;
import com.example.bsx.dto.DiaBanDto;
import com.example.bsx.utils.NumberToVietnamese;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ExcelReader {

    private static final int START_ROW = 5; // Excel dòng 6 (0-based)
    private static final int DON_GIA_O_TO = 119400;
    private static final int DON_GIA_XE_MAY = 33500;

    public List<DiaBanDto> read(InputStream inputStream) throws IOException {

        Workbook wb = WorkbookFactory.create(inputStream);
        Sheet sheet = wb.getSheet("TỔNG HỢP");

        // Địa bàn -> (Số công văn -> Công văn)
        Map<String, Map<String, CongVanDto>> map = new LinkedHashMap<>();

        for (int i = START_ROW; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);

            if (row == null) {
                continue;
            }

            String diaBan = getString(row, 5);
            if (diaBan == null || diaBan.isBlank()) {
                continue;
            }

            String soCongVan = getString(row, 6);

            List<BienSoDto> bienSo = new ArrayList<>();

            addPlate(bienSo, row, 7, 8, 9, "Biển ô tô", "Nền trắng");
            addPlate(bienSo, row,10,11,12,"Biển ô tô", "Nền vàng");
            addPlate(bienSo, row,13,14,15,"Biển ô tô", "Nền xanh");
            addPlate(bienSo, row,16,17,null,"Rơ mooc", "");
            addPlate(bienSo, row,18,19,null,"Biển mô tô", "Nền trắng");
            addPlate(bienSo, row,20,21,null,"Biển mô tô", "Nền xanh");

            Map<String, CongVanDto> congVanMap =
                    map.computeIfAbsent(diaBan, k -> new LinkedHashMap<>());

            CongVanDto dto = congVanMap.get(soCongVan);

            if (dto == null) {
                dto = new CongVanDto();

                dto.setNgayTaoDon(getDate(row, 2));
                dto.setNgayCv(getDate(row, 3));
                dto.setTinh(getString(row, 4));
                dto.setSoCongVan(soCongVan);
                dto.setBienSo(new ArrayList<>());
                dto.setSoPx(getString(row, 22));
                dto.setNgayGiao(getDate(row, 24));

                congVanMap.put(soCongVan, dto);
            }

            dto.getBienSo().addAll(bienSo);
        }

        List<DiaBanDto> result = new ArrayList<>();

        for (Map.Entry<String, Map<String, CongVanDto>> e : map.entrySet()) {

            DiaBanDto dto = new DiaBanDto();
            dto.setDiaBan(e.getKey());

            List<CongVanDto> congVanList = new ArrayList<>(e.getValue().values());

            BigDecimal tongTien = BigDecimal.ZERO;

            for (CongVanDto congVan : congVanList) {

                int stt = 1;
                for (BienSoDto bienSo : congVan.getBienSo()) {
                    bienSo.setStt(stt++);
                    tongTien = tongTien.add(
                            BigDecimal.valueOf(bienSo.getDonGia())
                                    .multiply(BigDecimal.valueOf(bienSo.getSoLuong()))
                    );
                }
            }

            dto.setCongVan(congVanList);
            dto.setTongTien(NumberToVietnamese.convert(tongTien));
            result.add(dto);
        }

        wb.close();

        return result;
    }

    //----------------------------------------------------

    private void addPlate(List<BienSoDto> list,
                          Row row,
                          int plateCol,
                          int slCol,
                          Integer gcCol,
                          String loai,
                          String nen){

        String plate = getString(row, plateCol);

        if(plate==null || plate.isBlank())
            return;

        BienSoDto dto = new BienSoDto();

        dto.setLoai(loai);
        dto.setBienSo(plate);
        dto.setSoLuong(Optional.ofNullable(getDouble(row, slCol)).orElse(1D));
        dto.setDonGia(getDonGia(dto.getLoai()));
        dto.setNen(nen);

        if(gcCol!=null)
            dto.setGhiChu(getString(row,gcCol));

        list.add(dto);
    }

    //----------------------------------------------------

    private String getString(Row row,int col){

        Cell cell=row.getCell(col);

        if(cell==null)
            return null;

        DataFormatter df=new DataFormatter();

        String s=df.formatCellValue(cell);

        return s.isBlank()?null:s;
    }

    private Integer getDonGia(String loaiBien) {
        if (loaiBien == null) {
            return null;
        }

        loaiBien = loaiBien.trim();

        if (loaiBien.contains("Biển ô tô")) {
            return DON_GIA_O_TO;
        }

        if (loaiBien.contains("Biển mô tô")) {
            return DON_GIA_XE_MAY;
        }

        //  Todo
        return 1;
    }

    private Double getDouble(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case NUMERIC:
                return cell.getNumericCellValue();
            case STRING:
                String value = cell.getStringCellValue().trim();
                return value.isEmpty() ? null : Double.parseDouble(value);
            default:
                return null;
        }
    }

    private String getDate(Row row,int col){

        return getString(row,col);
    }

}
