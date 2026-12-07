package com.sekolah.perpustakaan.model;

import java.time.LocalDate;

public record Anggota(int idAnggota, String noAnggota, String nama,
                      String jenisKelamin, String alamat, String noHp,
                      String status, LocalDate tglDaftar) {
    @Override
    public String toString() {
        return noAnggota + " - " + nama;
    }
}
