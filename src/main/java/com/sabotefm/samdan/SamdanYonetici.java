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

public class SamdanYonetici {

    public static void showYonetici(WindowBasedTextGUI gui) {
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
		
		BasicWindow window = new BasicWindow("Şamdan - Yönetici Sayfası");
		window.setHints(Arrays.asList(Window.Hint.CENTERED));
		window.setTheme(customTheme);

		Panel mainPanel = new Panel(new GridLayout(1));
		
		//Kitap Ödünç Verme
		Panel kitapOduncVerPanel = new Panel(new GridLayout(3));            
		TextBox kitapISBNOduncTextBox = new TextBox(new TerminalSize(40, 1));
		kitapISBNOduncTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOduncVerPanel.addComponent(kitapISBNOduncTextBox.withBorder(Borders.singleLine("ISBN")));
		
		TextBox kullaniciAdiOduncTextBox = new TextBox(new TerminalSize(40, 1));
		kullaniciAdiOduncTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9_ -]{0,30}$"));
		kitapOduncVerPanel.addComponent(kullaniciAdiOduncTextBox.withBorder(Borders.singleLine("Kullanıcı Adı")));
		
		TextBox kutuphaneNumarasiOduncTextBox = new TextBox(new TerminalSize(40, 1));
		kutuphaneNumarasiOduncTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOduncVerPanel.addComponent(kutuphaneNumarasiOduncTextBox.withBorder(Borders.singleLine("Kütüphane Numarası")));
		
		kitapOduncVerPanel.addComponent(new Button("Ödünç Ver", () -> {
			SamdanMechanic.markBookAsBorrowed(gui, kitapISBNOduncTextBox.getTextOrDefault("0"), kullaniciAdiOduncTextBox.getTextOrDefault("0"), kutuphaneNumarasiOduncTextBox.getTextOrDefault("0"));
		}));
		
		//Kitap İade Alma
		Panel kitapIadeVerPanel = new Panel(new GridLayout(3));            
		TextBox kitapISBNIadeTextBox = new TextBox(new TerminalSize(40, 1));
		kitapISBNIadeTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapIadeVerPanel.addComponent(kitapISBNIadeTextBox.withBorder(Borders.singleLine("ISBN")));
		
