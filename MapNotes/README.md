# Map Notes

Bu uygulama, Google Maps üzerinde konum seçerek yerel notlar oluşturmayı ve cihazın mevcut konumunu haritada göstermeyi öğrenmek amacıyla hazırlanmıştır.

Kullanıcı haritaya uzun bastığında bir not ekleyebilir; başlık ve açıklama girdikten sonra not haritada bir işaretleyici olarak görünür. Notlar cihazda saklanır ve uygulama yeniden açıldığında haritaya tekrar eklenir.

## Ekran Görüntüleri

<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src="./screenshots/home.png" alt="Not işaretleyicilerinin gösterildiği harita ekranı" width="300" />
      <br />
      <strong>Harita</strong>
    </td>
    <td align="center" width="50%">
      <img src="./screenshots/popup.png" alt="Haritadaki konum için not düzenleme penceresi" width="300" />
      <br />
      <strong>Not Ekleme ve Düzenleme</strong>
    </td>
  </tr>
</table>

## Konum Servisleri

Cihaz konumunu kullanmak için uygulamanın konum özelliklerine erişim izni olmalı ve cihaz konum sağlayıcılarından konum bilgisi alabilmelidir. Konum izni verilmiş olsa bile uygulama konumu kendiliğinden elde etmez; Android konum API’si üzerinden bir istek oluşturur ve uygun konum sonucunu bekler.

Bu projede `LocationManager` kullanılır. Uygulama GPS sağlayıcısından konum güncellemeleri ister ve ilk konumu aldığında güncellemeleri durdurur. Harita, bu koordinata ortalanır. Harita üzerinde not oluşturmak için cihaz konumuna ihtiyaç yoktur; kullanıcı izin vermezse de haritaya uzun basarak not ekleyebilir.

## Konum İzinleri

Android’de konum izinleri kullanım amacına ve gereken doğruluk seviyesine göre ayrılır.

- **`ACCESS_COARSE_LOCATION`** yaklaşık konum erişimi sağlar.
- **`ACCESS_FINE_LOCATION`** daha hassas konuma erişim isteği sağlar.
- **`ACCESS_BACKGROUND_LOCATION`** uygulama arka plandayken konuma erişim için kullanılır. Arka plan konumu, ön plan konum izninin yerine geçmez; ayrıca istenmesi gerekir.
- **`ACCESS_MEDIA_LOCATION`** kullanıcının medya dosyalarındaki konum metaverisini okumaya yöneliktir. Haritada mevcut konumu göstermek için gerekli değildir.

Bu projede `ACCESS_COARSE_LOCATION` ve `ACCESS_FINE_LOCATION` manifestte tanımlanır ve çalışma sırasında kullanıcıdan istenir. Android 12 ve üzerindeki sürümlerde kullanıcı yaklaşık konum izni vermeyi seçebilir; uygulama bu seçimi dikkate almalıdır. Bu uygulama arka plan konum takibi yapmadığı için `ACCESS_BACKGROUND_LOCATION` istemez.

Konum izni yalnızca uygulamanın cihaz konumunu göstermesi için gereklidir. Harita notlarının başlığını, açıklamasını veya haritaya dokunulan koordinatları kaydetmek için bu izin gerekmez.

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

İzinler manifestte tanımlansa da kullanıcı onayı ayrıca alınmalıdır. Uygulama izin sonucunu kontrol eder; kullanıcı izin verirse konum güncellemesi başlatılır ve Google Haritalar üzerindeki mevcut konum katmanı etkinleştirilir.

## LocationManager ve Konum İsteği

`LocationManager`, Android’in konum sağlayıcılarından konum bilgisi almak için sunduğu platform API’sidir. İstek yapılırken bir sağlayıcı, güncelleme aralığı ve en küçük mesafe değişimi belirlenebilir.

### Provider

