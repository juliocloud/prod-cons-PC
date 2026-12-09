package prodcons.v5;

import java.util.Objects;
import java.util.Random;

public class Consumer extends Thread {
    ProdConsBuffer prodConsBuffer;
    Message msg;
    Message[] msgs;
    int minMsgCons;
    int maxMsgCons;

    public Consumer(ProdConsBuffer prodConsBuffer, int minMsgCons, int maxMsgCons) {
        this.prodConsBuffer = prodConsBuffer;
        this.minMsgCons = minMsgCons;
        this.maxMsgCons = maxMsgCons;
    }

    public void run() {
        try {
            while (true) {
                int n = new Random().nextInt(100);

                if (n > 50) {
                    msg = prodConsBuffer.get();
                    Thread.sleep(prodConsBuffer.consTime);
                    if (Objects.isNull(msg)) {
                        break;
                    }
                } else {
                    int k = minMsgCons + new Random().nextInt(maxMsgCons - minMsgCons + 1);
                    msgs = prodConsBuffer.get(k);
                    Thread.sleep(prodConsBuffer.consTime);
                    if (Objects.isNull(msgs)) {
                        break;
                    }
                }

            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
