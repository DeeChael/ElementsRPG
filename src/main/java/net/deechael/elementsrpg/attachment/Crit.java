package net.deechael.elementsrpg.attachment;

import com.mojang.serialization.Codec;

public class Crit {

    public static final Codec<Crit> CODEC = Codec.INT.xmap(Crit::new, Crit::getCounter);

    private int nonCritCounter = 0;

    public Crit() {
    }

    public Crit(int counter) {
        this.nonCritCounter = counter;
    }

    public int getCounter() {
        return nonCritCounter;
    }

    public void setCounter(int val) {
        this.nonCritCounter = val;
    }

    public void increment() {
        this.nonCritCounter++;
    }

    public void reset() {
        this.nonCritCounter = 0;
    }


}