Provider, konumun hangi kaynaktan alınacağını belirtir. Android’de GPS ve ağ gibi sağlayıcılar bulunur. Bu projede `GPS_PROVIDER` kullanılır. GPS sinyalinin bulunmadığı veya sağlayıcının uygun konum veremediği durumlarda konum alınamayabilir; uygulama böyle bir durumu kullanıcı arayüzünde ele almalıdır.

Tek seferlik veya pil tasarrufu öncelikli güncel konum ihtiyaçlarında Google Play Services içindeki Fused Location Provider da değerlendirilebilir. Fused provider, mevcut konum kaynaklarını birleştirerek istek doğruluğu ve güç kullanımı için seçenekler sunar.

### `minTimeMs` ve `minDistanceM`

Projede konum isteği şu aralıklarla yapılır:

```kotlin
locationManager.requestLocationUpdates(
    LocationManager.GPS_PROVIDER,
    LOCATION_MIN_TIME_MS,
    LOCATION_MIN_DISTANCE_M,
    locationListener
)
```

- `minTimeMs`, konum güncellemeleri arasındaki istenen en kısa süreyi milisaniye cinsinden belirtir.
- `minDistanceM`, yeni güncelleme almak için istenen en küçük hareketi metre cinsinden belirtir.
- `LocationListener`, yeni konum geldiğinde uygulamaya haber verir.

Bu değerler kesin zaman garantisi değildir; sağlayıcı güncellemeleri daha seyrek iletebilir. Projede süre `1000 ms`, mesafe ise `0.1 m` olarak ayarlanmıştır. Bu küçük mesafe eşiği sık güncellemelere neden olabilir. Sürekli konum takibi yapan uygulamalarda gereğinden sık güncelleme pil tüketimini artırabileceğinden, aralıklar kullanım amacına göre seçilmelidir.

Uygulama ilk konumu aldıktan sonra `removeUpdates()` çağırarak dinleyiciyi kaldırır. Ayrıca Activity yok edilirken de konum güncellemeleri kapatılır. Böylece ek konum verisi gerekmeyen durumda güncelleme almaya devam edilmez.

## Google Maps SDK

Google Maps SDK for Android, uygulamaya etkileşimli Google Haritası eklemeyi sağlar. Bu projede harita `SupportMapFragment` ile gösterilir. Harita hazır olduğunda `OnMapReadyCallback` çalışır ve tıklama, uzun basma, işaretleyici ve kamera davranışları yapılandırılır.

Google Maps haritasının görüntülenebilmesi için Google Cloud projesinde Maps SDK for Android etkinleştirilmeli ve API anahtarı tanımlanmalıdır. Proje `MAPS_API_KEY` değerini `local.properties` dosyasından alacak şekilde yapılandırılmıştır. Gerçek bir anahtarı depoya eklemek yerine API anahtarını paket adı ve imza sertifikasıyla kısıtlamak gerekir.

## Haritada Not Oluşturma ve Görüntüleme

Haritaya uzun basıldığında basılan koordinatı içeren yeni bir `Place` nesnesi oluşturulur. Not formu bir `PopupWindow` içinde açılır; kullanıcı başlık ve açıklama girer. Başlık boş bırakılamaz. Kaydetme işlemi tamamlandığında popup kapanır ve seçilen koordinatta bir marker gösterilir.

Marker’a dokunulduğunda aynı popup mevcut not bilgileriyle açılır. Kullanıcı başlığı veya açıklamayı güncellediğinde marker başlığı da güncellenir.

Her not `Place` modeliyle temsil edilir:

```kotlin
data class Place(
    var title: String = "",
    var detail: String = "",
    val location: LatLng? = null
)
```

## Notların Yerel Olarak Saklanması

Notlar bir sunucuya gönderilmez; `SharedPreferences` içinde JSON biçiminde cihazda saklanır. Gson, `Place` listesini JSON metnine dönüştürür ve uygulama açıldığında tekrar Kotlin nesnelerine çevirir.

