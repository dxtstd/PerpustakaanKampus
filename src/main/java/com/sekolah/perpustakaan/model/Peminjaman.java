package com.sekolah.perpustakaan.model;

import java.time.LocalDate;

public record Peminjaman(int idPinjam, String noTransaksi, int idAnggota,
                         int idPetugas, LocalDate tglPinjam,
                         LocalDate tglJatuhTempo, String status) {
}
