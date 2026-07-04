package com.example.bsx.service;

import com.example.bsx.dto.DiaBanDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExecuteService {
    private final ExcelReader excelReader;
    private final ExportService exportService;

    @PostConstruct
    public void execute() throws IOException {

        try (InputStream is = getClass().getClassLoader().getResourceAsStream("data.xlsx")) {

            if (is == null) {
                throw new FileNotFoundException("Không tìm thấy file data.xlsx");
            }

            List<DiaBanDto> data = excelReader.read(is);

            for (DiaBanDto diaBan : data) {
                exportService.export(diaBan);
            }
        }
    }
}
