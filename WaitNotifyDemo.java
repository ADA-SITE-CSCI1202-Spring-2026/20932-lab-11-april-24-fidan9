public class WaitNotifyDemo {

    static class SharedResource {
        private int value;
        private boolean bChanged = false;

        public synchronized int get() {
            while (!bChanged) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Thread interrupted", e);
                }
            }
            bChanged = false;
            return value;
        }

        public synchronized void set(int v) {
            value = v;
            bChanged = true;
            notify();
        }
    }

    static class Producer implements Runnable {
        private final SharedResource resource;

        public Producer(SharedResource r) { this.resource = r; }

        @Override
        public void run() {
            int[] items = {10, 20, 30, 40, 50};
            for (int item : items) {
                System.out.println("Producer: setting " + item);
                resource.set(item);
                try { Thread.sleep(500); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    static class Consumer implements Runnable {
        private final SharedResource resource;

        public Consumer(SharedResource r) { this.resource = r; }

        @Override
        public void run() {
            for (int i = 0; i < 5; i++) {
                int val = resource.get();
                System.out.println("Consumer: got " + val);
            }
        }
    }

    public static void main(String[] args) {
        SharedResource resource = new SharedResource();

        Thread producer = new Thread(new Producer(resource));
        Thread consumer = new Thread(new Consumer(resource));

        consumer.start();
        producer.start();
    }
}