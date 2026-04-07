/*
 * Copyright Lealone Database Group.
 * Licensed under the Server Side Public License, v 1.
 * Initial Developer: zhh
 */
package com.lealone.services.excel;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class PoiExcelDemo {

    public static void main(String[] args) {
        String filePath = "test.xlsx";

        // 1. 写入 Excel
        writeExcel(filePath);

        // 2. 读取 Excel
        readExcel(filePath);
    }

    /**
     * 写入 Excel（xlsx）
     */
    public static void writeExcel(String filePath) {
        // 创建工作簿（xlsx用XSSFWorkbook，xls用HSSFWorkbook）
        try (Workbook workbook = new XSSFWorkbook()) {
            // 创建工作表
            Sheet sheet = workbook.createSheet("用户信息");

            // 创建表头行
            Row headerRow = sheet.createRow(0);

            // 表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // 设置表头
            String[] headers = { "ID", "姓名", "年龄", "城市" };
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 模拟数据
            Object[][] data = { { 1, "张三", 20, "北京" }, { 2, "李四", 25, "上海" }, { 3, "王五", 30, "广州" } };

            // 填充数据
            for (int rowIndex = 0; rowIndex < data.length; rowIndex++) {
                Row row = sheet.createRow(rowIndex + 1);
                Object[] rowData = data[rowIndex];

                for (int colIndex = 0; colIndex < rowData.length; colIndex++) {
                    Cell cell = row.createCell(colIndex);
                    Object value = rowData[colIndex];

                    if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(value));
                    }
                }
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 写入文件
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
                System.out.println("Excel 写入完成：" + filePath);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取 Excel
     */
    public static void readExcel(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = WorkbookFactory.create(fis)) {

            // 获取第一个 sheet
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null)
                return;

            // 遍历行（跳过表头可从1开始）
            for (int rowIndex = 0; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null)
                    continue;

                // 遍历列
                for (int colIndex = 0; colIndex < row.getLastCellNum(); colIndex++) {
                    Cell cell = row.getCell(colIndex);
                    String cellValue = getCellValue(cell);
                    System.out.print(cellValue + "\t");
                }
                System.out.println();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 统一获取单元格值
     */
    private static String getCellValue(Cell cell) {
        if (cell == null)
            return "";

        return switch (cell.getCellType()) {
        case STRING -> cell.getStringCellValue();
        case NUMERIC -> {
            if (DateUtil.isCellDateFormatted(cell)) {
                yield cell.getDateCellValue().toString();
            } else {
                // 去掉小数尾.0
                double num = cell.getNumericCellValue();
                yield num == (int) num ? String.valueOf((int) num) : String.valueOf(num);
            }
        }
        case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
        case FORMULA -> cell.getCellFormula();
        default -> "";
        };
    }
}
