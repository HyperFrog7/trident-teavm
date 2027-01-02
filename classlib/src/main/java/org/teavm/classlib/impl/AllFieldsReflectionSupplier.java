package org.teavm.classlib.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.teavm.classlib.ReflectionContext;
import org.teavm.classlib.ReflectionSupplier;

public class AllFieldsReflectionSupplier implements ReflectionSupplier {
    private static final Map<String, Set<String>> FIELDS = new HashMap<>();

    static {
        FIELDS.put("com.github.benmanes.caffeine.cache.BBHeader$ReadAndWriteCounterRef", set("writeCounter"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BBHeader$ReadCounterRef", set("readCounter"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BLCHeader$DrainStatusRef", set("drainStatus"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BaseMpscLinkedArrayQueueColdProducerFields", set("producerLimit"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BaseMpscLinkedArrayQueueConsumerFields", set("consumerIndex"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BaseMpscLinkedArrayQueueProducerFields", set("producerIndex"));
        FIELDS.put("com.github.benmanes.caffeine.cache.BoundedLocalCache", set("refreshes"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FD", set("value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FDA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FDAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FDAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FDR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FDW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FS", set("key", "value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FSA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FSAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FSAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FSR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FSW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FW", set("value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FWA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FWAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FWAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FWR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.FWW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.LocalCacheFactory", set("FACTORY"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PD", set("value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PDA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PDAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PDAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PDR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PDW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PS", set("key", "value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PSA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PSAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PSAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PSR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PSW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PW", set("value"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PWA", set("accessTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PWAR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PWAW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PWR", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.PWW", set("writeTime"));
        FIELDS.put("com.github.benmanes.caffeine.cache.StripedBuffer", set("tableBusy"));
        FIELDS.put("com.github.benmanes.caffeine.cache.UnboundedLocalCache", set("refreshes"));
        FIELDS.put("com.google.common.util.concurrent.AbstractFutureState", set("listenersField", "valueField", "waitersField"));
        FIELDS.put("com.google.common.util.concurrent.AbstractFutureState$Waiter", set("next", "thread"));
        FIELDS.put("io.netty.util.internal.RefCnt", set("value"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.BaseLinkedVarHandleQueueConsumerNodeRef", set("consumerNode"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.BaseLinkedVarHandleQueueProducerNodeRef", set("producerNode"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.BaseMpscLinkedVarHandleArrayQueueColdProducerFields", set("producerLimit"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.BaseMpscLinkedVarHandleArrayQueueConsumerFields", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.BaseMpscLinkedVarHandleArrayQueueProducerFields", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.LinkedQueueVarHandleNode", set("next"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.MpmcVarHandleArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.MpmcVarHandleArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.MpscVarHandleArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.MpscVarHandleArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.MpscVarHandleArrayQueueProducerLimitField", set("producerLimit"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.unpadded.MpscVarHandleUnpaddedArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.unpadded.MpscVarHandleUnpaddedArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.varhandle.unpadded.MpscVarHandleUnpaddedArrayQueueProducerLimitField", set("producerLimit"));
        FIELDS.put("io.netty.buffer.AdaptivePoolingAllocator$Magazine", set("nextInLine"));
        FIELDS.put("io.netty.buffer.AdaptivePoolingAllocator$SizeClassedChunk", set("state"));
        FIELDS.put("io.netty.channel.AbstractChannelHandlerContext", set("handlerState"));
        FIELDS.put("io.netty.channel.ChannelOutboundBuffer", set("totalPendingSize", "unwritable"));
        FIELDS.put("io.netty.channel.DefaultChannelConfig", set("autoRead", "writeBufferWaterMark"));
        FIELDS.put("io.netty.channel.DefaultChannelPipeline", set("estimatorHandle"));
        FIELDS.put("io.netty.channel.local.LocalChannel", set("finishReadFuture", "state"));
        FIELDS.put("io.netty.util.DefaultAttributeMap", set("attributes"));
        FIELDS.put("io.netty.util.DefaultAttributeMap$DefaultAttribute", set("attributeMap"));
        FIELDS.put("io.netty.util.HashedWheelTimer", set("workerState"));
        FIELDS.put("io.netty.util.HashedWheelTimer$HashedWheelTimeout", set("state"));
        FIELDS.put("io.netty.util.Recycler$DefaultHandle", set("state"));
        FIELDS.put("io.netty.util.ResourceLeakDetector$DefaultResourceLeak", set("head", "droppedRecords"));
        FIELDS.put("io.netty.util.concurrent.ConcurrentSkipListIntObjMultimap", set("head"));
        FIELDS.put("io.netty.util.concurrent.ConcurrentSkipListIntObjMultimap$Node", set("next", "val"));
        FIELDS.put("io.netty.util.concurrent.ConcurrentSkipListIntObjMultimap$Index", set("right"));
        FIELDS.put("io.netty.util.concurrent.DefaultPromise", set("result"));
        FIELDS.put("io.netty.util.concurrent.MpscIntQueue$MpscAtomicIntegerArrayQueue", set("producerIndex", "producerLimit", "consumerIndex"));
        FIELDS.put("io.netty.util.concurrent.SingleThreadEventExecutor", set("state", "threadProperties", "accumulatedActiveTimeNanos", "consecutiveIdleCycles", "consecutiveBusyCycles"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.BaseLinkedAtomicQueueConsumerNodeRef", set("consumerNode"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.BaseLinkedAtomicQueueProducerNodeRef", set("producerNode"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.BaseMpscLinkedAtomicArrayQueueColdProducerFields", set("producerLimit"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.BaseMpscLinkedAtomicArrayQueueConsumerFields", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.BaseMpscLinkedAtomicArrayQueueProducerFields", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.MpmcAtomicArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.MpmcAtomicArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.MpscAtomicArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.MpscAtomicArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.MpscAtomicArrayQueueProducerLimitField", set("producerLimit"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.unpadded.MpscAtomicUnpaddedArrayQueueConsumerIndexField", set("consumerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.unpadded.MpscAtomicUnpaddedArrayQueueProducerIndexField", set("producerIndex"));
        FIELDS.put("io.netty.util.internal.shaded.org.jctools.queues.atomic.unpadded.MpscAtomicUnpaddedArrayQueueProducerLimitField", set("producerLimit"));
    }

    @Override
    public Collection<String> getAccessibleFields(ReflectionContext context, String className) {
        Set<String> fields = FIELDS.get(className);
        return fields != null ? fields : Collections.emptyList();
    }

    private static Set<String> set(String... names) {
        Set<String> result = new HashSet<>();
        Collections.addAll(result, names);
        return Collections.unmodifiableSet(result);
    }
}
