package com.example.bsx.service;

import com.example.bsx.dto.DiaBanDto;
import org.jxls.common.Context;
import org.jxls.util.JxlsHelper;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
public class ExportService {

    public void export(DiaBanDto data) throws IOException {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HH");
        String runTimeFolder = LocalDateTime.now().format(formatter);

        Path outputDir = Paths.get("output", runTimeFolder);
        Files.createDirectories(outputDir);


        String fileName = data.getDiaBan()
                .replaceAll("[\\\\/:*?\"<>|]", "_");

        Path outputFile = outputDir.resolve(fileName + ".xlsx");

        Context context = new Context();
        context.putVar("data", data.getCongVan());
        context.putVar("tongTien", data.getTongTien());
        LocalDate today = LocalDate.now();

        context.putVar("day", today.getDayOfMonth());
        context.putVar("month", today.getMonthValue());
        context.putVar("year", today.getYear());

        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("template/Phiếu xuất kho/template_pxk.xlsx");
             OutputStream os = Files.newOutputStream(outputFile)) {

            JxlsHelper.getInstance().processTemplate(is, os, context);
        }
    }
}
