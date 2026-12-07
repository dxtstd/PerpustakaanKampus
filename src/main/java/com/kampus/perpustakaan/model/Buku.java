package com.kampus.perpustakaan.model;

public record Buku(int idBuku, String isbn, String judul, String pengarang,
                   String penerbit, int tahun, int idKategori,
                   String namaKategori, int stok) {
}
