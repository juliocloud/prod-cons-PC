package prodcons.v2;

import java.util.Objects;

public class Consumer extends Thread {
    ProdConsBuffer prodConsBuffer;
    Message msg;

    public Consumer(ProdConsBuffer prodConsBuffer) {
        this.prodConsBuffer = prodConsBuffer;
    }

    public void run() {
        try {
            while(true){
                msg = prodConsBuffer.get();
                Thread.sleep(prodConsBuffer.consTime);
                if(Objects.isNull(msg)){
                    break;
                }
            }
            
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