		TextBox kullaniciAdiIadeTextBox = new TextBox(new TerminalSize(40, 1));
		kullaniciAdiIadeTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9_ -]{0,30}$"));
		kitapIadeVerPanel.addComponent(kullaniciAdiIadeTextBox.withBorder(Borders.singleLine("Kullanıcı Adı")));
		
		TextBox kutuphaneNumarasiIadeTextBox = new TextBox(new TerminalSize(40, 1));
		kutuphaneNumarasiIadeTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapIadeVerPanel.addComponent(kutuphaneNumarasiIadeTextBox.withBorder(Borders.singleLine("Kütüphane Numarası")));
		
		kitapIadeVerPanel.addComponent(new Button("İade Al", () -> {
			SamdanMechanic.returnBook(gui, kitapISBNIadeTextBox.getTextOrDefault("0"), kullaniciAdiIadeTextBox.getTextOrDefault("0"), kutuphaneNumarasiIadeTextBox.getTextOrDefault("0"));
		}));
		
		//Kitap Ekleme Text Box
		//kitapISBN, kitapAdi, kitapTuru, kitapSayfaSayisi, kitapCikisYili, kitapBaskiSayisi
		Panel kitapOzellikleriPanel = new Panel(new GridLayout(3));
		
		TextBox kitapISBNTextBox = new TextBox(new TerminalSize(40, 1));
		kitapISBNTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOzellikleriPanel.addComponent(kitapISBNTextBox.withBorder(Borders.singleLine("ISBN")));
		
		TextBox kitapAdiTextBox = new TextBox(new TerminalSize(40, 1));
		kitapAdiTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9_ ?'ıüğşçö-]{0,30}$"));
		kitapOzellikleriPanel.addComponent(kitapAdiTextBox.withBorder(Borders.singleLine("Kitap Adı")));
		
		
		Panel kitapTuruPanel = new Panel(new GridLayout(1));
		kitapTuruPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
			
		//Kitap Türü Combo Box
		new Label("Kitap Türü: ").addTo(kitapTuruPanel);
		ComboBox<String> kitapTuruComboBox = new ComboBox<String>();
		kitapTuruComboBox.addItem("Tarih");
		kitapTuruComboBox.addItem("Bilimkurgu");
		kitapTuruComboBox.addItem("İş Kitapları");
		kitapTuruComboBox.addItem("Dil Öğrenimi");
		kitapTuruComboBox.addItem("Çocuk");
		kitapTuruComboBox.addItem("Macera");
		kitapTuruComboBox.addItem("Gizem");
		kitapTuruComboBox.addItem("Korku");
		kitapTuruComboBox.addItem("Romantizm");
		kitapTuruComboBox.addItem("Grafik Roman");
		kitapTuruComboBox.addItem("Biyografi");
		kitapTuruComboBox.addItem("Otobiyografi");
		kitapTuruComboBox.addItem("Yemek");
		kitapTuruComboBox.addItem("Şiir");
		kitapTuruComboBox.addItem("Kılavuz");
		kitapTuruComboBox.addItem("Seyahat");
		kitapTuruComboBox.addItem("Albüm");
		kitapTuruComboBox.addItem("Deneme");
		kitapTuruComboBox.addItem("Bilim");
		String kitapTurleri[] = {"Tarih", "Bilimkurgu", "İş Kitapları", "Dil Öğrenimi", "Çocuk", "Macera", "Gizem", "Korku", "Romantizm", "Grafik Roman", "Biyografi", "Otobiyografi", "Yemek", "Şiir", "Kılavuz", "Seyahat", "Albüm", "Deneme", "Bilim"};
		kitapTuruPanel.addComponent(kitapTuruComboBox);
		
		kitapOzellikleriPanel.addComponent(kitapTuruPanel);
		
		TextBox kitapSayfaSayisiTextBox = new TextBox(new TerminalSize(40, 1));
		kitapSayfaSayisiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,10}$"));
		kitapOzellikleriPanel.addComponent(kitapSayfaSayisiTextBox.withBorder(Borders.singleLine("Sayfa Sayısı")));
		
		TextBox kitapCikisYiliTextBox = new TextBox(new TerminalSize(40, 1));
		kitapCikisYiliTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,4}$"));
		kitapOzellikleriPanel.addComponent(kitapCikisYiliTextBox.withBorder(Borders.singleLine("Çıkış Yılı")));
		
		TextBox kitapBaskiSayisiTextBox = new TextBox(new TerminalSize(40, 1));
		kitapBaskiSayisiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,5}$"));
		kitapOzellikleriPanel.addComponent(kitapBaskiSayisiTextBox.withBorder(Borders.singleLine("Baskı Sayısı")));
		
		TextBox yazarNumarasiTextBox = new TextBox(new TerminalSize(40, 1));
		yazarNumarasiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOzellikleriPanel.addComponent(yazarNumarasiTextBox.withBorder(Borders.singleLine("Yazar Numarası")));
		
		TextBox yayineviNumarasiTextBox = new TextBox(new TerminalSize(40, 1));
		yayineviNumarasiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOzellikleriPanel.addComponent(yayineviNumarasiTextBox.withBorder(Borders.singleLine("Yayınevi Numarası")));
		
		TextBox kutuphaneNumarasiTextBox = new TextBox(new TerminalSize(40, 1));
		kutuphaneNumarasiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,13}$"));
		kitapOzellikleriPanel.addComponent(kutuphaneNumarasiTextBox.withBorder(Borders.singleLine("Kütüphane Numarası")));
		
		TextBox eklenecekKitapSayisiTextBox = new TextBox(new TerminalSize(40, 1));
		eklenecekKitapSayisiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,5}$"));
		kitapOzellikleriPanel.addComponent(eklenecekKitapSayisiTextBox.withBorder(Borders.singleLine("Eklenecek Kitap Sayısı")));
		
		//Yeni Kitap Ekle Butonu
		kitapOzellikleriPanel.addComponent(new Button("Ekle/Düzenle", () -> {
			int seciliKitapTuru = kitapTuruComboBox.getSelectedIndex();
			String secilmisKitapTuru = kitapTurleri[seciliKitapTuru];
			SamdanMechanic.addNewBook(gui, kitapISBNTextBox.getTextOrDefault("0"), kitapAdiTextBox.getTextOrDefault("0"), secilmisKitapTuru, kitapSayfaSayisiTextBox.getTextOrDefault("0"), kitapCikisYiliTextBox.getTextOrDefault("0"), kitapBaskiSayisiTextBox.getTextOrDefault("0"), yazarNumarasiTextBox.getTextOrDefault("0"), yayineviNumarasiTextBox.getTextOrDefault("0"), kutuphaneNumarasiTextBox.getTextOrDefault("0"), eklenecekKitapSayisiTextBox.getTextOrDefault("0"));
			}));
		
		
		
		//Kullanıcı Ekleme Text Box
		//kullaniciAdi, gercekAdi, sifre, yetkiSeviyesi, okurYasi, TCNO
		Panel kullanıcıOzellikleriPanel = new Panel(new GridLayout(3));
		
		TextBox kullaniciAdiTextBox = new TextBox(new TerminalSize(40, 1));
		kullaniciAdiTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9_ -]{0,30}$"));
		kullanıcıOzellikleriPanel.addComponent(kullaniciAdiTextBox.withBorder(Borders.singleLine("Kullanıcı Adı")));
		
		TextBox gercekAdiTextBox = new TextBox(new TerminalSize(40, 1));
		gercekAdiTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9 'ıüğşçö-]{0,30}$"));
		kullanıcıOzellikleriPanel.addComponent(gercekAdiTextBox.withBorder(Borders.singleLine("Gerçek Ad")));
		
		TextBox sifreTextBox = new TextBox(new TerminalSize(40, 1));
		sifreTextBox.setValidationPattern(Pattern.compile("^[a-zA-Z0-9_ ]{0,30}$"));
		kullanıcıOzellikleriPanel.addComponent(sifreTextBox.withBorder(Borders.singleLine("Şifre")));
		
		
		
		Panel yetkiSeviyesiPanel = new Panel(new GridLayout(1));
		yetkiSeviyesiPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
			
		//Yetki Seviyesi Combo Box
		new Label("Yetki Seviyesi: ").addTo(yetkiSeviyesiPanel);
		ComboBox<String> yetkiSeviyeleriComboBox = new ComboBox<String>();
		yetkiSeviyeleriComboBox.addItem("Okur");
		yetkiSeviyeleriComboBox.addItem("Gorevli");
		String yetkiSeviyeleri[] = {"Okur", "Gorevli"};
		yetkiSeviyesiPanel.addComponent(yetkiSeviyeleriComboBox);
		
		kullanıcıOzellikleriPanel.addComponent(yetkiSeviyesiPanel);
		
		
		TextBox okurYasiTextBox = new TextBox(new TerminalSize(40, 1));
		okurYasiTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,10}$"));
		kullanıcıOzellikleriPanel.addComponent(okurYasiTextBox.withBorder(Borders.singleLine("Okur Yaşı")));
		
		TextBox TCNOTextBox = new TextBox(new TerminalSize(40, 1));
		TCNOTextBox.setValidationPattern(Pattern.compile("^[0-9]{0,11}$"));
		kullanıcıOzellikleriPanel.addComponent(TCNOTextBox.withBorder(Borders.singleLine("T.C. NO")));
		
		//Yeni Kullanıcı Ekle Butonu
		kullanıcıOzellikleriPanel.addComponent(new Button("Ekle/Düzenle", () -> {
			int seciliYetkiSeviyesi = yetkiSeviyeleriComboBox.getSelectedIndex();
			String secilmisYetkiSeviyesi = yetkiSeviyeleri[seciliYetkiSeviyesi];
			SamdanMechanic.addNewUser(gui, kullaniciAdiTextBox.getTextOrDefault("0"), gercekAdiTextBox.getTextOrDefault("0"), sifreTextBox.getTextOrDefault("0"), secilmisYetkiSeviyesi, okurYasiTextBox.getTextOrDefault("0"), TCNOTextBox.getTextOrDefault("0"));
			}));
			
		new Label("Kitap Ödünç Ver: ").addTo(mainPanel);
		mainPanel.addComponent(kitapOduncVerPanel);
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		new Label("Kitap İadesi Al: ").addTo(mainPanel);
		mainPanel.addComponent(kitapIadeVerPanel);
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		new Label("Kitap Ekle/Düzenle: ").addTo(mainPanel);
		mainPanel.addComponent(kitapOzellikleriPanel);
		mainPanel.addComponent(new Separator(Direction.HORIZONTAL).setLayoutData(GridLayout.createHorizontallyFilledLayoutData(2)));
		new Label("Kullanıcı Ekle/Düzenle: ").addTo(mainPanel);
		mainPanel.addComponent(kullanıcıOzellikleriPanel);
		
		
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
