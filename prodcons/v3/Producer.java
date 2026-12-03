package prodcons.v3;

import java.util.Random;

public class Producer extends Thread {
    Message msg;
    ProdConsBuffer prodConsBuffer;
    public static int seqNumber = 0;

    public Producer(ProdConsBuffer prodConsBuffer) {
        this.prodConsBuffer = prodConsBuffer;
    }

    public void run() {
        try {

            Random r = new Random();
            int n = r.nextInt(prodConsBuffer.maxProd - prodConsBuffer.minProd) - prodConsBuffer.minProd;


            for (int i = 0; i < n; i++) {
                msg = new Message(seqNumber++, this.getId());
                prodConsBuffer.put(msg);
                Thread.sleep(prodConsBuffer.prodTime);
            }
        } catch (InterruptedException e) {

        }
    }
}
