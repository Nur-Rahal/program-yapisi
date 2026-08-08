package DillOdev1;

import java.util.Scanner;
import java.util.Locale;

public class gramer {

    static String[] ozneler = {
            "Ben", "Sen", "Hasan", "Nergis", "Nurşah", "Elif",
            "Abdulrezzak", "Şehribanu", "Zeynelabidin", "Naki", "Furkan"
    };

    static String[] nesneler = {
            "Bahçe", "Okul", "Park", "Sınıf", "Yarın", "Pazartesi",
            "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar",
            "Merkez", "Ev", "Kitap", "Defter", "Güneş", "Beydağı", "Kantin"
    };

    static String[] yuklemler = {
            "Gitmek", "Gelmek", "Okumak", "Yazmak", "Yürümek", "Görmek"
    };

    static String[]  kelimeler;
    static boolean[] noktaVar;

    static String buyukHarf(String s) {
        return s.toUpperCase(new Locale("tr", "TR"));
    }

    static boolean esitMi(String a, String b) {
        String kelime = buyukHarf(a);
        String liste = buyukHarf(b);
        if (kelime.length() != liste.length()) {
            return false;
        }
        for (int i = 0; i < kelime.length(); i++) {
            if (kelime.charAt(i) != liste.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    static boolean listede(String kelime, String[] liste) {
        for (int i = 0; i < liste.length; i++) {
            if (esitMi(kelime, liste[i])) {
                return true;
            }
        }
        return false;
    }

    static boolean boslukMu(char c) {
        return c == ' ' || c == '\t';
    }

    static boolean noktaMi(char c) {
        return c == '.';
    }

    static void kelimelereAyir(String metin) {
        int uzunluk = metin.length();

        int kelimeSayisi = 0;
        boolean kelimedeyiz = false;

        for (int i = 0; i < uzunluk; i++) {
            char c = metin.charAt(i);
            if (!boslukMu(c) && !noktaMi(c)) {
                if (!kelimedeyiz) {
                    kelimeSayisi++;
                    kelimedeyiz = true;
                }
            } else {
                kelimedeyiz = false;
            }
        }

        kelimeler = new String[kelimeSayisi];
        noktaVar  = new boolean[kelimeSayisi];

        int index     = 0;
        kelimedeyiz   = false;
        int kelimeBas = 0;

        for (int i = 0; i <= uzunluk; i++) {
            char c = (i < uzunluk) ? metin.charAt(i) : ' ';

            if (!boslukMu(c) && !noktaMi(c)) {
                if (!kelimedeyiz) {
                    kelimeBas   = i;
                    kelimedeyiz = true;
                }
            } else {
                if (kelimedeyiz) {
                    int boy = i - kelimeBas;
                    char[] harfler = new char[boy];
                    for (int j = 0; j < boy; j++) {
                        harfler[j] = metin.charAt(kelimeBas + j);
                    }
                    kelimeler[index] = new String(harfler);

                    if (i < uzunluk
                            && metin.charAt(i) == ' '
                            && (i + 1) < uzunluk
                            && noktaMi(metin.charAt(i + 1))
                            && (i + 2) < uzunluk
                            && metin.charAt(i + 2) == ' ') {
                        noktaVar[index] = true;
                    } else {
                        noktaVar[index] = false;
                    }

                    index++;
                    kelimedeyiz = false;
                }
            }
        }
    }

    static boolean turkceGramer(int baslangic) {
        if (baslangic == kelimeler.length) {
            return true;
        }

        if (kelimeler.length - baslangic < 3) {
            return false;
        }

        String ozne   = kelimeler[baslangic];
        String nesne  = kelimeler[baslangic + 1];
        String yuklem = kelimeler[baslangic + 2];

        if (listede(ozne, ozneler) && listede(nesne, nesneler) && listede(yuklem, yuklemler)) {
            if (noktaVar[baslangic]) {
                return false;
            }
            if (noktaVar[baslangic + 1]) {
                return false;
            }
            if (!noktaVar[baslangic + 2]) {
                return false;
            }
            return turkceGramer(baslangic + 3);
        }

        return false;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("Paragraf giriniz:");

        String metin = scanner.nextLine();

        kelimelereAyir(metin);

        if (kelimeler.length == 0) {
            System.out.println("HAYIR");
            scanner.close();
            return;
        }

        if (kelimeler.length % 3 != 0) {
            System.out.println("HAYIR");
            scanner.close();
            return;
        }

        if (turkceGramer(0)) {
            System.out.println("EVET");
        } else {
            System.out.println("HAYIR");
        }

        scanner.close();
    }
}