package com.kampus.perpustakaan.model;

public record Kategori(int idKategori, String namaKategori) {
    @Override
    public String toString() {
        return namaKategori;
    }
}
