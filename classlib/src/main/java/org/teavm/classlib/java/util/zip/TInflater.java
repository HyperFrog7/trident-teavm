/*
 *  Copyright 2017 Alexey Andreev.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package org.teavm.classlib.java.util.zip;

import com.jcraft.jzlib.GZIPException;
import com.jcraft.jzlib.Inflater;
import com.jcraft.jzlib.JZlib;
import java.util.Arrays;
import org.teavm.classlib.java.lang.TAutoCloseable;

public class TInflater implements TAutoCloseable {
    private boolean finished;
    private boolean nowrap;
    int inLength;
    int inRead;
    private boolean needsDictionary;
    private Inflater impl;

    public TInflater() {
        this(false);
    }

    public TInflater(boolean noHeader) {
        nowrap = noHeader;
        try {
            impl = new Inflater(noHeader);
        } catch (GZIPException e) {
            // Do nothing
        }
    }

    public void end() {
        inRead = 0;
        inLength = 0;
        impl = null;
    }

    public boolean finished() {
        return finished;
    }

    public int getAdler() {
        if (impl == null) {
            throw new IllegalStateException();
        }
        return (int) impl.getAdler();
    }

    private native int getAdlerImpl(long handle);

    public long getBytesRead() {
        if (impl == null) {
            throw new IllegalStateException();
        }
        return impl.getTotalIn();
    }

    public long getBytesWritten() {
        if (impl == null) {
            throw new IllegalStateException();
        }
        return impl.getTotalOut();
    }

    public int getRemaining() {
        return inLength - inRead;
    }

    public int getTotalIn() {
        return (int) getBytesRead();
    }

    private native long getTotalInImpl(long handle);

    public int getTotalOut() {
        return (int) getBytesWritten();
    }

    private native long getTotalOutImpl(long handle);

    public int inflate(byte[] buf) throws TDataFormatException {
        return inflate(buf, 0, buf.length);
    }

    public int inflate(java.nio.ByteBuffer buf) throws TDataFormatException {
        if (buf == null) {
            throw new NullPointerException();
        }
        if (buf.isReadOnly()) {
            throw new java.nio.ReadOnlyBufferException();
        }
        if (buf.hasArray()) {
            int position = buf.position();
            int count = inflate(buf.array(), position + buf.arrayOffset(), buf.remaining());
            buf.position(position + count);
            return count;
        }
        byte[] tmp = new byte[buf.remaining()];
        int count = inflate(tmp, 0, tmp.length);
        buf.put(tmp, 0, count);
        return count;
    }

    public int inflate(byte[] buf, int off, int nbytes) throws TDataFormatException {
        // avoid int overflow, check null buf
        if (off > buf.length || nbytes < 0 || off < 0 || buf.length - off < nbytes) {
            throw new ArrayIndexOutOfBoundsException();
        }

        if (impl == null) {
            throw new IllegalStateException();
        }

        long lastInSize = impl.total_in;
        long lastOutSize = impl.total_out;
        boolean neededDict = needsDictionary;
        needsDictionary = false;
        impl.setOutput(buf, off, nbytes);

        int errCode = impl.inflate(0);
        switch (errCode) {
            case JZlib.Z_OK:
                break;
            case JZlib.Z_NEED_DICT:
                needsDictionary = true;
                break;
            case JZlib.Z_STREAM_END:
                finished = true;
                break;
            default:
                throw new TDataFormatException("Error occurred: " + errCode);
        }

        if (needsDictionary && neededDict) {
            throw new TDataFormatException();
        }

        inRead += impl.total_in - lastInSize;
        return (int) (impl.total_out - lastOutSize);
    }

    public boolean needsDictionary() {
        return needsDictionary;
    }

    public boolean needsInput() {
        return inRead == inLength;
    }

    public void reset() {
        if (impl == null) {
            throw new NullPointerException();
        }
        finished = false;
        needsDictionary = false;
        inLength = 0;
        inRead = 0;
        impl.init(nowrap);
    }

    private native void resetImpl(long handle);

    public void setDictionary(byte[] buf) {
        setDictionary(buf, 0, buf.length);
    }

    public void setDictionary(byte[] buf, int off, int nbytes) {
        if (impl == null) {
            throw new IllegalStateException();
        }
        // avoid int overflow, check null buf
        if (off <= buf.length && nbytes >= 0 && off >= 0 && buf.length - off >= nbytes) {
            if (off > 0) {
                buf = Arrays.copyOfRange(buf, off, buf.length);
            }
            impl.setDictionary(buf, nbytes);
        } else {
            throw new ArrayIndexOutOfBoundsException();
        }
    }
    public void setInput(byte[] buf) {
        setInput(buf, 0, buf.length);
    }

    public void setInput(java.nio.ByteBuffer buf) {
        if (buf == null) {
            throw new NullPointerException();
        }
        if (buf.hasArray()) {
            int position = buf.position();
            int count = buf.remaining();
            setInput(buf.array(), position + buf.arrayOffset(), count);
            buf.position(position + count);
            return;
        }
        byte[] bytes = new byte[buf.remaining()];
        buf.get(bytes);
        setInput(bytes);
    }

    public void setInput(byte[] buf, int off, int nbytes) {
        if (impl == null) {
            throw new IllegalStateException();
        }
        // avoid int overflow, check null buf
        if (off <= buf.length && nbytes >= 0 && off >= 0 && buf.length - off >= nbytes) {
            inRead = 0;
            inLength = nbytes;
            impl.setInput(buf, off, nbytes, false);
        } else {
            throw new ArrayIndexOutOfBoundsException();
        }
    }

    @Override
    public void close() throws Exception {
        end();
    }
}
