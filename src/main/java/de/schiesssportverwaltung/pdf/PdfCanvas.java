package de.schiesssportverwaltung.pdf;

import java.io.IOException;
import java.nio.file.Path;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

/**
 * Draws on the current page. The origin is the lower left corner; {@code y} is the base line of the current text line
 * and moves down while drawing.
 */
final class PdfCanvas implements AutoCloseable {

	static final float LEFT = 72;
	static final int TEXT_SIZE = 9;
	static final int LINE_HEIGHT = 11;
	private static final float RIGHT_BORDER = 37;
	private static final float BOTTOM = 25;

	private final PDDocument document = new PDDocument();
	private final PDFont normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
	private final PDFont bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

	private PDRectangle size;
	private PDPageContentStream content;
	float y;

	void newPage(boolean landscape) throws IOException {
		size = landscape ? new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()) : PDRectangle.A4;
		newPage();
	}

	private void newPage() throws IOException {
		closePage();
		PDPage page = new PDPage(size);
		document.addPage(page);
		content = new PDPageContentStream(document, page);
		y = size.getHeight() - BOTTOM;
	}

	/** Continues on a new page if there is less space than required. */
	boolean ensureSpace(float height) throws IOException {
		if (y - height >= BOTTOM) {
			return false;
		}
		newPage();
		return true;
	}

	float height() {
		return size.getHeight();
	}

	float right() {
		return size.getWidth() - RIGHT_BORDER;
	}

	float width(String text) throws IOException {
		return width(normal, TEXT_SIZE, text);
	}

	float boldWidth(String text) throws IOException {
		return width(bold, TEXT_SIZE, text);
	}

	private static float width(PDFont font, int fontSize, String text) throws IOException {
		return font.getStringWidth(PdfText.encodable(text)) / 1000 * fontSize;
	}

	void text(String text, float x) throws IOException {
		text(text, x, y, TEXT_SIZE);
	}

	void text(String text, float x, float baseLine, int fontSize) throws IOException {
		draw(normal, text, x, baseLine, fontSize);
	}

	void boldText(String text, float x) throws IOException {
		draw(bold, text, x, y, TEXT_SIZE);
	}

	void boldTextCentered(String text) throws IOException {
		boldText(text, LEFT + (right() - LEFT) / 2 - boldWidth(text) / 2);
	}

	void textRightAligned(String text, int fontSize) throws IOException {
		text(text, right() - width(normal, fontSize, text), y, fontSize);
	}

	private void draw(PDFont font, String text, float x, float baseLine, int fontSize) throws IOException {
		if (text.isEmpty()) {
			return;
		}
		content.beginText();
		content.setFont(font, fontSize);
		content.newLineAtOffset(x, baseLine);
		content.showText(PdfText.encodable(text));
		content.endText();
	}

	/** Vertical line at the height of the current text line. */
	void verticalLine(float x) throws IOException {
		line(x, y + LINE_HEIGHT, x, y - LINE_HEIGHT / 2);
	}

	void lineAbove(float right) throws IOException {
		line(LEFT, y + LINE_HEIGHT, right, y + LINE_HEIGHT);
	}

	void lineBelow(float right) throws IOException {
		line(LEFT, y - LINE_HEIGHT / 2, right, y - LINE_HEIGHT / 2);
	}

	private void line(float fromX, float fromY, float toX, float toY) throws IOException {
		content.moveTo(fromX, fromY);
		content.lineTo(toX, toY);
		content.stroke();
	}

	PDImageXObject loadJpeg(byte[] data) throws IOException {
		return PDImageXObject.createFromByteArray(document, data, null);
	}

	void image(PDImageXObject image, float x, float bottom, float width, float height) throws IOException {
		content.drawImage(image, x, bottom, width, height);
	}

	void save(Path file) throws IOException {
		closePage();
		document.save(file.toFile());
	}

	private void closePage() throws IOException {
		if (content != null) {
			content.close();
			content = null;
		}
	}

	@Override
	public void close() throws IOException {
		closePage();
		document.close();
	}
}
