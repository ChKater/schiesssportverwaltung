package de.schiesssportverwaltung.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;

/** Rows of a table with this model cannot be selected. */
final class NoSelectionModel<S> extends TableView.TableViewSelectionModel<S> {

	private NoSelectionModel(TableView<S> table) {
		super(table);
		setSelectedIndex(-1);
		setSelectedItem(null);
	}

	static <S> void install(TableView<S> table) {
		table.setSelectionModel(new NoSelectionModel<>(table));
	}

	@Override
	public ObservableList<Integer> getSelectedIndices() {
		return FXCollections.emptyObservableList();
	}

	@Override
	public ObservableList<S> getSelectedItems() {
		return FXCollections.emptyObservableList();
	}

	@Override
	@SuppressWarnings("rawtypes") // defined like this in the superclass
	public ObservableList<TablePosition> getSelectedCells() {
		return FXCollections.emptyObservableList();
	}

	@Override
	public boolean isEmpty() {
		return true;
	}

	@Override
	public boolean isSelected(int index) {
		return false;
	}

	@Override
	public boolean isSelected(int row, TableColumn<S, ?> column) {
		return false;
	}

	@Override
	public void select(int index) {
	}

	@Override
	public void select(S item) {
	}

	@Override
	public void select(int row, TableColumn<S, ?> column) {
	}

	@Override
	public void selectAll() {
	}

	@Override
	public void selectIndices(int index, int... indices) {
	}

	@Override
	public void selectFirst() {
	}

	@Override
	public void selectLast() {
	}

	@Override
	public void selectNext() {
	}

	@Override
	public void selectPrevious() {
	}

	@Override
	public void selectLeftCell() {
	}

	@Override
	public void selectRightCell() {
	}

	@Override
	public void selectAboveCell() {
	}

	@Override
	public void selectBelowCell() {
	}

	@Override
	public void clearAndSelect(int index) {
	}

	@Override
	public void clearAndSelect(int row, TableColumn<S, ?> column) {
	}

	@Override
	public void clearSelection() {
	}

	@Override
	public void clearSelection(int index) {
	}

	@Override
	public void clearSelection(int row, TableColumn<S, ?> column) {
	}
}
