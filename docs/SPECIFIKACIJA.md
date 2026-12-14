# FreeParkiranje: funkcionalna specifikacija

| Podatek             | Vrednost                                                     |
| ------------------- | ------------------------------------------------------------ |
| Člani               | ‹Dopolnite z imeni članov›                                   |
| Repozitorij         | https://github.com/jeraj636/FreeParkitanje-JakobIza          |
| Platforma in orodja | Android, Kotlin, Jetpack Compose; zaledni API v PHP; MariaDB |
| Različica dokumenta | 0.2                                                          |
| Datum               | 14. 12. 2026                                                 |

## 1. Uvod

### 1.1 Namen

Aplikacija uporabnikom omogoča pregled parkirnih mest, preverjanje njihove razpoložljivosti in rezervacijo za izbrani časovni interval.

### 1.2 Uporabniki

| Vloga                     | Opis                                                                                                                                   |
| ------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| Osnovni uporabnik         | Oseba, ki želi najti/rezervirati parkirno mesto pri fakulteti                                                                          |
| VIP uporabnik             | Uporabnik z vlogo VIP, ki mu zaledni sistem dodeli dodatne pravice. Nadgradnja v tej različici nima integriranega plačilnega postopka. |
| Administrator             | Oseba, ki želi nadzorovati in upravljati vse rezervacije                                                                               |

### 1.3 Obseg

**Aplikacija omogoča:**

- Prijavo uporabnika
- Iskanje prostega parkirnega mesta v določenem časovnem intervalu
- Rezervacijo parkirnega mesta v določenem časovnem obdobju
- Dodajanje in odstranjevanje avtov
- Preklic prihodnjih rezervacij
- Nadzor vseh rezervacij (admin)
- Zahteva za nadgradnjo uporabniškega statusa v VIP (brez obdelave plačila)
  **Izven obsega** (v tej različici aplikacija tega ne dela):
- iOS
- Preverjanje pristnosti lastnika avta
- Preverjanje obstoja registrske tablice
- Odvzem pravic uporabnikom

### 1.4 Slovar pojmov

| Pojem       | Pomen v tej aplikaciji                                                              |
| ----------- | ----------------------------------------------------------------------------------- |
| Rezervacija | Zapis v podatkovni bazi o zasedenosti parkirnega mesta za določeno časovno obdobje  |
| VIP         | Uporabnik, ki ima več pravic, saj za storitev plačuje                               |

---

## 2. Funkcionalne zahteve

**Prioritete (MoSCoW):** **Must**: brez tega aplikacija nima smisla, mora delovati na zagovoru. **Should**: pomembno, naredite, če je le mogoče. **Could**: dobrodošlo, če ostane čas. **Won't**: zavestno izpuščeno.

### US-01: Samodejna prijava s shranjenim žetonom

**Prioriteta:** Must

Kot prijavljen uporabnik želim, da aplikacija ob zagonu samodejno preveri moj shranjen žeton in me odpre neposredno na zaslonu parkirišča, da se mi ni treba vsakič znova prijavljati.

- **Scenarij 1 (Uspešen): Veljaven shranjen žeton**
    - **Given** aplikacija se zažene (`MainActivity`) in v napravi je shranjen veljaven žeton (`prijavaToken` vrne uspešen odgovor).
    - **When** aplikacija v ozadju izvede preverjanje žetona.
    - **Then** uporabnik je označen kot prijavljen in aplikacija odpre zaslon parkirišča (`ParkirisceZaslon`).
- **Scenarij 2 (Robni / napačen): Neveljaven žeton, napaka pri prijavi ali manjkajoč žeton**
    - **Given** aplikacija se zažene in shranjeni žeton je potekel, neveljaven, manjka ali pride do napake pri prijavi (`NapakaPriPrijavi`) oziroma ni omrežne povezave.
    - **When** aplikacija v ozadju izvede preverjanje žetona.
    - **Then** aplikacija uporabnika preusmeri na zaslon za prijavo (`PrijavaZaslon`), kjer se lahko prijavi z vnosom podatkov.

---

### US-02: Prijava uporabnika z uporabniškimi podatki

**Prioriteta:** Must

Kot uporabnik brez veljavne seje se želim prijaviti v aplikacijo s svojimi podatki, da dostopam do parkirišč, svojih vozil in rezervacij.

- **Scenarij 1 (Uspešen): Pravilni prijavni podatki**
    - **Given** uporabnik se nahaja na zaslonu za prijavo (`PrijavaZaslon`) in ima omrežno povezavo.
    - **When** uporabnik vnese veljavne prijavne podatke in potrdi prijavo (`prijavaAndroid`).
    - **Then** zaledni sistem potrdi prijavo, shrani sejo/žeton in aplikacija odpre zaslon parkirišča (`ParkirisceZaslon`).
