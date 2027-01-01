package org.teavm.classlib.java.util.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/** Single-threaded implementation; async stages run through the supplied executor. */
public class TCompletableFuture<T> implements TFuture<T>, TCompletionStage<T> {
    private boolean done;
    private boolean cancelled;
    private T value;
    private Throwable failure;
    private final List<Runnable> dependents = new ArrayList<>();

    public TCompletableFuture() {
    }

    public static <U> TCompletableFuture<U> completedFuture(U value) {
        TCompletableFuture<U> future = new TCompletableFuture<>();
        future.complete(value);
        return future;
    }

    public static <U> TCompletableFuture<U> failedFuture(Throwable ex) {
        TCompletableFuture<U> future = new TCompletableFuture<>();
        future.completeExceptionally(ex);
        return future;
    }

    public static <U> TCompletableFuture<U> supplyAsync(Supplier<U> supplier) {
        return supplyAsync(supplier, TCompletableFuture::directRun);
    }

    public static <U> TCompletableFuture<U> supplyAsync(Supplier<U> supplier, Executor executor) {
        TCompletableFuture<U> future = new TCompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(supplier.get());
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future;
    }

    public static TCompletableFuture<Void> runAsync(Runnable runnable) {
        return runAsync(runnable, TCompletableFuture::directRun);
    }

