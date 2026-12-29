package com.fogsense.gateway.deduplication;

public class MessageDeduplicator {
    
    private long lastProcessedSeq = 0;

    public boolean isDuplicate(long seq) {
        if (seq <= lastProcessedSeq) {
            return true;
        }
        lastProcessedSeq = seq;
        return false;
    }

    public void markReceived(long seq) {
        lastProcessedSeq = Math.max(lastProcessedSeq, seq);
    }

    public void reset() {
        lastProcessedSeq = 0;
    }

    public long getLastProcessedSeq() {
        return lastProcessedSeq;
    }
}