- **Scenarij 2 (Robni / napačen): Napačni podatki ali prekinjena povezava**
    - **Given** uporabnik se nahaja na zaslonu za prijavo.
    - **When** uporabnik vnese napačne ali prazne podatke oziroma pošlje zahtevo brez omrežne povezave.
    - **Then** prijava ne uspe, uporabnik ostane na zaslonu za prijavo in prejme jasno povratno informacijo o napaki.

---

### US-03: Registracija novega uporabniškega računa

**Prioriteta:** Must

Kot nov uporabnik želim ustvariti svoj uporabniški račun v aplikaciji, da lahko začnem uporabljati storitve parkiranja in rezervacij.

- **Scenarij 1 (Uspešen): Veljavni registracijski podatki**
    - **Given** uporabnik se nahaja na zaslonu za registracijo (`RegistracijaZaslon`) in ima omrežno povezavo.
    - **When** uporabnik izpolni zahtevana polja z veljavnimi podatki in potrdi registracijo (`registracija`).
    - **Then** račun je uspešno ustvarjen, aplikacija pa uporabnika preusmeri na zaslon parkirišča.
- **Scenarij 2 (Robni / napačen): Prazna obvezna polja ali že zaseden račun**
    - **Given** uporabnik se nahaja na zaslonu za registracijo.
    - **When** uporabnik odda obrazec s praznimi obveznimi polji, neveljavnim vnosom, že obstoječim uporabnikom ali brez povezave s strežnikom.
    - **Then** registracija se ne izvede, uporabnik pa vidi obvestilo o napaki oziroma razlogu zavrnitve.

---

### US-04: Pregled in preverjanje prostosti parkirnih mest

**Prioriteta:** Must

Kot uporabnik želim preveriti razpoložljivost parkirnih mest (`parkirplaci`, `prostost`), da vem, ali je na voljo prosto mesto pred rezervacijo ali prihodom.

- **Scenarij 1 (Uspešen): Uspešna pridobitev podatkov o prostosti**
    - **Given** uporabnik je prijavljen, ima aktivno povezavo in se nahaja na zaslonu parkirišča (`ParkirisceZaslon`).
    - **When** aplikacija zahteva podatke o parkirnih mestih oziroma prostosti (`parkirplaci` / `prostost`).
    - **Then** na zaslonu se prikažejo posodobljeni podatki o parkirnih mestih in njihovi razpoložljivosti.
- **Scenarij 2 (Robni / napačen): Napaka strežnika ali brez omrežne povezave**
    - **Given** uporabnik odpre ali osveži pregled parkirnih mest brez omrežne povezave ali ob napaki zalednega API-ja.
    - **When** aplikacija poskuša naložiti podatke o prostosti.
    - **Then** aplikacija obvlada napako brez zrušitve in uporabnika obvesti, da podatkov trenutno ni mogoče osvežiti.

---

### US-05: Upravljanje uporabniških vozil

**Prioriteta:** Must

Kot prijavljen uporabnik želim upravljati svoja vozila (`avto/{akcija}`), da lahko za rezervacijo izberem ustrezno vozilo.

- **Scenarij 1 (Uspešen): Dodajanje ali posodobitev vozila**
    - **Given** uporabnik je prijavljen in odpre zaslon za vozila (`AvtiZaslon`) z delujočo omrežno povezavo.
    - **When** uporabnik vnese veljavne podatke o vozilu in izvede izbrano akcijo (`avto/{akcija}`).
    - **Then** zaledni sistem potrdi spremembo in seznam vozil uporabnika odraža posodobljeno stanje.
- **Scenarij 2 (Robni / napačen): Neveljaven vnos podatkov ali neuspešna zahteva**
    - **Given** uporabnik je na zaslonu za vozila.
    - **When** uporabnik poskuša shraniti vozilo s praznimi/neveljavnimi podatki ali ob izgubi povezave / napaki strežnika.
    - **Then** sprememba se ne shrani, uporabnik pa prejme obvestilo o napaki.

---

### US-06: Ustvarjanje rezervacije parkirnega mesta

**Prioriteta:** Must

Kot prijavljen uporabnik z vozilom želim ustvariti rezervacijo parkirnega mesta, da imam zagotovljeno parkirno mesto ob predvidenem času.

- **Scenarij 1 (Uspešen): Veljavna rezervacija**
    - **Given** uporabnik je prijavljen, ima izbrano vozilo in razpoložljivo parkirno mesto ter ima omrežno povezavo.
    - **When** uporabnik na zaslonu rezervacije (`Parkirišče`) odda veljavno zahtevo za rezervacijo.
    - **Then** rezervacija je potrjena in prikazana med uporabnikovimi rezervacijami.
- **Scenarij 2 (Robni / napačen): Zasedeno mesto, manjkajoči podatki ali brez povezave**
    - **Given** uporabnik želi ustvariti rezervacijo.
    - **When** parkirno mesto ni več prosto, manjkajo obvezni podatki ali zahteva spodleti zaradi omrežne/strežniške napake.
    - **Then** rezervacija se ne ustvari, uporabnik pa prejme obvestilo o napaki in lahko popravi izbiro ali poskusi znova.

