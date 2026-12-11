# Turkcell Geleceği Yazanlar — Kotlin ile Android Programlama

Bu repository, **Turkcell Geleceği Yazanlar Kotlin ile Android Programlama** eğitimleri kapsamında geliştirilen örnek Android uygulamalarını içerir.

Her uygulama, eğitimlerde ele alınan konuları pratik olarak uygulamak amacıyla oluşturulmuş bağımsız bir Android Studio projesidir. Projeler, eğitim seviyelerine ve ilgili ders konularına göre organize edilmiştir.

## Eğitim Kaynağı

[Kotlin ile Android Programlama – Turkcell Geleceği Yazanlar](https://gelecegiyazanlar.turkcell.com.tr/egitimler/kotlin-ile-android-programlama)

## Teorik Dokümantasyon

Uygulama projelerinin yanı sıra Android platformunun çalışma yapısını ve uygulama geliştirme kavramlarını açıklayan teorik dokümanlar da bulunmaktadır.

| Dokümantasyon                                                                                        | Açıklama                                                                                |
| ---------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------- |
| [Android Mimarisi](.documents/android-architecture.md)                                               | Android platformunun katmanlı mimarisi, Linux Kernel, HAL, ART ve Application Framework |
| [Android Context ve Uygulama Yaşam Döngüsü](.documents/android-context-and-application-lifecycle.md) | Context, Application, Activity ve Service kavramları                                    |
| [Activity Yapısı ve Yaşam Döngüsü](.documents/activity-lifeycycle.md)                                | Activity lifecycle metotları ve yaşam döngüsü yönetimi                                  |
| [Fragments](.documents/fragments.md)                                                                 | Fragment kullanımı, çoklu Fragment yerleşimleri ve Fragment yaşam döngüsü               |
| [RecyclerView](.documents/recyclerview.md)                                                           | RecyclerView, Adapter, ViewHolder ve LayoutManager yapısı                               |
| [Android Studio](.documents/android-studio.md) | Android Studio araçları, kod düzenleme, derleme, çalıştırma ve hata ayıklama |

## Eğitimler

| Eğitim                                              | Açıklama                                                                    |
| --------------------------------------------------- | --------------------------------------------------------------------------- |
| [Android Programlama 101](#android-programlama-101) | Giriş, tasarım işlemleri, standart yapılar ve kullanımları                  |
| [Android Programlama 201](#android-programlama-201) | Listeleme yapıları ve listeleme yapıları üzerinde detaylı işlemler         |
| [Android Programlama 301](#android-programlama-301) | Depolama, internet tabanlı işlemler, konum işlemleri ve arka plan işlemleri |

## Android Programlama 101

101 eğitimi kapsamında geliştirilen uygulamalar ve ilgili ders konuları aşağıda listelenmiştir.


<table>
  <thead>
    <tr>
      <th>App</th>
      <th>Konu</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td colspan="2"><strong>Arayüz Tasarımı</strong></td>
    </tr>
    <tr>
      <td><a href="LoginUI/">Login UI</a></td>
      <td>Constraint Lab - 1</td>
    </tr>
    <tr>
      <td><a href="CalculatorUI/">Calculator UI</a></td>
      <td>Constraint Lab - 2</td>
    </tr>
    <tr>
      <td><a href="InfoScreenUI/">Info Screen UI</a></td>
      <td>Custom UI Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Arayüz Kaynakları</strong></td>
    </tr>
    <tr>
      <td><a href="LocalizationBasics/">Localization Basics</a></td>
      <td>Çoklu Dil Desteği</td>
    </tr>
    <tr>
      <td><a href="LoginDrawable/">Login Drawable</a></td>
      <td>Drawable Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Uygulama Çalışma Yapısı</strong></td>
    </tr>
    <tr>
      <td><a href="ActivityLifecycle/">Activity Lifecycle</a></td>
      <td>Debugging</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Kullanıcı Etkileşimleri</strong></td>
    </tr>
    <tr>
      <td><a href="UserInteractionsBasics/">User Interactions Basics</a></td>
      <td>Android Kullanıcı Etkileşimleri Giriş</td>
    </tr>
    <tr>
      <td><a href="ToastnSnackbar/">Toast n Snackbar</a></td>
      <td>Toast Snackbar</td>
    </tr>
    <tr>
      <td><a href="EventHandling/">Event Handling</a></td>
      <td>Olay Yönetimi<br>Toggle - Button - Switch<br>Checkbox - Radio Button<br>ImageView - WebView</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Form ve Kaydırma</strong></td>
    </tr>
    <tr>
      <td><a href="SignUpFormUI/">Sign Up Form UI</a></td>
      <td>ScrollView Lab</td>
    </tr>
    <tr>
      <td><a href="ProductFormUI/">Product Form UI</a></td>
      <td>Nested ScrollView Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Dialog ve Uyarılar</strong></td>
    </tr>
    <tr>
      <td><a href="BackPressAlert/">Back Press Alert</a></td>
      <td>Alert Dialog Lab</td>
    </tr>
    <tr>
      <td><a href="CustomPopupBasics/">Custom Popup Basics</a></td>
      <td>Custom Popup Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Çok Ekranlı Uygulamalar</strong></td>
    </tr>
    <tr>
      <td><a href="MultiScreenBasics/">Multi Screen Basics</a></td>
      <td>Çok Ekran ile Çalışmak<br>Intent Kavramı ve Çalışma Yapısı<br>Ekranlar Arası Veri Taşımak<br>Geri Yönlü Veri Taşımak</td>
    </tr>
    <tr>
      <td><a href="FragmentFloatingView/">Fragment Floating View</a></td>
      <td>Fragment Lab</td>
    </tr>
    <tr>
      <td><a href="TabNavigation/">Tab Navigation</a></td>
      <td>Custom Tab ViewPager Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Zamanlama ve Asenkron İşlemler</strong></td>
    </tr>
    <tr>
      <td><a href="HandlerBasics/">Handler Basics</a></td>
      <td>Handler</td>
    </tr>
    <tr>
      <td><a href="SplashBasics/">Splash Basics</a></td>
      <td>Splash</td>
    </tr>
    <tr>
      <td><a href="AsyncTaskBasics/">Async Task Basics</a></td>
      <td>Async Task</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Platform Özellikleri</strong></td>
    </tr>
    <tr>
      <td><a href="CameraAndGallery/">Camera And Gallery</a></td>
      <td>Kamera ve Galeri Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Material Design</strong></td>
    </tr>
    <tr>
      <td><a href="MaterialDesignBasics/">Material Design Basics</a></td>
      <td>Floating Action Button<br>Text Input Layout - Floating Label<br>Toolbar<br>CardView<br>Bottom Navigation View - 1</td>
    </tr>
  </tbody>
</table>

### Ele Alınan Konular

- Android Studio ve Android uygulama yapısına giriş
- XML Layout ve ConstraintLayout ile arayüz tasarımı
- Drawable kaynakları ve özel UI bileşenleri
- Çoklu dil desteği ve kaynak yönetimi
- Activity yapısı, Context ve Activity yaşam döngüsü
- Debugging ve breakpoint kullanımı
- Kullanıcı etkileşimleri ve event handling
- Toast, Snackbar ve Alert Dialog
- ToggleButton, Switch, CheckBox ve RadioButton
- ScrollView ve NestedScrollView
- Intent ile Activity'ler arası geçiş ve veri aktarımı
- Fragment, TabLayout, ViewPager ve Bottom Navigation
- Handler, Splash Screen ve asenkron işlemlere giriş
- Kamera ve galeri kullanımı
- Material Design bileşenleri

## Android Programlama 201

201 eğitimi kapsamında geliştirilen uygulamalar ve ilgili ders konuları aşağıda listelenmiştir.

<table>
  <thead>
    <tr>
      <th>App</th>
      <th>Konu</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><a href="SpinnerBasics/">Spinner Basics</a></td>
      <td>Spinner, Adapter</td>
    </tr>
    <tr>
      <td><a href="ListViewBasics/">ListView Basics</a></td>
      <td>ListView</td>
    </tr>
    <tr>
      <td><a href="CountryListView/">Country ListView</a></td>
      <td>Custom Adapter Lab</td>
    </tr>
    <tr>
      <td><a href="CountryRecyclerView/">Country RecyclerView</a></td>
      <td>RecyclerView Lab<br>Sayfalama Lab<br>Filtreleme Lab</td>
    </tr>
  </tbody>
</table>

### Ele Alınan Konular

- Spinner ve Adapter kullanımı
- ListView ile listeleme
- Custom Adapter geliştirme
- RecyclerView ve ViewHolder yapısı
- Liste verilerinin sayfalanması
- Liste verilerinin filtrelenmesi


**Genel konular:** Listeleme yapıları ve listeleme yapıları üzerinde detaylı işlemler.

## Android Programlama 301

301 eğitimi kapsamında geliştirilen uygulamalar ve ilgili ders konuları aşağıda listelenmiştir.

<table>
  <thead>
    <tr>
      <th>App</th>
      <th>Konu</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td colspan="2"><strong>Depolama İşlemleri</strong></td>
    </tr>
    <tr>
      <td><a href="ThemePreference/">Theme Preference</a></td>
      <td>Shared Preferences Lab</td>
    </tr>
    <tr>
      <td><a href="TodoListDatabase/">Todo List Database</a></td>
      <td>Yerel Veritabanı CRUD</td>
    </tr>
    <tr>
      <td><a href="ContactManager/">Contact Manager</a></td>
      <td>Yerel Veritabanı Lab<br>Hazır Veritabanı Kullanımı</td>
    </tr>
    <tr>
      <td><a href="FileManagerBasics/">File Manager Basics</a></td>
      <td>Dosya İşlemleri</td>
    </tr>
    <tr>
      <td colspan="2"><strong>Çalışma Alanı</strong></td>
    </tr>
    <tr>
      <td><a href="PersonJson/">Person Json</a></td>
      <td>Gradle Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>İnternet Tabanlı İşlemler</strong></td>
    </tr>
    <tr>
      <td><a href="NetworkingBasics/">Networking Basics</a></td>
      <td>OkHttp Lab<br>Retrofit Lab</td>
    </tr>
    <tr>
      <td><a href="ServiceHub/">Service Hub</a></td>
      <td>Firebase Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>İleri Lokasyon İşlemleri</strong></td>
    </tr>
    <tr>
      <td><a href="MapNotes/">Map Notes</a></td>
      <td>Konum Lab</td>
    </tr>
    <tr>
      <td colspan="2"><strong>İleri Android</strong></td>
    </tr>
    <tr>
      <td><a href="ServiceBasics/">Service Basics</a></td>
      <td>Service Kullanımı</td>
    </tr>
    <tr>
      <td><a href="BroadcastBasics/">Broadcast Basics</a></td>
      <td>Broadcast Receiver<br>Broadcast Yayınlama</td>
    </tr>
    <tr>
      <td><a href="NotificationBasics/">Notification Basics</a></td>
      <td>Bildirim Oluşturma<br>Push Notification</td>
    </tr>
    <tr>
      <td><a href="AlarmBasics/">Alarm Basics</a></td>
      <td>Alarm Manager Lab</td>
    </tr>
  </tbody>
</table>

### Ele Alınan Konular

- Shared Preferences ile basit kullanıcı tercihlerini saklama
- Yerel veritabanında kayıt oluşturma, okuma, güncelleme ve silme (CRUD)
- Dosya oluşturma, dosyaya yazma ve dosyadan okuma
- Gradle yapılandırması ve bağımlılık yönetimi
- OkHttp ve Retrofit ile ağ istekleri yapma
- Firebase servisleriyle uygulama geliştirme
- Android’de harita ve konum özelliklerini kullanma
- Service ile arka plan işlemlerini yürütme
- Broadcast Receiver ile sistem ve uygulama yayınlarını dinleme
- Broadcast yayınlama
- Yerel bildirim oluşturma ve push notification kavramları
- AlarmManager ile zamana bağlı alarm planlama ve iptal etme
- RTC ve geçen zaman temelli alarm türlerini, wakeup davranışlarıyla birlikte kullanma
- PendingIntent ve BroadcastReceiver ile alarm tetiklenmesini karşılama
- Alarm durumunu Shared Preferences ile saklama
- Kesin ve kesin olmayan alarmların farklarını ve güncel Android kısıtlamalarını anlama

**Genel konular:** Veri saklama, dosya işlemleri, Gradle, ağ iletişimi, Firebase, konum servisleri ve Android’in arka plan bileşenleri.

## Projeleri Açma

Her uygulama kendi klasöründe bağımsız bir Android Studio/Gradle projesi olarak bulunur.

Bir uygulamayı incelemek veya çalıştırmak için ilgili klasördeki Gradle projesi Android Studio üzerinden açılabilir. Uygulamalara ait açıklamalar ve ekran görüntüleri kendi README dosyalarında yer alır.
