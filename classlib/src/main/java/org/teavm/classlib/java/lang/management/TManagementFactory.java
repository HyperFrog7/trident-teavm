package org.teavm.classlib.java.lang.management;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TManagementFactory {
    private static final TMemoryMXBean MEMORY = new TMemoryMXBean() {
        @Override public TMemoryUsage getHeapMemoryUsage() {
            Runtime runtime = Runtime.getRuntime();
            long total = runtime.totalMemory();
            long free = runtime.freeMemory();
            return new TMemoryUsage(0L, total - free, total, runtime.maxMemory());
        }
        @Override public TMemoryUsage getNonHeapMemoryUsage() {
            return new TMemoryUsage(0L, 0L, 0L, -1L);
        }
        @Override public int getObjectPendingFinalizationCount() { return 0; }
        @Override public boolean isVerbose() { return false; }
        @Override public void setVerbose(boolean value) { }
    };

    private static final TRuntimeMXBean RUNTIME = new TRuntimeMXBean() {
        @Override public String getName() { return "trident"; }
        @Override public String getVmName() { return "Trident WebAssembly"; }
        @Override public String getVmVendor() { return "Trident"; }
        @Override public String getVmVersion() { return "1.0"; }
        @Override public String getSpecName() { return "Java SE"; }
        @Override public String getSpecVendor() { return "Trident"; }
        @Override public String getSpecVersion() { return "25"; }
        @Override public String getManagementSpecVersion() { return "1.0"; }
        @Override public String getClassPath() { return ""; }
        @Override public String getLibraryPath() { return ""; }
        @Override public boolean isBootClassPathSupported() { return false; }
        @Override public String getBootClassPath() { return ""; }
        @Override public List<String> getInputArguments() { return Collections.emptyList(); }
        @Override public long getUptime() { return System.currentTimeMillis(); }
        @Override public long getStartTime() { return 0L; }
        @Override public long getPid() { return 1L; }
    };

    private static final TThreadMXBean THREADS = new TThreadMXBean() {
        @Override public boolean isObjectMonitorUsageSupported() { return false; }
        @Override public boolean isSynchronizerUsageSupported() { return false; }
        @Override public TThreadInfo[] dumpAllThreads(boolean lockedMonitors, boolean lockedSynchronizers) {
            return new TThreadInfo[0];
        }
        @Override public int getThreadCount() { return 1; }
        @Override public int getPeakThreadCount() { return 1; }
        @Override public int getDaemonThreadCount() { return 0; }
        @Override public long getTotalStartedThreadCount() { return 1L; }
    };

    private TManagementFactory() {
    }

    public static TMemoryMXBean getMemoryMXBean() { return MEMORY; }
    public static TRuntimeMXBean getRuntimeMXBean() { return RUNTIME; }
    public static TThreadMXBean getThreadMXBean() { return THREADS; }

    public static List<TGarbageCollectorMXBean> getGarbageCollectorMXBeans() {
        return Collections.emptyList();
    }

    public static javax.management.MBeanServer getPlatformMBeanServer() {
        return null;
    }
}