---

### US-07: Pregled in preklic lastnih prihodnjih rezervacij

**Prioriteta:** Must

Kot prijavljen uporabnik želim pregledati svoje prihodnje rezervacije in jih po potrebi preklicati, da sprostim mesto, če parkiranja ne potrebujem več.

- **Scenarij 1 (Uspešen): Prikaz in preklic prihodnje rezervacije**
    - **Given** uporabnik je prijavljen, ima aktivno povezavo in ima vsaj eno prihodnjo rezervacijo.
    - **When** uporabnik odpre svoje prihodnje rezervacije in potrdi preklic izbrane rezervacije.
    - **Then** zaledni sistem potrdi preklic in rezervacija izgine oziroma se posodobi na seznamu prihodnjih rezervacij.
- **Scenarij 2 (Robni / napačen): Napaka pri preklicu ali manjkajoča povezava**
    - **Given** uporabnik ima prikazano prihodnjo rezervacijo in sproži preklic.
    - **When** zahteva za preklic spodleti zaradi napake strežnika ali izgube povezave.
    - **Then** rezervacija ostane aktivna v aplikaciji, uporabnik pa je obveščen o napaki pri preklicu.

---

### US-08: Administrativni pregled in preklic rezervacij

**Prioriteta:** Should

Kot administrator želim pregledovati prihodnje rezervacije in jih po potrebi preklicati, da lahko upravljam zasedenost in reševanje izjem na parkirišču.

- **Scenarij 1 (Uspešen): Administrativni vpogled in preklic rezervacije**
    - **Given** uporabnik z administrativnimi pravicami je prijavljen na zaslonu `AdminZaslon` z aktivno omrežno povezavo.
    - **When** administrator naloži prihodnje rezervacije in izvede administrativni preklic izbrane rezervacije.
    - **Then** zaledni sistem izvede preklic in seznam rezervacij se osveži.
- **Scenarij 2 (Robni / napačen): Neavtoriziran dostop ali napaka pri zahtevi**
    - **Given** neprijavljen uporabnik ali uporabnik brez ustreznih pravic poskuša dostopati do administrativnih akcij oziroma pride do napake pri klicu API-ja.
    - **When** aplikacija pošlje administrativno zahtevo ali odpre administrativni pogled.
    - **Then** akcija je zavrnjena ali obravnavana z obvestilom o napaki, aplikacija pa ostane stabilna.

---

### US-09: Nadgradnja v VIP uporabnika

**Prioriteta:** Could

Kot prijavljen uporabnik želim nadgraditi svoj status v VIP (`vip`), da pridobim pravice, ki jih zaledni sistem povezuje z vlogo VIP.

- **Scenarij 1 (Uspešen): Uspešna aktivacija VIP statusa**
    - **Given** uporabnik je prijavljen in ima aktivno omrežno povezavo.
    - **When** uporabnik sproži zahtevo za VIP status (`postaniVip`) in zaledni sistem zahtevo potrdi.
    - **Then** uporabnikov status je posodobljen in aplikacija o tem obvesti uporabnika.
- **Scenarij 2 (Robni / napačen): Neuspešna zahteva ali prekinjena povezava**
    - **Given** uporabnik poskuša aktivirati VIP status.
    - **When** zaledni strežnik zahtevo zavrne ali pride do omrežne napake.
    - **Then** VIP status se ne aktivira, uporabnik pa prejme obvestilo o napaki.

---

### US-10: Pregled osnovnih podatkov uporabniškega profila

**Prioriteta:** Could

Kot prijavljen uporabnik želim pridobiti podatke o svojem računu (`jaz`), da preverim svojo identiteto in stanje profila v aplikaciji.

- **Scenarij 1 (Uspešen): Uspešna pridobitev podatkov o uporabniku**
    - **Given** uporabnik je prijavljen in ima veljavno sejo ter omrežno povezavo.
    - **When** aplikacija pošlje zahtevo `jaz`.
    - **Then** aplikacija prejme podatke o prijavljenem uporabniku in jih uporabi za prikaz stanja profila.
- **Scenarij 2 (Robni / napačen): Nepotvrjena seja ali napaka strežnika**
    - **Given** aplikacija pošlje zahtevo `jaz`.
    - **When** seja ni veljavna ali strežnik vrne napako / ni povezave.
    - **Then** aplikacija napako ustrezno obravnava in ne prikaže napačnih ali zastarelih podatkov o seji.

### Won't (zavestno izpuščeno)

- **Spletna plačila in avtomatizirana obdelava plačil**: V kodi (`ApiStoritev`) ni integriranega plačilnega prehoda; podprt je le prehod na VIP status (`vip`), medtem ko se dejanska plačila oziroma obračunavanje v tej različici ne izvajata.
- **Podpora za delo brez povezave (offline sinhronizacija)**: Ker se podatki o prostosti, vozilih, uporabniškem profilu in rezervacijah pridobivajo ter spreminjajo prek klicev zalednega API-ja, lokalna čakalna vrsta in naknadna sinhronizacija brez omrežne povezave nista vključeni.
- **Potisna obvestila (push notifications) in opomniki**: Aplikacija nima mehanizma za pošiljanje potisnih obvestil ob poteku rezervacije ali spremembi statusa, saj za to ni vključenih ustreznih storitev za obveščanje v ozadju.

