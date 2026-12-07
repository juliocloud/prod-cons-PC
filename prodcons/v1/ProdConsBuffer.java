package prodcons.v1;


public class ProdConsBuffer implements IProdConsBuffer {
    public int nfull, nempty;
    public int in, out;
    public final Message[] buff;
    public int consTime, prodTime, minProd, maxProd;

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
        while (nfull == 0) {
            wait();
        }
        buff[in] = m;
        in = (in + 1) % buff.length;
        nempty++;
        nfull--;
        System.out.println("Producteur " + m.prodId + " : a produit le message " + m.seq);
        printBuff();
        notifyAll();
    }

    @Override
    public synchronized Message get() throws InterruptedException {
        while (nempty == 0) {
            wait();
        }
        Message msg = buff[out];
        buff[out] = null;
        out = (out + 1) % buff.length;
        nfull++;
        nempty--;
        System.out.println("Consommateur : a consommé le message " + msg.seq);
        printBuff();
        notifyAll();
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

    public void printBuff() {
        String sep = "+------+--------+-------+----------+\n";
        StringBuilder sb = new StringBuilder();

        sb.append("Buffer (").append(nempty).append("/").append(buff.length).append(")\n");
        sb.append(sep);
        sb.append(String.format("| %-4s | %-6s | %-5s | %-8s |\n", "Case", "ProdId", "Seq", "Pointeur"));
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