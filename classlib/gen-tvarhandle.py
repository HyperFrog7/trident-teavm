#!/usr/bin/env python3
"""Generates TVarHandle with the signature-polymorphic accessors reachable from
Guava, Caffeine and Netty. Each method boxes its operands and calls
TVarHandleSupport, which implements field, array, byte[] view and ByteBuffer
view access on the single browser thread."""
import os
import struct
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
METHODS_FILE = os.path.join(HERE, "varhandle-methods.txt")

GET_OPS = {"get", "getVolatile", "getOpaque", "getAcquire"}
SET_OPS = {"set", "setRelease", "setOpaque", "setVolatile"}
CAS_OPS = {"compareAndSet", "weakCompareAndSet", "weakCompareAndSetPlain",
           "weakCompareAndSetAcquire", "weakCompareAndSetRelease"}
GETSET_OPS = {"getAndSet", "getAndSetAcquire", "getAndSetRelease"}
GETADD_OPS = {"getAndAdd", "getAndAddAcquire", "getAndAddRelease"}
FENCE_OPS = {"storeStoreFence", "loadLoadFence", "acquireFence", "releaseFence", "fullFence"}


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
        if len(raw) > 65535:
            raise ValueError("utf8 constant too large")
        return self.add(('u', text), b'\x01' + struct.pack('>H', len(raw)) + raw)

    def cls(self, name):
        return self.add(('c', name), b'\x07' + struct.pack('>H', self.utf8(name)))

    def nat(self, name, desc):
        return self.add(('nt', name, desc), b'\x0c' + struct.pack('>HH', self.utf8(name), self.utf8(desc)))

    def mref(self, owner, name, desc):
        return self.add(('mr', owner, name, desc),
                        b'\x0a' + struct.pack('>HH', self.cls(owner), self.nat(name, desc)))

    def fref(self, owner, name, desc):
        return self.add(('fr', owner, name, desc),
                        b'\x09' + struct.pack('>HH', self.cls(owner), self.nat(name, desc)))

    def encode(self):
        return struct.pack('>H', len(self.entries) + 1) + b''.join(self.entries)


def parse_params(desc):
    params = desc[1:desc.index(')')]
    out = []
    i = 0
    while i < len(params):
        start = i
        while params[i] == '[':
            i += 1
        if params[i] == 'L':
            i = params.index(';', i) + 1
        else:
            i += 1
        out.append(params[start:i])
    return out


def ret_type(desc):
    return desc[desc.index(')') + 1:]


def param_slots(desc):
    slots = 1
    for p in parse_params(desc):
        slots += 2 if p in ('J', 'D') else 1
    return slots


def load_bytes(op, slot):
    short_op = {'a': 0x19, 'i': 0x15, 'l': 0x16, 'f': 0x17, 'd': 0x18}[op]
    if slot <= 3:
        return bytes([{'a': 0x2a, 'i': 0x1a, 'l': 0x1e, 'f': 0x22, 'd': 0x26}[op] + slot])
    return bytes([short_op, slot])


def box_primitive(cp, kind):
    owner, desc = {
        'Z': ('java/lang/Boolean', '(Z)Ljava/lang/Boolean;'),
        'B': ('java/lang/Byte', '(B)Ljava/lang/Byte;'),
        'S': ('java/lang/Short', '(S)Ljava/lang/Short;'),
        'C': ('java/lang/Character', '(C)Ljava/lang/Character;'),
        'I': ('java/lang/Integer', '(I)Ljava/lang/Integer;'),
        'J': ('java/lang/Long', '(J)Ljava/lang/Long;'),
        'F': ('java/lang/Float', '(F)Ljava/lang/Float;'),
        'D': ('java/lang/Double', '(D)Ljava/lang/Double;'),
    }[kind]
    return b'\xb8' + struct.pack('>H', cp.mref(owner, 'valueOf', desc))


def push_arg(cp, ptype, slot):
    code = b''
    if ptype in 'ZBCSIJFD':
        op = {'Z': 'i', 'B': 'i', 'S': 'i', 'C': 'i', 'I': 'i', 'J': 'l', 'F': 'f', 'D': 'd'}[ptype]
        code += load_bytes(op, slot)
        code += box_primitive(cp, ptype)
    else:
        code += load_bytes('a', slot)
    return code