---

## 3. Nefunkcionalne zahteve

| Oznaka | Kategorija                            | Zahteva                                                                                                                                                                                                                                            | Kako preverimo                                                                                                                                                                                                    |
| ------ | ------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| NFR-01 | Zmogljivost (ISO/IEC 25010)           | Hladen zagon aplikacije (`MainActivity`) in prehod na začetni zaslon (`ParkirisceZaslon` ob veljavnem žetonu ali `PrijavaZaslon`) se zaključi v manj kot 2,5 s na emulatorju Pixel 8 (API 34/35, standardna omrežna povezava v razvojnem okolju).  | Merjenje časa od zagona procesa do izrisa prvega interaktivnega zaslona v Android Studio Profilerju / Logcatu (3 ponovitve, povprečje pod 2,5 s).                                                                 |
| NFR-02 | Zmogljivost (ISO/IEC 25010)           | Klic API-ja za seznam parkirišč (`parkirplaci`) in rezervacij (`rezervacija/prihodnje`) ter izris seznama v Compose se zaključi v manj kot 2,0 s ob lokalnem/testnem zalednem strežniku na emulatorju Pixel 8.                                     | Testiranje v Android Studio Network Inspectorju in merjenje od sprožitve klica do posodobitve stanja v UI.                                                                                                        |
| NFR-03 | Varnost (MASVS-NETWORK)               | Vsa komunikacija z zalednim strežnikom (`ApiStoritev` prek Retrofit) poteka izključno prek šifriranega protokola HTTPS (TLS); nešifrirani HTTP promet je zavrnjen oziroma ni uporabljen.                                                           | Pregled konfiguracije baznega URL-ja v Retrofitu in `networkSecurityConfig` ter spremljanje prometa z orodjem (npr. Logcat / proxy), kjer se potrdi uporaba HTTPS.                                                |
| NFR-04 | Varnost (MASVS-AUTH & MASVS-STORAGE)  | Sejni žeton za samodejno prijavo (`prijavaToken`) se ne izpisuje v produkcijske dnevnike in ob neveljavnem žetonu ali `NapakaPriPrijavi` aplikacija ne dovoli dostopa do zaščitenih zaslonov, temveč preusmeri na `PrijavaZaslon`.                 | Testiranje zagona s poteklim/neveljavnim žetonom in pregled klica `PrijavniSistem.prijavaSToken` ter izpisov v Logcatu.                                                                                           |
| NFR-05 | Zanesljivost (ISO/IEC 25010)          | Brez omrežne povezave ali ob izjemi/napaki API-ja aplikacija ne zruši (`Crash`), ohrani stabilno stanje v `Ogrodje` in uporabniku prikaže razumljivo sporočilo o napaki oziroma o nedostopnosti povezave.                                          | Izklop omrežja v emulatorju (Airplane mode / Wi-Fi off) in izvedba poskusa prijave, osvežitve prostosti, upravljanja vozil ter rezervacije; preverjanje, da ni `UncaughtException` in da je prikazano obvestilo.  |
| NFR-06 | Združljivost (ISO/IEC 25010)          | Aplikacija deluje na operacijskem sistemu Android s podprto `minSdk` različico (Android 7.0 / API 24 ali višje, skladno z `build.gradle.kts`) in podpira `enableEdgeToEdge()` z upoštevanjem `innerPadding` v `Scaffold`.                          | Preverjanje vrednosti `minSdk` v `build.gradle.kts` in zagon/pregled postavitve robov na emulatorju Pixel 8.                                                                                                      |

### 3.1 Osebni podatki in dovoljenja

| Podatek ali dovoljenje                        | Zakaj ga potrebujemo                                                | Kdaj ga zahtevamo                                               | Kje je shranjen                                                             |
| --------------------------------------------- | ------------------------------------------------------------------- | --------------------------------------------------------------- | --------------------------------------------------------------------------- |
| Prijavni podatki (uporabnik/e-pošta, geslo)   | Avtentikacija (`prijavaAndroid`) in registracija (`registracija`).  | Ob potrditvi na `PrijavaZaslon` / `RegistracijaZaslon`.         | Pošlje se strežniku; trajno na napravi se ne shranjuje kot golo geslo.      |
| Sejni žeton                                   | Samodejna prijava ob zagonu (`prijavaToken` / `prijavaSToken`).     | Ob zagonu v `MainActivity` (`LaunchedEffect`) in ob prijavi.    | Lokalno na napravi (`Context` / shramba `PrijavniSistem`) in na strežniku.  |
| Podatki profila in VIP (`jaz`, `vip`)         | Identifikacija računa in upravljanje VIP statusa.                   | Ob pridobivanju profila ali zahtevi za VIP.                     | Na strežniku in v pomnilniku med sejo.                                      |
| Podatki o vozilih (`avto/{akcija}`)           | Upravljanje vozil in izbira vozila pri rezervaciji.                 | Na `AvtiZaslon` ob dodajanju/urejanju.                          | V zaledni bazi in v stanju UI.                                              |
| Podatki o rezervacijah (`rezervacija/\*`)     | Ustvarjanje, pregled in preklic rezervacij.                         | Na `RezervacijaZaslon`, pregledu rezervacij ali `AdminZaslon`.  | V zaledni bazi in v pomnilniku med prikazom.                                |
| Omrežje (`INTERNET`)                          | Komunikacija z zalednim API-jem prek Retrofit (`ApiStoritev`).      | Ob zagonu in ob vsakem klicu API-ja (standardno dovoljenje).    | Upravlja Android OS; podatki gredo prek omrežja na strežnik.                |

