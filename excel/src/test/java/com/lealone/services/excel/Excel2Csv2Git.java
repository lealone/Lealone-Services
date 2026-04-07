/*
 * Copyright Lealone Database Group.
 * Licensed under the Server Side Public License, v 1.
 * Initial Developer: zhh
 */
package com.lealone.services.excel;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class Excel2Csv2Git {

    // ====================== 你必须修改这 4 个配置 ======================
    private static final String GIT_REPO_DIR = "E:\\lealone\\git-test"; // 重要：必须是git clone下来的目录
    private static final String GIT_USER_NAME = "你的GitHub用户名";
    private static final String GIT_USER_EMAIL = "你的GitHub邮箱";
    private static final String COMMIT_MSG = "auto commit test.csv from java";
    // =================================================================

    public static void main(String[] args) {
        try {
            // 1. Excel → CSV
            xlsxToCsv("test.xlsx", "test.csv");
            System.out.println("✅ Excel 转 CSV 完成");

            // 2. 移动 CSV 到 Git 仓库
            moveFileToGitRepo("test.csv");
            System.out.println("✅ CSV 文件已移入 Git 仓库");

            // 3. Git 提交推送（修复版）
            gitCommitPush();
            System.out.println("✅ 全部完成！已推送到 GitHub");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Excel 转 CSV
    public static void xlsxToCsv(String xlsxPath, String csvPath) throws Exception {
        try (Workbook workbook = WorkbookFactory.create(new File(xlsxPath));
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(new FileOutputStream(csvPath), StandardCharsets.UTF_8))) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    String val = getCellValue(cell);
                    line.append(val).append(",");
                }
                if (!line.isEmpty())
                    line.setLength(line.length() - 1);
                writer.write(line.toString());
                writer.newLine();
            }
        }
    }

    // 获取单元格值
    private static String getCellValue(Cell cell) {
        if (cell == null)
            return "";
        return switch (cell.getCellType()) {
        case STRING -> cell.getStringCellValue().replace(",", " ");
        case NUMERIC -> {
            double v = cell.getNumericCellValue();
            yield v == (int) v ? String.valueOf((int) v) : String.valueOf(v);
        }
        case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
        default -> "";
        };
    }

    // 移动文件到 Git 仓库
    private static void moveFileToGitRepo(String csv) throws Exception {
        File src = new File(csv);
        File dest = new File(GIT_REPO_DIR, csv);
        try (FileInputStream in = new FileInputStream(src);
                FileOutputStream out = new FileOutputStream(dest)) {
            in.transferTo(out);
        }
        src.delete();
    }

    // ====================== 这里已完全修复 ======================
    private static void gitCommitPush() throws Exception {
        execCmd(List.of("git", "add", "test.csv"));
        execCmd(List.of("git", "config", "user.name", GIT_USER_NAME));
        execCmd(List.of("git", "config", "user.email", GIT_USER_EMAIL));
        execCmd(List.of("git", "commit", "-m", COMMIT_MSG));
        execCmd(List.of("git", "push", "origin", "main")); // 分支是 main 还是 master 看你c
    }

    // 正确执行命令：传递目录 + 正确启动进程
    private static void execCmd(List<String> cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(new File(GIT_REPO_DIR)); // 关键：指定在Git仓库目录执行
        pb.inheritIO(); // 把Git输出打印到控制台，方便看错误
        Process process = pb.start();
        process.waitFor();
    }
}
