package com.sabotefm.samdan;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.SimpleTheme;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.gui2.table.TableModel;
import com.googlecode.lanterna.gui2.Direction.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class SamdanKitap {

    public static void showKitap(WindowBasedTextGUI gui, String selectedIsbn, String selectedLibraryNumber) {
		SimpleTheme customTheme = SimpleTheme.makeTheme(
			true,
			TextColor.ANSI.YELLOW_BRIGHT,
			TextColor.ANSI.BLACK,
			TextColor.ANSI.WHITE,
			TextColor.ANSI.CYAN,
			TextColor.ANSI.WHITE,
			TextColor.ANSI.BLACK_BRIGHT,
			TextColor.ANSI.MAGENTA
		);
		
		TextColor araplanRengi = new TextColor.RGB(255, 90, 90);
		
		BasicWindow window = new BasicWindow("Şamdan - Kitap Sayfası");
		window.setHints(Arrays.asList(Window.Hint.CENTERED));
		window.setTheme(customTheme);

		Panel mainPanel = new Panel(new GridLayout(1));
		
		Panel informationPanel = new Panel();
		informationPanel.setLayoutManager(new GridLayout(2));
		
		Panel firstPanel = new Panel();
		firstPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Kitap Adı").addTo(firstPanel);
		new Label(SamdanMechanic.getBookName(gui, selectedIsbn)).addTo(firstPanel);
		firstPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel seventhPanel = new Panel();
		seventhPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Tür").addTo(seventhPanel);
		new Label(SamdanMechanic.getTypeName(gui, selectedIsbn)).addTo(seventhPanel);
		seventhPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel fourthPanel = new Panel();
		fourthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Yazar").addTo(fourthPanel);
		new Label(SamdanMechanic.getWriterName(gui, selectedIsbn)).addTo(fourthPanel);
		fourthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel ninthPanel = new Panel();
		ninthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Yazar Numarası").addTo(ninthPanel);
		new Label(SamdanMechanic.getWriterNumber(gui, selectedIsbn)).addTo(ninthPanel);
		ninthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel fifthPanel = new Panel();
		fifthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Yayınevi").addTo(fifthPanel);
		new Label(SamdanMechanic.getPublisherName(gui, selectedIsbn)).addTo(fifthPanel);
		fifthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel tenthPanel = new Panel();
		tenthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Yayınevi Numarası").addTo(tenthPanel);
		new Label(SamdanMechanic.getPublisherNumber(gui, selectedIsbn)).addTo(tenthPanel);
		tenthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel secondPanel = new Panel();
		secondPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Basım Tarihi").addTo(secondPanel);
		new Label(SamdanMechanic.getReleaseDate(gui, selectedIsbn)).addTo(secondPanel);
		secondPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel thirdPanel = new Panel();
		thirdPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Baskı Sayısı").addTo(thirdPanel);
		new Label(SamdanMechanic.getNumberOfPrint(gui, selectedIsbn)).addTo(thirdPanel);
		thirdPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel eighthPanel = new Panel();
		eighthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Sayfa Sayısı").addTo(eighthPanel);
		new Label(SamdanMechanic.getPageCount(gui, selectedIsbn)).addTo(eighthPanel);
		eighthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel sixthPanel = new Panel();
		sixthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Kütüphane").addTo(sixthPanel);
		new Label(SamdanMechanic.getLibraryName(gui, selectedIsbn, SamdanMechanic.getCopyNumber(gui, selectedIsbn, selectedLibraryNumber))).addTo(sixthPanel);
		sixthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel eleventhPanel = new Panel();
		eleventhPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Kütüphane Numarası").addTo(eleventhPanel);
		new Label(SamdanMechanic.getLibraryNumber(gui, selectedIsbn, SamdanMechanic.getCopyNumber(gui, selectedIsbn, selectedLibraryNumber))).addTo(eleventhPanel);
		eleventhPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		Panel twelvthPanel = new Panel();
		twelvthPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
		new Label("Kütüphane Konumu").addTo(twelvthPanel);
		new Label(SamdanMechanic.getLibraryLocation(gui, selectedIsbn, SamdanMechanic.getCopyNumber(gui, selectedIsbn, selectedLibraryNumber))).addTo(twelvthPanel);
		twelvthPanel.addComponent(new Separator(Direction.HORIZONTAL));
		
		informationPanel.addComponent(firstPanel);
		informationPanel.addComponent(seventhPanel);
		informationPanel.addComponent(eighthPanel);
		informationPanel.addComponent(secondPanel);
		informationPanel.addComponent(thirdPanel);
		informationPanel.addComponent(fourthPanel);
		informationPanel.addComponent(ninthPanel);
		informationPanel.addComponent(fifthPanel);
		informationPanel.addComponent(tenthPanel);
		informationPanel.addComponent(sixthPanel);
		informationPanel.addComponent(eleventhPanel);
		informationPanel.addComponent(twelvthPanel);
		
		mainPanel.addComponent(informationPanel);
		
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
			
		
		
		Table<String> ratingsTable = new Table<>("[ ]", "Kitap Adı", "Kütüphane Adı", "Ariyetçinin Gerçek Adı", "Ariyetçinin Kullanıcı Adı");
		ratingsTable.setVisibleRows(6);
		TableModel<String> tableModel = ratingsTable.getTableModel();

		// Track the explicitly selected row index (-1 means none selected yet)
		final int[] confirmedSelectedRow = {-1};

		// Helper to load and format table data with the [ ] selection column
		Runnable loadAndFormatArchive = () -> {
			tableModel.clear();
			Table<String> tempTable = new Table<>("Kitap Adı", "Kütüphane Adı", "Ariyetçinin Gerçek Adı", "Ariyetçinin Kullanıcı Adı");
			SamdanMechanic.getWhoBorrowed(gui, tempTable.getTableModel(), selectedIsbn, selectedLibraryNumber);
			
			for (int i = 0; i < tempTable.getTableModel().getRowCount(); i++) {
				List<String> srcRow = tempTable.getTableModel().getRow(i);
				List<String> newRow = new ArrayList<>();
				newRow.add("[ ]");
				newRow.addAll(srcRow);
				tableModel.addRow(newRow.toArray(new String[0]));
			}
			confirmedSelectedRow[0] = -1;
		};

		loadAndFormatArchive.run();

		// Helper to update selection indicators based on the confirmed selection
		Runnable updateSelectionIndicators = () -> {
			int currentHighlight = ratingsTable.getSelectedRow();
			// If the user hits enter or explicitly interacts, we can lock in the highlighted row
			if (currentHighlight >= 0) {
				confirmedSelectedRow[0] = currentHighlight;
			}

			for (int i = 0; i < tableModel.getRowCount(); i++) {
				String indicator = (i == confirmedSelectedRow[0] && confirmedSelectedRow[0] >= 0) ? "[*]" : "[ ]";
				if (tableModel.getColumnCount() > 0) {
					tableModel.setCell(0, i, indicator);
				}
			}
		};

		// When user presses Enter or triggers selection action on a row
		ratingsTable.setSelectAction(() -> {
			int currentHighlight = ratingsTable.getSelectedRow();
			if (currentHighlight >= 0) {
				confirmedSelectedRow[0] = currentHighlight;
				updateSelectionIndicators.run();
			}
		});
		
		updateSelectionIndicators.run();
		
		mainPanel.addComponent(ratingsTable.withBorder(Borders.singleLine("Kitabı Ariyeten Alanlar Tablosu")));
		
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		
		
		
		//Zemin Panel
		Panel zeminPanel = new Panel(new GridLayout(1));
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		zeminPanel.addComponent(new Button("Geri Gel", () -> {
			gui.removeWindow(window);
			SamdanDashboard.showDashboard(gui);
			gui.addWindow(window);
		}));
		mainPanel.addComponent(zeminPanel);

		window.setComponent(mainPanel);
		gui.addWindowAndWait(window);
    }
}
