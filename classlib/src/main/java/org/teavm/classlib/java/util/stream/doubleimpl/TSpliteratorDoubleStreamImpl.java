package org.teavm.classlib.java.util.stream.doubleimpl;

import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import org.teavm.classlib.java.util.TSpliterator;

public class TSpliteratorDoubleStreamImpl extends TSimpleDoubleStreamImpl {
    private final TSpliterator.OfDouble spliterator;

    public TSpliteratorDoubleStreamImpl(TSpliterator.OfDouble spliterator) {
        this.spliterator = spliterator;
    }

    @Override
    public boolean next(DoublePredicate consumer) {
        double[] value = new double[1];
        while (spliterator.tryAdvance((DoubleConsumer) v -> value[0] = v)) {
            if (!consumer.test(value[0])) {
                return true;
            }
        }
        return false;
    }
}
