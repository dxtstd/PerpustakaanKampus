CREATE DATABASE IF NOT EXISTS db_perpustakaan_093
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_perpustakaan_093;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS detail_peminjaman;
DROP TABLE IF EXISTS peminjaman;
DROP TABLE IF EXISTS buku;
DROP TABLE IF EXISTS anggota;
DROP TABLE IF EXISTS kategori;
DROP TABLE IF EXISTS petugas;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(30) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    judul VARCHAR(200) NOT NULL,
    pengarang VARCHAR(120) NOT NULL,
    penerbit VARCHAR(120) NOT NULL,
    tahun INT NOT NULL,
    id_kategori INT NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_buku_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori(id_kategori)
) ENGINE=InnoDB;

CREATE TABLE anggota (
    id_anggota INT AUTO_INCREMENT PRIMARY KEY,
    no_anggota VARCHAR(50) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    jenis_kelamin ENUM('Laki-laki','Perempuan') NOT NULL,
    alamat TEXT NOT NULL,
    no_hp VARCHAR(13) NOT NULL,
    status ENUM('Aktif','Nonaktif') NOT NULL DEFAULT 'Aktif',
    tgl_daftar DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE peminjaman (
    id_pinjam INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(30) NOT NULL UNIQUE,
    id_anggota INT NOT NULL,
    id_petugas INT NOT NULL,
    tgl_pinjam DATE NOT NULL,
    tgl_jatuh_tempo DATE NOT NULL,
    status ENUM('Dipinjam','Selesai') NOT NULL DEFAULT 'Dipinjam',
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota)
        REFERENCES anggota(id_anggota),
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas)
        REFERENCES petugas(id_petugas)
) ENGINE=InnoDB;

CREATE TABLE detail_peminjaman (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_pinjam INT NOT NULL,
    id_buku INT NOT NULL,
    tgl_kembali DATE NULL,
    denda INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_pinjam)
        REFERENCES peminjaman(id_pinjam),
    CONSTRAINT fk_detail_buku FOREIGN KEY (id_buku)
        REFERENCES buku(id_buku)
) ENGINE=InnoDB;

INSERT INTO petugas (nama, username, password_hash, role)
VALUES ('Ceria Debora Suoth', 'admin', SHA2('admin123', 256), 'admin');

INSERT INTO kategori (nama_kategori) VALUES
('Fiksi'), ('Teknologi'), ('Sains'), ('Sejarah'), ('Pelajaran');

INSERT INTO buku (isbn, judul, pengarang, penerbit, tahun, id_kategori, stok) VALUES
('9786020000011', 'Laskar Pelangi', 'Andrea Hirata', 'Bentang Pustaka', 2005, 1, 6),
('9786020000028', 'Bumi', 'Tere Liye', 'Gramedia Pustaka Utama', 2014, 1, 5),
('9786020000035', 'Negeri 5 Menara', 'Ahmad Fuadi', 'Gramedia Pustaka Utama', 2009, 1, 4),
('9786020000042', 'Belajar Java Dasar', 'Budi Raharjo', 'Informatika', 2021, 2, 8),
('9786020000059', 'Jaringan Komputer', 'Sofana', 'Informatika', 2019, 2, 5),
('9786020000066', 'Pemrograman Berorientasi Objek', 'Rosa A.S.', 'Modula', 2020, 2, 4),
('9786020000073', 'Ensiklopedia Sains', 'Tim Pustaka', 'Erlangga', 2018, 3, 7),
('9786020000080', 'Fisika untuk SMA', 'Marthen Kanginan', 'Erlangga', 2020, 3, 6),
('9786020000097', 'Biologi Modern', 'Irnaningtyas', 'Erlangga', 2017, 3, 4),
('9786020000103', 'Sejarah Indonesia', 'Sardiman', 'Yudhistira', 2016, 4, 6),
('9786020000110', 'Sejarah Dunia', 'S. K. Kochhar', 'Grasindo', 2015, 4, 3),
('9786020000127', 'Pahlawan Nusantara', 'Agus S.', 'Tiga Serangkai', 2019, 4, 5),
('9786020000134', 'Matematika SMA Kelas X', 'Bornok Sinaga', 'Kemendikbud', 2021, 5, 10),
('9786020000141', 'Bahasa Indonesia', 'Wahyuni', 'Erlangga', 2020, 5, 7),
('9786020000158', 'Bahasa Inggris untuk Pelajar', 'Dina R.', 'Yudhistira', 2019, 5, 5);

