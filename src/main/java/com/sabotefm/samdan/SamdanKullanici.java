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

public class SamdanKullanici {

    public static void showKullanici(WindowBasedTextGUI gui) {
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
		
		BasicWindow window = new BasicWindow("Şamdan - Kullanıcı Sayfası");
		window.setHints(Arrays.asList(Window.Hint.CENTERED));
		window.setTheme(customTheme);

		Panel mainPanel = new Panel(new GridLayout(1));
		
		new Label("Kullanıcı Adı: " + SamdanMechanic.getUserName()).addTo(mainPanel);
		new Label("Gerçek Ad: " + SamdanMechanic.getRealName(gui, SamdanMechanic.getUserName())).addTo(mainPanel);
		new Label("Yetki: " + SamdanMechanic.getAuthorization()).addTo(mainPanel);
		
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		
		Table<String> ratingsTable = new Table<>("[ ]", "Kitap Adı", "Puan", "Değerlendirme");
		ratingsTable.setVisibleRows(10);
		TableModel<String> tableModel = ratingsTable.getTableModel();

		// Track the explicitly selected row index (-1 means none selected yet)
		final int[] confirmedSelectedRow = {-1};

		// Helper to load and format table data with the [ ] selection column
		Runnable loadAndFormatArchive = () -> {
			tableModel.clear();
			Table<String> tempTable = new Table<>("Kitap Adı", "Puan", "Değerlendirme");
			SamdanMechanic.loadRatingsTableForUsers(gui, tempTable.getTableModel());
			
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
		
		// Helper lambda to fetch the currently confirmed selected book's name
		java.util.function.Supplier<String> getSelectedBookName = () -> {
			// If nothing was explicitly selected via Enter, fall back to current highlight if valid
			if (confirmedSelectedRow[0] == -1 && ratingsTable.getSelectedRow() >= 0) {
				confirmedSelectedRow[0] = ratingsTable.getSelectedRow();
				updateSelectionIndicators.run();
			}
			
			if (confirmedSelectedRow[0] >= 0 && tableModel.getRowCount() > confirmedSelectedRow[0]) {
				return tableModel.getCell(1, confirmedSelectedRow[0]);
			}
			return null;
		};
		
		updateSelectionIndicators.run();
		
		mainPanel.addComponent(ratingsTable.withBorder(Borders.singleLine("Değerlendirmeler")));
		
		mainPanel.addComponent(new Button("Değerlendirmeyi düzenle", () -> {
			gui.removeWindow(window);
			SamdanDegerlendirmeler.showDegerlendirmeler(gui, SamdanMechanic.getISBN(gui,getSelectedBookName.get()));
			gui.addWindow(window);
		}));
		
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