```kotlin
getSharedPreferences(packageName, MODE_PRIVATE)
    .edit {
        putString(KEY_PLACES, gson.toJson(places))
    }
```

Böylece notlar uygulama yeniden açıldığında yüklenip harita üzerinde tekrar marker olarak gösterilir. Bu örnek küçük ve basit bir yerel veri kümesi için uygundur; notların cihazlar arasında eşitlenmesi veya büyüyen verilerin sorgulanması gerekiyorsa veritabanı ya da sunucu tabanlı bir yapı düşünülmelidir.

## Kullanıcı Deneyimi Tercihleri

- **Haritaya uzun basarak not ekleme:** Kullanıcı, notun konumunu harita üzerinde doğrudan seçer.
- **Koordinatları gösterme:** Not formunda seçilen koordinatlar görüntülenir.
- **Aynı formu kullanma:** Yeni not ekleme ve mevcut notu düzenleme aynı popup üzerinden yapılır.
- **Başlık doğrulaması:** Başlık boş bırakılırsa kaydetme durdurulur ve ilgili alanda hata gösterilir.
- **İzin isteme amacı:** Konum izni yalnızca mevcut konumu gösterme özelliği için kullanılır; not ekleme izinden bağımsız çalışır.
- **Klavye ve sistem çubuklarına uyum:** Popup, klavye ve sistem çubuklarının kapattığı alanları dikkate alacak şekilde inset değerlerini uygular.
- **Tek seferlik konum odağı:** Uygulama ilk kullanılabilir konumu alınca haritayı bu konuma ortalar ve sürekli güncelleme isteğini kapatır.

## Uygulama Akışı

1. Uygulama Google Haritası ile açılır.
2. Daha önce kaydedilmiş notlar `SharedPreferences` içinden okunur ve marker’lar oluşturulur.
3. Konum izni yoksa kullanıcıdan yaklaşık veya hassas konum izni istenir.
4. İzin verilirse GPS konum isteği başlatılır; alınan ilk konum harita kamerasını ortalar.
5. Kullanıcı haritaya uzun basarak yeni not için koordinat seçer.
6. Başlık ve isteğe bağlı açıklama girerek notu kaydeder.
7. Not JSON biçiminde yerel olarak saklanır ve marker haritaya eklenir.
8. Kullanıcı marker’a dokunarak notu düzenleyebilir.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- Google Maps SDK for Android
- `LocationManager`
- `SharedPreferences`
- Gson
- View Binding
- AndroidX AppCompat
- Material Components

## Öğrenme Kazanımları

- Google Maps SDK ile Android uygulamasında harita gösterme.
- Google Maps API anahtarını projeye yapılandırma.
- Manifest ve çalışma zamanı konum izinlerini kullanma.
- Yaklaşık ve hassas konum izinleri arasındaki farkı anlama.
- `LocationManager`, provider, `LocationListener` ve konum güncelleme isteğini kullanma.
- Konum güncellemelerini artık gerekmediğinde durdurma.
- Harita uzun basma ve marker tıklama olaylarını yönetme.
- Harita üzerinde seçilen koordinata bağlı veri oluşturma.
- `SharedPreferences` ve Gson ile küçük bir veri kümesini yerel olarak saklama.

## Kaynaklar

- [Android: Konum izinleri](https://developer.android.com/develop/sensors-and-location/location/permissions)
- [Android: Çalışma zamanında konum izni isteme](https://developer.android.com/develop/sensors-and-location/location/permissions/runtime)
- [Android: Mevcut konumu alma ve Fused Location Provider](https://developer.android.com/develop/sensors-and-location/location/retrieve-current)
- [Google Maps SDK for Android: Kurulum ve API anahtarı](https://developers.google.com/maps/documentation/android-sdk/get-api-key)
- [Google Maps SDK for Android: Başlangıç](https://developers.google.com/maps/documentation/android-sdk/start)