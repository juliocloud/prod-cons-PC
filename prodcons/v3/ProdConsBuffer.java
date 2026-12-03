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

    public int in, out;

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

        in = 0;
        out = 0;
    }

    @Override
    public void put(Message m) throws InterruptedException {
        notFull.acquire(); // await here untill the buffer is not full
        mutex.acquire(); 
        
        buffer[out] = m;
        out = (out + 1) % buffSize;
        System.out.println("Producteur >>");
        printBuff();
        mutex.release();
        notEmpty.release();
    }

    @Override
    public Message get() throws InterruptedException {
        notEmpty.acquire();
        mutex.acquire();
        Message msg = buffer[in];
        buffer[in] = null;
        in = (in + 1) % buffSize;
        System.out.println("Consomateur >>");
        printBuff();
        mutex.release();
        notFull.release();
        return msg;
    }

    @Override
    public int nmsg() {
        throw new UnsupportedOperationException("Unimplemented method 'nmsg'");
    }

    @Override
    public int totmsg() {
        throw new UnsupportedOperationException("Unimplemented method 'totmsg'");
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
