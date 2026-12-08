package id.soledistrict.repository;

import id.soledistrict.exception.PenyimpananException;
import id.soledistrict.exception.SoleDistrictException;
import id.soledistrict.interfaces.Repositori;
import id.soledistrict.model.Barang;
import id.soledistrict.model.SesiPengguna;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Adaptor konkret {@link Repositori} untuk entitas {@link Barang} yang meneruskan operasi CRUD
 * ke backend {@link PenyimpananData} aktif (Supabase atau in-memory pengujian) memakai sesi berjalan.
 */
public class BarangRepositori implements Repositori<Barang, String> {

    private final PenyimpananData penyimpanan;
    private final Supplier<SesiPengguna> penyediaSesi;

    public BarangRepositori(PenyimpananData penyimpanan, Supplier<SesiPengguna> penyediaSesi) {
        this.penyimpanan = penyimpanan;
        this.penyediaSesi = penyediaSesi;
    }

    @Override
    public List<Barang> cariSemua() throws PenyimpananException {
        try {
            SesiPengguna sesi = penyediaSesi.get();
            return penyimpanan.muatSemuaBarang(sesi, sesi != null && sesi.isAdmin());
        } catch (SoleDistrictException ex) {
            throw new PenyimpananException(ex.getMessage(), ex);
        }
    }

    @Override
    public Optional<Barang> cariBerdasarkanId(String id) throws PenyimpananException {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return cariSemua().stream()
                .filter(b -> b.getId().equalsIgnoreCase(id.trim()))
                .findFirst();
    }

    @Override
    public Barang simpan(Barang entitas) throws PenyimpananException {
        try {
            return penyimpanan.simpanBarang(penyediaSesi.get(), entitas);
        } catch (SoleDistrictException ex) {
            throw new PenyimpananException(ex.getMessage(), ex);
        }
    }

    @Override
    public void hapus(String id) throws PenyimpananException {
        try {
            penyimpanan.hapusAtauNonaktifkanBarang(penyediaSesi.get(), id);
        } catch (SoleDistrictException ex) {
            throw new PenyimpananException(ex.getMessage(), ex);
        }
    }
}