INSERT INTO anggota
(no_anggota, nama, jenis_kelamin, alamat, no_hp, status, tgl_daftar) VALUES
('AGT093-0001', 'Andi Pratama', 'Laki-laki', 'Jl. Merdeka No. 1', '081234567801', 'Aktif', CURDATE() - INTERVAL 180 DAY),
('AGT093-0002', 'Bunga Lestari', 'Perempuan', 'Jl. Mawar No. 2', '081234567802', 'Aktif', CURDATE() - INTERVAL 170 DAY),
('AGT093-0003', 'Citra Anggraini', 'Perempuan', 'Jl. Melati No. 3', '081234567803', 'Aktif', CURDATE() - INTERVAL 160 DAY),
('AGT093-0004', 'Dimas Saputra', 'Laki-laki', 'Jl. Kenanga No. 4', '081234567804', 'Aktif', CURDATE() - INTERVAL 150 DAY),
('AGT093-0005', 'Eka Putri', 'Perempuan', 'Jl. Flamboyan No. 5', '081234567805', 'Aktif', CURDATE() - INTERVAL 140 DAY),
('AGT093-0006', 'Farhan Maulana', 'Laki-laki', 'Jl. Anggrek No. 6', '081234567806', 'Aktif', CURDATE() - INTERVAL 130 DAY),
('AGT093-0007', 'Gita Permata', 'Perempuan', 'Jl. Dahlia No. 7', '081234567807', 'Aktif', CURDATE() - INTERVAL 120 DAY),
('AGT093-0008', 'Hendra Wijaya', 'Laki-laki', 'Jl. Cempaka No. 8', '081234567808', 'Aktif', CURDATE() - INTERVAL 110 DAY),
('AGT093-0009', 'Intan Safitri', 'Perempuan', 'Jl. Teratai No. 9', '081234567809', 'Aktif', CURDATE() - INTERVAL 100 DAY),
('AGT093-0010', 'Joko Santoso', 'Laki-laki', 'Jl. Pahlawan No. 10', '081234567810', 'Nonaktif', CURDATE() - INTERVAL 90 DAY);

INSERT INTO peminjaman
(no_transaksi, id_anggota, id_petugas, tgl_pinjam, tgl_jatuh_tempo, status) VALUES
('PJM093-0001', 1, 1, CURDATE() - INTERVAL 25 DAY, CURDATE() - INTERVAL 18 DAY, 'Selesai'),
('PJM093-0002', 2, 1, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 13 DAY, 'Selesai'),
('PJM093-0003', 3, 1, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 3 DAY, 'Dipinjam'),
('PJM093-0004', 4, 1, CURDATE() - INTERVAL 8 DAY, CURDATE() - INTERVAL 1 DAY, 'Dipinjam'),
('PJM093-0005', 5, 1, CURDATE() - INTERVAL 1 DAY, CURDATE() + INTERVAL 6 DAY, 'Dipinjam'),
('PJM093-0006', 6, 1, CURDATE() - INTERVAL 2 DAY, CURDATE() + INTERVAL 5 DAY, 'Dipinjam'),
('PJM093-0007', 7, 1, CURDATE() - INTERVAL 5 DAY, CURDATE() + INTERVAL 2 DAY, 'Selesai'),
('PJM093-0008', 8, 1, CURDATE() - INTERVAL 4 DAY, CURDATE() + INTERVAL 3 DAY, 'Dipinjam'),
('PJM093-0009', 9, 1, CURDATE() - INTERVAL 8 DAY, CURDATE() - INTERVAL 1 DAY, 'Selesai'),
('PJM093-0010', 1, 1, CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 4 DAY, 'Dipinjam');

INSERT INTO detail_peminjaman (id_pinjam, id_buku, tgl_kembali, denda) VALUES
(1, 1, CURDATE() - INTERVAL 19 DAY, 0),
(1, 2, CURDATE() - INTERVAL 19 DAY, 0),
(2, 4, CURDATE() - INTERVAL 14 DAY, 0),
(3, 7, NULL, 0),
(4, 8, NULL, 0),
(5, 10, NULL, 0),
(6, 12, NULL, 0),
(7, 13, CURDATE() - INTERVAL 3 DAY, 0),
(7, 14, CURDATE() - INTERVAL 3 DAY, 0),
(8, 5, NULL, 0),
(9, 6, CURDATE() - INTERVAL 2 DAY, 0),
(10, 15, NULL, 0);
