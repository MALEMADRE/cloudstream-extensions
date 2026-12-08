# CloudStream TR Dizi & Film Deposu

9 Turkce dizi ve film kaynagi icin CloudStream 3 eklenti projesi. `main` dalina her push'ta GitHub Actions eklentileri derleyip `builds` dalina yayinlar.

## CloudStream'e Ekleme

CloudStream -> **Ayarlar -> Eklentiler -> Depo Ekle** bolumune su adresi yapistir:

```
https://raw.githubusercontent.com/MALEMADRE/cloudstream-extensions/main/repo.json
```

## Eklentiler ve Durumlari

Son kontrol: 2026-12-09

| Eklenti | Adres | Durum | Not |
|---|---|---|---|
| Dizibox | `https://www.dizibox.live` | Beta | Site acik; sadece dizi arsivi listeleniyor, oynatici JS ile yukleniyor |
| Dizipal | `https://dizipal1832.com` | Beta | Adres degisti (1829 -> 1832); sayfa yapisi farkli |
| DiziRella | `https://dizirella.one` | Beta | Adres degisti (.net -> .one); secicileri eslesmiyor |
| FullHDFilmIzlesene | `https://www.fullhdfilmizlesene.now` | Beta | Arama ve kategoriler calisiyor, oynatici JS ile yukleniyor |
| JetFilmizle | `https://jetfilmizle.eu` | Beta | Adres degisti (.now -> .eu); secicileri eslesmiyor |
| DiziMag | `https://dizimag.best` | Bakimda | Adres degisti (.onl -> .best); site su an yanit vermiyor (522) |
| Diziwatch | `https://diziwatch.net` | Bakimda | Alan adi artik calismiyor |
| FilmMakinesi | `https://filmmakinesi.to` | Bakimda | Site otomatik istekleri engelliyor (403) |
| HDFilmCehennemi | `https://www.hdfilmcehennemi.nl` | Bakimda | Cloudflare dogrulamasi istiyor |

## Guncelleme

Bir sitenin adresi degistiginde:

1. `<Eklenti>/src/main/kotlin/.../<Eklenti>Provider.kt` icindeki `mainUrl` satirini yeni adresle degistir.
2. `<Eklenti>/build.gradle.kts` icindeki `version` numarasini bir artir.
3. `main` dalina push et; Actions yeni paketi otomatik yayinlar.

## Derleme Ayarlari

- Kotlin 2.4.21 (CloudStream kutuphanesi Kotlin 2.4 ile derleniyor)
- `setRepo("MALEMADRE", "cloudstream-extensions", "github")`
- jsoup icin `org.jspecify:jspecify` derleme bagimliligi
