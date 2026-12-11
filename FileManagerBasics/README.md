# File Manager Basics

Bu proje, Android uygulamalarında dosyaya metin yazma ve dosyadan metin okuma işlemlerini gösterir. Kullanıcı **Yaz** düğmesine dokunarak örnek metni uygulamaya ait bir dosyaya kaydeder; **Oku** düğmesiyle dosya içeriğini ekranda görüntüler.

## Ekran Görüntüsü

<table align="center">
  <tr>
    <td align="center" width="100%">
      <img src="./screenshots/home.png" alt="File Manager Basics ana ekranı" width="300" />
      <br />
      <strong>Dosyaya yazma ve dosyadan okuma</strong>
    </td>
  </tr>
</table>

## Dosya İşlemleri

Dosyalar uygulama verilerini saklamak, daha sonra okumak veya başka işlemlerde kullanmak için tercih edilebilir. Android’de dosyanın nereye kaydedileceği, dosyanın kim tarafından kullanılacağına ve uygulama kaldırıldığında saklanmasının gerekip gerekmediğine göre belirlenir.

Bu uygulama, dosyayı `getExternalFilesDir(null)` ile alınan **uygulamaya özel harici depolama** alanında oluşturur. Bu alan uygulamaya ait dosyalar içindir; Android 4.4 ve üzeri sürümlerde bu dizine erişmek için depolama izni gerekmez. Uygulama kaldırıldığında burada tutulan dosyalar da silinir. [Uygulamaya özel dosyalar](https://developer.android.com/training/data-storage/app-specific)

## Uygulamadaki Akış

1. **Yaz** düğmesine dokunulduğunda uygulamaya özel depolama alanında `files` adlı bir klasör oluşturulur.
2. Bu klasörün içine `sample.txt` dosyası açılır.
3. `"Dosya içeriği değeri"` metni dosyaya yazılır. Dosya daha önce varsa `FileOutputStream` içeriği yeniden yazar.
4. **Oku** düğmesine dokunulduğunda `sample.txt` okunur.
5. Okunan metin ekrandaki **Dosya İçeriği** alanında gösterilir.

Dosya yolu, `getExternalFilesDir(null)` ile elde edilen uygulamaya özel dizinin altındaki `files/sample.txt` konumudur. Bu dosyanın uygulama dışındaki kullanıcı dosyalarıyla karıştırılmaması gerekir.

## Kullanılan Dosya İşlemleri

### Klasör oluşturma

`File` sınıfı dosya ve dizin yollarını temsil eder. `mkdirs()` metodu, belirtilen dizin henüz yoksa oluşturur.

```kotlin
val directory = File(getExternalFilesDir(null), "files")
directory.mkdirs()
```

### Dosyaya yazma

`FileOutputStream`, dosyaya bayt verisi yazmak için kullanılır. Örnekte metin `encodeToByteArray()` ile baytlara dönüştürülür. `use` bloğu, işlem tamamlandığında akışın kapatılmasını sağlar.

```kotlin
val textFile = File(directory, "sample.txt")
val content = "Dosya içeriği değeri"

FileOutputStream(textFile).use { output ->
    output.write(content.encodeToByteArray())
}
```

Bu kullanım dosya mevcutsa içeriğini baştan yazar. Var olan içeriğin sonuna ekleme yapmak için `appendText()` gibi ekleme davranışı sağlayan bir yöntem kullanılabilir.

### Dosyadan okuma

`FileInputStream`, dosyayı okumak için açar. Akış `bufferedReader()` ile metin olarak okunur; `readText()` dosyanın tüm içeriğini döndürür.

```kotlin
val content = FileInputStream(textFile).bufferedReader().use {
    it.readText()
}
```

## Depolama Alanı Seçimi

Android’de dosyanın kullanım amacına göre uygun depolama alanını seçmek gerekir:

- **Uygulamaya özel alanlar (app-specific storage):** Uygulamanın kendi verileri için uygundur. Bu projedeki örnek bu alanı kullanır. Uygulama kaldırıldığında dosyalar silinir.
- **Paylaşılan depolama (shared storage):** Kullanıcının uygulamalar arasında erişmek isteyeceği fotoğraf, video veya belgeler gibi dosyalar için değerlendirilir.
- **Storage Access Framework (SAF):** Kullanıcının sistem dosya seçicisinden bir dosya veya konum seçmesi gereken durumlarda kullanılır. Kullanıcı dosyayı seçtiği için uygulamaya genel depolama erişimi vermek gerekmez. [Paylaşılan dosyalara erişim ve Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files)

## Önemli Noktalar

- Dosyayı okumadan önce yazma işleminin tamamlanmış olması gerekir. Uygulamayı ilk kez açtıktan sonra önce **Yaz**, ardından **Oku** düğmesine basın.
- Gerçek uygulamalarda dosya okuma ve yazma hataları ele alınmalıdır. Dosya bulunamadığında, depolama alanı kullanılamadığında veya işlem başarısız olduğunda uygun hata durumu kullanıcıya gösterilmelidir.
- Dosya işlemleri bu örnekte basit bir eğitim akışı olarak doğrudan düğme olaylarından başlatılır. Büyük dosyalar veya uzun süren işlemler ana iş parçacığında yapılmamalıdır; arayüzün yanıt verebilir kalması için arka plan iş parçacığı ya da Kotlin coroutine’leri kullanılmalıdır.
- Kullanıcının seçtiği veya uygulamalar arasında paylaşılması gereken dosyalar için uygulamaya özel dizin yerine uygun paylaşılan depolama API’leri tercih edilmelidir.

## Proje Yapısı

| Dosya | Açıklama |
| --- | --- |
| `MainActivity.kt` | Yaz ve Oku düğmelerinin davranışını, dosyaya yazma ve dosyadan okuma işlemlerini yönetir. |
| `activity_main.xml` | Başlık, açıklama, işlem düğmeleri ve okunan içeriğin gösterildiği arayüzü tanımlar. |
| `AndroidManifest.xml` | Uygulama etkinliğini tanımlar. Proje, uygulamaya özel dizin kullandığı için genel depolama izni istemez. |

## Kullanılan Teknolojiler

- Kotlin
- Android SDK
- `java.io.File`
- `FileOutputStream`
- `FileInputStream`
- Android uygulamasına özel dosya depolama alanı

## Öğrenilen Konular

- Android’de uygulamaya özel dosya dizinini kullanma
- `File` ile dosya ve klasör yolu oluşturma
- `mkdirs()` ile klasör oluşturma
- `FileOutputStream` ile dosyaya yazma
- `FileInputStream` ve `BufferedReader` ile dosya okuma
- `use` ile kaynakları güvenli biçimde kapatma
- Uygulamaya özel depolama ile paylaşılan depolama arasındaki fark

## Kaynaklar

- [Android: Uygulamaya özel dosyalara erişim](https://developer.android.com/training/data-storage/app-specific)
- [Android: Depolama alanına genel bakış](https://developer.android.com/training/data-storage)
- [Android: Paylaşılan dosyalara erişim ve Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files)