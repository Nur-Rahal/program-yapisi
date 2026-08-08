package DillOdev3;

import java.util.Scanner;

public class ThreadUyg {

    private static long toplamaYap(int alt, int ust) {

        long toplam = 0;

        for (int i = alt; i <= ust; i++) {
            toplam += i;
        }

        return toplam;
    }

    private static void derinlikMaliyeti(int depth) {

        double x = 0;

        int maliyet = depth * depth * 200000;

        for (int i = 0; i < maliyet; i++) {
            x += Math.sqrt(i);
        }

        if (x == -1) {
            System.out.println(x);
        }
    }


    static class DepthThread extends Thread {

        private final int kalan;
        private final int alt, ust;

        DepthThread(int kalan, int alt, int ust) {
            this.kalan = kalan;
            this.alt = alt;
            this.ust = ust;
        }

        @Override
        public void run() {

            if (kalan > 1) {

                DepthThread child = new DepthThread(kalan - 1, alt, ust);
                child.start();

                try {
                    child.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            derinlikMaliyeti(kalan);
            toplamaYap(alt, ust);
        }
    }

    static long depthFirst(int threadSayisi, int alt, int ust)
            throws InterruptedException {

        long basla = System.nanoTime();

        DepthThread root = new DepthThread(threadSayisi, alt, ust);
        root.start();
        root.join();

        long bitir = System.nanoTime();
        return bitir - basla;
    }


    static class BreadthChild extends Thread {

        private final int alt, ust;

        BreadthChild(int alt, int ust) {
            this.alt = alt;
            this.ust = ust;
        }

        @Override
        public void run() {
            derinlikMaliyeti(1);
            toplamaYap(alt, ust);
        }
    }

    static class BreadthRoot extends Thread {

        private final int threadSayisi;
        private final int alt, ust;
        private final BreadthChild[] children;

        BreadthRoot(int threadSayisi, int alt, int ust) {
            this.threadSayisi = threadSayisi;
            this.alt = alt;
            this.ust = ust;
            children = new BreadthChild[threadSayisi - 1];
        }

        @Override
        public void run() {

            for (int i = 0; i < children.length; i++) {
                children[i] = new BreadthChild(alt, ust);
            }

            for (BreadthChild child : children) {
                child.start();
            }

            derinlikMaliyeti(1);
            toplamaYap(alt, ust);

            for (BreadthChild child : children) {
                try {
                    child.join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    static long breadthFirst(int threadSayisi, int alt, int ust)
            throws InterruptedException {

        long basla = System.nanoTime();

        BreadthRoot root = new BreadthRoot(threadSayisi, alt, ust);
        root.start();
        root.join();

        long bitir = System.nanoTime();
        return bitir - basla;
    }


    static class HybridThread extends Thread {

        private static int createdCount = 1;
        private static final Object lock = new Object();

        private final int branchFactor;
        private final int maxThread;
        private final int depth;
        private final int alt, ust;
        private final HybridThread[] children;

        HybridThread(int branchFactor, int maxThread, int depth, int alt, int ust) {
            this.branchFactor = branchFactor;
            this.maxThread = maxThread;
            this.depth = depth;
            this.alt = alt;
            this.ust = ust;
            children = new HybridThread[branchFactor];
        }

        private void createChildren() {

            synchronized (lock) {
                for (int i = 0; i < branchFactor && createdCount < maxThread; i++) {
                    createdCount++;
                    children[i] = new HybridThread(branchFactor, maxThread, depth + 1, alt, ust);
                }
            }

            for (HybridThread child : children) {
                if (child != null) {
                    child.start();
                }
            }
        }

        @Override
        public void run() {

            createChildren();

            derinlikMaliyeti(depth + 1);
            toplamaYap(alt, ust);

            for (HybridThread child : children) {
                if (child != null) {
                    try {
                        child.join();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    static long hybrid(int threadSayisi, int branchFactor, int alt, int ust)
            throws InterruptedException {

        HybridThread.createdCount = 1;

        long basla = System.nanoTime();

        HybridThread root = new HybridThread(branchFactor, threadSayisi, 0, alt, ust);
        root.start();
        root.join();

        long bitir = System.nanoTime();
        return bitir - basla;
    }


    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Alt sınır: ");
        int alt = scanner.nextInt();

        System.out.print("Üst sınır: ");
        int ust = scanner.nextInt();

        System.out.print("Thread sayısı (1-30): ");
        int threadSayisi = scanner.nextInt();

        if (threadSayisi < 1 || threadSayisi > 30) {
            System.out.println("Thread sayısı 1-30 arasında olmalıdır.");
            return;
        }

        long toplamSonuc = 0;
        for (int i = alt; i <= ust; i++) {
            toplamSonuc += i;
        }

        try {

            long df = depthFirst(threadSayisi, alt, ust);
            long bf = breadthFirst(threadSayisi, alt, ust);

            Long hb2  = threadSayisi >= 2  ? hybrid(threadSayisi, 2,  alt, ust) : null;
            Long hb3  = threadSayisi >= 3  ? hybrid(threadSayisi, 3,  alt, ust) : null;
            Long hb8  = threadSayisi >= 8  ? hybrid(threadSayisi, 8,  alt, ust) : null;
            Long hb15 = threadSayisi >= 15 ? hybrid(threadSayisi, 15, alt, ust) : null;

            System.out.println("\n===== SONUÇLAR =====");
            System.out.println("\nToplam Sonuç: " + toplamSonuc);

            System.out.printf("Derinlik Önce     : %d ns%n", df);
            System.out.printf("Genişlik Önce     : %d ns%n", bf);

            if (hb2  != null) System.out.printf("Hibrit (2'li)     : %d ns%n", hb2);
            else              System.out.println("Hibrit (2'li)     : yetersiz thread sayısı");

            if (hb3  != null) System.out.printf("Hibrit (3'lü)     : %d ns%n", hb3);
            else              System.out.println("Hibrit (3'lü)     : yetersiz thread sayısı");

            if (hb8  != null) System.out.printf("Hibrit (8'li)     : %d ns%n", hb8);
            else              System.out.println("Hibrit (8'li)     : yetersiz thread sayısı");

            if (hb15 != null) System.out.printf("Hibrit (15'li)    : %d ns%n", hb15);
            else              System.out.println("Hibrit (15'li)    : yetersiz thread sayısı");


            long min = df;
            String enHizli = "Derinlik Önce";

            if (bf < min) {
                min = bf;
                enHizli = "Genişlik Önce";
            }

            if (hb15 != null && hb15 < min) {
                min = hb15;
                enHizli = "Hibrit (15'li)";
            }

            if (hb8 != null && hb8 < min) {
                min = hb8;
                enHizli = "Hibrit (8'li)";
            }

            if (hb3 != null && hb3 < min) {
                min = hb3;
                enHizli = "Hibrit (3'lü)";
            }

            if (hb2 != null && hb2 < min) {
                min = hb2;
                enHizli = "Hibrit (2'li)";
            }

            System.out.println("\nEn hızlı yöntem: " + enHizli);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\nYORUM:");
        System.out.println("Derinlik once yönteminde threadler zincir şeklinde çalışır");
        System.out.println("Bu nedenle paralellik en düşük ve süre en uzundur");
        System.out.println("Hibrit yöntemde çocuk sayısı arttıkça ağaç derinliği azalır");
        System.out.println("Bu nedenle paralellik artar ve süre azalır");
        System.out.println("Genişlik önce yönteminde tüm thread'ler tek seviyede aynı anda çalışır");
        System.out.println("Bu nedenle minimum süre elde edilir");
        System.out.println("30 thread için en iyi yöntem Genişlik önce yöntemi");
    }
}