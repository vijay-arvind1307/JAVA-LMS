package com.lms.service;

import com.lms.model.*;
import com.lms.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExcelExportService {

    @Autowired private AttendanceRepository attendanceRepository;
    @Autowired private StudentRepository    studentRepository;
    @Autowired private CourseRepository     courseRepository;

    // ── Attendance Sheet Export ───────────────────────────────────────────────

    public byte[] exportAttendanceSheet(int courseId) throws IOException {
        List<Attendance> records = attendanceRepository.findByCourseId(courseId);
        Course course = courseRepository.findById(courseId).orElse(null);
        String courseName = course != null ? course.getCourseName() : "Course " + courseId;

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Attendance");

            // Styles
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            Font hf2 = wb.createFont();
            hf2.setBold(true);
            hf2.setColor(IndexedColors.WHITE.getIndex());
            hf2.setFontHeightInPoints((short) 12);
            headerStyle.setFont(hf2);

            CellStyle titleStyle = wb.createCellStyle();
            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);

            CellStyle presentStyle = wb.createCellStyle();
            presentStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            presentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            presentStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle absentStyle = wb.createCellStyle();
            absentStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            absentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            absentStyle.setAlignment(HorizontalAlignment.CENTER);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("ATTENDANCE SHEET - " + courseName.toUpperCase());
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // Collect unique dates and students
            Set<String> dates = records.stream()
                .map(Attendance::getAttendanceDate).collect(Collectors.toCollection(TreeSet::new));
            Set<Long> studentIds = records.stream()
                .map(Attendance::getStudentId).collect(Collectors.toCollection(TreeSet::new));

            Map<String, String> studentNames = new HashMap<>();
            for (Attendance a : records) {
                studentNames.put(String.valueOf(a.getStudentId()), a.getStudentName());
            }

            // Header row
            Row header = sheet.createRow(2);
            Cell c0 = header.createCell(0); c0.setCellValue("Student ID"); c0.setCellStyle(headerStyle);
            Cell c1 = header.createCell(1); c1.setCellValue("Student Name"); c1.setCellStyle(headerStyle);
            int col = 2;
            List<String> dateList = new ArrayList<>(dates);
            for (String date : dateList) {
                Cell dc = header.createCell(col++);
                dc.setCellValue(date);
                dc.setCellStyle(headerStyle);
            }
            Cell totalHdr = header.createCell(col++); totalHdr.setCellValue("Total Present"); totalHdr.setCellStyle(headerStyle);
            Cell pctHdr   = header.createCell(col);   pctHdr.setCellValue("Attendance %");   pctHdr.setCellStyle(headerStyle);

            // Build lookup map: studentId -> date -> status
            Map<String, Map<String, String>> lookup = new HashMap<>();
            for (Attendance a : records) {
                lookup
                    .computeIfAbsent(String.valueOf(a.getStudentId()), k -> new HashMap<>())
                    .put(a.getAttendanceDate(), a.getStatus());
            }

            // Data rows
            int rowIdx = 3;
            for (Long sid : studentIds) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(sid);
                row.createCell(1).setCellValue(studentNames.getOrDefault(String.valueOf(sid), ""));
                Map<String, String> dateStatus = lookup.getOrDefault(String.valueOf(sid), new HashMap<>());
                int present = 0;
                int dc2 = 2;
                for (String date : dateList) {
                    String status = dateStatus.getOrDefault(date, "-");
                    Cell cell = row.createCell(dc2++);
                    cell.setCellValue(status);
                    if ("PRESENT".equals(status)) { cell.setCellStyle(presentStyle); present++; }
                    else if ("ABSENT".equals(status)) { cell.setCellStyle(absentStyle); }
                }
                row.createCell(dc2).setCellValue(present);
                double pct = dateList.isEmpty() ? 0 : Math.round((present * 100.0) / dateList.size());
                row.createCell(dc2 + 1).setCellValue(pct + "%");
            }

            // Auto-size
            for (int i = 0; i <= col; i++) sheet.autoSizeColumn(i);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }

    // ── Marks Sheet Export ───────────────────────────────────────────────────

    public byte[] exportMarksSheet(int courseId) throws IOException {
        List<Student> students = studentRepository.findAll();
        Course course = courseRepository.findById(courseId).orElse(null);
        String courseName = course != null ? course.getCourseName() : "Course " + courseId;

        // Filter students enrolled in this course
        students = students.stream()
            .filter(s -> s.getCourseList().stream()
                .anyMatch(c -> c.getCourseId() == courseId))
            .collect(Collectors.toList());

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Marks");

            CellStyle headerStyle = wb.createCellStyle();
            Font hFont = wb.createFont();
            hFont.setBold(true);
            hFont.setColor(IndexedColors.WHITE.getIndex());
            hFont.setFontHeightInPoints((short) 11);
            headerStyle.setFont(hFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle titleStyle = wb.createCellStyle();
            Font tFont = wb.createFont();
            tFont.setBold(true);
            tFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(tFont);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("MARKS SHEET - " + courseName.toUpperCase());
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 8));

            Row header = sheet.createRow(2);
            String[] cols = {"Student ID","Student Name","Subject","Quiz Attempts",
                             "Last Score","Total","Level","Subject Level","Date"};
            for (int i = 0; i < cols.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(cols[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 3;
            for (Student s : students) {
                Progress p = s.getProgress();
                if (p == null || p.getAttempts().isEmpty()) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(s.getUserId());
                    row.createCell(1).setCellValue(s.getUserName());
                    row.createCell(2).setCellValue("—");
                    row.createCell(3).setCellValue(0);
                    row.createCell(4).setCellValue("—");
                    row.createCell(5).setCellValue("—");
                    row.createCell(6).setCellValue("No attempts");
                    row.createCell(7).setCellValue("Beginner");
                    row.createCell(8).setCellValue("—");
                } else {
                    // Group by subject, show last attempt
                    Map<String, List<QuizAttempt>> bySubject = new LinkedHashMap<>();
                    for (QuizAttempt a : p.getAttempts()) {
                        bySubject.computeIfAbsent(a.getSubject(), k -> new ArrayList<>()).add(a);
                    }
                    for (Map.Entry<String, List<QuizAttempt>> entry : bySubject.entrySet()) {
                        String subject = entry.getKey();
                        List<QuizAttempt> attempts = entry.getValue();
                        QuizAttempt last = attempts.get(attempts.size() - 1);
                        Row row = sheet.createRow(rowIdx++);
                        row.createCell(0).setCellValue(s.getUserId());
                        row.createCell(1).setCellValue(s.getUserName());
                        row.createCell(2).setCellValue(subject);
                        row.createCell(3).setCellValue(attempts.size());
                        row.createCell(4).setCellValue(last.getScore());
                        row.createCell(5).setCellValue(last.getTotal());
                        row.createCell(6).setCellValue(last.getLevel());
                        row.createCell(7).setCellValue(p.getSubjectLevel(subject));
                        row.createCell(8).setCellValue(last.getDateTime());
                    }
                }
            }

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        }
    }
}