    public static TCompletableFuture<Void> runAsync(Runnable runnable, Executor executor) {
        TCompletableFuture<Void> future = new TCompletableFuture<>();
        executor.execute(() -> {
            try {
                runnable.run();
                future.complete(null);
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        return future;
    }

    private static void directRun(Runnable runnable) {
        runnable.run();
    }

    public static TCompletableFuture<Void> allOf(TCompletableFuture<?>... cfs) {
        TCompletableFuture<Void> future = new TCompletableFuture<>();
        for (TCompletableFuture<?> cf : cfs) {
            if (cf == null) {
                future.completeExceptionally(new NullPointerException());
                return future;
            }
            if (cf.failed()) {
                future.completeExceptionally(cf.rawFailure());
                return future;
            }
            if (!cf.isDone()) {
                cf.whenCompleteRaw((v, e) -> {
                    if (future.isDone()) {
                        return;
                    }
                    if (e != null) {
                        future.completeExceptionally(e);
                        return;
                    }
                    boolean allDone = true;
                    for (TCompletableFuture<?> other : cfs) {
                        if (!other.isDone()) {
                            allDone = false;
                            break;
                        }
                        if (other.failed()) {
                            future.completeExceptionally(other.rawFailure());
                            return;
                        }
                    }
                    if (allDone) {
                        future.complete(null);
                    }
                });
            }
        }
        for (TCompletableFuture<?> cf : cfs) {
            if (!cf.isDone()) {
                return future;
            }
        }
        future.complete(null);
        return future;
    }

    public static TCompletableFuture<Object> anyOf(TCompletableFuture<?>... cfs) {
        TCompletableFuture<Object> future = new TCompletableFuture<>();
        for (TCompletableFuture<?> cf : cfs) {
            if (cf.isDone()) {
                future.complete(cf.failed() ? null : cf.value);
                return future;
            }
            cf.whenCompleteRaw((v, e) -> {
                if (!future.isDone()) {
                    if (e != null) {
                        future.completeExceptionally(e);
                    } else {
                        future.complete(v);
                    }
                }
            });
        }
        return future;
    }

    boolean failed() {
        return done && (failure != null || cancelled);
    }

    Throwable rawFailure() {
        if (cancelled) {
            return new CancellationException();
        }
        return failure;
    }

    private void whenCompleteRaw(BiConsumer<Object, Throwable> action) {
        Runnable task = () -> {
            if (cancelled) {
                action.accept(null, new CancellationException());
            } else if (failure != null) {
                action.accept(null, failure);
            } else {
                action.accept(value, null);
            }
        };
        if (done) {
            task.run();
        } else {
            dependents.add(task);
        }
    }

    public boolean complete(T value) {
        if (done) {
            return false;
        }
        this.value = value;
        this.done = true;
        fireDependents();
        return true;
    }

    public boolean completeExceptionally(Throwable ex) {
        if (done) {
            return false;
        }
        this.failure = ex == null ? new NullPointerException() : ex;
        this.done = true;
        fireDependents();
        return true;
    }

    private void fireDependents() {
        List<Runnable> pending = new ArrayList<>(dependents);
        dependents.clear();
        for (Runnable runnable : pending) {
            runnable.run();
        }
    }

    public boolean cancel(boolean mayInterruptIfRunning) {
        if (done) {
            return false;
        }
        cancelled = true;
        failure = new CancellationException();
        done = true;
        fireDependents();
        return true;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    public T resultNow() {
        if (cancelled) {
            throw new CancellationException();
        }
        if (failure != null) {
            throw new CompletionException(failure);
        }
        return value;
    }

    public T join() {
        if (!done) {
            throw new IllegalStateException("Future is not complete");
        }
        return resultNow();
    }

    @Override
    public T get() throws InterruptedException, ExecutionException {
        if (!done) {
            throw new IllegalStateException("Future is not complete");
        }
        if (cancelled) {
            throw new CancellationException();
        }
        if (failure != null) {
            throw new ExecutionException(failure);
        }
        return value;
    }

    @Override
    public T get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        return get();
    }

    public T getNow(T valueIfAbsent) {
        return done ? resultNow() : valueIfAbsent;
    }

    public void obtrudeValue(T value) {
        this.value = value;
        this.failure = null;
        this.cancelled = false;
        this.done = true;
        fireDependents();
    }

    public void obtrudeException(Throwable ex) {
        this.failure = ex;
        this.value = null;
        this.cancelled = false;
        this.done = true;
        fireDependents();
    }

    public int getNumberOfDependents() {
        return dependents.size();
    }

    public boolean completeAsync(Supplier<? extends T> supplier) {
        return completeAsync(supplier, TCompletableFuture::directRun);
    }

    public boolean completeAsync(Supplier<? extends T> supplier, Executor executor) {
        executor.execute(() -> {
            try {
                complete(supplier.get());
            } catch (Throwable throwable) {
                completeExceptionally(throwable);
            }
        });
        return true;
    }

    public TCompletableFuture<T> completeOnTimeout(T value, long timeout, TimeUnit unit) {
        if (!done) {
            complete(value);
        }
        return this;
    }

    public TCompletableFuture<T> orTimeout(long timeout, TimeUnit unit) {
        if (!done) {
            completeExceptionally(new TimeoutException());
        }
        return this;
    }

    public TCompletableFuture<T> exceptional(Function<Throwable, ? extends T> fn) {
        return handle((v, e) -> e == null ? v : fn.apply(e)).thenApply(x -> x);
    }

    public boolean isCompletedExceptionally() {
        return done && (failure != null || cancelled);
    }

    private TCompletableFuture<T> exceptionallyStage(Function<Throwable, ? extends T> fn, Executor executor) {
        TCompletableFuture<T> out = new TCompletableFuture<>();
        Runnable run = () -> {
            Throwable error = cancelled ? new CancellationException() : failure;
            if (error == null) {
                out.complete(value);
            } else {
                try {
                    out.complete(fn.apply(error));
                } catch (Throwable throwable) {
                    out.completeExceptionally(throwable);
                }
            }
        };
        if (done) {
            executor.execute(run);
        } else {
            dependents.add(() -> executor.execute(run));
        }
        return out;
    }

    @Override
    public TCompletableFuture<T> exceptionally(Function<Throwable, ? extends T> fn) {
        return exceptionallyStage(fn, TCompletableFuture::directRun);
    }

    public TCompletableFuture<T> exceptionallyAsync(Function<Throwable, ? extends T> fn) {
        return exceptionallyStage(fn, TCompletableFuture::directRun);
    }

    public TCompletableFuture<T> exceptionallyAsync(Function<Throwable, ? extends T> fn, Executor executor) {
        return exceptionallyStage(fn, executor);
    }

    private TCompletableFuture<T> exceptionallyComposeStage(
            Function<? super Throwable, ? extends TCompletionStage<T>> fn, Executor executor) {
        TCompletableFuture<T> out = new TCompletableFuture<>();
        Runnable run = () -> {
            Throwable error = cancelled ? new CancellationException() : failure;
            if (error == null) {
                out.complete(value);
                return;
            }
            try {
                TCompletionStage<T> next = fn.apply(error);
                if (next == null) {
                    out.completeExceptionally(new NullPointerException());
                    return;
                }
                TCompletableFuture<T> nextFuture = next.toCompletableFuture();
                nextFuture.whenCompleteRaw((v, e) -> {
                    if (e != null) {
                        out.completeExceptionally(e);
                    } else {
                        out.complete((T) v);
                    }
                });
            } catch (Throwable throwable) {
                out.completeExceptionally(throwable);
            }
        };
        if (done) {
            executor.execute(run);
        } else {
            dependents.add(() -> executor.execute(run));
        }
        return out;
    }

    @Override
    public TCompletableFuture<T> exceptionallyCompose(
            Function<? super Throwable, ? extends TCompletionStage<T>> fn) {
        return exceptionallyComposeStage(fn, TCompletableFuture::directRun);
    }

    public TCompletableFuture<T> exceptionallyComposeAsync(
            Function<? super Throwable, ? extends TCompletionStage<T>> fn) {
        return exceptionallyComposeStage(fn, TCompletableFuture::directRun);
    }

    public TCompletableFuture<T> exceptionallyComposeAsync(
            Function<? super Throwable, ? extends TCompletionStage<T>> fn, Executor executor) {
        return exceptionallyComposeStage(fn, executor);
    }

    public TCompletableFuture<T> copy() {
        TCompletableFuture<T> copy = new TCompletableFuture<>();
        whenCompleteRaw((v, e) -> {
            if (e != null) {
                copy.completeExceptionally(e);
            } else {
                copy.complete((T) v);
            }
        });
        return copy;
    }

    @Override
    public TCompletableFuture<T> toCompletableFuture() {
        return this;
    }

    public TCompletionStage<T> minimalCompletionStage() {
        return this;
    }

    private <U> TCompletableFuture<U> apply(Function<? super T, ? extends U> fn, Executor executor) {
        TCompletableFuture<U> out = new TCompletableFuture<>();
        Runnable run = () -> {
            if (cancelled) {
                out.completeExceptionally(new CancellationException());
            } else if (failure != null) {
                out.completeExceptionally(failure);
            } else {
                try {
                    out.complete(fn.apply(value));
                } catch (Throwable throwable) {
                    out.completeExceptionally(throwable);
                }
            }
        };
        if (!done) {
            dependents.add(() -> executor.execute(run));
        } else {
            executor.execute(run);
        }
        return out;
    }

    @Override
    public <U> TCompletableFuture<U> thenApply(Function<? super T, ? extends U> fn) {
        return apply(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> thenApplyAsync(Function<? super T, ? extends U> fn) {
        return apply(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> thenApplyAsync(Function<? super T, ? extends U> fn, Executor executor) {
        return apply(fn, executor);
    }

    private TCompletableFuture<Void> accept(Consumer<? super T> action, Executor executor) {
        return apply(v -> {
            action.accept(v);
            return null;
        }, executor);
    }

    @Override
    public TCompletableFuture<Void> thenAccept(Consumer<? super T> action) {
        return accept(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> thenAcceptAsync(Consumer<? super T> action) {
        return accept(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> thenAcceptAsync(Consumer<? super T> action, Executor executor) {
        return accept(action, executor);
    }

    private TCompletableFuture<Void> runStage(Runnable action, Executor executor) {
        return apply(v -> {
            action.run();
            return null;
        }, executor);
    }

    @Override
    public TCompletableFuture<Void> thenRun(Runnable action) {
        return runStage(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> thenRunAsync(Runnable action) {
        return runStage(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> thenRunAsync(Runnable action, Executor executor) {
        return runStage(action, executor);
    }

    private <U, V> TCompletableFuture<V> combine(TCompletionStage<? extends U> other,
            BiFunction<? super T, ? super U, ? extends V> fn, Executor executor) {
        TCompletableFuture<? extends U> o = other.toCompletableFuture();
        TCompletableFuture<V> out = new TCompletableFuture<>();
        Runnable run = () -> {
            if (cancelled) {
                out.completeExceptionally(new CancellationException());
            } else if (failure != null) {
                out.completeExceptionally(failure);
            } else if (o.cancelled) {
                out.completeExceptionally(new CancellationException());
            } else if (o.failure != null) {
                out.completeExceptionally(o.failure);
            } else {
                try {
                    out.complete(fn.apply(value, o.value));
                } catch (Throwable throwable) {
                    out.completeExceptionally(throwable);
                }
            }
        };
        Runnable check = () -> {
            if (done && o.done) {
                executor.execute(run);
            }
        };
        if (!done) {
            dependents.add(check);
        }
        o.whenCompleteRaw((v, e) -> check.run());
        if (done && o.done) {
            executor.execute(run);
        }
        return out;
    }

    @Override
    public <U, V> TCompletableFuture<V> thenCombine(TCompletionStage<? extends U> other,
            BiFunction<? super T, ? super U, ? extends V> fn) {
        return combine(other, fn, TCompletableFuture::directRun);
    }

    @Override
    public <U, V> TCompletableFuture<V> thenCombineAsync(TCompletionStage<? extends U> other,
            BiFunction<? super T, ? super U, ? extends V> fn) {
        return combine(other, fn, TCompletableFuture::directRun);
    }

    @Override
    public <U, V> TCompletableFuture<V> thenCombineAsync(TCompletionStage<? extends U> other,
            BiFunction<? super T, ? super U, ? extends V> fn, Executor executor) {
        return combine(other, fn, executor);
    }

    @Override
    public <U> TCompletableFuture<Void> thenAcceptBoth(TCompletionStage<? extends U> other,
            BiConsumer<? super T, ? super U> action) {
        return combine(other, (a, b) -> {
            action.accept(a, b);
            return null;
        }, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<Void> thenAcceptBothAsync(TCompletionStage<? extends U> other,
            BiConsumer<? super T, ? super U> action) {
        return thenAcceptBoth(other, action);
    }

    @Override
    public <U> TCompletableFuture<Void> thenAcceptBothAsync(TCompletionStage<? extends U> other,
            BiConsumer<? super T, ? super U> action, Executor executor) {
        return combine(other, (a, b) -> {
            action.accept(a, b);
            return null;
        }, executor);
    }

    private TCompletableFuture<Void> runAfterBoth(TCompletionStage<?> other, Runnable action, Executor executor) {
        return combine(other, (a, b) -> {
            action.run();
            return null;
        }, executor);
    }

    @Override
    public TCompletableFuture<Void> runAfterBoth(TCompletionStage<?> other, Runnable action) {
        return runAfterBoth(other, action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> runAfterBothAsync(TCompletionStage<?> other, Runnable action) {
        return runAfterBoth(other, action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> runAfterBothAsync(TCompletionStage<?> other, Runnable action, Executor executor) {
        return runAfterBoth(other, action, executor);
    }

    private <U> TCompletableFuture<U> either(TCompletionStage<? extends T> other, Function<? super T, U> fn,
            Executor executor, boolean accept, Consumer<? super T> consumer) {
        TCompletableFuture<T> o = (TCompletableFuture<T>) other.toCompletableFuture();
        TCompletableFuture<U> out = new TCompletableFuture<>();
        Runnable run = () -> {
            T chosen;
            Throwable error = null;
            if (done) {
                chosen = value;
                error = cancelled ? new CancellationException() : failure;
            } else if (o.done) {
                chosen = o.value;
                error = o.cancelled ? new CancellationException() : o.failure;
            } else {
                return;
            }
            if (error != null) {
                out.completeExceptionally(error);
                return;
            }
            try {
                if (accept) {
                    consumer.accept(chosen);
                    out.complete(null);
                } else {
                    out.complete(fn.apply(chosen));
                }
            } catch (Throwable throwable) {
                out.completeExceptionally(throwable);
            }
        };
        if (!done) {
            dependents.add(run);
        }
        if (!o.done) {
            o.whenCompleteRaw((v, e) -> run.run());
        }
        if (done || o.done) {
            executor.execute(run);
        }
        return out;
    }

    @Override
    public <U> TCompletableFuture<U> applyToEither(TCompletionStage<? extends T> other, Function<? super T, U> fn) {
        return either(other, fn, TCompletableFuture::directRun, false, null);
    }

    @Override
    public <U> TCompletableFuture<U> applyToEitherAsync(TCompletionStage<? extends T> other, Function<? super T, U> fn) {
        return applyToEither(other, fn);
    }

    @Override
    public <U> TCompletableFuture<U> applyToEitherAsync(TCompletionStage<? extends T> other, Function<? super T, U> fn,
            Executor executor) {
        return either(other, fn, executor, false, null);
    }

    @Override
    public TCompletableFuture<Void> acceptEither(TCompletionStage<? extends T> other, Consumer<? super T> action) {
        return either(other, null, TCompletableFuture::directRun, true, action);
    }

    @Override
    public TCompletableFuture<Void> acceptEitherAsync(TCompletionStage<? extends T> other, Consumer<? super T> action) {
        return acceptEither(other, action);
    }

    @Override
    public TCompletableFuture<Void> acceptEitherAsync(TCompletionStage<? extends T> other, Consumer<? super T> action,
            Executor executor) {
        return either(other, null, executor, true, action);
    }

    private TCompletableFuture<Void> runAfterEither(TCompletionStage<?> other, Runnable action, Executor executor) {
        return either((TCompletionStage<? extends T>) other, null, executor, true, v -> action.run());
    }

    @Override
    public TCompletableFuture<Void> runAfterEither(TCompletionStage<?> other, Runnable action) {
        return runAfterEither(other, action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<Void> runAfterEitherAsync(TCompletionStage<?> other, Runnable action) {
        return runAfterEither(other, action);
    }

    @Override
    public TCompletableFuture<Void> runAfterEitherAsync(TCompletionStage<?> other, Runnable action, Executor executor) {
        return runAfterEither(other, action, executor);
    }

    private <U> TCompletableFuture<U> compose(Function<? super T, ? extends TCompletionStage<U>> fn, Executor executor) {
        TCompletableFuture<U> out = new TCompletableFuture<>();
        Runnable run = () -> {
            if (cancelled) {
                out.completeExceptionally(new CancellationException());
                return;
            }
            if (failure != null) {
                out.completeExceptionally(failure);
                return;
            }
            try {
                TCompletionStage<U> next = fn.apply(value);
                if (next == null) {
                    out.completeExceptionally(new NullPointerException());
                    return;
                }
                TCompletableFuture<U> nextFuture = next.toCompletableFuture();
                nextFuture.whenCompleteRaw((v, e) -> {
                    if (e != null) {
                        out.completeExceptionally(e);
                    } else {
                        out.complete((U) v);
                    }
                });
            } catch (Throwable throwable) {
                out.completeExceptionally(throwable);
            }
        };
        if (done) {
            executor.execute(run);
        } else {
            dependents.add(() -> executor.execute(run));
        }
        return out;
    }

    @Override
    public <U> TCompletableFuture<U> thenCompose(Function<? super T, ? extends TCompletionStage<U>> fn) {
        return compose(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> thenComposeAsync(Function<? super T, ? extends TCompletionStage<U>> fn) {
        return compose(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> thenComposeAsync(Function<? super T, ? extends TCompletionStage<U>> fn,
            Executor executor) {
        return compose(fn, executor);
    }

    private TCompletableFuture<T> whenCompleteStage(BiConsumer<? super T, ? super Throwable> action, Executor executor) {
        TCompletableFuture<T> out = new TCompletableFuture<>();
        Runnable run = () -> {
            Throwable error = cancelled ? new CancellationException() : failure;
            try {
                action.accept(error == null ? value : null, error);
            } catch (Throwable throwable) {
                error = throwable;
            }
            if (error != null) {
                out.completeExceptionally(error);
            } else {
                out.complete(value);
            }
        };
        if (done) {
            executor.execute(run);
        } else {
            dependents.add(() -> executor.execute(run));
        }
        return out;
    }

    @Override
    public TCompletableFuture<T> whenComplete(BiConsumer<? super T, ? super Throwable> action) {
        return whenCompleteStage(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<T> whenCompleteAsync(BiConsumer<? super T, ? super Throwable> action) {
        return whenCompleteStage(action, TCompletableFuture::directRun);
    }

    @Override
    public TCompletableFuture<T> whenCompleteAsync(BiConsumer<? super T, ? super Throwable> action, Executor executor) {
        return whenCompleteStage(action, executor);
    }

    private <U> TCompletableFuture<U> handleStage(BiFunction<? super T, Throwable, ? extends U> fn, Executor executor) {
        TCompletableFuture<U> out = new TCompletableFuture<>();
        Runnable run = () -> {
            Throwable error = cancelled ? new CancellationException() : failure;
            try {
                out.complete(fn.apply(error == null ? value : null, error));
            } catch (Throwable throwable) {
                out.completeExceptionally(throwable);
            }
        };
        if (done) {
            executor.execute(run);
        } else {
            dependents.add(() -> executor.execute(run));
        }
        return out;
    }

    @Override
    public <U> TCompletableFuture<U> handle(BiFunction<? super T, Throwable, ? extends U> fn) {
        return handleStage(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> handleAsync(BiFunction<? super T, Throwable, ? extends U> fn) {
        return handleStage(fn, TCompletableFuture::directRun);
    }

    @Override
    public <U> TCompletableFuture<U> handleAsync(BiFunction<? super T, Throwable, ? extends U> fn, Executor executor) {
        return handleStage(fn, executor);
    }
}
