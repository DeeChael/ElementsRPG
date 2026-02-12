package net.deechael.elementsrpg.attachment;

import com.mojang.serialization.Codec;

public class CritAttachment {

    public static final Codec<CritAttachment> CODEC = Codec.INT.xmap(CritAttachment::new, CritAttachment::getCounter);

    private int nonCritCounter = 0;

    public CritAttachment() {
    }

    public CritAttachment(int counter) {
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
