import java.util.ArrayList;
import java.util.List;

class ProducerConsumerBox{
   private List<Integer>list;
   private final int MAX_SIZE = 4;
   private int val;
    public ProducerConsumerBox() {
        this.list = new ArrayList<>();
        val = 0;
    }

    public synchronized void produce(){
        while(list.size()>=MAX_SIZE){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        while(list.size()<=MAX_SIZE){
            System.out.println("producer produced: "+val);
            list.add(val++);
        }
        notify();

    }

    public synchronized void consume(){
        while(list.size()<MAX_SIZE){
            try {
                wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        while(list.size()>0){
            int temp =  list.removeFirst();
            System.out.println("consumer consumed: "+temp);
        }
       notify();
    }


}


public class ProducerConsumer {
    void main() {
        ProducerConsumerBox producerConsumerBox = new ProducerConsumerBox();

        Thread producerThread = new Thread(() -> {
            producerConsumerBox.consume();
        });

        Thread consumerThread = new Thread(() -> {
            producerConsumerBox.produce();
        });
       producerThread.start();
       consumerThread.start();

    }
}
