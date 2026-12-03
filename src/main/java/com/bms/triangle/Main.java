package com.bms.triangle;

import com.bms.triangle.cli.TriangleCli;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.exit(new TriangleCli(System.out, System.err).run(args));
    }
}
