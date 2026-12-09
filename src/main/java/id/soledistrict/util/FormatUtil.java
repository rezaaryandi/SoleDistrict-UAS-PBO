package id.soledistrict.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah, tanggal Bahasa Indonesia, dan pembuat ID.
 */
public final class FormatUtil {

    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FMT_TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FMT_WAKTU = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", LOCALE_ID);

    private FormatUtil() {
    }

    /**
     * Memformat angka integer rupiah menjadi teks seperti {@code Rp1.899.000}.
     *
     * @param nominal nominal rupiah
     * @return string terformat
     */
    public static String rupiah(long nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(LOCALE_ID);
        String prefix = nominal < 0 ? "-Rp" : "Rp";
        return prefix + nf.format(Math.abs(nominal));
    }

    public static String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FMT_TANGGAL);
    }

    public static String waktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(FMT_WAKTU);
    }

    /**
     * Membuat ID berurutan dengan prefiks (mis. {@code SD025}, {@code KAT07}).
     *
     * @param prefix awalan kode
     * @param jumlahSaatIni jumlah item saat ini
     * @param lebarDigit jumlah digit nol pengisi
     * @return ID unik kandidat
     */
    public static String buatIdBerikutnya(String prefix, int jumlahSaatIni, int lebarDigit) {
        String fmt = "%s%0" + lebarDigit + "d";
        return String.format(fmt, prefix, jumlahSaatIni + 1);
    }
}