---

## 4. Uporabniški vmesnik

### 4.1 Tok zaslonov

```mermaid

flowchart LR

    L[Nalaganje / Prijava s tokenom] -->|veljaven token| P[Parkirišče]

    L -->|neveljaven token / napaka| PR[Prijava]

    PR -->|uspešna prijava| P

    PR -->|ustvari račun| R[Registracija]

    R -->|uspešna registracija| P

    R -->|nazaj| PR

    P -->|izberi mesto / rezerviraj| RZ[Rezervacija]

    RZ -->|potrditev / nazaj| P

    P -->|navigacija: Avti| A[Avto]

    A -->|nazaj| P

    P -->|navigacija: VIP| V[VIP]

    V -->|nazaj| P

    P -->|navigacija: Admin| AD[Admin]

    AD -->|nazaj| P

```

### 4.2 Zasloni

#### Nalaganje / Prijava s tokenom (`PrijavaSTokenZaslon`)

Začetni zaslon ob zagonu aplikacije (`MainActivity`), ki v ozadju preveri shranjeni sejni žeton (`prijavaToken`). Med preverjanjem prikazuje indikator nalaganja, ob uspehu pa samodejno odpre zaslon **Parkirišče** oziroma ob napaki ali manjkajočem žetonu preusmeri na **Prijavo**.

#### Prijava (`PrijavaZaslon`)

Zaslon za avtentikacijo uporabnika z vnosnimi polji za prijavne podatke, gumbom za potrditev prijave (`prijavaAndroid`), prikazom morebitnih sporočil o napaki in povezavo za prehod na zaslon **Registracija**.

#### Registracija (`RegistracijaZaslon`)

Zaslon za ustvarjanje novega uporabniškega računa (`registracija`), ki vsebuje obrazec za vnos registracijskih podatkov, gumb za potrditev registracije, povratno povezavo na **Prijavo** ter ob uspehu neposredno preusmeri na zaslon **Parkirišče**.

#### Parkirišče (`ParkirisceZaslon`)

Osrednji zaslon aplikacije, ki znotraj skupnega ogrodja (`Ogrodje`) prikazuje seznam parkirišč in trenutno prostost parkirnih mest (`parkirplaci`, `prostost`), omogoča osveževanje podatkov, izbiro mesta za rezervacijo ter navigacijo do ostalih zaslonov (**Rezervacija**, **Avto**, **VIP**, **Admin**).

#### Rezervacija (`RezervacijaZaslon`)

Zaslon za ustvarjanje novih rezervacij parkirnih mest (`rezervacija/{akcija}`) ob izbiri parkirišča in uporabnikovega vozila ter za pregled (`rezervacija/prihodnje`) in preklic (`rezervacija/skenslaj`) lastnih prihodnjih rezervacij.

#### Avto (`AvtiZaslon`)

Zaslon za upravljanje uporabnikovih vozil (`avto/{akcija}`), kjer uporabnik pregleduje seznam svojih vozil, dodaja nova vozila oziroma ureja ali odstranjuje obstoječa, ki jih nato uporablja pri rezervacijah.

#### VIP

Zaslon za pregled osnovnih podatkov o prijavljenem uporabniškem profilu (`jaz`), trenutnega statusa računa ter sprožitev nadgradnje v VIP uporabnika (`vip` / `postaniVip`).

#### Admin (`AdminZaslon`)

Administrativni zaslon, namenjen pregledu vseh prihodnjih rezervacij v sistemu (`rezervacija/prihodnjeAdmin`) in izvajanju administrativnega preklica rezervacij (`rezervacija/skenslajAdmin`).

---

## 5. Arhitektura

### 5.1 Kontekst (C4, raven 1)

```mermaid

flowchart TB

    U1([Uporabnik]) -->|prijava, registracija, pregled prostosti,\\<br/>upravljanje vozil, rezervacije, VIP| APP[FreeParkiranje\\<br/>Android mobilna aplikacija]

    U2([Administrator]) -->|pregled in preklic\\<br/>prihodnjih rezervacij| APP

    APP -->|HTTPS / JSON\\<br/>Retrofit / ApiStoritev| API[Zaledni strežnik / REST API\\<br/>FreeParkiranje Backend]

```

