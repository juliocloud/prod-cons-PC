package prodcons.v2;

import java.util.Objects;

public class ProdConsBuffer implements IProdConsBuffer {
    public int nfull, nempty;
    public int in, out;
    public final Message[] buff;
    public int consTime, prodTime, minProd, maxProd;
    public static int nmessage = 0;
    public static int totmessage = 0;
    public boolean productionFinished = false;

    public ProdConsBuffer(int bufSize, int consTime, int prodTime, int minProd, int maxProd) {

        this.consTime = consTime;
        this.prodTime = prodTime;
        this.minProd = minProd;
        this.maxProd = maxProd;
        
        buff = new Message[bufSize];
        nempty = 0;
        nfull = bufSize;
    }

    @Override
    public synchronized void put(Message m) throws InterruptedException {
        while (nfull == 0){
            System.out.println("Produtor: " + m.prodId + ". Aguardando");
            wait();
        }
        buff[in] = m;
        in = (in + 1) % buff.length;
        totmessage++;
        nmessage++;
        nempty++;
        nfull--;
        System.out.println("Produtor: " + m.prodId + ". Produziu msg");
        printBuff();
        notifyAll();
    }

    @Override
    public synchronized Message get() throws InterruptedException {
        while (nempty == 0 && !productionFinished){
            System.out.println("Consumidor aguardando ");
            wait(); // aqui a thread atual solta o lock. quando alguem chama notify, ele pega o lock de novo
        }

        if(nempty == 0 && productionFinished){
            System.out.println("Acordando outras");
            return null;
        }

        Message msg = buff[out];
        buff[out] = null;
        out = (out + 1) % buff.length;
        nmessage--;
        nfull++;
        nempty--;
        System.out.println("Consumidor consumiu : " + msg.seq);
        printBuff();
        notifyAll();
        return msg;
    }

    @Override
    public synchronized int nmsg() {
        return nmessage;
    }

    @Override
    public synchronized int totmsg() {
        return totmessage;
    }

    public synchronized void finishProduction(){
        productionFinished = true;
        notifyAll();
    }

    public void printBuff() {
        System.out.println("------------ Buffer -----------");
        for (Message o : buff) {
            if (!Objects.isNull(o)) {
                System.out.println("seq: " + o.seq);
                System.out.println("prodId: " + o.prodId);
            } else {
                System.out.println("seq: empty");
                System.out.println("prodId: empty");
            }
        }
        System.out.println("> Total produit: " + totmessage);
        System.out.println("> Dans Buffer: " + nmessage);
        System.out.println("---------------------------");
    }

}
