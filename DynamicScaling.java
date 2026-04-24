public class DynamicScaling {

    static class MathTask implements Runnable {
        private final int threadId;
        private final int j;

        public MathTask(int threadId, int j) {
            this.threadId = threadId;
            this.j = j;
        }

        @Override
        public void run() {
            long sum = 0;
            for (int i = 0; i < 10_000_000; i++) {
                sum += (long) i * i * i + (long) i * j;
            }
            System.out.printf("Thread %d finished. Sum = %d%n", threadId, sum);
        }
    }

    public static void main(String[] args) throws InterruptedException {

        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("Cores available: " + cores);

        long t1 = System.currentTimeMillis();
        Thread single = new Thread(new MathTask(0, 1));
        single.start();
        single.join();
        long singleTime = System.currentTimeMillis() - t1;

        Thread[] threads = new Thread[cores];
        for (int i = 0; i < cores; i++) {
            threads[i] = new Thread(new MathTask(i, i + 1));
        }

        long t2 = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        long multiTime = System.currentTimeMillis() - t2;

        System.out.println("\n=== Results ===");
        System.out.println("1 thread : " + singleTime + " ms");
        System.out.println(cores + " threads: " + multiTime + " ms");
    }
}