package prodcons.v3;

import java.util.Objects;
import java.util.concurrent.Semaphore;

public class ProdConsBuffer implements IProdConsBuffer{
    public Semaphore mutex;
    public Semaphore notEmpty;
    public Semaphore notFull;
    public int buffSize;
    public int consTime, prodTime, minProd, maxProd;
    public Message[] buffer;
    public boolean productionFinished = false;

    public int out, in;

    public ProdConsBuffer(int buffSize, int consTime, int prodTime, int minProd, int maxProd) {
        this.buffer = new Message[buffSize];
        this.buffSize = buffSize;
        this.mutex = new Semaphore(1);
        this.notEmpty = new Semaphore(0);
        this.notFull = new Semaphore(buffSize);

        this.consTime = consTime;
        this.prodTime = prodTime;
        this.minProd = minProd;
        this.maxProd = maxProd;

        out = 0;
        in = 0;
    }

    @Override
    public void put(Message m) throws InterruptedException {
        notFull.acquire(); // await here untill the buffer is not full
        mutex.acquire(); 
        
        buffer[in] = m;
        in = (in + 1) % buffSize;
        System.out.println("Producteur >>");
        printBuff();
        mutex.release();
        notEmpty.release();
    }

    @Override
    public Message get() throws InterruptedException {
        System.out.println("Consomatteur entering get (waiting) <");
        notEmpty.acquire();
        mutex.acquire();
        if(nmsg() == 0 && productionFinished == true){
            mutex.release();
            notEmpty.release();
            return null;
        }
        System.out.println("Consomatteur entering get (waited) <");
        Message msg = buffer[out];
        System.out.println(msg);

        buffer[out] = null;
        out = (out + 1) % buffSize;
        System.out.println("Consomateur >>");
        printBuff();
        mutex.release();
        notFull.release();
        return msg;
    }

    @Override
    public int nmsg() {
        return notEmpty.availablePermits();
    }

    @Override
    public int totmsg() {
        throw new UnsupportedOperationException("Unimplemented method 'totmsg'");
    }

    public void finishProduction(){
        productionFinished = true;
        notEmpty.release();
    }

    public void printBuff(){
        System.out.println("-------------- Buffer --------------");
        for(Message m : buffer){
            if(Objects.nonNull(m)){
                System.out.println("|| ProdId: " + m.prodId);
                System.out.println("||| Seq: " + m.seq);
            }else {
                System.out.println("|| ProdId: " + "-");
                System.out.println("||| Seq: " + "-");
            }
        }
    }
    
}
