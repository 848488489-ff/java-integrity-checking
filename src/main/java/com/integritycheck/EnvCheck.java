package com.integritycheck;

import java.io.File;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Deep environment inspection: operating system, JVM, memory, encoding,
 * locale, temp/disk state, threading, fonts, GC and class-loading basics.
 * Every probe is dynamic (no hardcoded assumptions) and reported as a
 * {@link Result} so a damaged runtime shows up immediately.
 */
public final class EnvCheck {

    private EnvCheck() {
    }

    public static List<Result> run() {
        List<Result> out = new ArrayList<Result>();
        Runtime rt = Runtime.getRuntime();
        java.util.Properties p = System.getProperties();

        out.add(prop(out, "os", "os.name", "os.version", "os.arch"));
        out.add(prop(out, "jvm", "java.vm.name", "java.vm.version", "java.vm.info"));
        out.add(prop(out, "java", "java.version", "java.vendor", "java.home"));
        out.add(prop(out, "encoding", "file.encoding", "sun.jnu.encoding", "native.encoding"));
        out.add(prop(out, "locale", "user.language", "user.country", "user.timezone"));
        out.add(prop(out, "user", "user.name", "user.dir", "user.home"));

        int procs = rt.availableProcessors();
        out.add(Result.ok("env", "processors", String.valueOf(procs), 0));

        long total = rt.totalMemory();
        long free = rt.freeMemory();
        long max = rt.maxMemory();
        out.add(Result.ok("env", "memory",
                "total=" + mb(total) + " free=" + mb(free) + " max=" + mb(max), 0));

        RuntimeMXBean rmx = ManagementFactory.getRuntimeMXBean();
        out.add(Result.ok("env", "heap-args", String.valueOf(rmx.getInputArguments()), 0));

        String cp = p.getProperty("java.class.path", "");
        int cpCount = cp.isEmpty() ? 0 : cp.split(java.io.File.pathSeparator).length;
        out.add(Result.ok("env", "classpath", "entries=" + cpCount + " length=" + cp.length(), 0));

        String boot = p.getProperty("sun.boot.class.path", "");
        out.add(Result.ok("env", "boot-classpath", "length=" + boot.length(), 0));

        String tmp = p.getProperty("java.io.tmpdir", ".");
        boolean tmpOk = tempWritable(tmp);
        out.add(tmpOk ? Result.ok("env", "temp-writable", tmp, 0)
                      : Result.fail("env", "temp-writable", tmp, 0));

        long freeDisk = new File(tmp).getUsableSpace();
        out.add(Result.ok("env", "disk-free", tmp + " free=" + mb(freeDisk), 0));

        int threads = ManagementFactory.getThreadMXBean().getThreadCount();
        out.add(Result.ok("env", "threads", String.valueOf(threads), 0));

        boolean headless = java.awt.GraphicsEnvironment.isHeadless();
        out.add(Result.ok("env", "headless", String.valueOf(headless), 0));
        if (!headless) {
            String[] fonts = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            out.add(Result.ok("env", "fonts", "families=" + fonts.length, 0));
        }

        List<GarbageCollectorMXBean> gcs = ManagementFactory.getGarbageCollectorMXBeans();
        StringBuilder gcb = new StringBuilder();
        for (GarbageCollectorMXBean g : gcs) {
            if (gcb.length() > 0) {
                gcb.append(", ");
            }
            gcb.append(g.getName()).append('(').append(g.getCollectionCount()).append(')');
        }
        out.add(Result.ok("env", "gc", gcb.toString(), 0));

        Map<String, String> env = System.getenv();
        String path = env.get("PATH");
        out.add(Result.ok("env", "env-vars",
                "count=" + env.size() + " pathLength=" + (path == null ? 0 : path.length()), 0));

        boolean sm = System.getSecurityManager() != null;
        out.add(Result.ok("env", "security-manager", String.valueOf(sm), 0));

        ClassLoader cl = EnvCheck.class.getClassLoader();
        out.add(Result.ok("env", "classloader", String.valueOf(cl), 0));

        return out;
    }

    private static Result prop(List<Result> out, String name, String... keys) {
        StringBuilder sb = new StringBuilder();
        for (String k : keys) {
            String v = System.getProperty(k);
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(k).append('=').append(v == null ? "?" : v);
        }
        return Result.ok("env", name, sb.toString(), 0);
    }

    private static boolean tempWritable(String tmp) {
        try {
            File f = File.createTempFile("jic-", ".tmp", new File(tmp));
            boolean ok = f.exists();
            f.delete();
            return ok;
        } catch (Throwable t) {
            return false;
        }
    }

    private static String mb(long bytes) {
        return (bytes / (1024L * 1024L)) + "MB";
    }
}
