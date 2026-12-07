package com.sekolah.perpustakaan.model;

import java.time.LocalDate;

public record DetailPeminjaman(int idDetail, int idPinjam, int idBuku,
                               LocalDate tglKembali, int denda) {
}
