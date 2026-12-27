package de.schiesssportverwaltung.pdf;

import java.text.Normalizer;

import org.apache.pdfbox.pdmodel.font.encoding.GlyphList;
import org.apache.pdfbox.pdmodel.font.encoding.WinAnsiEncoding;

/** The standard PDF fonts only support WinAnsi; PDFBox throws an exception for every other character. */
final class PdfText {

	private PdfText() {
	}

	static String encodable(String text) {
		StringBuilder result = new StringBuilder(text.length());
		Normalizer.normalize(text, Normalizer.Form.NFC).codePoints().forEach(c -> {
			if (isEncodable(c)) {
				result.appendCodePoint(c);
			} else if (c == '\t') {
				result.append(' ');
			} else if (!Character.isISOControl(c)) {
				int base = Normalizer.normalize(Character.toString(c), Normalizer.Form.NFD).codePointAt(0);
				result.appendCodePoint(isEncodable(base) ? base : '?');
			}
		});
		return result.toString();
	}

	private static boolean isEncodable(int codePoint) {
		return WinAnsiEncoding.INSTANCE.contains(GlyphList.getAdobeGlyphList().codePointToName(codePoint));
	}
}
