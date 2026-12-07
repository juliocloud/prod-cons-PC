package prodcons.v3;

import java.util.Objects;

public class Consumer extends Thread {
    Message msg;
    public ProdConsBuffer prodConsBuffer;

    public Consumer(ProdConsBuffer prodConsBuffer){
        this.prodConsBuffer = prodConsBuffer;
    }

    public void run(){
        while(true){
            try {
                msg = prodConsBuffer.get();
                Thread.sleep(prodConsBuffer.consTime);
                if(Objects.isNull(msg)){
                    break;
                }
                
                
            } catch (InterruptedException e){

            }
    
        }

    }
}