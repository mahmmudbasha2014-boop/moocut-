package com.mahmoud.sawti;

import java.util.ArrayList;
import java.util.List;

/** Splits text into pieces the cloning model can handle (it has a length limit). */
public final class Chunker {

    public static List<String> split(String text, int max) {
        List<String> out = new ArrayList<String>();
        if (text == null) return out;
        text = text.replace("\r", "\n").trim();
        if (text.isEmpty()) return out;

        String[] paragraphs = text.split("\n+");
        for (String p : paragraphs) {
            p = p.trim();
            if (p.isEmpty()) continue;
            List<String> sentences = new ArrayList<String>();
            StringBuilder cur = new StringBuilder();
            for (int i = 0; i < p.length(); i++) {
                char c = p.charAt(i);
                cur.append(c);
                boolean end = c == '.' || c == '!' || c == '?' || c == '؟' || c == '…' || c == '،' || c == '؛' || c == ':';
                if (end && cur.length() > 40) {
                    sentences.add(cur.toString().trim());
                    cur.setLength(0);
                }
            }
            if (cur.toString().trim().length() > 0) sentences.add(cur.toString().trim());

            StringBuilder piece = new StringBuilder();
            for (String s : sentences) {
                if (s.length() > max) {
                    if (piece.length() > 0) { out.add(piece.toString().trim()); piece.setLength(0); }
                    for (String part : hardSplit(s, max)) out.add(part);
                    continue;
                }
                if (piece.length() + s.length() + 1 > max && piece.length() > 0) {
                    out.add(piece.toString().trim());
                    piece.setLength(0);
                }
                if (piece.length() > 0) piece.append(' ');
                piece.append(s);
            }
            if (piece.toString().trim().length() > 0) out.add(piece.toString().trim());
        }
        return out;
    }

    private static List<String> hardSplit(String s, int max) {
        List<String> parts = new ArrayList<String>();
        String rest = s.trim();
        while (rest.length() > max) {
            int cut = rest.lastIndexOf(' ', max);
            if (cut < max / 2) cut = max;
            parts.add(rest.substring(0, cut).trim());
            rest = rest.substring(cut).trim();
        }
        if (rest.length() > 0) parts.add(rest);
        return parts;
    }
}
