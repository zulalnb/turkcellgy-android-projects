# Networking Basics

Bu uygulama, Android'de internet üzerinden web servisleriyle haberleşmeyi ve aynı istekleri iki farklı kütüphaneyle gerçekleştirmeyi gösterir. Örneklerde JSONPlaceholder servisine `GET`, `POST`, `PUT` ve `DELETE` istekleri gönderilir. Sonuçlar uygulama ekranında OkHttp ve Retrofit için ayrı ayrı görüntülenir.

## Ekran Görüntüsü

<table align="center">
  <tr>
    <td align="center" width="100%">
      <img src="./screenshots/home.png" alt="OkHttp ve Retrofit isteklerinin gösterildiği ana ekran" width="300" />
      <br />
      <strong>Ana Ekran</strong>
    </td>
  </tr>
</table>

## İnternet Tabanlı İşlemler

Günümüz uygulamalarının çoğu, içeriğini sunmak veya kullanıcı işlemlerini gerçekleştirmek için internet bağlantısından yararlanır. Uygulama içeriğinin web servisinden alınması yaygın kullanım alanlarından biridir. Reklam, tanıtım ve bilgilendirme gibi amaçlarla da internet tabanlı servislerden yararlanılabilir.

Kullanıcı bilgileri veya kişisel veriler internet üzerinden işlenirken gizlilik ve veri koruma kurallarına uyulmalıdır. Bu projede kullanıcı verisi toplanmaz; odak noktası, uygulamanın bir web servisine nasıl bağlandığını ve gelen yanıtı nasıl işlediğini göstermektir.

## Gereksinimler

### İnternet İzni

Bir Android uygulamasının ağ soketlerini kullanabilmesi için manifest dosyasında `INTERNET` izni tanımlanır. Bu, çalışma zamanında kullanıcıdan istenmeyen normal bir izindir.

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Bu projede izin `AndroidManifest.xml` dosyasında tanımlıdır.

### Ağ Durumunu Kontrol Etme

Uygulama, cihazın ağ bağlantısı durumunu okuyacaksa uygun ağ durumu API'lerini ve `ACCESS_NETWORK_STATE` iznini kullanabilir. `INTERNET` izninden farklı olarak bu izin, ağ bağlantısı bilgilerine erişmek içindir; her ağ isteği için zorunlu değildir. Her iki izin de normal izin olduğundan çalışma zamanında ayrı bir izin diyaloğu gösterilmez.

Ağ bağlantısının görünür olması, servise erişimin kesin olarak mümkün olduğu anlamına gelmez. Ağ kesintisi, DNS hatası veya sunucu yanıt vermemesi gibi durumlar istek sırasında oluşabilir. Bu nedenle bağlantı durumunu kontrol etmenin yanında istek hatalarını da ele almak gerekir.

Bu projede bağlantı durumu önceden kontrol edilmez; olası ağ hataları istek sırasında yakalanarak sonuç modeline dönüştürülür.

### HTTPS ve HTTP Bağlantıları

HTTPS, istemci ile sunucu arasındaki iletişimi TLS ile şifreler. Mümkün olduğunda servis adreslerinde HTTPS kullanılmalıdır.

Şifrelenmemiş HTTP trafiği, Android 9 (API 28) ve üzerini hedefleyen uygulamalarda varsayılan olarak engellenir. HTTP bağlantısı zorunluysa izin, mümkün olduğunca yalnızca gerekli alan adı için Network Security Configuration ile tanımlanmalıdır. Tüm alan adları için cleartext trafiği açan geniş bir ayar güvenlik riskini artırır.

Bu uygulama `https://jsonplaceholder.typicode.com/` adresine bağlandığı için HTTP trafiğini açan bir ayara ihtiyaç duymaz.

## Web Servisleri

Web servisi, istemcilerden gelen HTTP isteklerini işleyen ve yanıt döndüren bir sistemdir. İstek; URL, HTTP metodu, başlıklar ve gerekirse bir gövde içerebilir. Sunucu yanıtı ise HTTP durum kodu ve isteğe bağlı bir yanıt gövdesinden oluşur.