### 5.2 Vsebniki (C4, raven 2)

```mermaid

flowchart LR

    APP[FreeParkiranje\\<br/>Android / Jetpack Compose] -->|HTTPS / JSON\\<br/>Retrofit / ApiStoritev| SRV[Zaledni strežnik / REST API]

    SRV --> DB[(Podatkovna baza\\<br/>uporabniki, vozila, parkirna mesta,\\<br/>rezervacije, VIP)]

    APP --> LDB[(Lokalna shramba na napravi\\<br/>sejni žeton / stanje seje)]

```

### 5.3 Plasti aplikacije

Aplikacija **FreeParkiranje** je razdeljena na uporabniški vmesnik in navigacijo z **Jetpack Compose** (`MainActivity`, `Ogrodje`, `UpraviteljZaslonov` ter posamezni zasloni v paketu `zasloni`), aplikacijsko in prijavno logiko (`PrijavniSistem` in korutine `kotlinx.coroutines` na `Dispatchers.IO`) ter omrežni sloj za komunikacijo z zalednim API-jem z uporabo knjižnice **Retrofit** (`ApiStoritev` in podatkovni modeli v `logika.api`), medtem ko se lokalni podatki o seji/žetonu upravljajo prek Android konteksta in lokalne shrambe naprave.

```mermaid

flowchart LR

    UI[Uporabniški vmesnik / Compose\\<br/>MainActivity, Ogrodje, UpraviteljZaslonov, zasloni] --> LOG[Logika in stanje\\<br/>PrijavniSistem, korutine / Dispatchers.IO]

    LOG --> NET[Oddaljeni vir\\<br/>Retrofit / ApiStoritev, API modeli]

    LOG --> LOC[(Lokalni vir\\<br/>Context / lokalna shramba žetona)]

```

---

## 6. Podatkovni model

Podatkovni model zaledne relacijske podatkovne baze je sestavljen iz tabel `USER`, `AVTO`, `PARKING` in `REZERVACIJA` (v SQL skripti je omenjen tudi `DROP TABLE IF EXISTS USER_AVTO`, medtem ko je lastništvo vozila neposredno vezano prek `AVTO.userId`). Aplikacija ob zagonu lokalno hrani še sejni žeton (`token`) za samodejno prijavo.

```mermaid

erDiagram

    USER ||--o{ AVTO : "ima (userId)"

    USER ||--o{ REZERVACIJA : "ustvari (uporabnikID)"

    AVTO ||--o{ REZERVACIJA : "uporablja (avtoID)"

    PARKING ||--o{ REZERVACIJA : "rezervirano (parkingID)"

    USER {

        int id PK

        string ime UK

        string role

        string token

        string geslo

    }

    AVTO {

        int id PK

        string registrska UK

        int userId FK

    }

    PARKING {

        int id PK

        int x

        int y

        int smer

        int placljivo

    }

    REZERVACIJA {

        int id PK

        datetime zac

        datetime kon

        int parkingID FK

        int uporabnikID FK

        int avtoID FK

    }

```

### USER

| Atribut  | Tip             | Obvezen  | Opis                                                                               |
| -------- | --------------- | -------- | ---------------------------------------------------------------------------------- |
| `id`     | `INT` (PK)      | da       | Unikaten identifikator uporabnika.                                                 |
| `ime`    | `VARCHAR(255)`  | da       | Unikatno uporabniško ime.                                                          |
| `role`   | `VARCHAR(50)`   | da       | Vloga oziroma pravice uporabnika (npr. standardni uporabnik, VIP, administrator).  |
| `token`  | `VARCHAR(255)`  | ne       | Sejni žeton za samodejno prijavo.                                                  |
| `geslo`  | `VARCHAR(255)`  | da       | Geslo uporabnika za avtentikacijo.                                                 |

**Hramba:** Podatki so shranjeni na strežniku (v podatkovni bazi); na napravi se za samodejno prijavo ob zagonu lokalno hrani le sejni žeton (`token`), pri čemer je strežnik glavni vir resnice za stanje računa in vlogo.

### AVTO

| Atribut       | Tip            | Obvezen  | Opis                                                                                           |
| ------------- | -------------- | -------- | ---------------------------------------------------------------------------------------------- |
| `id`          | `INT` (PK)     | da       | Unikaten identifikator vozila.                                                                 |
| `registrska`  | `VARCHAR(20)`  | da       | Unikatna registrska številka vozila.                                                           |
| `userId`      | `INT` (FK)     | da       | Tuji ključ na `USER.id` (lastnik vozila; ob brisanju uporabnika se vozila kaskadno izbrišejo). |

**Hramba:** Samo na strežniku (v podatkovni bazi); v mobilni aplikaciji se prikazujejo med aktivno sejo na podlagi klicev API-ja (`avto/{akcija}`).

