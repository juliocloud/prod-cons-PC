package prodcons.v3;

import java.io.IOException;
import java.util.Properties;

public class TestProdCons {
    public Properties properties;

    public int nProd;
    public int minProd;
    public int maxProd;
    public int prodTime;

    public int nCons;
    public int consTime;
    
    public int buffSize;
    public ProdConsBuffer prodConsBuffer;

    public TestProdCons () throws IOException{
        properties = new Properties();
        properties.loadFromXML(TestProdCons.class.getClassLoader().getResourceAsStream("prodcons/options.xml"));
        nProd = Integer.parseInt(properties.getProperty("nProd"));
        nCons = Integer.parseInt(properties.getProperty("nCons"));
        buffSize = Integer.parseInt(properties.getProperty("bufSz"));
        consTime = Integer.parseInt(properties.getProperty("consTime"));
        prodTime = Integer.parseInt(properties.getProperty("prodTime"));
        minProd = Integer.parseInt(properties.getProperty("minProd"));
        maxProd = Integer.parseInt(properties.getProperty("maxProd"));
        prodConsBuffer = new ProdConsBuffer(buffSize, consTime, prodTime, minProd, maxProd);
    }

    public void run() throws InterruptedException {
        Consumer[] consumers = new Consumer[nCons];
        Producer[] producers = new Producer[nProd];

        for(int i = 0; i < nCons; i++){
            consumers[i] = new Consumer(prodConsBuffer);
            consumers[i].start();
        }

        for(int i = 0; i < nProd; i++){
            producers[i] = new Producer(prodConsBuffer);
            producers[i].start();
        }

        for(Producer p : producers) {
            p.join();
        }

        prodConsBuffer.finishProduction();

        for(Consumer c : consumers) {
            c.join();
        }
        
    }
}
