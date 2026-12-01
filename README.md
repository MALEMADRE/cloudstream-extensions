# CloudStream TR Dizi & Film Deposu

Bu depo, 9 Turkce dizi ve film kaynagi icin hazirlanmis CloudStream 3 eklenti projesini ve otomatik GitHub Actions derleme akisini icerir.

## Icerilen Eklentiler

| # | Eklenti | Kaynak URL | Durum |
|---|---|---|---|
| 1 | Dizipal | `https://dizipal1829.com` | Aktif |
| 2 | Dizibox | `https://www.dizibox.live` | Aktif |
| 3 | HDFilmCehennemi | `https://www.hdfilmcehennemi.nl` | Aktif |
| 4 | JetFilmizle | `https://jetfilmizle.now` | Aktif |
| 5 | Diziwatch | `https://diziwatch.net` *(guncel domaini girin)* | Beta |
| 6 | FullHDFilmIzlesene | `https://www.fullhdfilmizlesene.now` | Aktif |
| 7 | FilmMakinesi | `https://filmmakinesi.to` | Aktif |
| 8 | DiziMag | `https://dizimag.onl` | Aktif |
| 9 | DiziRella | `https://dizirella.net` *(uzantiyi dogrulayin)* | Beta |

## Kurulum Adimlari

1. **Depo Bilgileri Hazir:** `repo.json` ve `build.gradle.kts` dosyalari `https://github.com/MALEMADRE/cloudstream-extensions` deposu icin yapilandirildi.
3. **Domain Kontrolleri:**
   - `Diziwatch/src/main/kotlin/com/trmedya/diziwatch/DiziwatchProvider.kt` icindeki `mainUrl` satirini aktif adresle guncelle.
   - `DiziRella/src/main/kotlin/com/trmedya/dizirella/DiziRellaProvider.kt` icindeki `mainUrl` uzantisini (`.net`, `.nl`, `.now` vb.) kontrol et.
4. **GitHub Actions Iznini Ac:**
   - GitHub reponda **Settings -> Actions -> General -> Workflow permissions** bolumunden **Read and write permissions** secenegini isaretle ve kaydet.
5. **Dosyalari `main` Dalina Yukle:**
   - Dosyalari `main` dalina gonderdiginde Actions sekmesinde **Build CloudStream Plugins** otomatik calisir, `.cs3` dosyalarini ve `plugins.json` dosyasini `builds` dalina yazar.
6. **CloudStream Uygulamasina Ekle:**
   - `repo.json` dosyasinin GitHub **Raw** adresini kopyala: `https://raw.githubusercontent.com/MALEMADRE/cloudstream-extensions/main/repo.json`
   - CloudStream -> **Ayarlar -> Eklentiler -> Depo Ekle** menusune yapistir.
