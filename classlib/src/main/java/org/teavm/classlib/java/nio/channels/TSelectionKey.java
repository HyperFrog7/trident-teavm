package org.teavm.classlib.java.nio.channels;

import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;

public class TSelectionKey {
    public static final int OP_READ = 1;
    public static final int OP_WRITE = 4;
    public static final int OP_CONNECT = 8;
    public static final int OP_ACCEPT = 16;

    private int interestOps;
    private int readyOps;
    private boolean valid = true;
    private final SelectableChannel channel;
    private final Object attachment;

    public TSelectionKey(SelectableChannel channel, int ops, Object attachment) {
        this.channel = channel;
        this.interestOps = ops;
        this.attachment = attachment;
    }

    public Object attachment() {
        return attachment;
    }

    public SelectableChannel channel() {
        return channel;
    }

    public int interestOps() {
        return interestOps;
    }

    public SelectionKey interestOps(int ops) {
        this.interestOps = ops;
        return (SelectionKey) (Object) this;
    }

    public boolean isValid() {
        return valid;
    }

    public void cancel() {
        valid = false;
    }

    public int readyOps() {
        return readyOps;
    }

    public Selector selector() {
        return null;
    }
}
