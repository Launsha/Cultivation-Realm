package com.example.data

import android.content.Context

enum class ThemeMode(val key: String, val label: String) {
    TERANG("terang", "Terang"),
    GELAP("gelap", "Gelap"),
    SISTEM("sistem", "Ikut sistem");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SISTEM
    }
}

enum class PaletteId(val key: String, val label: String) {
    KABUT("kabut", "Kabut"),
    LUMUT("lumut", "Lumut"),
    ANGGUR("anggur", "Anggur"),
    EMAS("emas", "Emas"),
    LAZUARDI("lazuardi", "Lazuardi"),
    SENJA("senja", "Senja"),
    BATU("batu", "Batu");

    companion object {
        fun fromKey(key: String?): PaletteId = entries.firstOrNull { it.key == key } ?: KABUT
    }
}

enum class AccentSource(val key: String, val label: String) {
    JUDUL("judul", "Per judul"),
    SERAGAM("seragam", "Seragam");

    companion object {
        fun fromKey(key: String?): AccentSource = entries.firstOrNull { it.key == key } ?: JUDUL
    }
}

enum class FontChoice(val key: String, val label: String) {
    STANDAR("standar", "Standar"),
    SERIF("serif", "Serif"),
    SISTEM("sistem", "Bawaan HP");

    companion object {
        fun fromKey(key: String?): FontChoice = entries.firstOrNull { it.key == key } ?: STANDAR
    }
}

enum class DensityMode(val key: String, val label: String, val padDp: Int) {
    LONGGAR("longgar", "Longgar", 17),
    NYAMAN("nyaman", "Nyaman", 12),
    RAPAT("rapat", "Rapat", 7);

    companion object {
        fun fromKey(key: String?): DensityMode = entries.firstOrNull { it.key == key } ?: NYAMAN
    }
}

enum class CornerMode(val key: String, val label: String, val radiusDp: Int) {
    TAJAM("tajam", "Tajam", 2),
    SEDANG("sedang", "Sedang", 14),
    BULAT("bulat", "Bulat", 24);

    companion object {
        fun fromKey(key: String?): CornerMode = entries.firstOrNull { it.key == key } ?: SEDANG
    }
}

enum class LayoutMode(val key: String, val label: String) {
    TANGGA("tangga", "Tangga"),
    RAPAT("rapat", "Daftar"),
    KARTU("kartu", "Kartu"),
    GARIS("garis", "Garis waktu"),
    PIRAMIDA("piramida", "Piramida"),
    KAPSUL("kapsul", "Kapsul");

    companion object {
        fun fromKey(key: String?): LayoutMode = entries.firstOrNull { it.key == key } ?: TANGGA
    }
}

enum class CardStyle(val key: String, val label: String) {
    GRADIEN("gradien", "Gradien"),
    HALUS("halus", "Halus"),
    GARIS("garis", "Garis"),
    ELEVASI("elevasi", "Elevasi");

    companion object {
        fun fromKey(key: String?): CardStyle = entries.firstOrNull { it.key == key } ?: GRADIEN
    }
}

enum class StartupTab(val key: String, val label: String) {
    JELAJAH("jelajah", "Jelajah"),
    CARI("cari", "Cari"),
    STUDIO("studio", "Pengaturan");

    companion object {
        fun fromKey(key: String?): StartupTab = entries.firstOrNull { it.key == key } ?: JELAJAH
    }
}

enum class ContentWidthMode(val key: String, val label: String, val maxWidthDp: Int) {
    RINGKAS("ringkas", "Ringkas", 580),
    STANDAR("standar", "Standar", 680),
    LEBAR("lebar", "Lebar", 920);

    companion object {
        fun fromKey(key: String?): ContentWidthMode = entries.firstOrNull { it.key == key } ?: STANDAR
    }
}

