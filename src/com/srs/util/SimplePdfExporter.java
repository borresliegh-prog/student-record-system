package com.srs.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java PDF 1.4 writer (no external libraries required) for exporting
 * monospaced text reports such as Official Academic Transcripts to .pdf.
 */
public final class SimplePdfExporter {
    private static final int PAGE_WIDTH = 612;   // US Letter width in points
    private static final int PAGE_HEIGHT = 792;  // US Letter height in points
    private static final int MARGIN_LEFT = 42;
    private static final int START_Y = 740;
    private static final int LINE_HEIGHT = 13;
    private static final int MAX_LINES_PER_PAGE = 52;

    private SimplePdfExporter() {
    }

    public static Path writeTextAsPdf(String text, Path targetFile) throws IOException {
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }

        String[] rawLines = text.replace("\r\n", "\n").split("\n", -1);
        List<List<String>> pages = paginate(rawLines);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        writeAscii(out, "%PDF-1.4\n");

        // Object 1: Catalog
        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // Object 2: Pages (kids populated below)
        int pagesObjOffsetIndex = offsets.size();
        offsets.add(0); // placeholder
        StringBuilder kids = new StringBuilder();
        int firstPageObjId = 4;
        for (int i = 0; i < pages.size(); i++) {
            int pageObjId = firstPageObjId + (i * 2);
            kids.append(pageObjId).append(" 0 R ");
        }

        // Object 3: Courier Font
        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        // Page & Content objects
        for (int i = 0; i < pages.size(); i++) {
            int pageObjId = firstPageObjId + (i * 2);
            int contentObjId = pageObjId + 1;

            String streamContent = buildPageStream(pages.get(i));
            byte[] streamBytes = streamContent.getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(out.size());
            writeAscii(out, String.format(
                    "%d 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %d %d] "
                            + "/Resources << /Font << /F1 3 0 R >> >> /Contents %d 0 R >>\nendobj\n",
                    pageObjId, PAGE_WIDTH, PAGE_HEIGHT, contentObjId));

            offsets.add(out.size());
            writeAscii(out, String.format("%d 0 obj\n<< /Length %d >>\nstream\n", contentObjId, streamBytes.length));
            out.write(streamBytes);
            writeAscii(out, "\nendstream\nendobj\n");
        }

        // Write Object 2 (Pages) at the end and record its real offset
        offsets.set(pagesObjOffsetIndex, out.size());
        writeAscii(out, String.format("2 0 obj\n<< /Type /Pages /Kids [ %s] /Count %d >>\nendobj\n",
                kids, pages.size()));

        // Cross-reference table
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

    private static List<List<String>> paginate(String[] rawLines) {
        List<List<String>> pages = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : rawLines) {
            current.add(line);
            if (current.size() >= MAX_LINES_PER_PAGE) {
                pages.add(current);
                current = new ArrayList<>();
            }
        }
        if (!current.isEmpty() || pages.isEmpty()) {
            pages.add(current);
        }
        return pages;
    }

    private static String buildPageStream(List<String> lines) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT\n/F1 10 Tf\n");
        int y = START_Y;
        for (String line : lines) {
            sb.append(String.format("1 0 0 1 %d %d Tm (%s) Tj\n", MARGIN_LEFT, y, escapePdfText(line)));
            y -= LINE_HEIGHT;
        }
        sb.append("ET");
        return sb.toString();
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
