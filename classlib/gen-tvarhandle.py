#!/usr/bin/env python3
"""Generates TVarHandle class with the signature-polymorphic descriptors used by
reachable Netty, Guava and Caffeine call sites. Java source cannot declare
methods that differ only by return type, so the class is emitted as bytecode.
The default bodies are placeholders until a runtime implementation is wired."""
import json
import struct
import sys

METHODS = [
    ("compareAndSet", "(Lcom/google/common/util/concurrent/AbstractFutureState;Lcom/google/common/util/concurrent/AbstractFuture$Listener;Lcom/google/common/util/concurrent/AbstractFuture$Listener;)Z"),
    ("compareAndSet", "(Lcom/google/common/util/concurrent/AbstractFutureState;Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;)Z"),
    ("compareAndSet", "(Lcom/google/common/util/concurrent/AbstractFutureState;Ljava/lang/Object;Ljava/lang/Object;)Z"),
    ("compareAndSet", "(Lio/netty/util/ReferenceCounted;II)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/RefCnt;II)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseLinkedVarHandleQueueProducerNodeRef;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueColdProducerFields;JJ)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueProducerFields;JJ)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpmcVarHandleArrayQueueConsumerIndexField;JJ)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpmcVarHandleArrayQueueProducerIndexField;JJ)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpscVarHandleArrayQueueProducerIndexField;JJ)Z"),
    ("compareAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/unpadded/MpscVarHandleUnpaddedArrayQueueProducerIndexField;JJ)Z"),
    ("get", "(Lio/netty/util/ReferenceCounted;)I"),
    ("get", "(Lio/netty/util/internal/RefCnt;)I"),
    ("get", "(Ljava/lang/foreign/MemorySegment;)I"),
    ("get", "(Ljava/lang/foreign/MemorySegment;)J"),
    ("get", "(Ljava/lang/foreign/MemorySegment;)S"),
    ("get", "(Ljava/nio/ByteBuffer;I)I"),
    ("get", "(Ljava/nio/ByteBuffer;I)J"),
    ("get", "(Ljava/nio/ByteBuffer;I)S"),
    ("get", "([BI)I"),
    ("get", "([BI)J"),
    ("get", "([BI)S"),
    ("getAcquire", "(Lio/netty/util/ReferenceCounted;)I"),
    ("getAcquire", "(Lio/netty/util/internal/RefCnt;)I"),
    ("getAcquire", "([JI)J"),
    ("getAcquire", "([Ljava/lang/Object;I)Ljava/lang/Object;"),
    ("getAndAdd", "(Lio/netty/util/ReferenceCounted;I)I"),
    ("getAndAdd", "(Lio/netty/util/internal/RefCnt;I)I"),
    ("getAndAdd", "(Lio/netty/util/internal/RefCnt;I)V"),
    ("getAndSet", "(Lcom/google/common/util/concurrent/AbstractFutureState;Lcom/google/common/util/concurrent/AbstractFuture$Listener;)Lcom/google/common/util/concurrent/AbstractFuture$Listener;"),
    ("getAndSet", "(Lcom/google/common/util/concurrent/AbstractFutureState;Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;)Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;"),
    ("getAndSet", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseLinkedVarHandleQueueProducerNodeRef;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;"),
    ("getVolatile", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseLinkedVarHandleQueueConsumerNodeRef;)Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;"),
    ("getVolatile", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueConsumerFields;)J"),
    ("getVolatile", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpscVarHandleArrayQueueConsumerIndexField;)J"),
    ("getVolatile", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/unpadded/MpscVarHandleUnpaddedArrayQueueConsumerIndexField;)J"),
    ("getVolatile", "([JI)J"),
    ("getVolatile", "([Ljava/lang/Object;I)Ljava/lang/Object;"),
    ("set", "(Lio/netty/util/ReferenceCounted;I)V"),
    ("set", "(Lio/netty/util/internal/RefCnt;I)V"),
    ("set", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)V"),
    ("set", "(Ljava/lang/foreign/MemorySegment;I)V"),
    ("set", "(Ljava/lang/foreign/MemorySegment;J)V"),
    ("set", "(Ljava/lang/foreign/MemorySegment;S)V"),
    ("set", "(Ljava/nio/ByteBuffer;II)V"),
    ("set", "(Ljava/nio/ByteBuffer;IJ)V"),
    ("set", "(Ljava/nio/ByteBuffer;IS)V"),
    ("set", "([BII)V"),
    ("set", "([BIJ)V"),
    ("set", "([BIS)V"),
    ("set", "([JIJ)V"),
    ("set", "([Ljava/lang/Object;ILjava/lang/Object;)V"),
    ("setRelease", "(Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;)V"),
    ("setRelease", "(Lcom/google/common/util/concurrent/AbstractFutureState$Waiter;Ljava/lang/Thread;)V"),
    ("setRelease", "(Lio/netty/util/ReferenceCounted;I)V"),
    ("setRelease", "(Lio/netty/util/internal/RefCnt;I)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseLinkedVarHandleQueueConsumerNodeRef;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseLinkedVarHandleQueueProducerNodeRef;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueColdProducerFields;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueConsumerFields;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/BaseMpscLinkedVarHandleArrayQueueProducerFields;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/LinkedQueueVarHandleNode;)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpscVarHandleArrayQueueConsumerIndexField;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/MpscVarHandleArrayQueueProducerLimitField;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/unpadded/MpscVarHandleUnpaddedArrayQueueConsumerIndexField;J)V"),
    ("setRelease", "(Lio/netty/util/internal/shaded/org/jctools/queues/varhandle/unpadded/MpscVarHandleUnpaddedArrayQueueProducerLimitField;J)V"),
    ("setRelease", "([JIJ)V"),
    ("setRelease", "([Ljava/lang/Object;ILjava/lang/Object;)V"),
    ("setVolatile", "([Ljava/lang/Object;ILjava/lang/Object;)V"),
    ("storeStoreFence", "()V"),
]

class CP:
    def __init__(self):
        self.entries = []
        self.index = {}

    def add(self, key, data):
        if key in self.index:
            return self.index[key]
        self.entries.append(data)
        idx = len(self.entries)
        self.index[key] = idx
        return idx

    def utf8(self, text):
        raw = text.encode('utf-8')
        return self.add(('u', text), b'\x01' + struct.pack('>H', len(raw)) + raw)

    def cls(self, name):
        return self.add(('c', name), b'\x07' + struct.pack('>H', self.utf8(name)))

    def nat(self, name, desc):
        return self.add(('nt', name, desc), b'\x0c' + struct.pack('>HH', self.utf8(name), self.utf8(desc)))

    def mref(self, owner, name, desc):
        return self.add(('mr', owner, name, desc), b'\x0a' + struct.pack('>HH', self.cls(owner), self.nat(name, desc)))

    def encode(self):
        return struct.pack('>H', len(self.entries) + 1) + b''.join(self.entries)

def param_slots(desc):
    params = desc[1:desc.index(')')]
    slots = 1
    i = 0
    while i < len(params):
        c = params[i]
        if c in 'JD':
            slots += 2
            i += 1
        elif c == 'L':
            slots += 1
            i = params.index(';', i) + 1
        elif c == '[':
            slots += 1
            i += 1
            while params[i] == '[':
                i += 1
            if params[i] == 'L':
                i = params.index(';', i) + 1
            else:
                i += 1
        else:
            slots += 1
            i += 1
    return slots

def ret_type(desc):
    return desc[desc.index(')') + 1:]

def method_code(name, desc, cp):
    rt = ret_type(desc)
    if rt == 'V':
        code, max_stack = b'\xb1', 0
    elif rt in 'ZBCSI':
        code, max_stack = b'\x03\xac', 1
    elif rt == 'J':
        code, max_stack = b'\x09\xad', 2
    elif rt == 'F':
        code, max_stack = b'\x0b\xae', 1
    elif rt == 'D':
        code, max_stack = b'\x0e\xaf', 2
    else:
        code, max_stack = b'\x01\xb0', 1
    return code, max_stack, param_slots(desc)

def build_class():
    cp = CP()
    this_cls = cp.cls('org/teavm/classlib/java/lang/invoke/TVarHandle')
    super_cls = cp.cls('java/lang/Object')
    code_name = cp.utf8('Code')
    init_name = cp.utf8('<init>')
    init_desc = cp.utf8('()V')
    obj_init = cp.mref('java/lang/Object', '<init>', '()V')
    methods = []
    # constructor
    init_code = b'\x2a\xb7' + struct.pack('>H', obj_init) + b'\xb1'
    methods.append((0x0001, init_name, init_desc, 1, 1, init_code))
    seen = set()
    for name, desc in METHODS:
        if (name, desc) in seen:
            continue
        seen.add((name, desc))
        code, max_stack, max_locals = method_code(name, desc, cp)
        methods.append((0x0001, cp.utf8(name), cp.utf8(desc), max_stack, max_locals, code))
    body = struct.pack('>HHH', 0x0021, this_cls, super_cls)
    body += struct.pack('>H', 0)  # interfaces
    body += struct.pack('>H', 0)  # fields
    body += struct.pack('>H', len(methods))
    for flags, name_i, desc_i, max_stack, max_locals, code in methods:
        attr = struct.pack('>HHI', max_stack, max_locals, len(code)) + code
        attr += struct.pack('>HH', 0, 0)  # exception table
        attr += struct.pack('>H', 0)  # attributes
        code_attr = struct.pack('>HI', code_name, len(attr)) + attr
        body += struct.pack('>HHHH', flags, name_i, desc_i, 1) + code_attr
    body += struct.pack('>H', 0)  # class attributes
    return b'\xca\xfe\xba\xbe' + struct.pack('>HH', 0, 49) + cp.encode() + body

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'classlib/src/main/resources/org/teavm/classlib/java/lang/invoke/TVarHandle.class'
    with open(out, 'wb') as f:
        f.write(build_class())
    print('wrote', out)