data class DisplaySettings(
    val mode: ThemeMode = ThemeMode.SISTEM,
    val palet: PaletteId = PaletteId.KABUT,
    val aksen: AccentSource = AccentSource.JUDUL,
    val gayaKartu: CardStyle = CardStyle.GRADIEN,
    val ukuran: Int = 16,
    val jarakBaris: Int = 148,
    val huruf: FontChoice = FontChoice.STANDAR,
    val rapat: DensityMode = DensityMode.NYAMAN,
    val sudut: CornerMode = CornerMode.SEDANG,
    val geser: Int = 100,
    val tata: LayoutMode = LayoutMode.TANGGA,
    val terbalik: Boolean = false,
    val tampilBanner: Boolean = true,
    val tampilProgres: Boolean = true,
    val tampilNomor: Boolean = true,
    val tampilHan: Boolean = true,
    val tampilTahap: Boolean = true,
    val tampilAlias: Boolean = true,
    val tampilCiri: Boolean = true,
    val tampilKelompok: Boolean = true,
    val bukaSemua: Boolean = false,
    val haptikAktif: Boolean = true,
    val animasiAktif: Boolean = true,
    val tampilSplash: Boolean = true,
    val kontrasTinggi: Boolean = false,
    val tetapNyala: Boolean = false,
    val simpanRiwayatCari: Boolean = true,
    val debounceCariMs: Int = 140,
    val batasHasilCari: Int = 0,
    val lebarKonten: ContentWidthMode = ContentWidthMode.STANDAR,
    val tabAwal: StartupTab = StartupTab.JELAJAH,
    val ingatJudulTerakhir: Boolean = true,
    val judulTerakhirId: String = "",
    val autoCekUpdate: Boolean = false
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("ranah.v3", Context.MODE_PRIVATE)

    fun load(): DisplaySettings {
        val def = DisplaySettings()
        return DisplaySettings(
            mode = ThemeMode.fromKey(prefs.getString("mode", def.mode.key)),
            palet = PaletteId.fromKey(prefs.getString("palet", def.palet.key)),
            aksen = AccentSource.fromKey(prefs.getString("aksen", def.aksen.key)),
            gayaKartu = CardStyle.fromKey(prefs.getString("gayaKartu", def.gayaKartu.key)),
            ukuran = prefs.getInt("ukuran", def.ukuran).coerceIn(14, 22),
            jarakBaris = prefs.getInt("jarakBaris", def.jarakBaris).coerceIn(120, 180),
            huruf = FontChoice.fromKey(prefs.getString("huruf", def.huruf.key)),
            rapat = DensityMode.fromKey(prefs.getString("rapat", def.rapat.key)),
            sudut = CornerMode.fromKey(prefs.getString("sudut", def.sudut.key)),
            geser = prefs.getInt("geser", def.geser).coerceIn(0, 150),
            tata = LayoutMode.fromKey(prefs.getString("tata", def.tata.key)),
            terbalik = prefs.getBoolean("terbalik", def.terbalik),
            tampilBanner = prefs.getBoolean("tampilBanner", def.tampilBanner),
            tampilProgres = prefs.getBoolean("tampilProgres", def.tampilProgres),
            tampilNomor = prefs.getBoolean("tampilNomor", def.tampilNomor),
            tampilHan = prefs.getBoolean("tampilHan", def.tampilHan),
            tampilTahap = prefs.getBoolean("tampilTahap", def.tampilTahap),
            tampilAlias = prefs.getBoolean("tampilAlias", def.tampilAlias),
            tampilCiri = prefs.getBoolean("tampilCiri", def.tampilCiri),
            tampilKelompok = prefs.getBoolean("tampilKelompok", def.tampilKelompok),
            bukaSemua = prefs.getBoolean("bukaSemua", def.bukaSemua),
            haptikAktif = prefs.getBoolean("haptikAktif", def.haptikAktif),
            animasiAktif = prefs.getBoolean("animasiAktif", def.animasiAktif),
            tampilSplash = prefs.getBoolean("tampilSplash", def.tampilSplash),
            kontrasTinggi = prefs.getBoolean("kontrasTinggi", def.kontrasTinggi),
            tetapNyala = prefs.getBoolean("tetapNyala", def.tetapNyala),
            simpanRiwayatCari = prefs.getBoolean("simpanRiwayatCari", def.simpanRiwayatCari),
            debounceCariMs = prefs.getInt("debounceCariMs", def.debounceCariMs).coerceIn(0, 400),
            batasHasilCari = prefs.getInt("batasHasilCari", def.batasHasilCari).coerceIn(0, 200),
            lebarKonten = ContentWidthMode.fromKey(prefs.getString("lebarKonten", def.lebarKonten.key)),
            tabAwal = StartupTab.fromKey(prefs.getString("tabAwal", def.tabAwal.key)),
            ingatJudulTerakhir = prefs.getBoolean("ingatJudulTerakhir", def.ingatJudulTerakhir),
            judulTerakhirId = prefs.getString("judulTerakhirId", def.judulTerakhirId).orEmpty(),
            autoCekUpdate = prefs.getBoolean("autoCekUpdate", def.autoCekUpdate)
        )
    }

    fun save(s: DisplaySettings) {
        prefs.edit()
            .putString("mode", s.mode.key)
            .putString("palet", s.palet.key)
            .putString("aksen", s.aksen.key)
            .putString("gayaKartu", s.gayaKartu.key)
            .putInt("ukuran", s.ukuran)
            .putInt("jarakBaris", s.jarakBaris)
            .putString("huruf", s.huruf.key)
            .putString("rapat", s.rapat.key)
            .putString("sudut", s.sudut.key)
            .putInt("geser", s.geser)
            .putString("tata", s.tata.key)
            .putBoolean("terbalik", s.terbalik)
            .putBoolean("tampilBanner", s.tampilBanner)
            .putBoolean("tampilProgres", s.tampilProgres)
            .putBoolean("tampilNomor", s.tampilNomor)
            .putBoolean("tampilHan", s.tampilHan)
            .putBoolean("tampilTahap", s.tampilTahap)
            .putBoolean("tampilAlias", s.tampilAlias)
            .putBoolean("tampilCiri", s.tampilCiri)
            .putBoolean("tampilKelompok", s.tampilKelompok)
            .putBoolean("bukaSemua", s.bukaSemua)
            .putBoolean("haptikAktif", s.haptikAktif)
            .putBoolean("animasiAktif", s.animasiAktif)
            .putBoolean("tampilSplash", s.tampilSplash)
            .putBoolean("kontrasTinggi", s.kontrasTinggi)
            .putBoolean("tetapNyala", s.tetapNyala)
            .putBoolean("simpanRiwayatCari", s.simpanRiwayatCari)
            .putInt("debounceCariMs", s.debounceCariMs)
            .putInt("batasHasilCari", s.batasHasilCari)
            .putString("lebarKonten", s.lebarKonten.key)
            .putString("tabAwal", s.tabAwal.key)
            .putBoolean("ingatJudulTerakhir", s.ingatJudulTerakhir)
            .putString("judulTerakhirId", s.judulTerakhirId)
            .putBoolean("autoCekUpdate", s.autoCekUpdate)
            .apply()
    }

    fun loadSearchHistory(): List<String> {
        val raw = prefs.getString("riwayatCari", "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split("\u001F").map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_SEARCH_HISTORY)
    }

    fun saveSearchHistory(history: List<String>) {
        prefs.edit()
            .putString("riwayatCari", history.take(MAX_SEARCH_HISTORY).joinToString("\u001F"))
            .apply()
    }

    companion object {
        const val MAX_SEARCH_HISTORY = 8
    }
}
