/*
 *  Copyright 2026 Trident contributors.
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
package org.teavm.backend.wasm.transformation.gc;

import java.util.ArrayList;
import org.teavm.backend.wasm.model.WasmFunction;
import org.teavm.backend.wasm.model.WasmModule;
import org.teavm.backend.wasm.model.expression.WasmCall;
import org.teavm.backend.wasm.model.expression.WasmDefaultExpressionVisitor;
import org.teavm.backend.wasm.model.expression.WasmExpression;

public final class WasmGCInitFunctionSplitter {
    // Only consider functions bigger than this (estimated AST node count).
    private static final int MIN_NODES = 20_000;
    // Target sub-function size (estimated AST node count). Conservative so each sub-function
    // stays well under V8's Zone cap; tune from the post-build function-size probe.
    private static final int NODE_BUDGET = 10_000;

    private WasmGCInitFunctionSplitter() {
    }

    public static void apply(WasmModule module) {
        var snapshot = new ArrayList<WasmFunction>();
        for (var f : module.functions) {
            snapshot.add(f);
        }
        for (var f : snapshot) {
            trySplit(module, f);
        }
    }

    private static void trySplit(WasmModule module, WasmFunction fn) {
        if (fn.getImportName() != null) {
            return;
        }
        if (!fn.getType().getParameterTypes().isEmpty() || !fn.getType().getReturnTypes().isEmpty()) {
            return;
        }
        var body = fn.getBody();
        var n = body.size();
        if (n < 4) {
            return;
        }

        // Estimate per-statement node counts + total.
        var sizes = new int[n];
        var total = 0L;
        for (var i = 0; i < n; i++) {
            var counter = new NodeCounter();
            counter.visitDefault(body.get(i));
            sizes[i] = counter.count;
            total += counter.count;
        }
        if (total < MIN_NODES) {
            return;
        }

        var hasLocals = !fn.getLocalVariables().isEmpty();
        if (hasLocals) {
            // Cannot move locals across functions; leave it (would need a source-level split).
            return;
        }

        // Chunk contiguous statements by the node budget.
        var chunks = new ArrayList<int[]>(); // [start, endExclusive]
        var start = 0;
        var acc = 0L;
        for (var i = 0; i < n; i++) {
            acc += sizes[i];
            if (acc >= NODE_BUDGET && i + 1 < n) {
                chunks.add(new int[] { start, i + 1 });
                start = i + 1;
                acc = 0;
            }
        }
        chunks.add(new int[] { start, n });
        if (chunks.size() < 2) {
            return;
        }

        var calls = new ArrayList<WasmExpression>(chunks.size());
        var k = 0;
        for (var range : chunks) {
            var sub = new WasmFunction(fn.getType());
            sub.setName(fn.getName() + "@part" + k);
            for (var i = range[0]; i < range[1]; i++) {
                sub.getBody().add(body.get(i));
            }
            module.functions.add(sub);
            calls.add(new WasmCall(sub));
            k++;
        }
        body.clear();
        body.addAll(calls);
    }

    private static final class NodeCounter extends WasmDefaultExpressionVisitor {
        int count;

        @Override
        public void visitDefault(WasmExpression expression) {
            count++;
            super.visitDefault(expression);
        }
    }
}
