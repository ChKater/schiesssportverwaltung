package de.schiesssportverwaltung.ui;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import org.controlsfx.control.CheckListView;

import de.schiesssportverwaltung.model.AgeGroup;
import de.schiesssportverwaltung.model.Season;
import de.schiesssportverwaltung.pdf.PdfSection;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Asks which parts of the season should be in the PDF. */
public class PdfSelectionDialog extends Dialog<PdfSelectionDialog.Selection> {

	public record Selection(List<PdfSection> sections, List<Integer> weeks) {
	}

	public PdfSelectionDialog(Season season) {
		ObservableList<PdfSection> available = FXCollections.observableArrayList(PdfSection.values());
		if (Arrays.stream(AgeGroup.values()).allMatch(group -> season.getScores(group).isEmpty())) {
			available.remove(PdfSection.PERSONAL_SCORES);
		}
		CheckListView<PdfSection> sections = new CheckListView<>(available);
		sections.getCheckModel().checkAll();
		sections.setMaxHeight(80);
		CheckListView<Integer> weeks = new CheckListView<>(
				FXCollections.observableArrayList(IntStream.rangeClosed(1, season.getMaxWeek()).boxed().toList()));
		Label label = new Label("Wettkampfwochen");
		label.setPadding(new Insets(10, 0, 3, 0));

		setTitle("Welche Dokumente sollen in das PDF?");
		// with a fixed size JavaFX shows an empty window on some Linux desktops
		setResizable(true);
		getDialogPane().setContent(new VBox(sections, label, weeks));
		getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

		ObservableList<PdfSection> checkedSections = sections.getCheckModel().getCheckedItems();
		ObservableList<Integer> checkedWeeks = weeks.getCheckModel().getCheckedItems();
		getDialogPane().lookupButton(ButtonType.OK).disableProperty()
				.bind(Bindings.isEmpty(checkedSections).and(Bindings.isEmpty(checkedWeeks)));
		setResultConverter(button -> button == ButtonType.OK
				? new Selection(List.copyOf(checkedSections), List.copyOf(checkedWeeks))
				: null);
	}
}
