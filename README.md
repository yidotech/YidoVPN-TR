# YidoVPN TR

**YidoTech** tarafından geliştirilen, **Shroudly** (`https://github.com/umutxyp/Shroudly`, MIT Lisansı) projesini temel alan ücretsiz, reklamsız, mor / neon yeşil / siyah / beyaz temalı Android VPN ve DNS gizlilik istemcisi.

## Önemli Şeffaflık Notu (Ne Çalışır, Ne Eklenmelidir?)

Bu proje **Python kullanılmadan**, tamamen Android Studio / Gradle ve Termux ile geliştirilebilir bir Kotlin + Jetpack Compose projesi olarak oluşturulmuştur.

1. **Çalışır olarak teslim edilen bileşenler:**
   - Android Studio / Gradle Kotlin DSL proje yapısı (`com.yidotech.yidovpntr`, `minSdk 24`, `compileSdk 35`, `targetSdk 35`).
   - Özgün **YidoVPN TR** logosu (`app/src/main/res/drawable/yidovpn_logo.jpg`).
   - **10 ücretsiz tema** (`YidoThemes.kt`) — kilitli veya ücretli tema yoktur.
   - **100 farklı seçilebilir uygulama simgesi** (`AppIconCatalog.kt` + 100 adaptive icon XML + 100 `activity-alias`).
   - **Tam Türkçe (varsayılan) ve Azərbaycanca çoklu dil desteği** (`values/strings.xml`, `values-tr/strings.xml`, `values-az/strings.xml`, sistem dili otomatik algılama ve uygulama içinden anlık değiştirme).
   - **Android `VpnService` servisi** (`YidoVpnService.kt`): `VpnService.prepare()`, TUN arayüzü kurulumu, özel DNS seçimi, kalıcı bildirim (`START` / `STOP` / `TOGGLE`), bağlantı süresi sayacı ve hata yönetimi.
   - **Alan adı ve reklam engelleme yöneticisi** (`DomainBlocklist.kt`): yerleşik örnek liste + kullanıcı özel engelleme listesi.
   - **Gerçek zamanlı bağlantı günlükleri** (`ConnectionLogger.kt`) — seviye filtreleme, kopyalama ve temizleme.
   - **Hakkında ekranı** ve MIT lisans koruması.

2. **Bu ortamda doğrulanamayan ve yerel ortamda entegre edilmesi gereken bileşenler:**
   - Üretim ortamında dış ağ erişimi olmadığından `https://github.com/umutxyp/Shroudly` deposu doğrudan klonlanamamış, Shroudly'nin yerel (native) `core/` DPI-bypass motoru ve `hev-socks5-tunnel` ikili dosyaları (`.so`) projeye dahil edilememiştir.
   - Bu nedenle `core/ShroudlyEngineBridge.kt` dosyası **temiz bir entegrasyon köprüsü (adapter)** olarak hazırlanmıştır. Yerel makinenizde Shroudly deposunu klonladıktan sonra ilgili `.so` kütüphanelerini `app/src/main/jniLibs/<abi>/` klasörüne koyup `ShroudlyEngineBridge.kt` içindeki `TODO(Shroudly-Native)` çağrılarını bağlamanız gerekir.
   - Bu ortamda Android SDK / Gradle / NDK bulunmadığından **APK derlemesi ve gerçek cihazda VPN tünel testi yapılmamıştır**.

## Gereksinimler

- Android Studio (Ladybug veya üstü önerilir) **veya** Termux (OpenJDK 17 + Android SDK + Gradle 8.7+)
- Android 7.0 (API 24) veya üstü cihaz

## Android Studio ile Derleme

1. `YidoVPN-TR.zip` arşivini açın.
2. Android Studio -> **Open** ile `YidoVPN-TR` klasörünü seçin.
3. Gradle Sync işleminin tamamlanmasını bekleyin (`gradle/wrapper/gradle-wrapper.properties` Gradle 8.9 kullanır; ilk açılışta Android Studio wrapper jar dosyasını otomatik oluşturabilir).
4. **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** ile debug APK üretin.

## Termux ile Derleme (Özet)

```bash
pkg install openjdk-17 gradle
cd YidoVPN-TR
gradle assembleDebug
```

*(Not: Termux'ta derleme için `ANDROID_HOME` ortam değişkeninin Android SDK konumunu göstermesi gerekir.)*

## Shroudly Yerel Motorunu (`core/`) Bağlama Adımları

1. Bilgisayarınızda `git clone https://github.com/umutxyp/Shroudly.git` çalıştırın.
2. Shroudly `android/` dizinindeki `minSdkVersion` değerini kontrol edip gerekirse `app/build.gradle.kts` içinde güncelleyin.
3. Shroudly'nin derlediği `hev-socks5-tunnel` ve `shroudly-core` `.so` dosyalarını `app/src/main/jniLibs/arm64-v8a/` ve `armeabi-v7a/` dizinlerine kopyalayın.
4. `app/src/main/java/com/yidotech/yidovpntr/core/ShroudlyEngineBridge.kt` içindeki `startEngine()` / `stopEngine()` metotlarını ilgili JNI/process çağrılarına bağlayın.

## Lisans ve Atıf

Bu proje MIT Lisansı ile dağıtılır. Temel alınan açık kaynak proje **Shroudly** (`Copyright (c) 2026 CODESHARE TECHNOLOGY LTD`, `https://github.com/umutxyp/Shroudly`) telif ve lisans bildirimleri `LICENSE` ve `THIRD_PARTY_NOTICES.md` dosyalarında korunmuştur.
