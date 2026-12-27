package de.schiesssportverwaltung.pdf;

import java.io.IOException;
import java.util.List;

/** Table with borders. If a page is full, it continues on the next one with a new header. */
final class PdfTable {

	static final int ROW_HEIGHT = PdfCanvas.LINE_HEIGHT + 4;
	private static final float PADDING = 5;

	/** @param lineOffset distance between the start of the next column and the line before it */
	record Column(String header, float width, boolean centered, float lineOffset) {

		static Column left(String header, float width) {
			return new Column(header, width, false, PADDING);
		}

		static Column centered(String header, float width) {
			return new Column(header, width, true, 0);
		}
	}

	private interface CellWriter {
		void write(String text, float x) throws IOException;
	}

	private interface CellWidth {
		float of(String text) throws IOException;
	}

	private final PdfCanvas canvas;
	private final List<Column> columns;

	PdfTable(PdfCanvas canvas, List<Column> columns) {
		this.canvas = canvas;
		this.columns = columns;
	}

	void draw(List<List<String>> rows) throws IOException {
		drawHeader();
		for (List<String> row : rows) {
			canvas.y -= ROW_HEIGHT;
			if (canvas.ensureSpace(0)) {
				drawHeader();
				canvas.y -= ROW_HEIGHT;
			}
			canvas.lineBelow(drawCells(row, canvas::text, canvas::width));
		}
	}

	private void drawHeader() throws IOException {
		float right = drawCells(columns.stream().map(Column::header).toList(), canvas::boldText, canvas::boldWidth);
		canvas.lineAbove(right);
		canvas.lineBelow(right);
	}

	private float drawCells(List<String> texts, CellWriter writer, CellWidth textWidth) throws IOException {
		float x = PdfCanvas.LEFT + PADDING;
		canvas.verticalLine(PdfCanvas.LEFT);
		for (int i = 0; i < columns.size(); i++) {
			Column column = columns.get(i);
			String text = texts.get(i);
			writer.write(text, column.centered ? x + column.width / 2 - textWidth.of(text) / 2 : x);
			x += column.width;
			canvas.verticalLine(x - column.lineOffset);
		}
		return x - columns.getLast().lineOffset;
	}
}
