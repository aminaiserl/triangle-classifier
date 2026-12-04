package com.bms.triangle;

import com.bms.triangle.cli.TriangleCli;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        TriangleCli cli = new TriangleCli(System.out, System.err);
        int exitCode = args.length == 0
                ? cli.runInteractive(new BufferedReader(new InputStreamReader(System.in, Charset.defaultCharset())))
                : cli.run(args);
        System.exit(exitCode);
    }
}