def slot_map(params):
    slots = []
    s = 1
    for p in params:
        slots.append(s)
        s += 2 if p in ('J', 'D') else 1
    return slots


def helper_call(cp, name, desc):
    return b'\xb8' + struct.pack('>H', cp.mref('org/teavm/classlib/java/lang/invoke/TVarHandleSupport', name, desc))


def unbox_return(cp, rt):
    if rt == 'Z':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Boolean'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Boolean', 'booleanValue', '()Z'))
        return code + b'\xac'
    if rt == 'B':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Byte'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Byte', 'byteValue', '()B'))
        return code + b'\xac'
    if rt == 'S':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Short'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Short', 'shortValue', '()S'))
        return code + b'\xac'
    if rt == 'C':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Character'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Character', 'charValue', '()C'))
        return code + b'\xac'
    if rt == 'I':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Integer'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Integer', 'intValue', '()I'))
        return code + b'\xac'
    if rt == 'J':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Long'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Long', 'longValue', '()J'))
        return code + b'\xad'
    if rt == 'F':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Float'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Float', 'floatValue', '()F'))
        return code + b'\xae'
    if rt == 'D':
        code = b'\xc0' + struct.pack('>H', cp.cls('java/lang/Double'))
        code += b'\xb6' + struct.pack('>H', cp.mref('java/lang/Double', 'doubleValue', '()D'))
        return code + b'\xaf'
    if rt.startswith('L') or rt.startswith('['):
        if rt.startswith('L'):
            cls_name = rt[1:-1]
        else:
            cls_name = rt
        if cls_name == 'java/lang/Object':
            return b'\xb0'
        return b'\xc0' + struct.pack('>H', cp.cls(cls_name)) + b'\xb0'
    raise ValueError('unknown return type ' + rt)


def method_code(cp, name, desc):
    params = parse_params(desc)
    slots = slot_map(params)
    rt = ret_type(desc)
    vh_desc = 'Lorg/teavm/classlib/java/lang/invoke/TVarHandle;'
    arg_desc = 'Ljava/lang/Object;'
    code = b'\x2a'  # aload_0

    if name in FENCE_OPS:
        return b'\xb1', 1, param_slots(desc)

    if name in GET_OPS:
        if len(params) == 0:
            code += b'\x01\x01'
        elif len(params) == 1:
            code += push_arg(cp, params[0], slots[0]) + b'\x01'
        else:
            code += push_arg(cp, params[0], slots[0]) + push_arg(cp, params[1], slots[1])
        code += helper_call(cp, 'get', '(' + vh_desc + arg_desc + arg_desc + ')' + arg_desc)
    elif name in SET_OPS:
        if len(params) == 1:
            code += b'\x01\x01' + push_arg(cp, params[0], slots[0])
        elif len(params) == 2:
            code += push_arg(cp, params[0], slots[0]) + b'\x01' + push_arg(cp, params[1], slots[1])
        else:
            code += push_arg(cp, params[0], slots[0]) + push_arg(cp, params[1], slots[1])
            code += push_arg(cp, params[2], slots[2])
        code += helper_call(cp, 'set', '(' + vh_desc + arg_desc + arg_desc + arg_desc + ')V')
        return code + b'\xb1', 16, param_slots(desc)
    elif name in CAS_OPS:
        if len(params) == 2:
            code += b'\x01\x01' + push_arg(cp, params[0], slots[0]) + push_arg(cp, params[1], slots[1])
        elif len(params) == 3:
            code += push_arg(cp, params[0], slots[0]) + b'\x01'
            code += push_arg(cp, params[1], slots[1]) + push_arg(cp, params[2], slots[2])
        else:
            code += push_arg(cp, params[0], slots[0]) + push_arg(cp, params[1], slots[1])
            code += push_arg(cp, params[2], slots[2]) + push_arg(cp, params[3], slots[3])
        code += helper_call(cp, 'compareAndSet',
                            '(' + vh_desc + arg_desc + arg_desc + arg_desc + arg_desc + ')Z')
        if rt == 'Z':
            return code + b'\xac', 16, param_slots(desc)
        if rt == 'V':
            code += b'\x57\xb1'
            return code, 16, param_slots(desc)
        code += b'\xb8' + struct.pack('>H', cp.mref('java/lang/Boolean', 'valueOf', '(Z)Ljava/lang/Boolean;'))
    elif name in GETSET_OPS or name in GETADD_OPS:
        helper_name = 'getAndSet' if name in GETSET_OPS else 'getAndAdd'
        if len(params) == 1:
            code += b'\x01\x01' + push_arg(cp, params[0], slots[0])
        elif len(params) == 2:
            code += push_arg(cp, params[0], slots[0]) + b'\x01' + push_arg(cp, params[1], slots[1])
        else:
            code += push_arg(cp, params[0], slots[0]) + push_arg(cp, params[1], slots[1])
            code += push_arg(cp, params[2], slots[2])
        code += helper_call(cp, helper_name,
                            '(' + vh_desc + arg_desc + arg_desc + arg_desc + ')' + arg_desc)
    else:
        raise ValueError('unsupported VarHandle operation: ' + name)

    if rt == 'V':
        return code + b'\x57\xb1', 16, param_slots(desc)
    code += unbox_return(cp, rt)
    return code, 16, param_slots(desc)

