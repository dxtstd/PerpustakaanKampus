package com.kampus.perpustakaan.util;

import com.kampus.perpustakaan.model.Petugas;

public final class Session {
    private static Petugas petugas;

    private Session() {
    }

    public static Petugas getPetugas() {
        return petugas;
    }

    public static void setPetugas(Petugas loggedInPetugas) {
        petugas = loggedInPetugas;
    }

    public static void clear() {
        petugas = null;
    }
}
