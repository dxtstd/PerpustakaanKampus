-- Jalankan setelah db_perpustakaan_093.sql dengan akun MySQL administrator.
CREATE USER IF NOT EXISTS 'app_perpus'
    IDENTIFIED BY 'Perpus093!';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON db_perpustakaan_093.*
    TO 'app_perpus';

FLUSH PRIVILEGES;