def load_methods():
    if os.path.exists(METHODS_FILE):
        methods = []
        with open(METHODS_FILE, 'r', encoding='utf-8') as f:
            for line in f:
                line = line.strip()
                if not line:
                    continue
                name, desc = line.split(' ', 1)
                if any(name in ops for ops in (GET_OPS, SET_OPS, CAS_OPS, GETSET_OPS, GETADD_OPS, FENCE_OPS)):
                    methods.append((name, desc))
        if methods:
            return methods
    return []


def build_class():
    cp = CP()
    this_cls = cp.cls('org/teavm/classlib/java/lang/invoke/TVarHandle')
    super_cls = cp.cls('java/lang/Object')
    code_name = cp.utf8('Code')
    init_name = cp.utf8('<init>')
    init_desc = cp.utf8('()V')
    obj_init = cp.mref('java/lang/Object', '<init>', '()V')
    field_t = 'Lorg/teavm/classlib/java/lang/reflect/TField;'

    methods = []
    init_code = b'\x2a\xb7' + struct.pack('>H', obj_init) + b'\xb1'
    methods.append((0x0001, init_name, init_desc, 1, 1, init_code))
    seen = set()
    for name, desc in load_methods():
        if (name, desc) in seen:
            continue
        seen.add((name, desc))
        code, max_stack, max_locals = method_code(cp, name, desc)
        methods.append((0x0001, cp.utf8(name), cp.utf8(desc), max_stack, max_locals, code))

    fields = [
        (0x0000, cp.utf8('field'), cp.utf8(field_t)),
        (0x0000, cp.utf8('kind'), cp.utf8('I')),
        (0x0000, cp.utf8('viewType'), cp.utf8('I')),
        (0x0000, cp.utf8('bigEndian'), cp.utf8('Z')),
    ]
    body = struct.pack('>HHH', 0x0021, this_cls, super_cls)
    body += struct.pack('>H', 0)
    body += struct.pack('>H', len(fields))
    for flags, name_i, desc_i in fields:
        body += struct.pack('>HHHH', flags, name_i, desc_i, 0)
    body += struct.pack('>H', len(methods))
    for flags, name_i, desc_i, max_stack, max_locals, code in methods:
        attr = struct.pack('>HHI', max_stack, max_locals, len(code)) + code
        attr += struct.pack('>HH', 0, 0)
        attr += struct.pack('>H', 0)
        code_attr = struct.pack('>HI', code_name, len(attr)) + attr
        body += struct.pack('>HHHH', flags, name_i, desc_i, 1) + code_attr
    body += struct.pack('>H', 0)
    return b'\xca\xfe\xba\xbe' + struct.pack('>HH', 0, 49) + cp.encode() + body


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        HERE, 'src/main/resources/org/teavm/classlib/java/lang/invoke/TVarHandle.class')
    with open(out, 'wb') as f:
        f.write(build_class())
    print('wrote', out)
