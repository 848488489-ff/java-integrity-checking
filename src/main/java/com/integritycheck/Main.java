package com.integritycheck;

import java.util.ArrayList;
import java.util.List;

/**
 * Command-line entry point.
 *
 * <p>The tool is designed to test a Java obfuscator: obfuscate this very
 * program, then run it. The deep environment checks and the functional
 * self-tests (including loading the full JDK standard library) tell you
 * whether the obfuscator kept the program usable: every check PASS and exit
 * code 0 means usable, any FAIL means the runtime was broken. The optional
 * {@code --gui} mode opens an interactive Swing window.
 *
 * <p>All user-facing text comes from the language files via {@link Lang}.
 */
public final class Main {

    private Main() {
    }

    /**
     * Application version, read from the jar manifest
     * {@code Implementation-Version}; falls back to the build-generated
     * {@code /version.properties} resource. Single source: {@code gradle.properties}.
     */
    public static String version() {
        String v = Main.class.getPackage().getImplementationVersion();
        if (v == null) {
            try {
                java.io.InputStream in = Main.class.getResourceAsStream("/version.properties");
                if (in != null) {
                    java.util.Properties p = new java.util.Properties();
                    p.load(in);
                    in.close();
                    v = p.getProperty("version");
                }
            } catch (java.io.IOException ignored) {
            }
        }
        return v != null ? v : "unknown";
    }

    public static void main(String[] args) {
        boolean env = false;
        boolean selftest = false;
        boolean gui = false;
        boolean json = false;
        boolean help = false;
        boolean modeGiven = false;

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (a.equals("--lang")) {
                if (i + 1 >= args.length) {
                    System.err.println(Lang.t("cli.needLang"));
                    System.exit(2);
                    return;
                }
                String l = args[++i];
                if (l.equals("chinese")) {
                    Lang.setMode(Lang.Mode.CHINESE);
                } else if (l.equals("english")) {
                    Lang.setMode(Lang.Mode.ENGLISH);
                } else {
                    System.err.println(Lang.t("cli.langInvalid"));
                    System.exit(2);
                    return;
                }
            } else if (a.equals("--env")) {
                env = true;
                modeGiven = true;
            } else if (a.equals("--selftest")) {
                selftest = true;
                modeGiven = true;
            } else if (a.equals("--all")) {
                env = selftest = true;
                modeGiven = true;
            } else if (a.equals("--gui")) {
                gui = true;
            } else if (a.equals("--json")) {
                json = true;
            } else if (a.equals("-v") || a.equals("--version")) {
                System.out.println(Lang.t("cli.version") + " " + version());
                return;
            } else if (a.equals("--help")) {
                help = true;
            } else {
                System.err.println(Lang.t("cli.unknownOption") + a);
                printUsage();
                System.exit(2);
                return;
            }
        }

        if (help) {
            printUsage();
            return;
        }
        if (gui) {
            // Interactive Swing GUI; the window stays open until closed.
            GuiApp.launch();
            return;
        }
        if (!modeGiven) {
            env = selftest = true;
        }

        List<Result> results = new ArrayList<Result>();
        if (env) {
            results.addAll(EnvCheck.run());
        }
        if (selftest) {
            results.addAll(SelfTest.run());
        }

        boolean allOk = true;
        for (Result r : results) {
            if (!r.passed()) {
                allOk = false;
            }
        }

        if (json) {
            printJson(results, allOk);
        } else {
            printText(results, allOk);
        }
        System.exit(allOk ? 0 : 1);
    }

    private static String renderLine(Result r) {
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(r.group).append("] ").append(r.name).append(": ")
          .append(r.statusText());
        if (!r.detail.isEmpty()) {
            sb.append(' ').append(r.detail);
        }
        if (r.ms > 0) {
            sb.append(" (").append(r.ms).append("ms)");
        }
        return sb.toString();
    }

    private static void printText(List<Result> results, boolean allOk) {
        System.out.println(Lang.t("app.title"));
        System.out.println(Lang.t("app.purpose"));
        System.out.println(Lang.t("label.language") + ": " + Lang.modeName());
        System.out.println();
        for (Result r : results) {
            System.out.println(renderLine(r));
        }
        System.out.println();
        int envCount = 0;
        int selfCount = 0;
        for (Result r : results) {
            if ("env".equals(r.group)) {
                envCount++;
            } else if ("selftest".equals(r.group)) {
                selfCount++;
            }
        }
        System.out.println(Lang.t("label.result") + ": "
                + (allOk ? Lang.t("result.pass") : Lang.t("result.fail"))
                + " (env=" + envCount + " selftest=" + selfCount + ")");
    }

    private static void printJson(List<Result> results, boolean allOk) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"tool\":\"java-integrity-checking\",");
        sb.append("\"lang\":\"").append(Lang.modeName()).append("\",");
        sb.append("\"result\":\"").append(allOk ? "PASS" : "FAIL").append("\",");
        sb.append("\"checks\":[");
        for (int i = 0; i < results.size(); i++) {
            Result r = results.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
              .append("\"group\":\"").append(json(r.group)).append("\",")
              .append("\"name\":\"").append(json(r.name)).append("\",")
              .append("\"status\":\"").append(r.statusText()).append("\",")
              .append("\"detail\":\"").append(json(r.detail)).append("\",")
              .append("\"ms\":").append(r.ms)
              .append('}');
        }
        sb.append("]}");
        System.out.println(sb.toString());
    }

    private static String json(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private static void printUsage() {
        System.out.println(Lang.t("cli.usage"));
    }
}