### PARKING

| Atribut      | Tip         | Obvezen  | Opis                                                                 |
| ------------ | ----------- | -------- | -------------------------------------------------------------------- |
| `id`         | `INT` (PK)  | da       | Unikaten identifikator parkirnega mesta.                             |
| `x`          | `INT`       | da       | Koordinata `x` parkirnega mesta.                                     |
| `y`          | `INT`       | da       | Koordinata `y` parkirnega mesta.                                     |
| `smer`       | `INT`       | da       | Orientacija / smer parkirnega mesta (skupaj z `x` in `y` unikatna).  |
| `placljivo`  | `INT`       | da       | Oznaka plačljivosti parkirnega mesta (privzeto `0`).                 |

**Hramba:** Samo na strežniku (v podatkovni bazi); aplikacija podatke in prostost pridobiva prek klicev API-ja (`parkirplaci`, `prostost`).

### REZERVACIJA

| Atribut        | Tip         | Obvezen  | Opis                                                |
| -------------- | ----------- | -------- | --------------------------------------------------- |
| `id`           | `INT` (PK)  | da       | Unikaten identifikator rezervacije.                 |
| `zac`          | `DATETIME`  | da       | Začetni čas rezervacije.                            |
| `kon`          | `DATETIME`  | da       | Končni čas rezervacije (mora biti večji od `zac`).  |
| `parkingID`    | `INT` (FK)  | da       | Tuji ključ na `PARKING.id`.                         |
| `uporabnikID`  | `INT` (FK)  | da       | Tuji ključ na `USER.id`.                            |
| `avtoID`       | `INT` (FK)  | da       | Tuji ključ na `AVTO.id`.                            |

## **Hramba:** Samo na strežniku (v podatkovni bazi); aplikacija rezervacije ustvarja, pregleduje in preklicuje prek končnih točk `rezervacija/\*`, pri čemer strežnik skrbi za veljavnost in preprečevanje konfliktov.

## 7. Zunanji vmesniki

Aplikacija uporablja lasten zaledni REST API. API je opisan v datoteki `docs/openapi.yaml` (OpenAPI 3.0.3, različica 1.0.0). Komunikacija poteka prek HTTPS, podatki pa se prenašajo v obliki JSON.

### 7.1 Zaledni API FreeParkiranje

| Lastnost        | Opis                                                                                                                                                                                                                                      |
| --------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Namen           | Registracija in avtentikacija uporabnikov, upravljanje profila in vozil, pregled parkirnih mest, preverjanje prostosti ter ustvarjanje in preklic rezervacij. API vsebuje tudi funkcionalnost AI-asistenta, če je ta omogočena v zaledju. |
| Osnovni naslov  | `https://fp.kokosek.si/api/`                                                                                                                                                                                                              |
| Dokumentacija   | `docs/openapi.yaml`, OpenAPI 3.0.3                                                                                                                                                                                                        |
| Prenos podatkov | HTTPS in JSON                                                                                                                                                                                                                             |
| Avtentikacija   | Klasični spletni klici uporabljajo strežniško sejo oziroma piškotek seje. Android prijava uporablja žeton prek končnih točk `prijavaAndroid` in `prijavaToken`. Žetoni so v podatkovni bazi shranjeni v zgoščeni obliki.                  |
| Omejitve        | Plačilni prehod ni integriran. Dostop do administrativnih funkcij in preverjanje pravic izvaja zaledni strežnik.                                                                                                                          |

Glavne skupine končnih točk, uporabljene v aplikaciji:

- `prijavaAndroid`, `prijavaToken`: prijava in preverjanje žetona.
- `registracija`: ustvarjanje uporabniškega računa.
- `jaz`: pridobivanje podatkov prijavljenega uporabnika.
- `avto/{akcija}`: pregled oziroma upravljanje uporabnikovih vozil.
- `parkirplaci`, `prostost`: pridobivanje parkirnih mest in preverjanje njihove razpoložljivosti.
- `rezervacija?akcija=...`: ustvarjanje, pregled in preklic rezervacij; administrativne akcije so ločene.
- `vip` oziroma `postaniVip`: zahteva za nadgradnjo uporabniškega statusa.

### 7.2 API-ji naprave

| API oziroma knjižnica                                                         | Dovoljenje                                | Namen                                                                                                                         |
| ----------------------------------------------------------------------------- | ----------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| Android Keystore in `EncryptedSharedPreferences` (`androidx.security.crypto`) | Ni potrebno posebno dovoljenje uporabnika | Šifrirano shranjevanje, branje in brisanje sejnega žetona. Uporablja se shramba `freeparkiranje_varno` in ključ `auth_token`. |
| Android omrežje prek Retrofit/OkHttp                                          | `INTERNET`                                | Pošiljanje zahtev zalednemu API-ju prek HTTPS.                                                                                |

## 8. Dinamika

### 8.1 Rezervacija parkirnega mesta

