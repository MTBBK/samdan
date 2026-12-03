package com.sabotefm.samdan;

import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogBuilder;
import com.googlecode.lanterna.gui2.table.TableModel;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import java.lang.Integer;

public class SamdanMechanic {

    // for database connection
    private static String databaseURL;
    private static String databaseUser;
    private static String databasePassword;
    private static Connection con;

    // for user information
    private static String userName;
    private static String authorisation;

    // Getters

    // UserName
    public static String getUserName() {
        return userName;
    }

    // Authorization
    public static String getAuthorization() {
        return authorisation;
    }
    
    // Real Name
    public static String getRealName(WindowBasedTextGUI gui, String kullaniciAdi) {
		try {
			establishConnection();

			String query = """
					SELECT gercekAdi
					FROM KULLANICI
					WHERE kullaniciAdi = ?
					LIMIT 1;""";

			try (PreparedStatement ps = con.prepareStatement(query)) {
				ps.setString(1, kullaniciAdi);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getString("gercekAdi");
					}
				}
			}
		} catch (SQLException e) {
			popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
		}

		return null;
	}

    // Book ISBN
    public static String getISBN(WindowBasedTextGUI gui, String kitapAdi) {
        try {
            establishConnection();

            String query = """
                    SELECT kitapISBN
                    FROM KITAP
                    WHERE kitapAdi = ?
                    LIMIT 1;""";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, kitapAdi);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("kitapISBN");
                    }
                }
            }
        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    // Book Informations
    // Book Name
    public static String getBookName(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "Osman Kuru'nun Hayatı";

        ResultSet rs = null;

        try {

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapAdi
                    FROM KITAP
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("kitapAdi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    public static String getWriterNumber(WindowBasedTextGUI gui, String selectedIsbn) {
        ResultSet rs = null;

        try {
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT yazarNumarasi
                    FROM YAZARI_OLMA
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("yazarNumarasi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    public static String getPublisherNumber(WindowBasedTextGUI gui, String selectedIsbn) {
        ResultSet rs = null;

        try {
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT yayineviNumarasi
                    FROM YAYINEVI_OLMA
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("yayineviNumarasi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }
    
    //Library Name
    public static String getLibraryName(WindowBasedTextGUI gui, String selectedIsbn, String kopyaNumarasi) {
		try {
			establishConnection();

			String query = """
					SELECT K.kutuphaneAdi
					FROM KUTUPHANE_BULUNMA KB
					INNER JOIN KUTUPHANE K ON KB.kutuphaneNumarasi = K.kutuphaneNumarasi
					WHERE KB.kitapISBN = ? AND KB.kopyaNumarasi = ?
					LIMIT 1;""";

			try (PreparedStatement ps = con.prepareStatement(query)) {
				ps.setString(1, selectedIsbn);
				ps.setString(2, kopyaNumarasi);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getString("kutuphaneAdi");
					}
				}
			}
		} catch (SQLException e) {
			popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
		}

		return null;
	}

	//Library Number from ISBN and kopyaNumarasi
	public static String getLibraryNumber(WindowBasedTextGUI gui, String selectedIsbn, String kopyaNumarasi) {
		try {
			establishConnection();

			String query = """
					SELECT kutuphaneNumarasi
					FROM KUTUPHANE_BULUNMA
					WHERE kitapISBN = ? AND kopyaNumarasi = ?
					LIMIT 1;""";

			try (PreparedStatement ps = con.prepareStatement(query)) {
				ps.setString(1, selectedIsbn);
				ps.setString(2, kopyaNumarasi);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getString("kutuphaneNumarasi");
					}
				}
			}
		} catch (SQLException e) {
			popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
		}

		return null;
	}
	
	
	//Library Number from kutuphaneAdi
	public static String getLibraryNumberFromLibraryName(WindowBasedTextGUI gui, String kutuphaneAdi) {
		try {
			establishConnection();
			String query = "SELECT kutuphaneNumarasi FROM KUTUPHANE WHERE kutuphaneAdi = ? LIMIT 1;";
			try (PreparedStatement ps = con.prepareStatement(query)) {
				ps.setString(1, kutuphaneAdi);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getString("kutuphaneNumarasi");
					}
				}
			}
		} catch (SQLException e) {
			popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
		}
		return "-";
	}

	//Library Location
	public static String getLibraryLocation(WindowBasedTextGUI gui, String selectedIsbn, String kopyaNumarasi) {
		try {
			establishConnection();

			String query = """
					SELECT K.kutuphaneKonumu
					FROM KUTUPHANE_BULUNMA KB
					INNER JOIN KUTUPHANE K ON KB.kutuphaneNumarasi = K.kutuphaneNumarasi
					WHERE KB.kitapISBN = ? AND KB.kopyaNumarasi = ?
					LIMIT 1;""";

			try (PreparedStatement ps = con.prepareStatement(query)) {
				ps.setString(1, selectedIsbn);
				ps.setString(2, kopyaNumarasi);

				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						return rs.getString("kutuphaneKonumu");
					}
				}
			}
		} catch (SQLException e) {
			popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
		}

		return null;
	}

    public static String getNumberOfPrint(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "Osman Kuru'nun Hayatı";

        ResultSet rs = null;

        try {

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapBaskiSayisi
                    FROM KITAP
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("kitapBaskiSayisi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    public static String getReleaseDate(WindowBasedTextGUI gui, String selectedIsbn) {
        ResultSet rs = null;

        try {

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapCikisYili
                    FROM KITAP
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("kitapCikisYili");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    // Writer Name
    public static String getWriterName(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "Melih Efe Tursun";

        ResultSet rs = null;

        try {

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT yazarAdi
                    FROM YAZAR Y, YAZARI_OLMA K
                    WHERE K.kitapISBN='""" + selectedIsbn + "' AND K.yazarNumarasi=Y.yazarNumarasi;";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("yazarAdi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    // Publisher Name
    public static String getPublisherName(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "Osman Kuru Yayınları";
        ResultSet rs = null;

        try {
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT yayineviAdi
                    FROM YAYINEVI_OLMA K, YAYINEVI Y
                    WHERE kitapISBN='""" + selectedIsbn + "' AND K.yayineviNumarasi=Y.yayineviNumarasi;";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("yayineviAdi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    // Book Type
    public static String getTypeName(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "Roman";
        ResultSet rs = null;

        try {
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapTuru
                    FROM KITAP K
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("kitapTuru");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;

    }

    // Page Count
    public static String getPageCount(WindowBasedTextGUI gui, String selectedIsbn) {
        // return "18";
        ResultSet rs = null;

        try {
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapSayfaSayisi
                    FROM KITAP K
                    WHERE kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);
            String answer = null;
            if (rs.next()) {
                answer = rs.getString("kitapSayfaSayisi");
            }
            rs.close();
            return answer;

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return null;
    }

    // Comment of a given user about given isbn's corresponding book
    public static String getComment(WindowBasedTextGUI gui, String selectedIsbn, String kullaniciAdi) {
        try {
            establishConnection();

            String query = """
                    SELECT degerlendirme
                    FROM DEGERLENDIRME
                    WHERE kitapISBN = ? AND kullaniciAdi = ?;""";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, selectedIsbn);
                ps.setString(2, kullaniciAdi);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("degerlendirme");
                    }
                }
            }
        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return "";
    }
    
    //O kütüphanedeki o ISBN numaralı kitap için herhangi bir kopya numarası
    public static String getCopyNumber(WindowBasedTextGUI gui, String selectedIsbn, String kutuphaneNumarasi) {
    try {
        establishConnection();

        String query = """
                SELECT KB.kopyaNumarasi
                FROM KUTUPHANE_BULUNMA KB
                INNER JOIN KUTUPHANE K ON KB.kutuphaneNumarasi = K.kutuphaneNumarasi
                WHERE KB.kitapISBN = ? AND K.kutuphaneNumarasi = ?
                ORDER BY KB.kopyaNumarasi ASC
                LIMIT 1;""";

        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, selectedIsbn);
            ps.setString(2, kutuphaneNumarasi);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("kopyaNumarasi");
                }
            }
        }
    } catch (SQLException e) {
        popUpMakerOK(gui, "Error: " + e.getSQLState(), e.getMessage());
    }

    return null;
}

    // Rating of a given user about given isbn's corresponding book
    public static int getRating(WindowBasedTextGUI gui, String selectedIsbn, String kullaniciAdi) {
        try {
            establishConnection();

            String query = """
                    SELECT puan
                    FROM DEGERLENDIRME
                    WHERE kitapISBN = ? AND kullaniciAdi = ?;""";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, selectedIsbn);
                ps.setString(2, kullaniciAdi);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("puan");
                    }
                }
            }
        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        return 1;
    }

    // Login
    public static void loginToSamdan(WindowBasedTextGUI gui, String username, String passWord) {

        userName = null;
        authorisation = null;

        String passAnswer = null;
        String authAnswer = null;

        try {
            ResultSet rs = null;
            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT sifre, yetkiSeviyesi
                    FROM KULLANICI K
                    WHERE kullaniciAdi='""" + username + "';";

            rs = stmt.executeQuery(query);

            if (!rs.next()) {
                // No matching user found
                popUpMakerOK(gui, "Error: Yanlis kullanici adi veya sifre",
                        "Yanlis kullanici adi veya sifre" + "\nKullanıcı: " + username + "Sifre: " + passWord);
            } else {
                passAnswer = rs.getString("sifre");
                authAnswer = rs.getString("yetkiSeviyesi");

                if (null == passAnswer) {
                    // throw error "wrong password or username"
                    popUpMakerOK(gui, "Error: Yanlis kullanici adi veya sifre", "Yanlis kullanici adi veya sifre");
                } else if (!passWord.equals(passAnswer)) {
                    // throw error "wrong password or username"
                    popUpMakerOK(gui, "Error: Yanlis kullanici adi veya sifre", "Yanlis kullanici adi veya sifre");
                } else if (null == authAnswer) {
                    // throw error "user's auth level couldn't be found"
                    popUpMakerOK(gui, "Error: Yetki seviyesi bulunamadi", "Yetki seviyesi bulunamadi");
                } else {
                    userName = username;
                    authorisation = authAnswer;
                    SamdanDashboard.showDashboard(gui);
                }
            }

            rs.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

    }

    // Send Ratings
    public static void saveRatings(WindowBasedTextGUI gui, String selectedIsbn, int points, String evalution) {
        try {
            ResultSet rs = null;

            establishConnection();

            Statement stmt = con.createStatement();

            String searchQuery = """
                    SELECT kullaniciAdi
                    FROM DEGERLENDIRME K
                    WHERE kitapISBN='""" + selectedIsbn + "' AND kullaniciAdi='" + userName + "';";
            ;
            rs = stmt.executeQuery(searchQuery);
            if (!rs.next()) {
                String insertQuery = """
                        INSERT INTO DEGERLENDIRME
                        VALUES ('""" + selectedIsbn + "', '" + userName + "', '" + evalution + "', '" + points + "');";
                stmt.executeUpdate(insertQuery);
            } else {
                String updateQuery = null;
                if (null == evalution) {
                    updateQuery = """
                            UPDATE DEGERLENDIRME
                            SET puan = '""" + points + "'" + """
                            WHERE kitapISBN='""" + selectedIsbn + "' AND kullaniciAdi='" + userName + "';";
                } else {
                    updateQuery = """
                            UPDATE DEGERLENDIRME
                            SET puan = '""" + points + "', degerlendirme = '" + evalution + "'" + """
                            WHERE kitapISBN='""" + selectedIsbn + "' AND kullaniciAdi='" + userName + "';";
                }
                stmt.executeUpdate(updateQuery);
            }
            rs.close();
            popUpMakerOK(gui, "Başarılı!", "Değerlendirmeniz başarıyla kaydedildi!");
        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }
    }

    // Load book table data
    public static void loadBookArchive(WindowBasedTextGUI gui, TableModel<String> tableModel) {
        tableModel.clear();

        try {
            ResultSet rs = null;

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT K.kitapISBN, K.kitapAdi, B.yazarAdi, Z.yayineviAdi, KP.kutuphaneAdi, K.kitapTuru, K.kitapSayfaSayisi
                    FROM (
                    	SELECT DISTINCT kitapISBN, kutuphaneNumarasi
                    	FROM KUTUPHANE_BULUNMA
                    	LIMIT 100
                    ) KB
                    INNER JOIN KITAP K ON K.kitapISBN = KB.kitapISBN
                    INNER JOIN YAZARI_OLMA Y ON K.kitapISBN = Y.kitapISBN
                    INNER JOIN YAZAR B ON B.yazarNumarasi = Y.yazarNumarasi
                    INNER JOIN YAYINEVI_OLMA X ON K.kitapISBN = X.kitapISBN
                    INNER JOIN YAYINEVI Z ON X.yayineviNumarasi = Z.yayineviNumarasi
                    INNER JOIN KUTUPHANE KP ON KB.kutuphaneNumarasi = KP.kutuphaneNumarasi;""";

            // GROUP BY makes program laggy

            rs = stmt.executeQuery(query);

            while (rs.next()) {
                String[] entry = new String[7];
                for (int i = 0; i < 7; i++) {
                    entry[i] = rs.getString(i + 1);
                }
                tableModel.addRow(entry[0], entry[1], entry[2], entry[3], entry[4], entry[5], entry[6]);
            }

            rs.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        /*
         * tableModel.addRow("978-975...", "Nutuk", "Mustafa Kemal Atatürk",
         * "Millî Eğitim", "Tarih", "550");
         * tableModel.addRow("978-973...", "Kürk Mantadolu Madonna", "Sabahattin Ali",
         * "Yapı Kredi", "Roman", "160");
         * tableModel.addRow("978-970...", "Saatleri Ayarlama Enstitüsü",
         * "Ahmet HamdiTanpınar", "Dergah", "Roman", "396");
         */
    }

    // Load ratings table data for users
    public static void loadRatingsTableForUsers(WindowBasedTextGUI gui, TableModel<String> tableModel) {
        tableModel.clear();

        try {
            ResultSet rs = null;

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT kitapAdi, puan, degerlendirme
                    FROM KITAP K
                    INNER JOIN DEGERLENDIRME Y ON K.kitapISBN=Y.kitapISBN
                    WHERE Y.kullaniciAdi='""" + userName + "'" + """
                    LIMIT 100;""";

            rs = stmt.executeQuery(query);

            while (rs.next()) {
                String[] entry = new String[3];
                for (int i = 0; i < 3; i++) {
                    entry[i] = rs.getString(i + 1);
                }
                tableModel.addRow(entry[0], entry[1] + "/10", entry[2]);
            }

            rs.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        // tableModel.addRow("Nutuk", "8/10", "Tarihiydi");
        // tableModel.addRow("Kestane Gürgen Palamut", "7/10", "Altı Yaprak Üstü
        // Bulut");
        // tableModel.addRow("Kürk Mantadolu Madonna", "6/10", "Sabahattin Aliliydi");
    }

    // Load ratings table data for a single book
    public static void loadRatingsTableForABook(WindowBasedTextGUI gui, TableModel<String> tableModel,
            String selectedIsbn) {
        tableModel.clear();

        try {
            ResultSet rs = null;

            establishConnection();

            Statement stmt = con.createStatement();

            String query = """
                    SELECT gercekAdi, puan, degerlendirme
                    FROM KITAP K
                    INNER JOIN DEGERLENDIRME Y ON K.kitapISBN=Y.kitapISBN
                    INNER JOIN KULLANICI A ON Y.kullaniciAdi=A.kullaniciAdi
                    WHERE K.kitapISBN='""" + selectedIsbn + "';";

            rs = stmt.executeQuery(query);

            while (rs.next()) {
                String[] entry = new String[3];
                for (int i = 0; i < 3; i++) {
                    entry[i] = rs.getString(i + 1);
                }
                tableModel.addRow(entry[0], entry[1] + "/10", entry[2]);
            }

            rs.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        // tableModel.addRow("Emre Karaduman", "8/10", "no way");
        // tableModel.addRow("Melih Efe Tursun", "7/10", "Çok iyi");
        // tableModel.addRow("Osman Kuru", "6/10", "Osman");
    }

    // Handle book search functionality
    public static void searchBooks(WindowBasedTextGUI gui, TableModel<String> tableModel, String kitapAdi,
            String yazarAdi, String yayineviAdi, String kutuphaneAdi,
            String kitapTuru) {

        try {
            ResultSet rs = null;

            establishConnection();

            Statement stmt = con.createStatement();
            // working code above

            String query = "SELECT K.kitapISBN, K.kitapAdi, B.yazarAdi, Z.yayineviAdi, KP.kutuphaneAdi, K.kitapTuru, K.kitapSayfaSayisi\n"
                    +
                    "FROM KITAP K\n" +
                    "INNER JOIN YAZARI_OLMA Y ON K.kitapISBN = Y.kitapISBN\n" +
                    "INNER JOIN YAZAR B ON B.yazarNumarasi = Y.yazarNumarasi\n" +
                    "INNER JOIN YAYINEVI_OLMA X ON K.kitapISBN = X.kitapISBN\n" +
                    "INNER JOIN YAYINEVI Z ON X.yayineviNumarasi = Z.yayineviNumarasi\n" +
                    "INNER JOIN KUTUPHANE_BULUNMA KB ON K.kitapISBN = KB.kitapISBN\n" +
                    "INNER JOIN KUTUPHANE KP ON KB.kutuphaneNumarasi = KP.kutuphaneNumarasi\n";

            String cond = "WHERE";

            if (!"0".equals(kitapAdi)) {
                cond += " K.kitapAdi LIKE '%" + kitapAdi + "%'";
            } else {
                cond += " K.kitapAdi LIKE '%'";
            }
            if (!"0".equals(yazarAdi)) {
                cond += " AND B.yazarAdi LIKE '%" + yazarAdi + "%'";
            }
            if (!"0".equals(yayineviAdi)) {
                cond += " AND Z.yayineviAdi LIKE '%" + yayineviAdi + "%'";
            }
            if (!"0".equals(kutuphaneAdi)) {
                cond += " AND KP.kutuphaneAdi LIKE '%" + kutuphaneAdi + "%'";
            }
            if (!"Hepsi".equals(kitapTuru) && !"Ara".equals(kitapTuru)) {
                cond += " AND K.kitapTuru LIKE '%" + kitapTuru + "%'";
            }
            cond += "\nGROUP BY K.kitapISBN, K.kitapAdi, B.yazarAdi, Z.yayineviAdi, KP.kutuphaneAdi, K.kitapTuru, K.kitapSayfaSayisi";
            cond += "\nLIMIT 100";
            cond += ";";

            query += cond;

            // working code below
            rs = stmt.executeQuery(query);

            while (rs.next()) {
                String[] entry = new String[7];
                for (int i = 0; i < 7; i++) {
                    entry[i] = rs.getString(i + 1);
                }
                tableModel.addRow(entry[0], entry[1], entry[2], entry[3], entry[4], entry[5], entry[6]);
            }

            rs.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
        }

        // kitapISBN, kitapAdi, yazarAdi, yayineviAdi, kitapTuru, kitapSayfaSayisi
        // tableModel.addRow("978-975...", "Nutuk", "Mustafa Kemal Atatürk", "Millî
        // Eğitim", "Tarih", "550");
        // tableModel.addRow("978-975...", "Nutuk", "Mustafa Kemal Atatürk", "Millî
        // Eğitim", "Tarih", "550");
        // tableModel.addRow("978-975...", "Nutuk", "Mustafa Kemal Atatürk", "Millî
        // Eğitim", "Tarih", "550");
    }

	public static void addNewBook(WindowBasedTextGUI gui, String kitapISBN, String kitapAdi, String kitapTuru,
								String kitapSayfaSayisi, String kitapCikisYili, String kitapBaskiSayisi, String yazarNumarasi,
								String yayineviNumarasi, String kutuphaneNumarasi, String eklenecekKitapSayisi) {
		// Function to add a new book or update an existing book in the database

		boolean bookExists = false;

		try {
			establishConnection();

			String checkQuery = "SELECT 1 FROM KITAP WHERE kitapISBN = ? LIMIT 1";
			try (PreparedStatement checkPs = con.prepareStatement(checkQuery)) {
				checkPs.setString(1, kitapISBN);
				try (ResultSet rs = checkPs.executeQuery()) {
					bookExists = rs.next();
				}
			}

			if (bookExists) {
				// Mevcut KITAP kaydını güncelle
				String updateKitap = "UPDATE KITAP " +
						"SET kitapAdi = ?, kitapTuru = ?, kitapSayfaSayisi = ?, kitapCikisYili = ?, kitapBaskiSayisi = ? " +
						"WHERE kitapISBN = ?";
				try (PreparedStatement ps = con.prepareStatement(updateKitap)) {
					ps.setString(1, kitapAdi);
					ps.setString(2, kitapTuru);
					ps.setInt(3, Integer.parseInt(kitapSayfaSayisi));
					ps.setInt(4, Integer.parseInt(kitapCikisYili));
					ps.setInt(5, Integer.parseInt(kitapBaskiSayisi));
					ps.setString(6, kitapISBN);
					ps.executeUpdate();
				}

				// YAYINEVI_OLMA kaydını güncelle
				String updateYayinevi = "UPDATE YAYINEVI_OLMA SET yayineviNumarasi = ? WHERE kitapISBN = ?";
				try (PreparedStatement ps3 = con.prepareStatement(updateYayinevi)) {
					ps3.setInt(1, Integer.parseInt(yayineviNumarasi));
					ps3.setString(2, kitapISBN);
					ps3.executeUpdate();
				}

				// YAZARI_OLMA kaydını güncelle
				String updateYazar = "UPDATE YAZARI_OLMA SET yazarNumarasi = ? WHERE kitapISBN = ?";
				try (PreparedStatement ps4 = con.prepareStatement(updateYazar)) {
					ps4.setInt(1, Integer.parseInt(yazarNumarasi));
					ps4.setString(2, kitapISBN);
					ps4.executeUpdate();
				}
			} else {
				// KITAP için yeni entity oluştur
				String insertKitap = "INSERT INTO KITAP (kitapISBN, kitapAdi, kitapTuru, kitapSayfaSayisi, kitapCikisYili, kitapBaskiSayisi) " +
						"VALUES (?, ?, ?, ?, ?, ?)";
				try (PreparedStatement ps = con.prepareStatement(insertKitap)) {
					ps.setString(1, kitapISBN);
					ps.setString(2, kitapAdi);
					ps.setString(3, kitapTuru);
					ps.setInt(4, Integer.parseInt(kitapSayfaSayisi));
					ps.setInt(5, Integer.parseInt(kitapCikisYili));
					ps.setInt(6, Integer.parseInt(kitapBaskiSayisi));
					ps.executeUpdate();
				}

				// YAYINEVI_OLMA için yeni entity oluştur
				String insertYayinevi = "INSERT INTO YAYINEVI_OLMA (kitapISBN, yayineviNumarasi) VALUES (?, ?)";
				try (PreparedStatement ps3 = con.prepareStatement(insertYayinevi)) {
					ps3.setString(1, kitapISBN);
					ps3.setInt(2, Integer.parseInt(yayineviNumarasi));
					ps3.executeUpdate();
				}

				// YAZARI_OLMA için yeni entity oluştur
				String insertYazar = "INSERT INTO YAZARI_OLMA (kitapISBN, yazarNumarasi) VALUES (?, ?)";
				try (PreparedStatement ps4 = con.prepareStatement(insertYazar)) {
					ps4.setString(1, kitapISBN);
					ps4.setInt(2, Integer.parseInt(yazarNumarasi));
					ps4.executeUpdate();
				}
			}

			// Yeni kopya eklenecekse KUTUPHANE_BULUNMA tablosuna ekle
			int yeniEklenecekKopyaSayisi = 0;
			try {
				yeniEklenecekKopyaSayisi = Integer.parseInt(eklenecekKitapSayisi);
			} catch (NumberFormatException e) {
				yeniEklenecekKopyaSayisi = 0;
			}

			if (yeniEklenecekKopyaSayisi > 0) {
				int maxKopyaNo = 0;
				String maxQuery = "SELECT COALESCE(MAX(kopyaNumarasi), 0) FROM KUTUPHANE_BULUNMA WHERE kitapISBN = ?";
				try (PreparedStatement psMax = con.prepareStatement(maxQuery)) {
					psMax.setString(1, kitapISBN);
					try (ResultSet rs = psMax.executeQuery()) {
						if (rs.next()) {
							maxKopyaNo = rs.getInt(1);
						}
					}
				}

				String insertKopya = "INSERT INTO KUTUPHANE_BULUNMA (kitapISBN, kopyaNumarasi, kutuphaneNumarasi) VALUES (?, ?, ?)";
				try (PreparedStatement ps2 = con.prepareStatement(insertKopya)) {
					int kutuphaneNo = Integer.parseInt(kutuphaneNumarasi);
					for (int i = 1 + maxKopyaNo; i <= yeniEklenecekKopyaSayisi + maxKopyaNo; i++) {
						ps2.setString(1, kitapISBN);
						ps2.setInt(2, i);
						ps2.setInt(3, kutuphaneNo);
						ps2.addBatch();
					}
					ps2.executeBatch();
				}
			}

			if (bookExists) {
				popUpMakerOK(gui, "İşlem Başarılı!", "Kitap '" + kitapAdi + "' bilgileri başarıyla güncellendi.");
			} else {
				popUpMakerOK(gui, "İşlem Başarılı!", "Kitap '" + kitapAdi + "' başarıyla sisteme eklendi.");
			}

		} catch (SQLException e) {
			String SQL_STATE = e.getSQLState();
			popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
		} catch (NumberFormatException e) {
			popUpMakerOK(gui, "Error", e.getMessage());
		}
	}

	public static void addNewUser(WindowBasedTextGUI gui, String kullaniciAdi, String gercekAdi, String sifre,
			String yetkiSeviyesi, String okurYasi, String TCNO) {
		// Function to add a new user or update an existing user in the KULLANICI table
		// Every string directly maps to the attribute that has the same name

		if ("0".equals(kullaniciAdi) || "0".equals(gercekAdi) || "0".equals(sifre)
				|| "0".equals(yetkiSeviyesi) || "0".equals(okurYasi) || "0".equals(TCNO)) {
			popUpMakerOK(gui, "Hata", "Tüm bilgiler dolu olmalı.");
			return;
		}

		boolean userExists = false;

		try {
			establishConnection();

			String checkQuery = "SELECT 1 FROM KULLANICI WHERE kullaniciAdi = ? LIMIT 1";
			try (PreparedStatement checkPs = con.prepareStatement(checkQuery)) {
				checkPs.setString(1, kullaniciAdi);
				try (ResultSet rs = checkPs.executeQuery()) {
					userExists = rs.next();
				}
			}

			if (userExists) {
				String updateQuery = "UPDATE KULLANICI " +
						"SET gercekAdi = ?, sifre = ?, yetkiSeviyesi = ?, okurYasi = ?, TCNO = ? " +
						"WHERE kullaniciAdi = ?";
				try (PreparedStatement updatePs = con.prepareStatement(updateQuery)) {
					updatePs.setString(1, gercekAdi);
					updatePs.setString(2, sifre);
					updatePs.setString(3, yetkiSeviyesi);
					updatePs.setInt(4, Integer.parseInt(okurYasi));
					updatePs.setString(5, TCNO);
					updatePs.setString(6, kullaniciAdi);
					updatePs.executeUpdate();
				}
			} else {
				String insertQuery = "INSERT INTO KULLANICI (kullaniciAdi, gercekAdi, sifre, yetkiSeviyesi, okurYasi, TCNO) " +
						"VALUES (?, ?, ?, ?, ?, ?)";
				try (PreparedStatement insertPs = con.prepareStatement(insertQuery)) {
					insertPs.setString(1, kullaniciAdi);
					insertPs.setString(2, gercekAdi);
					insertPs.setString(3, sifre);
					insertPs.setString(4, yetkiSeviyesi);
					insertPs.setInt(5, Integer.parseInt(okurYasi));
					insertPs.setString(6, TCNO);
					insertPs.executeUpdate();
				}
			}

		} catch (SQLException e) {
			String SQL_STATE = e.getSQLState();
			popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
			return;
		} catch (NumberFormatException e) {
			popUpMakerOK(gui, "Hata", "Okur yaşı geçerli bir sayı olmalıdır.");
			return;
		}

		if (userExists) {
			popUpMakerOK(gui, "İşlem Başarılı!", "Kullanıcı: '" + kullaniciAdi + "' bilgileri güncellendi.");
		} else {
			popUpMakerOK(gui, "İşlem Başarılı!", "Kullanıcı: '" + kullaniciAdi + "' sisteme eklendi.");
		}
	}

    // Handle marking a book as acquired by the user (Kitap Edinme)
    public static void markBookAsBorrowed(WindowBasedTextGUI gui, String kitapISBN, String kullaniciAdi,
            String kutuphaneNumarasi) {

        boolean flag = false;
        if ("0".equals(kullaniciAdi)) {
            flag = true;
        } else if ("0".equals(kitapISBN)) {
            flag = true;
        } else if ("0".equals(kutuphaneNumarasi)) {
            flag = true;
        }

        if (flag) {
            popUpMakerOK(gui, "Hata", "Tüm bilgiler dolu olmalı.");
            return;
        }

        try {

            establishConnection();
            Statement stat = con.createStatement();

            String query = """
                    SELECT KB.kopyaNumarasi
                    FROM KUTUPHANE_BULUNMA KB
                    LEFT JOIN ARIYET A
                        ON KB.kitapISBN = A.kitapISBN
                        AND KB.kopyaNumarasi = A.kopyaNumarasi
                        AND KB.kutuphaneNumarasi = A.kutuphaneNumarasi
                    WHERE KB.kitapISBN='""" + kitapISBN + """
                    ' AND KB.kutuphaneNumarasi='""" + kutuphaneNumarasi + """
                    ' AND A.kopyaNumarasi IS NULL;""";
            ResultSet rs = stat.executeQuery(query);

            String kopyaNumarasi = null;

            if (rs.next()) {
                kopyaNumarasi = rs.getString(1);
            } else {
                popUpMakerOK(gui, "Error", "Bu kitabın ödünç alınabilir bir kopyası bulunamadı");
                return;
            }

            String insertQuery = """
                    INSERT INTO ARIYET (kitapISBN, kopyaNumarasi, kutuphaneNumarasi, kullaniciAdi)
                    VALUES (?, ?, ?, ?);""";
            PreparedStatement ps = con.prepareStatement(insertQuery);

            ps.setString(1, kitapISBN);
            ps.setString(2, kopyaNumarasi);
            ps.setString(3, kutuphaneNumarasi);
            ps.setString(4, kullaniciAdi);

            ps.executeUpdate();

            ps.close();

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
            return;
        }

        // Kitabı kişiye ekle
        String title = "Başarılı";
        String message = "Seçilen kitap (ISBN: " + kitapISBN + ") belirtilen kullanıcıya (" + kullaniciAdi + "), \""
                + kutuphaneNumarasi + "\" numaralı kütüphaneden ödünç verildi.";
        popUpMakerOK(gui, title, message);
    }

    public static void returnBook(WindowBasedTextGUI gui, String kitapISBN, String kullaniciAdi, String kutuphaneNumarasi) {
        if ("0".equals(kullaniciAdi) || "0".equals(kitapISBN) || "0".equals(kutuphaneNumarasi)) {
            popUpMakerOK(gui, "Hata", "Tüm bilgiler dolu olmalı.");
            return;
        }

        try {
            establishConnection();

            String deleteQuery = """
                    DELETE FROM ARIYET
                    WHERE kitapISBN = ?
                      AND kullaniciAdi = ?
                      AND kutuphaneNumarasi = (
                    	  SELECT kutuphaneNumarasi
                    	  FROM KUTUPHANE
                    	  WHERE kutuphaneNumarasi = ?
                    	  LIMIT 1
                      )
                    LIMIT 1;""";

            PreparedStatement ps = con.prepareStatement(deleteQuery);
            ps.setString(1, kitapISBN);
            ps.setString(2, kullaniciAdi);
            ps.setString(3, kutuphaneNumarasi);

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                popUpMakerOK(gui, "Hata", "Belirtilen kitap ödünç alınmamış.");
                return;
            }

        } catch (SQLException e) {
            String SQL_STATE = e.getSQLState();
            popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
            return;
        }

        popUpMakerOK(gui, "Başarılı", "Seçilen kitap (ISBN: " + kitapISBN + ") iade edilmiştir.");
    }
    
    public static void getWhoBorrowed(WindowBasedTextGUI gui, TableModel<String> tableModel, String selectedIsbn, String kutuphaneNumarasi) {
    tableModel.clear();

    try {
        establishConnection();

        String query = """
                SELECT K.kitapAdi, KP.kutuphaneAdi, U.gercekAdi, U.kullaniciAdi
                FROM ARIYET A
                INNER JOIN KITAP K ON A.kitapISBN = K.kitapISBN
                INNER JOIN KUTUPHANE KP ON A.kutuphaneNumarasi = KP.kutuphaneNumarasi
                INNER JOIN KULLANICI U ON A.kullaniciAdi = U.kullaniciAdi
                WHERE A.kitapISBN = ? AND KP.kutuphaneNumarasi = ?;""";

        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, selectedIsbn);
            ps.setString(2, kutuphaneNumarasi);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(rs.getString("kitapAdi"), rs.getString("kutuphaneAdi"), rs.getString("gercekAdi"), rs.getString("kullaniciAdi"));
                }
            }
        }
    } catch (SQLException e) {
        String SQL_STATE = e.getSQLState();
        popUpMakerOK(gui, "Error: " + SQL_STATE, e.getMessage());
    }
	}

    public static void accessAdminPage(WindowBasedTextGUI gui) {
        if (SamdanMechanic.getAuthorization().equals("Gorevli")) {
            SamdanYonetici.showYonetici(gui);
        } else {
            String title = "Yetersiz Yetki";
            String message = "Yetki seviyeniz \"" + SamdanMechanic.getAuthorization()
                    + "\" yönetici sayfasına erişmek için yetersiz.";
            popUpMakerOK(gui, title, message);
        }
    }

    public static void popUpMakerOK(WindowBasedTextGUI gui, String title, String message) {
        new MessageDialogBuilder()
                .setTitle(title)
                .setText(message)
                .addButton(MessageDialogButton.OK)
                .build()
                .showDialog(gui);
    }

    public static void popUpMakerRetry(WindowBasedTextGUI gui, String title, String message) {
        new MessageDialogBuilder()
                .setTitle(title)
                .setText(message)
                .addButton(MessageDialogButton.Retry)
                .build()
                .showDialog(gui);
    }

    // https://www.geeksforgeeks.org/java/jdbc-tutorial/
    private static void establishConnection() {

        if (null != con) {
            return;
        }

        getDatabaseUser();

        Connection connection = null;

        try {
            // Establish Connection
            connection = DriverManager.getConnection(databaseURL, databaseUser, databasePassword);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Error Code: " + e.getErrorCode());
        }

        con = connection;
        return;
    }

    private static void getDatabaseUser() {
        if (null == databaseURL || null == databaseUser || null == databasePassword) {
            databaseURL = ConfigLoader.get("database-url");
            databaseUser = ConfigLoader.get("database-user");
            databasePassword = ConfigLoader.get("password");
        }
    }

    class ConfigLoader {
        private static final Properties properties = new Properties();

        static {
            try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {
                if (input == null) {
                    throw new RuntimeException("Unable to find config.properties in src/main/resources");
                }
                properties.load(input);
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load config.properties", ex);
            }
        }

        public static String get(String key) {
            // 1. Check real OS environment variables first (e.g., DATABASE_URL)
            String envKey = key.toUpperCase().replace('-', '_');
            String envValue = System.getenv(envKey);
            if (envValue != null && !envValue.isBlank()) {
                return envValue;
            }

            // 2. Fall back to config.properties (e.g., database-url)
            return properties.getProperty(key);
        }
    }
}
