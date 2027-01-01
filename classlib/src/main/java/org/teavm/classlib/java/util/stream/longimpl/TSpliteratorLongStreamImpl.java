package org.teavm.classlib.java.util.stream.longimpl;

import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import org.teavm.classlib.java.util.TSpliterator;

public class TSpliteratorLongStreamImpl extends TSimpleLongStreamImpl {
    private final TSpliterator.OfLong spliterator;

    public TSpliteratorLongStreamImpl(TSpliterator.OfLong spliterator) {
        this.spliterator = spliterator;
    }

    @Override
    public boolean next(LongPredicate consumer) {
        long[] value = new long[1];
        while (spliterator.tryAdvance((LongConsumer) v -> value[0] = v)) {
            if (!consumer.test(value[0])) {
                return true;
            }
        }
        return false;
    }
}