Sekvenčni diagram prikazuje potek ustvarjanja nove rezervacije parkirnega mesta: uporabnik izbere interval in parkirno mesto, aplikacija preveri prostost ter pošlje zahtevo za dodajanje rezervacije na strežnik, vključujoč obravnavo napak (brez povezave ali zavrnjena/neuspešna zahteva).

```mermaid

sequenceDiagram

    actor U as Prijavljeni uporabnik

    participant A as Aplikacija

    participant S as Zaledni strežnik

    U->>A: Izbere vozilo, interval (zac, kon) in parkirno mesto ter potrdi rezervacijo

    A->>S: POST /prostost (zac, kon)

    alt so prosta parkirna mesta in povezava deluje

        S-->>A: 200 OK (info: "ok", parkirplaci: [...])

        A->>S: POST /rezervacija?akcija=dodaj (registrska, zac, kon, parkingID)

        alt rezervacija uspešna

            S-->>A: 200 OK (info: "ok")

            A-->>U: Prikaže potrdilo o uspešni rezervaciji in osveži seznam

        else poslovna napaka ali zasedeno mesto

            S-->>A: 200 OK (info: sporočilo o napaki)

            A-->>U: Prikaže obvestilo o napaki (npr. mesto ni več prosto)

        end

    else ni povezave, timeout ali napaka strežnika

        S--xA: Napaka povezave / HTTP napaka / napaka v info

        A-->>U: Prikaže obvestilo o napaki povezave ali poskusu znova

    end

```

### 8.2 Samodejna prijava s shranjenim žetonom

Diagram prikazuje preverjanje žetona ob zagonu. Ob veljavnem žetonu aplikacija odpre parkirišče, sicer uporabnika preusmeri na prijavo.

```mermaid

sequenceDiagram

    actor U as Uporabnik

    participant A as Android aplikacija

    participant L as Lokalna šifrirana shramba

    participant S as Zaledni strežnik

    U->>A: Zažene aplikacijo

    A->>L: Prebere shranjeni žeton

    alt Žeton obstaja

        L-->>A: Vrne žeton

        A->>S: Zahteva prijavaToken

        alt Žeton je veljaven

            S-->>A: Potrditev in podatki uporabnika

            A-->>U: Odpre zaslon Parkirišče

        else Žeton ni veljaven ali zahteva ne uspe

            S-->>A: Napaka oziroma zavrnitev

            A->>L: Izbriše neveljavni žeton

            A-->>U: Odpre zaslon Prijava

        end

    else Žeton ne obstaja

        L-->>A: Brez shranjenega žetona

        A-->>U: Odpre zaslon Prijava

    end

```

## 9. Sledljivost

| Zgodba                                                  | Prioriteta | Zasloni                                            | Preverjanje                                                                                 | Stanje    |
| ------------------------------------------------------- | ---------- | -------------------------------------------------- | ------------------------------------------------------------------------------------------- | --------- |
| US-01: Samodejna prijava s shranjenim žetonom           | Must       | Nalaganje / Prijava s tokenom, Parkirišče, Prijava | Ročni test z veljavnim, neveljavnim in manjkajočim žetonom ter brez omrežne povezave        | preveriti |
| US-02: Prijava z uporabniškimi podatki                  | Must       | Prijava, Parkirišče                                | Ročni test s pravilnimi in napačnimi podatki ter brez povezave                              | preveriti |
| US-03: Registracija uporabniškega računa                | Must       | Registracija, Parkirišče                           | Ročni test z veljavnimi podatki, zasedenim uporabniškim imenom in neveljavnim vnosom        | preveriti |
| US-04: Pregled parkirnih mest in preverjanje prostosti  | Must       | Parkirišče                                         | Ročni test za izbrani časovni interval, osvežitev podatkov in nedosegljiv API               | preveriti |
| US-05: Upravljanje uporabniških vozil                   | Must       | Avti                                               | Ročni test dodajanja, pregleda in odstranjevanja vozila ter obravnave napak                 | preveriti |
| US-06: Ustvarjanje rezervacije                          | Must       | Parkirišče, Rezervacija                            | Ročni test uspešne rezervacije, zasedenega mesta, neveljavnega intervala in napake povezave | preveriti |
| US-07: Pregled in preklic lastnih prihodnjih rezervacij | Must       | Rezervacija                                        | Ročni test pregleda, preklica in neuspešnega preklica                                       | preveriti |
| US-08: Administrativni pregled in preklic rezervacij    | Should     | Admin                                              | Ročni test z administratorsko in navadno uporabniško vlogo                                  | preveriti |
| US-09: Nadgradnja v VIP                                 | Could      | VIP                                                | Ročni test uspešne in neuspešne zahteve za spremembo vloge; plačilo ni del aplikacije       | preveriti |
| US-10: Pregled podatkov uporabniškega profila           | Could      | VIP / Profil                                       | Ročni test pridobivanja profila z veljavno in neveljavno sejo                               | preveriti |

---
