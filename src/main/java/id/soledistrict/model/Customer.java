package id.soledistrict.model;

import id.soledistrict.exception.ValidasiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representasi akun pelanggan SoleDistrict.
 * Memiliki keranjang belanja, wishlist favorit, dan daftar invoice dari transaksi selesai.
 */
public class Customer extends Akun {

    private Keranjang keranjang;
    private Wishlist wishlist;
    private final ArrayList<Invoice> invoiceSelesai;

    public Customer(String id, String username, String email, String nama, String telepon, String alamat)
            throws ValidasiException {
        super(id, username, email, nama, telepon, alamat);
        this.keranjang = new Keranjang("CART-" + id, id);
        this.wishlist = new Wishlist(id);
        this.invoiceSelesai = new ArrayList<>();
    }

    @Override
    public RoleAkun getRole() {
        return RoleAkun.CUSTOMER;
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    public void setKeranjang(Keranjang keranjang) {
        if (keranjang != null) {
            this.keranjang = keranjang;
        }
    }

    public Wishlist getWishlist() {
        return wishlist;
    }

    public void setWishlist(Wishlist wishlist) {
        if (wishlist != null) {
            this.wishlist = wishlist;
        }
    }

    /**
     * Mengembalikan daftar invoice untuk transaksi yang telah diterima admin sesuai diagram kelas.
     *
     * @return daftar invoice selesai
     */
    public ArrayList<Invoice> getInvoiceSelesai() {
        return new ArrayList<>(invoiceSelesai);
    }

    /**
     * Alias yang selaras dengan istilah {@code transaksiSelesai} pada deskripsi soal halaman 1.
     *
     * @return daftar tak dapat diubah berisi invoice transaksi selesai
     */
    public List<Invoice> getTransaksiSelesai() {
        return Collections.unmodifiableList(invoiceSelesai);
    }

    /**
     * Menambahkan invoice ke riwayat transaksi selesai tanpa duplikasi nomor invoice.
     *
     * @param invoice invoice yang baru diterbitkan
     */
    public void tambahInvoiceSelesai(Invoice invoice) {
        if (invoice == null) {
            return;
        }
        boolean sudahAda = invoiceSelesai.stream()
                .anyMatch(inv -> inv.getNomorInvoice().equals(invoice.getNomorInvoice()));
        if (!sudahAda) {
            invoiceSelesai.add(invoice);
        }
    }

    /**
     * Mengganti seluruh koleksi invoice selesai berdasarkan hasil sinkronisasi penyimpanan.
     *
     * @param daftarInvoice daftar invoice terbaru milik pelanggan
     */
    public void setInvoiceSelesai(List<Invoice> daftarInvoice) {
        this.invoiceSelesai.clear();
        if (daftarInvoice != null) {
            for (Invoice inv : daftarInvoice) {
                tambahInvoiceSelesai(inv);
            }
        }
    }
}
