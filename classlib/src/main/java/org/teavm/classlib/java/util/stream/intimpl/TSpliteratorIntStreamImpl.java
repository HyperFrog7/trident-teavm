package org.teavm.classlib.java.util.stream.intimpl;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import org.teavm.classlib.java.util.TSpliterator;

public class TSpliteratorIntStreamImpl extends TSimpleIntStreamImpl {
    private final TSpliterator.OfInt spliterator;

    public TSpliteratorIntStreamImpl(TSpliterator.OfInt spliterator) {
        this.spliterator = spliterator;
    }

    @Override
    public boolean next(IntPredicate consumer) {
        int[] value = new int[1];
        while (spliterator.tryAdvance((IntConsumer) v -> value[0] = v)) {
            if (!consumer.test(value[0])) {
                return true;
            }
        }
        return false;
    }
}
