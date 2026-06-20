package com.cts.safetydesk.util;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal text-only PDF writer for Story 11 and Story 23 exports.
 */
public final class SimplePdfBuilder {

    private static final int LINES_PER_PAGE = 54;

    private SimplePdfBuilder() {
    }

    public static byte[] build(String title, List<String> lines) {
        List<String> allLines = new ArrayList<>();
        allLines.add(title);
        allLines.add("");
        allLines.addAll(lines);

        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < allLines.size(); i += LINES_PER_PAGE) {
            pages.add(allLines.subList(i, Math.min(i + LINES_PER_PAGE, allLines.size())));
        }
        if (pages.isEmpty()) {
            pages.add(List.of(title));
        }

        List<byte[]> objects = new ArrayList<>();
        objects.add(ascii("<< /Type /Catalog /Pages 2 0 R >>"));
        objects.add(ascii(pagesObject(pages.size())));
        objects.add(ascii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"));

        for (int i = 0; i < pages.size(); i++) {
            int pageObjectId = 4 + (i * 2);
            int contentObjectId = pageObjectId + 1;
            objects.add(ascii("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                    + "/Resources << /Font << /F1 3 0 R >> >> /Contents "
                    + contentObjectId + " 0 R >>"));

            byte[] content = ascii(contentStream(pages.get(i)));
            String wrapper = "<< /Length " + content.length + " >>\nstream\n"
                    + new String(content, StandardCharsets.US_ASCII) + "\nendstream";
            objects.add(ascii(wrapper));
        }

        return assemble(objects);
    }

    private static String pagesObject(int pageCount) {
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < pageCount; i++) {
            kids.append(4 + (i * 2)).append(" 0 R ");
        }
        return "<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>";
    }

    private static String contentStream(List<String> lines) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT\n/F1 10 Tf\n14 TL\n50 760 Td\n");
        for (String line : lines) {
            sb.append('(').append(escape(line)).append(") Tj\nT*\n");
        }
        sb.append("ET");
        return sb.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String ascii = value.replaceAll("[^\\x20-\\x7E]", " ");
        return ascii.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static byte[] assemble(List<byte[]> objects) {
        StringBuilder sb = new StringBuilder();
        List<Integer> offsets = new ArrayList<>();
        sb.append("%PDF-1.4\n");
        for (int i = 0; i < objects.size(); i++) {
            offsets.add(sb.length());
            sb.append(i + 1).append(" 0 obj\n")
                    .append(new String(objects.get(i), StandardCharsets.US_ASCII))
                    .append("\nendobj\n");
        }

        int xrefOffset = sb.length();
        sb.append("xref\n0 ").append(objects.size() + 1).append('\n');
        sb.append("0000000000 65535 f \n");
        for (int offset : offsets) {
            sb.append(String.format("%010d 00000 n \n", offset));
        }
        sb.append("trailer\n<< /Size ").append(objects.size() + 1).append(" /Root 1 0 R >>\n");
        sb.append("startxref\n").append(xrefOffset).append("\n%%EOF");
        return ascii(sb.toString());
    }

    private static byte[] ascii(String value) {
        return value.getBytes(StandardCharsets.US_ASCII);
    }
}
