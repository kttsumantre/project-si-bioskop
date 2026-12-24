package com.bioskop.bioskop_app.util;

/** Kesalahan dengan pesan yang aman ditampilkan ke pengguna. */
public class AppException extends RuntimeException {
    public AppException(String pesan) { super(pesan); }
    public AppException(String pesan, Throwable sebab) { super(pesan, sebab); }
}
