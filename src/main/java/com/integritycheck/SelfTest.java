package com.integritycheck;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Functional self-test. Every core Java capability is exercised with a real
 * assertion so a broken runtime (e.g. after a bad obfuscation pass) surfaces
 * as a FAIL. The {@code stdlib-load} probe enumerates the full JDK standard
 * library dynamically (rt.jar on Java 8, the jrt file system on 9+) and tries
 * to load every class, so the class list is never hardcoded.
 */
public final class SelfTest {

    private SelfTest() {
    }

    public static List<Result> run() {
        List<Result> out = new ArrayList<Result>();
        out.add(check("string-concat", new Runnable() {
            public void run() {
                String s = "";
                for (int i = 0; i < 1000; i++) {
                    s = s + "x";
                }
                if (s.length() != 1000) {
                    throw new IllegalStateException("concat length");
                }
            }
        }));
        out.add(check("string-regex", new Runnable() {
            public void run() {
                if (!"abc123".matches("[a-z]+\\d+")) {
                    throw new IllegalStateException("regex");
                }
            }
        }));
        out.add(check("string-format", new Runnable() {
            public void run() {
                if (!String.format("%04d", 7).equals("0007")) {
                    throw new IllegalStateException("format");
                }
            }
        }));
        out.add(check("collections", new Runnable() {
            public void run() {
                List<Integer> l = new ArrayList<Integer>();
                Map<String, Integer> m = new HashMap<String, Integer>();
                Set<Integer> s = new HashSet<Integer>();
                for (int i = 0; i < 100; i++) {
                    l.add(i);
                    m.put("k" + i, i);
                    s.add(i);
                }
                if (l.size() != 100 || m.size() != 100 || s.size() != 100) {
                    throw new IllegalStateException("collection size");
                }
                java.util.Collections.sort(l);
                if (l.get(0) != 0) {
                    throw new IllegalStateException("sort");
                }
            }
        }));
        out.add(check("math", new Runnable() {
            public void run() {
                if (Math.sqrt(16.0) != 4.0 || Math.pow(2.0, 10.0) != 1024.0) {
                    throw new IllegalStateException("math");
                }
            }
        }));
        out.add(check("random-deterministic", new Runnable() {
            public void run() {
                Random a = new Random(42L);
                Random b = new Random(42L);
                for (int i = 0; i < 10; i++) {
                    if (a.nextDouble() != b.nextDouble()) {
                        throw new IllegalStateException("seed");
                    }
                }
            }
        }));
        out.add(check("crypto-sha256", new Runnable() {
            public void run() {
                byte[] h = digest("SHA-256", "abc".getBytes(StandardCharsets.UTF_8));
                String hex = hex(h);
                if (!hex.startsWith("ba7816bf8f01cfea")) {
                    throw new IllegalStateException("sha256 vector " + hex);
                }
            }
        }));
        out.add(check("crypto-md5", new Runnable() {
            public void run() {
                byte[] h = digest("MD5", "abc".getBytes(StandardCharsets.UTF_8));
                String hex = hex(h);
                if (!hex.equals("900150983cd24fb0d6963f7d28e17f72")) {
                    throw new IllegalStateException("md5 vector " + hex);
                }
            }
        }));
        out.add(check("base64", new Runnable() {
            public void run() {
                String enc = Base64.getEncoder().encodeToString("hello".getBytes(StandardCharsets.UTF_8));
                if (!enc.equals("aGVsbG8=")) {
                    throw new IllegalStateException("base64");
                }
            }
        }));
        out.add(check("biginteger", new Runnable() {
            public void run() {
                BigInteger v = BigInteger.valueOf(2).pow(100);
                if (v.bitLength() != 101) {
                    throw new IllegalStateException("biginteger");
                }
            }
        }));
        out.add(check("io-temp", new Runnable() {
            public void run() {
                try {
                    File f = File.createTempFile("jic-st-", ".tmp");
                    java.io.FileOutputStream fo = new java.io.FileOutputStream(f);
                    fo.write("payload".getBytes(StandardCharsets.UTF_8));
                    fo.close();
                    byte[] b = readAll(new java.io.FileInputStream(f));
                    f.delete();
                    if (new String(b, StandardCharsets.UTF_8).equals("payload") == false) {
                        throw new IllegalStateException("io roundtrip");
                    }
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        }));
        out.add(check("serialize", new Runnable() {
            public void run() {
                try {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    ObjectOutputStream oos = new ObjectOutputStream(bos);
                    oos.writeObject("serial-me");
                    oos.close();
                    ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
                    Object o = ois.readObject();
                    ois.close();
                    if (!"serial-me".equals(o)) {
                        throw new IllegalStateException("serialize roundtrip");
                    }
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        }));
        out.add(check("zip-roundtrip", new Runnable() {
            public void run() {
                try {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    ZipOutputStream zos = new ZipOutputStream(bos);
                    zos.putNextEntry(new ZipEntry("a.txt"));
                    zos.write("zipdata".getBytes(StandardCharsets.UTF_8));
                    zos.closeEntry();
                    zos.close();
                    ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(bos.toByteArray()));
                    boolean found = false;
                    ZipEntry e;
                    while ((e = zis.getNextEntry()) != null) {
                        if (e.getName().equals("a.txt")) {
                            found = true;
                        }
                    }
                    zis.close();
                    if (!found) {
                        throw new IllegalStateException("zip roundtrip");
                    }
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        }));
        out.add(check("reflect", new Runnable() {
            public void run() {
                try {
                    Class<?> c = Class.forName("java.lang.String");
                    Method m = c.getMethod("length");
                    Object r = m.invoke("reflect", new Object[0]);
                    if (!Integer.valueOf(7).equals(r)) {
                        throw new IllegalStateException("reflect invoke");
                    }
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        }));
        out.add(check("thread-executor", new Runnable() {
            public void run() {
                try {
                    ExecutorService ex = Executors.newSingleThreadExecutor();
                    Future<Integer> f = ex.submit(new Callable<Integer>() {
                        public Integer call() {
                            return 42;
                        }
                    });
                    if (!Integer.valueOf(42).equals(f.get())) {
                        throw new IllegalStateException("executor");
                    }
                    ex.shutdown();
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        }));
        out.add(check("exception-flow", new Runnable() {
            public void run() {
                boolean caught = false;
                try {
                    throw new IllegalArgumentException("boom");
                } catch (IllegalArgumentException e) {
                    caught = e.getMessage().equals("boom");
                }
                if (!caught) {
                    throw new IllegalStateException("exception flow");
                }
            }
        }));
        out.add(check("datetime", new Runnable() {
            public void run() {
                java.util.Date d = new java.util.Date(0L);
                if (d.getTime() != 0L) {
                    throw new IllegalStateException("date");
                }
                java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy");
                if (!f.format(new java.util.Date(0L)).equals("1970")) {
                    throw new IllegalStateException("dateformat");
                }
            }
        }));
        out.add(check("stream-parallel", new Runnable() {
            public void run() {
                long n = java.util.stream.IntStream.range(1, 1001).parallel().sum();
                if (n != 500500L) {
                    throw new IllegalStateException("stream");
                }
            }
        }));
        out.add(check("optional", new Runnable() {
            public void run() {
                if (java.util.Optional.of(5).orElse(0) != 5) {
                    throw new IllegalStateException("optional");
                }
            }
        }));
        out.add(stdlibLoad());
        return out;
    }

    /** Enumerate the full JDK standard library and try to load every class. */
    private static Result stdlibLoad() {
        long t0 = System.nanoTime();
        List<String> classes;
        try {
            classes = enumerateRtJar();
            if (classes.isEmpty()) {
                classes = enumerateJrt();
            }
        } catch (Throwable e) {
            return Result.fail("selftest", "stdlib-load", "enumerate failed: " + e, elapsed(t0));
        }
        if (classes.isEmpty()) {
            return Result.fail("selftest", "stdlib-load", "no classes enumerated", elapsed(t0));
        }
        int loaded = 0;
        List<String> failed = new ArrayList<String>();
        for (String c : classes) {
            try {
                Class.forName(c, false, SelfTest.class.getClassLoader());
                loaded++;
            } catch (Throwable e) {
                if (failed.size() < 30) {
                    failed.add(c);
                }
            }
        }
        String detail = "loaded=" + loaded + "/" + classes.size();
        if (!failed.isEmpty()) {
            detail += " failed=" + failed.size() + " e.g. " + failed;
        }
        boolean ok = failed.size() == 0 || failed.size() < classes.size() / 50;
        return ok ? Result.ok("selftest", "stdlib-load", detail, elapsed(t0))
                  : Result.fail("selftest", "stdlib-load", detail, elapsed(t0));
    }

    private static List<String> enumerateRtJar() throws Exception {
        List<String> out = new ArrayList<String>();
        File rt = new File(System.getProperty("java.home"), "lib/rt.jar");
        if (!rt.isFile()) {
            return out;
        }
        java.util.zip.ZipFile zf = new java.util.zip.ZipFile(rt);
        java.util.Enumeration<? extends ZipEntry> en = zf.entries();
        while (en.hasMoreElements()) {
            ZipEntry e = en.nextElement();
            String n = e.getName();
            if (n.endsWith(".class") && !n.contains("module-info")) {
                out.add(n.substring(0, n.length() - 6).replace('/', '.'));
            }
        }
        zf.close();
        return out;
    }

    /** Java 9+ jrt file system, via the public NIO API (no module exports). */
    private static List<String> enumerateJrt() throws Exception {
        List<String> out = new ArrayList<String>();
        java.nio.file.FileSystem fs =
                java.nio.file.FileSystems.getFileSystem(URI.create("jrt:/"));
        java.nio.file.Path root = fs.getPath("/modules");
        java.util.stream.Stream<java.nio.file.Path> st = java.nio.file.Files.walk(root);
        java.util.Iterator<java.nio.file.Path> it = st.iterator();
        while (it.hasNext()) {
            java.nio.file.Path p = it.next();
            String s = p.toString();
            if (s.endsWith(".class") && !s.contains("module-info")) {
                String rel = s;
                if (rel.startsWith("/modules/")) {
                    rel = rel.substring("/modules/".length());
                }
                int slash = rel.indexOf('/');
                if (slash >= 0) {
                    rel = rel.substring(slash + 1);   // drop the module name
                }
                out.add(rel.substring(0, rel.length() - 6).replace('/', '.'));
            }
        }
        st.close();
        return out;
    }

    private static Result check(final String name, final Runnable body) {
        long t0 = System.nanoTime();
        try {
            body.run();
            return Result.ok("selftest", name, "", elapsed(t0));
        } catch (Throwable e) {
            return Result.fail("selftest", name, e.toString(), elapsed(t0));
        }
    }

    private static byte[] digest(String algo, byte[] data) {
        try {
            return MessageDigest.getInstance(algo).digest(data);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) {
            sb.append(String.format("%02x", x));
        }
        return sb.toString();
    }

    private static long elapsed(long t0) {
        return (System.nanoTime() - t0) / 1_000_000L;
    }

    private static byte[] readAll(java.io.InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        in.close();
        return bos.toByteArray();
    }
}
