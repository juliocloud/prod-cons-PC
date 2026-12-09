package prodcons.v5;

import java.util.Arrays;
import java.util.Objects;

public class ProdConsBuffer implements IProdConsBuffer {
    public int nfull, nempty;
    public int in, out;
    public final Message[] buff;
    public int consTime, prodTime, minProd, maxProd;
    public static int nmessage = 0;
    public static int totmessage = 0;
    public boolean productionFinished = false;
    public int bufSize;
    public boolean consuming = false;

    public ProdConsBuffer(int bufSize, int consTime, int prodTime, int minProd, int maxProd) {
        this.bufSize = bufSize;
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
        while (nfull == 0) {
            wait();
        }
        buff[in] = m;
        in = (in + 1) % buff.length;
        totmessage++;
        nmessage++;
        nempty++;
        nfull--;
        System.out.println("----------------------------------------");
        System.out.println("Produtor: " + m.prodId + ". Produziu msg");
        printBuff();
        notifyAll();
    }

    @Override
    public synchronized Message get() throws InterruptedException {
        System.out.println("Consuming > " + consuming);
        while ((nempty == 0 && !productionFinished) || consuming) {
            wait(); // aqui a thread atual solta o lock. quando alguem chama notify, ele pega o lock
                    // de novo
        }

        if (nempty == 0 && productionFinished) {
            return null;
        }

        Message msg = buff[out];
        buff[out] = null;
        out = (out + 1) % buff.length;
        nmessage--;
        nfull++;
        nempty--;
        System.out.println("----------------------------------------");
        System.out.println("Consumidor consumiu : " + msg.seq);
        printBuff();
        notifyAll();
        return msg;
    }

    @Override
    public synchronized Message[] get(int k) throws InterruptedException {
        int total = k;
        System.out.println(Thread.currentThread().getId() + "----- quer consumir  " + total + " mensagens");
        int min = Math.min(k, bufSize);
        Message[] msgs = new Message[k];
        int taken = 0;
        while (consuming) {
            wait();
        }

        consuming = true;
        try {
            if (nempty <= 0 && productionFinished) {
                consuming = false;
                return null;
            }

            while (k != 0) {
                while (nempty < min && !productionFinished) {
                    notifyAll();
                    wait();
                }
                if (nempty <= 0 && productionFinished) {
                    consuming = false;
                    return taken == 0 ? null : Arrays.copyOf(msgs, taken);
                }
                if(productionFinished){
                    min = Math.min(min, nempty);
                }
                for (int i = 0; i < min; i++) {
                    Message m = buff[out];
                    msgs[taken++] = m;
                    buff[out] = null;
                    out = (out + 1) % bufSize;
                    k--;
                    nmessage--;
                    nfull++;
                    nempty--;
                }
                System.out.println("----------------------------------------");
                System.out.println(Thread.currentThread().getId() + ": consumiu " + min + "mensagens " + "(" + (total-k) + "/" + total + ")");
                printBuff();
                
                min = Math.min(k, bufSize);
            }
        } finally {

            consuming = false;
            notifyAll();
        }
        return msgs;
    }

    @Override
    public synchronized int nmsg() {
        return nmessage;
    }

    @Override
    public synchronized int totmsg() {
        return totmessage;
    }

    public synchronized void finishProduction() {
        productionFinished = true;
        notifyAll();
    }

    public void printBuff() {
        String sep = "+------+--------+-------+----------+\n";
        StringBuilder sb = new StringBuilder();

        sb.append("Buffer (").append(nempty).append("/").append(buff.length).append(")\n");
        sb.append(sep);
        sb.append(String.format("| %-4s | %-6s | %-5s | %-8s |\n", "Case", "ProdId", "Seq", "Ponteiro"));
        sb.append(sep);

        for (int i = 0; i < buff.length; i++) {
            Message m = buff[i];
            String ptr = (i == in && i == out) ? "IN / OUT"
                    : (i == in) ? "IN"
                            : (i == out) ? "OUT" : "";
            sb.append(String.format("| %-4d | %-6s | %-5s | %-8s |\n",
                    i,
                    m == null ? "-" : String.valueOf(m.prodId),
                    m == null ? "-" : String.valueOf(m.seq),
                    ptr));
        }
        sb.append(sep);

        System.out.print(sb);
    }

}