Uygulama tarafında web servisinin sunucu kodunu yazmak bu projenin kapsamı dışındadır. Buradaki amaç, mevcut servise Android'den istek göndermek ve yanıtı uygulama içinde kullanmaktır.

### XML ve JSON

Web servisleri veriyi XML veya JSON gibi farklı biçimlerde döndürebilir. REST, bir mimari yaklaşımdır; JSON ise veri biçimidir. Bu nedenle REST servisi her zaman JSON döndürür demek doğru değildir; yanıt biçimi servisin tasarımına bağlıdır.

JSON, API'lerde yaygın olarak kullanılır ve nesne ile listeleri metin biçiminde temsil eder. XML de bazı servislerde kullanılır. Veri boyutunu XML ve JSON için sabit bir oranla karşılaştırmak doğru değildir; sonuç, verinin yapısına ve kullanılan alan adlarına bağlıdır. Bu projedeki JSON yanıtları Gson ile Kotlin veri sınıflarına dönüştürülür.

## Web Servis İşlemleri

Bir ağ isteğini elle oluşturmak mümkündür. İstekleri standart biçimde tanımlamayı ve yanıtları işlemeyi kolaylaştıran Retrofit ve OkHttp gibi kütüphaneler de kullanılabilir.

Temel süreç şu adımlardan oluşur:

1. **İstek oluşturma:** Servis adresi, HTTP metodu ve gerekiyorsa başlıklar ile istek gövdesi hazırlanır.
2. **İsteği gönderme:** Ağ işlemi ana kullanıcı arayüzü iş parçacığını engellemeyecek şekilde yürütülür.
3. **Yanıtı değerlendirme:** Önce HTTP yanıtının başarılı olup olmadığı kontrol edilir. Başarısız yanıtın gövdesi, beklenen başarılı yanıt yapısında olmayabilir.
4. **Veriyi dönüştürme:** Başarılı yanıtın gövdesi uygulamada kullanılacak modele dönüştürülür. Bu işlem Gson gibi bir dönüştürücüyle veya elle yapılabilir.
5. **Sonucu gösterme:** Başarı, yükleniyor veya hata durumu kullanıcıya uygun şekilde yansıtılır.

## OkHttp

