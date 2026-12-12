package com.integritycheck;

/**
 * A single check outcome. Every environment probe, self-test and benchmark
 * produces one of these; {@link #passed()} drives the final verdict.
 */
public final class Result {
    public enum Status { OK, FAIL, SKIP }

    public final String group;   // env / selftest / speed / gui
    public final String name;
    public final Status status;
    public final String detail;
    public final long ms;

    public Result(String group, String name, Status status, String detail, long ms) {
        this.group = group;
        this.name = name;
        this.status = status;
        this.detail = detail == null ? "" : detail;
        this.ms = ms;
    }

    public boolean passed() {
        return status != Status.FAIL;
    }

    public static Result ok(String g, String n, String d, long ms) {
        return new Result(g, n, Status.OK, d, ms);
    }

    public static Result fail(String g, String n, String d, long ms) {
        return new Result(g, n, Status.FAIL, d, ms);
    }

    public static Result skip(String g, String n, String d) {
        return new Result(g, n, Status.SKIP, d, 0L);
    }

    public String statusText() {
        switch (status) {
            case OK: return "OK";
            case FAIL: return "FAIL";
            default: return "SKIP";
        }
    }
}
