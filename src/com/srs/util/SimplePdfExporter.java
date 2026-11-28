package com.srs.util;

import com.srs.model.Enrollment;
import com.srs.model.Student;
import com.srs.service.GpaCalculator;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java PDF 1.4 writer (no external dependencies) that renders a styled,
 * official University Transcript of Records (TOR) with banners, tables, and summary boxes.
 */
public final class SimplePdfExporter {
    private static final int PAGE_WIDTH = 612;
    private static final int PAGE_HEIGHT = 792;
    private static final int MARGIN = 40;
    private static final int CONTENT_W = PAGE_WIDTH - (MARGIN * 2);

    private SimplePdfExporter() {
    }

    /**
     * Renders a structured, official Transcript of Records PDF for a student.
     */
    public static Path writeTranscriptPdf(
            Student student,
            List<Enrollment> enrollments,
            double cumulativeGpa,
            int earnedCredits,
            String standing,
            GpaCalculator gpaCalculator,
            Path targetFile) throws IOException {

        List<StringBuilder> pageStreams = new ArrayList<>();
        StringBuilder stream = new StringBuilder();
        pageStreams.add(stream);

        int y = PAGE_HEIGHT - 36;

        // Top University Header Banner (Deep Navy)
        drawRect(stream, MARGIN, y - 54, CONTENT_W, 54, 0.059, 0.090, 0.165, true);
        drawText(stream, "F2", 15, MARGIN + 16, y - 24, 1.0, 1.0, 1.0, "OFFICIAL ACADEMIC TRANSCRIPT OF RECORDS");
        drawText(stream, "F1", 9, MARGIN + 16, y - 40, 0.796, 0.835, 0.882,
                "Office of the University Registrar  |  Student Record System  |  CHED 1.00 - 5.00 Scale");
        y -= 68;

        // Student Info Card
        drawRect(stream, MARGIN, y - 76, CONTENT_W, 76, 0.973, 0.980, 0.988, true);
        drawRectStroke(stream, MARGIN, y - 76, CONTENT_W, 76, 0.886, 0.910, 0.941);

        drawText(stream, "F2", 9, MARGIN + 12, y - 18, 0.278, 0.333, 0.412, "STUDENT ID:");
        drawText(stream, "F1", 9, MARGIN + 88, y - 18, 0.059, 0.090, 0.165, student.getStudentId());
        drawText(stream, "F2", 9, MARGIN + 275, y - 18, 0.278, 0.333, 0.412, "PROGRAM:");
        drawText(stream, "F1", 9, MARGIN + 335, y - 18, 0.059, 0.090, 0.165, truncate(student.getProgram(), 32));

        drawText(stream, "F2", 9, MARGIN + 12, y - 36, 0.278, 0.333, 0.412, "FULL NAME:");
        drawText(stream, "F2", 9, MARGIN + 88, y - 36, 0.059, 0.090, 0.165, truncate(student.getFullName(), 30));
        drawText(stream, "F2", 9, MARGIN + 275, y - 36, 0.278, 0.333, 0.412, "YEAR / LEVEL:");
        drawText(stream, "F1", 9, MARGIN + 350, y - 36, 0.059, 0.090, 0.165,
                "Year " + student.getYearLevel() + " (" + student.getStudentType() + ")");

        drawText(stream, "F2", 9, MARGIN + 12, y - 54, 0.278, 0.333, 0.412, "EMAIL:");
        drawText(stream, "F1", 9, MARGIN + 88, y - 54, 0.059, 0.090, 0.165, truncate(student.getEmail(), 30));
        drawText(stream, "F2", 9, MARGIN + 275, y - 54, 0.278, 0.333, 0.412, "DATE ISSUED:");
        drawText(stream, "F1", 9, MARGIN + 350, y - 54, 0.059, 0.090, 0.165,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        y -= 92;

        if (enrollments == null || enrollments.isEmpty()) {
            drawText(stream, "F1", 10, MARGIN, y, 0.392, 0.455, 0.545, "No course enrollments recorded yet.");
            y -= 24;
        } else {
            Map<String, List<Enrollment>> bySemester = new LinkedHashMap<>();
            for (Enrollment e : enrollments) {
                bySemester.computeIfAbsent(e.getSemester(), k -> new ArrayList<>()).add(e);
            }

            for (Map.Entry<String, List<Enrollment>> entry : bySemester.entrySet()) {
                String sem = entry.getKey();
                List<Enrollment> semList = entry.getValue();

                if (y < 140) {
                    stream = new StringBuilder();
                    pageStreams.add(stream);
                    y = PAGE_HEIGHT - 50;
                }

                // Semester Title Bar
                drawRect(stream, MARGIN, y - 20, CONTENT_W, 20, 0.118, 0.227, 0.541, true);
                drawText(stream, "F2", 10, MARGIN + 10, y - 14, 1.0, 1.0, 1.0, "TERM: " + sem);
                y -= 22;

                // Table Header
                drawRect(stream, MARGIN, y - 20, CONTENT_W, 20, 0.945, 0.961, 0.976, true);
                drawLine(stream, MARGIN, y - 20, MARGIN + CONTENT_W, y - 20, 0.796, 0.835, 0.882);
                drawTableHeader(stream, y - 14);
                y -= 20;

                for (int i = 0; i < semList.size(); i++) {
                    if (y < 85) {
                        stream = new StringBuilder();
                        pageStreams.add(stream);
                        y = PAGE_HEIGHT - 50;
                        drawRect(stream, MARGIN, y - 20, CONTENT_W, 20, 0.945, 0.961, 0.976, true);
                        drawTableHeader(stream, y - 14);
                        y -= 20;
                    }
                    Enrollment e = semList.get(i);
                    if (i % 2 == 1) {
                        drawRect(stream, MARGIN, y - 18, CONTENT_W, 18, 0.976, 0.984, 0.992, true);
                    }
                    drawLine(stream, MARGIN, y - 18, MARGIN + CONTENT_W, y - 18, 0.900, 0.920, 0.950);

                    String numericStr = e.hasGrade() ? String.format("%.2f", e.getNumericGrade()) : "N/A";
                    String chedStr = e.hasGrade() ? String.format("%.2f", e.getGradePoints()) : "N/A";
                    String status = !Enrollment.STATUS_REGULAR.equalsIgnoreCase(e.getGradeStatus())
                            ? e.getGradeStatus()
                            : (!e.hasGrade() ? "PENDING" : (e.isPassing(student.getPassingGrade()) ? "PASSED" : "FAILED"));

                    int textY = y - 13;
                    drawText(stream, "F2", 9, MARGIN + 8, textY, 0.059, 0.090, 0.165, e.getCourse().getCourseCode());
                    drawText(stream, "F1", 9, MARGIN + 72, textY, 0.059, 0.090, 0.165, truncate(e.getCourse().getTitle(), 28));
                    drawText(stream, "F1", 9, MARGIN + 258, textY, 0.059, 0.090, 0.165, String.valueOf(e.getCourse().getCredits()));
                    drawText(stream, "F1", 9, MARGIN + 298, textY, 0.059, 0.090, 0.165, numericStr);
                    drawText(stream, "F2", 9, MARGIN + 350, textY, 0.145, 0.388, 0.922, chedStr);
                    drawText(stream, "F1", 9, MARGIN + 398, textY, 0.278, 0.333, 0.412, e.getLetterGrade());

                    if ("PASSED".equals(status)) {
                        drawText(stream, "F2", 9, MARGIN + 474, textY, 0.020, 0.588, 0.412, status);
                    } else if ("FAILED".equals(status)) {
                        drawText(stream, "F2", 9, MARGIN + 474, textY, 0.863, 0.149, 0.149, status);
                    } else {
                        drawText(stream, "F1", 9, MARGIN + 474, textY, 0.392, 0.455, 0.545, status);
                    }
                    y -= 18;
                }

                double semGpa = gpaCalculator.computeSemesterGpa(enrollments, sem);
                drawRect(stream, MARGIN, y - 20, CONTENT_W, 20, 0.945, 0.961, 0.976, true);
                drawLine(stream, MARGIN, y - 20, MARGIN + CONTENT_W, y - 20, 0.796, 0.835, 0.882);
                drawText(stream, "F2", 9, MARGIN + 360, y - 14, 0.059, 0.090, 0.165,
                        String.format("Semester GWA: %.2f", semGpa));
                y -= 32;
            }
        }

        if (y < 145) {
            stream = new StringBuilder();
            pageStreams.add(stream);
            y = PAGE_HEIGHT - 50;
        }

        // Academic Summary Box
        drawRect(stream, MARGIN, y - 58, CONTENT_W, 58, 0.937, 0.965, 1.0, true);
        drawRectStroke(stream, MARGIN, y - 58, CONTENT_W, 58, 0.576, 0.773, 0.992);
        drawText(stream, "F2", 10, MARGIN + 14, y - 20, 0.059, 0.090, 0.165,
                String.format("Cumulative GWA: %.2f", cumulativeGpa));
        drawText(stream, "F2", 10, MARGIN + 200, y - 20, 0.059, 0.090, 0.165,
                String.format("Earned Credits: %d", earnedCredits));
        drawText(stream, "F2", 10, MARGIN + 350, y - 20, 0.118, 0.227, 0.541,
                "Standing: " + standing);

        drawText(stream, "F1", 8, MARGIN + 14, y - 42, 0.278, 0.333, 0.412,
                "Grading Legend (CHED): 1.00 (97-100) | 1.25 (94-96) | 1.50 (91-93) | 1.75 (88-90) | 2.00 (85-87) | 2.25 (82-84) | 2.50 (79-81) | 2.75 (76-78) | 3.00 (75 Pass) | 5.00 (<75 Fail)");
        y -= 92;

        // Registrar Signature Footer
        drawLine(stream, MARGIN + 340, y, MARGIN + CONTENT_W, y, 0.278, 0.333, 0.412);
        drawText(stream, "F2", 9, MARGIN + 365, y - 14, 0.059, 0.090, 0.165, "University Registrar");
        drawText(stream, "F1", 8, MARGIN, y - 14, 0.392, 0.455, 0.545, "Generated by Student Record System");

        return writePdfDocument(pageStreams, targetFile);
    }

    /**
     * Fallback plain-text PDF writer (used if only raw text is passed).
     */
    public static Path writeTextAsPdf(String text, Path targetFile) throws IOException {
        String[] lines = text.replace("\r\n", "\n").split("\n", -1);
        List<StringBuilder> pageStreams = new ArrayList<>();
        StringBuilder stream = new StringBuilder();
        int y = PAGE_HEIGHT - 50;

        for (String line : lines) {
            if (y < 50) {
                pageStreams.add(stream);
                stream = new StringBuilder();
                y = PAGE_HEIGHT - 50;
            }
            drawText(stream, "F3", 9, 42, y, 0.059, 0.090, 0.165, line);
            y -= 13;
        }
        pageStreams.add(stream);
        return writePdfDocument(pageStreams, targetFile);
    }

    private static void drawTableHeader(StringBuilder stream, int y) {
        drawText(stream, "F2", 8, MARGIN + 8, y, 0.278, 0.333, 0.412, "CODE");
        drawText(stream, "F2", 8, MARGIN + 72, y, 0.278, 0.333, 0.412, "COURSE TITLE");
        drawText(stream, "F2", 8, MARGIN + 252, y, 0.278, 0.333, 0.412, "UNITS");
        drawText(stream, "F2", 8, MARGIN + 296, y, 0.278, 0.333, 0.412, "FINAL %");
        drawText(stream, "F2", 8, MARGIN + 348, y, 0.278, 0.333, 0.412, "CHED");
        drawText(stream, "F2", 8, MARGIN + 398, y, 0.278, 0.333, 0.412, "REMARK");
        drawText(stream, "F2", 8, MARGIN + 474, y, 0.278, 0.333, 0.412, "STATUS");
    }

    private static void drawRect(StringBuilder s, int x, int y, int w, int h, double r, double g, double b, boolean fill) {
        s.append(String.format("%.3f %.3f %.3f rg\n%d %d %d %d re %s\n", r, g, b, x, y, w, h, fill ? "f" : "S"));
    }

    private static void drawRectStroke(StringBuilder s, int x, int y, int w, int h, double r, double g, double b) {
        s.append(String.format("%.3f %.3f %.3f RG\n0.8 w\n%d %d %d %d re S\n", r, g, b, x, y, w, h));
    }

    private static void drawLine(StringBuilder s, int x1, int y1, int x2, int y2, double r, double g, double b) {
        s.append(String.format("%.3f %.3f %.3f RG\n0.6 w\n%d %d m %d %d l S\n", r, g, b, x1, y1, x2, y2));
    }

    private static void drawText(StringBuilder s, String fontKey, int size, int x, int y,
                                 double r, double g, double b, String text) {
        s.append(String.format("BT\n/%s %d Tf\n%.3f %.3f %.3f rg\n1 0 0 1 %d %d Tm (%s) Tj\nET\n",
                fontKey, size, r, g, b, x, y, escapePdfText(text)));
    }

    private static Path writePdfDocument(List<StringBuilder> pageStreams, Path targetFile) throws IOException {
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        // 1: Catalog
        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // 2: Pages placeholder
        int pagesOffsetIdx = offsets.size();
        offsets.add(0);

        // 3: Helvetica
        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        // 4: Helvetica-Bold
        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n");

        // 5: Courier
        offsets.add(out.size());
        writeAscii(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        int firstPageObjId = 6;
        for (int i = 0; i < pageStreams.size(); i++) {
            int pageObjId = firstPageObjId + (i * 2);
            int contentObjId = pageObjId + 1;
            kids.append(pageObjId).append(" 0 R ");

            byte[] streamBytes = pageStreams.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(out.size());
            writeAscii(out, String.format(
                    "%d 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %d %d] "
                            + "/Resources << /Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >> >> /Contents %d 0 R >>\nendobj\n",
                    pageObjId, PAGE_WIDTH, PAGE_HEIGHT, contentObjId));

            offsets.add(out.size());
            writeAscii(out, String.format("%d 0 obj\n<< /Length %d >>\nstream\n", contentObjId, streamBytes.length));
            out.write(streamBytes);
            writeAscii(out, "\nendstream\nendobj\n");
        }

        offsets.set(pagesOffsetIdx, out.size());
        writeAscii(out, String.format("2 0 obj\n<< /Type /Pages /Kids [ %s] /Count %d >>\nendobj\n",
                kids, pageStreams.size()));

        int xrefStart = out.size();
        int totalObjs = offsets.size() + 1;
        writeAscii(out, String.format("xref\n0 %d\n", totalObjs));
        writeAscii(out, "0000000000 65535 f \n");
        for (int offset : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", offset));
        }

        writeAscii(out, String.format("trailer\n<< /Size %d /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n",
                totalObjs, xrefStart));

        Files.write(targetFile, out.toByteArray());
        return targetFile;
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    private static String escapePdfText(String s) {
        return s.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