[OkHttp](https://square.github.io/okhttp/), HTTP isteklerini doğrudan oluşturup gönderen bir istemci kütüphanesidir. İstek URL'si, metodu ve gövdesi kod içinde açıkça tanımlanır; yanıt kodu ve gövdesi de uygulama tarafından işlenir.

Bu projedeki `WebService` sınıfı, OkHttp ile `GET`, `POST`, `PUT` ve `DELETE` isteklerini oluşturur. Ağ çağrısı `Dispatchers.IO` üzerinde çalıştırılır. Yanıt gövdesi `use` bloğunda okunarak kaynakların kapatılması sağlanır.

```kotlin
val request = Request.Builder()
    .url(ServiceConstants.OBJECT_FULL_URL)
    .get()
    .build()

client.newCall(request).execute().use { response ->
    val body = response.body.string()

    if (response.isSuccessful) {
        // Başarılı yanıtı işle
    } else {
        // Hata yanıtını işle
    }
}
```

OkHttp, HTTP iletişiminin ayrıntıları üzerinde doğrudan kontrol sağlar. Buna karşılık istekleri oluşturma, yanıt gövdesini dönüştürme ve hata durumlarını ele alma kodlarının daha fazlasını uygulamanın yazması gerekir.

## Retrofit

[Retrofit](https://square.github.io/retrofit/), HTTP API uç noktalarını Kotlin veya Java arayüzlerinde tanımlamayı sağlayan bir kütüphanedir. HTTP metodu ve servis yolu anotasyonlarla belirtilir. Retrofit ağ iletişimi için OkHttp kullanabilir; bu projede de bir `OkHttpClient` Retrofit'e verilir. JSON yanıtlarını `Post` modeline çevirmek için Gson converter kullanılır.

Servis tanımından örnekler:

```kotlin
@GET(ServiceConstants.OBJECT_URL)
suspend fun getObject(): Response<Post>

@POST(ServiceConstants.ARRAY_URL)
suspend fun createPost(@Body post: Post): Response<Post>
```

- `@GET`, `@POST`, `@PUT` ve `@DELETE` kullanılacak HTTP metodunu belirtir.
- `@Body`, gönderilecek nesneyi istek gövdesine ekler.
- `suspend`, servisin Kotlin Coroutines ile çağrılmasını sağlar.
- `Response<T>`, HTTP durum koduna ve yanıt gövdesine erişim sunar.

Retrofit, servis uç noktalarını tanımlamayı ve yanıtları modellere dönüştürmeyi kolaylaştırır. OkHttp ise isteklerin gönderildiği HTTP istemci katmanını sağlar.

## Projede OkHttp ve Retrofit Kullanımı

Uygulamadaki butonlar, aynı servis işlemlerini iki farklı yolla çalıştırır:

| İşlem | HTTP Metodu | Açıklama |
| --- | --- | --- |
| Nesne alma | `GET` | `posts/1` uç noktasından bir `Post` alır. |
| Liste alma | `GET` | `posts` uç noktasından `Post` listesi alır. |
| Nesne oluşturma | `POST` | Örnek `Post` verisini istek gövdesinde gönderir. |
| Nesneyi güncelleme | `PUT` | `posts/1` uç noktasına güncelleme verisi gönderir. |
| Nesneyi silme | `DELETE` | `posts/1` uç noktasına silme isteği gönderir. |

OkHttp çağrıları `WebService` içinde, Retrofit uç noktaları ise `IWebService` arayüzünde tanımlanır. Her iki yaklaşımın sonuçları `NetworkResult` modeliyle başarı veya hata olarak ortak biçimde ele alınır.

Retrofit çağrılarında `safeApiCall()` HTTP yanıt kodunu ve gövdesini kontrol eder. OkHttp çağrılarında da `response.isSuccessful` kontrolü yapılır. Ağ istisnaları kullanıcı arayüzünde gösterilebilecek hata mesajlarına dönüştürülür.

İstekler `lifecycleScope` içinde çalıştırılır. Yeni bir istek başladığında önceki tamamlanmamış istek iptal edilir; Activity'nin yaşam döngüsü sona erdiğinde ilişkili coroutine de iptal edilir. Büyük JSON yanıtlarını ekranda biçimlendirirken kullanıcı arayüzünü bloklamamak için işlem `Dispatchers.Default` üzerinde yapılır.

## Uygulama Akışı

1. Kullanıcı OkHttp veya Retrofit bölümündeki bir istek butonuna dokunur.
2. Uygulama ilgili HTTP isteğini oluşturup Coroutine üzerinden başlatır.
3. İstek ağ iş parçacığında çalışırken yükleme durumu ekranda gösterilir.
4. Yanıtın HTTP başarı durumu ve durum kodu kontrol edilir.
5. Başarılı JSON yanıtı Gson ile `Post` nesnesine veya `Post` listesine dönüştürülür.
6. Sonuç ya da hata mesajı ekranda gösterilir ve Logcat'e yazdırılır.

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- OkHttp
- Retrofit
- Gson
- Kotlin Coroutines
- AndroidX Lifecycle
- View Binding
- ConstraintLayout

## Öğrenme Kazanımları

- Android uygulamasından HTTP isteği gönderme.
- GET, POST, PUT ve DELETE metotlarını tanıma.
- OkHttp ile istek ve yanıtları doğrudan yönetme.
- Retrofit arayüzü ve anotasyonlarıyla servis tanımlama.
- JSON yanıtlarını Gson ile Kotlin modellerine dönüştürme.
- HTTP başarı ve hata yanıtlarını ele alma.
- Ağ çağrılarını Coroutine ile ana iş parçacığının dışında yürütme.
- Activity yaşam döngüsüyle ilişkili ağ isteklerini iptal etme.

## Kaynaklar

- [Android: İnternete bağlanma](https://developer.android.com/develop/connectivity/network-ops/connecting)
- [Android: Ağ durumunu okuma](https://developer.android.com/develop/connectivity/network-ops/reading-network-state)
- [Android: Network Security Configuration](https://developer.android.com/privacy-and-security/security-config)
- [OkHttp](https://square.github.io/okhttp/)
- [Retrofit](https://square.github.io/retrofit/)
- [Gson](https://github.com/google/gson)
- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)