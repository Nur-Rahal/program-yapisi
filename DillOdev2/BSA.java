package DillOdev2;

import java.util.Random;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class BSA {

    static class Dugum {
        int veri;
        int sol;
        int sag;

        Dugum() {
            this.veri = -1;
            this.sol  = -1;
            this.sag  = -1;
        }
    }

    static final int BOYUT = 100;
    static Dugum[]   dizi  = new Dugum[BOYUT];
    static int       kokIndeks = -1;
    static Random    rastgele  = new Random();

    static int bosIndeksBul() {
        for (int i = 0; i < BOYUT; i++) {
            if (dizi[i].veri == -1) return i;
        }
        return -1;
    }

    static int bosRastgeleIndeks() {
        if (bosIndeksBul() == -1) return -1;
        int indeks;
        do {
            indeks = rastgele.nextInt(BOYUT);
        } while (dizi[indeks].veri != -1);
        return indeks;
    }

    static void ekle(int deger) {
        int indeks = bosRastgeleIndeks();
        if (indeks == -1) {
            System.out.println("Dizi dolu eleman eklenemedi");
            return;
        }

        dizi[indeks].veri = deger;
        dizi[indeks].sol  = -1;
        dizi[indeks].sag  = -1;

        if (kokIndeks == -1) {
            kokIndeks = indeks;
            return;
        }

        int suanki = kokIndeks;
        while (true) {
            if (deger < dizi[suanki].veri) {
                if (dizi[suanki].sol == -1) {
                    dizi[suanki].sol = indeks;
                    break;
                } else {
                    suanki = dizi[suanki].sol;
                }
            } else if (deger > dizi[suanki].veri) {
                if (dizi[suanki].sag == -1) {
                    dizi[suanki].sag = indeks;
                    break;
                } else {
                    suanki = dizi[suanki].sag;
                }
            } else {
                System.out.println(deger + " zaten ağaçta mevcut eklenmedi");
                dizi[indeks].veri = -1;
                return;
            }
        }
    }

    static int ara(int deger) {
        int suanki = kokIndeks;
        while (suanki != -1) {
            if (deger == dizi[suanki].veri) return suanki;
            else if (deger < dizi[suanki].veri) suanki = dizi[suanki].sol;
            else                                suanki = dizi[suanki].sag;
        }
        return -1;
    }

    static int enKucuk(int indeks) {
        while (dizi[indeks].sol != -1) {
            indeks = dizi[indeks].sol;
        }
        return indeks;
    }

    static int sil(int dugumIndeks, int deger) {
        if (dugumIndeks == -1) {
            return -1;
        }

        if (deger < dizi[dugumIndeks].veri) {
            dizi[dugumIndeks].sol = sil(dizi[dugumIndeks].sol, deger);
        } else if (deger > dizi[dugumIndeks].veri) {
            dizi[dugumIndeks].sag = sil(dizi[dugumIndeks].sag, deger);
        } else {
            if (dizi[dugumIndeks].sol == -1 && dizi[dugumIndeks].sag == -1) {
                dizi[dugumIndeks].veri = -1;
                dizi[dugumIndeks].sol  = -1;
                dizi[dugumIndeks].sag  = -1;
                return -1;
            } else if (dizi[dugumIndeks].sol == -1) {
                int sagCocuk = dizi[dugumIndeks].sag;
                dizi[dugumIndeks].veri = -1;
                dizi[dugumIndeks].sol  = -1;
                dizi[dugumIndeks].sag  = -1;
                return sagCocuk;
            } else if (dizi[dugumIndeks].sag == -1) {
                int solCocuk = dizi[dugumIndeks].sol;
                dizi[dugumIndeks].veri = -1;
                dizi[dugumIndeks].sol  = -1;
                dizi[dugumIndeks].sag  = -1;
                return solCocuk;
            } else {
                int halefIndeks = enKucuk(dizi[dugumIndeks].sag);
                int halefVeri   = dizi[halefIndeks].veri;
                dizi[dugumIndeks].sag  = sil(dizi[dugumIndeks].sag, halefVeri);
                dizi[dugumIndeks].veri = halefVeri;
                dizi[halefIndeks].veri = -1;
                dizi[halefIndeks].sol  = -1;
                dizi[halefIndeks].sag  = -1;
            }
        }
        return dugumIndeks;
    }

    static void orphanTemizle() {
        for (int i = 0; i < BOYUT; i++) {
            if (dizi[i].veri != -1) {
                if (dizi[i].sol != -1 && dizi[dizi[i].sol].veri == -1) {
                    dizi[i].sol = -1;
                }
                if (dizi[i].sag != -1 && dizi[dizi[i].sag].veri == -1) {
                    dizi[i].sag = -1;
                }
            }
        }
    }

    static void preOrder(int indeks) {
        if (indeks == -1) return;
        System.out.print(dizi[indeks].veri + " ");
        preOrder(dizi[indeks].sol);
        preOrder(dizi[indeks].sag);
    }

    static void inOrder(int indeks) {
        if (indeks == -1) return;
        inOrder(dizi[indeks].sol);
        System.out.print(dizi[indeks].veri + " ");
        inOrder(dizi[indeks].sag);
    }

    static void postOrder(int indeks) {
        if (indeks == -1) return;
        postOrder(dizi[indeks].sol);
        postOrder(dizi[indeks].sag);
        System.out.print(dizi[indeks].veri + " ");
    }

    static void menuGoster() {
        System.out.println("\n=== MENÜ ===");
        System.out.println("1. Eleman Ekle");
        System.out.println("2. Eleman Sil");
        System.out.println("3. Eleman Ara");
        System.out.println("4. PreOrder Gezinme");
        System.out.println("5. InOrder Gezinme");
        System.out.println("6. PostOrder Gezinme");
        System.out.println("7. Diziyi Göster");
        System.out.println("0. Çıkış");
        System.out.print("Seçiminiz: ");
    }

    static void diziGoster() {
        System.out.println("\nDizi İçeriği (Boyut: " + BOYUT + ") ");
        System.out.printf("%-8s %-8s %-8s %-8s%n", "İndeks", "Veri", "Sol", "Sağ");
        for (int i = 0; i < BOYUT; i++) {
            if (dizi[i].veri != -1) {
                System.out.printf("%-8d %-8d %-8d %-8d%n",
                        i, dizi[i].veri, dizi[i].sol, dizi[i].sag);
            }
        }
        System.out.println("Kök İndeks: " + kokIndeks);
    }

    public static void main(String[] args) {

        for (int i = 0; i < BOYUT; i++) {
            dizi[i] = new Dugum();
        }

        Scanner klavye = new Scanner(System.in);

        System.out.print("Dosya adını girin: ");
        String dosyaAdi = klavye.nextLine().trim();

        int sayiSayisi = 0;
        try {
            Scanner dosyaOkuyucu = new Scanner(new File(dosyaAdi));
            while (dosyaOkuyucu.hasNextInt()) {
                int sayi = dosyaOkuyucu.nextInt();
                ekle(sayi);
                sayiSayisi++;
            }
            dosyaOkuyucu.close();
        } catch (FileNotFoundException e) {
            System.out.println("Dosya bulunamadı: " + dosyaAdi);
            return;
        }

        if (sayiSayisi == 0) {
            System.out.println("Dosya boş");
            return;
        }


        int secim;
        do {
            menuGoster();
            secim = klavye.nextInt();
            switch (secim) {
                case 1: {
                    System.out.print("Eklenecek değer: ");
                    int deger = klavye.nextInt();
                    if (bosIndeksBul() == -1) {
                        System.out.println("Dizi tamamen dolu (100 eleman) eleman eklenemedi");
                    } else {
                        ekle(deger);
                    }
                    break;
                }
                case 2: {
                    System.out.print("Silinecek değer: ");
                    int deger = klavye.nextInt();
                    if (ara(deger) == -1) {
                        System.out.println(deger + " ağaçta bulunamadı");
                    } else {
                        kokIndeks = sil(kokIndeks, deger);
                        orphanTemizle();
                        System.out.println(deger + " silindi");
                    }
                    break;
                }
                case 3: {
                    System.out.print("Aranacak değer: ");
                    int deger = klavye.nextInt();
                    int sonuc = ara(deger);
                    if (sonuc != -1) {
                        System.out.println(deger + " bulundu\nDizi indeksi: " + sonuc);
                    } else {
                        System.out.println(deger + " ağaçta bulunamadı");
                    }
                    break;
                }
                case 4:
                    System.out.print("PreOrder : ");
                    preOrder(kokIndeks);
                    System.out.println();
                    break;
                case 5:
                    System.out.print("InOrder  : ");
                    inOrder(kokIndeks);
                    System.out.println();
                    break;
                case 6:
                    System.out.print("PostOrder: ");
                    postOrder(kokIndeks);
                    System.out.println();
                    break;
                case 7:
                    diziGoster();
                    break;
                case 0:
                    System.out.println("Çıkılıyor...");
                    break;
                default:
                    System.out.println("Geçersiz seçim");
            }
        } while (secim != 0);

        klavye.close();
    }
}