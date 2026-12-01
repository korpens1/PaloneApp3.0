# Palone 3.0

### Plan lekcji Elektryka. Wszystko, czego potrzebujesz, w jednym miejscu.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2D2D2D?style=for-the-badge&logo=kotlin&logoColor=7F52FF)](https://kotlinlang.org/)
[![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

**Wersja projektu: 3.0 · Android**

[English version](README_EN.md)

------------------------------------------------------------------------

## O projekcie

**Palone 3.0** to aplikacja na Androida, która ułatwia codzienne
ogarnianie szkolnego planu dnia. Zbiera w jednym miejscu plan lekcji i
informacje o zastępstwach, pomagając szybko sprawdzić, co, gdzie i kiedy
masz na lekcji.

Aplikacja pobiera dane z publicznie dostępnych stron szkoły opartych na
**EduPage**. Nie wymaga zakładania konta ani logowania.

> **Palone 3.0** to przebudowana i rozwijana kontynuacja projektu [Palone 2.0](https://github.com/PaloneAppEnjoyer/PaloneApp2.0) (oraz wcześniejszego PaloneApp). Nazwa i zakres funkcji mogą ulec zmianie w trakcie rozwoju wersji 3.0.

## Funkcje

### 📅 Plan lekcji

-   Podgląd planu lekcji z podziałem na dni.
-   Wybór klasy oraz grup, aby wyświetlać właściwe zajęcia.
-   Informacje o przedmiotach, nauczycielach i salach.
-   Wyróżnianie zmian w planie, m.in. zastępstw, odwołanych i
    przeniesionych lekcji oraz zmian sal.
-   Wyszukiwanie informacji według nauczyciela lub sali.
-   Możliwość ukrywania wybranych grup.

### 🔁 Zastępstwa

-   Lista zastępstw pobieranych z danych szkoły.
-   Filtrowanie informacji według klasy.
-   Czytelne prezentowanie zmian dotyczących zajęć.

### 🔔 Powiadomienia

-   Powiadomienia o nowych zastępstwach.
-   Powiadomienia o zmianach w planie lekcji.
-   Powiadomienie z informacją o aktualnej lub następnej lekcji.
-   Możliwość włączania i wyłączania poszczególnych kategorii
    powiadomień.

### 🎨 Personalizacja

-   Wybór języka aplikacji (polski lub angielski).
-   Zmiana koloru akcentu i dostosowanie wyglądu.
-   Konfiguracja klasy i grup podczas pierwszego uruchomienia.
-   Dostęp do ustawień oraz informacji o aplikacji.

### 🧩 Widżet

Projekt zawiera komponent widżetu planu lekcji na ekran główny Androida.
Dostępność i zakres informacji widżetu mogą zależeć od wersji aplikacji
i konfiguracji urządzenia.

## Zrzuty ekranu

<p align="center">
  <img src="https://kezhost.com.pl/palone/img/pl_1.png" width="240" alt="Onboard">
  <img src="https://kezhost.com.pl/palone/img/pl_2.png" width="240" alt="Plan lekcji">
  <img src="https://kezhost.com.pl/palone/img/pl_3.png" width="240" alt="Settings">
</p>

## Wymagania

-   Android **6.0 (API 23)** lub nowszy.
-   Połączenie z internetem, aby pobierać aktualny plan i zastępstwa.

## Prywatność i dane

-   Aplikacja nie wymaga konta ani logowania.
-   Plan lekcji i zastępstwa są pobierane z publicznie dostępnych stron
    szkoły (elektryk.edupage.org).
-   Wybrana klasa, grupy, język i ustawienia wyglądu są przechowywane
    lokalnie na urządzeniu.
-   Powiadomienia push korzystają z Firebase Cloud Messaging i
    technicznego identyfikatora instalacji.
-   Projekt wykorzystuje Firebase Analytics oraz Firebase In-App
    Messaging.

Szczegóły przetwarzania danych są opisane w aktualnej [polityce
prywatności](https://kezhost.com.pl/palone/privacy) projektu.

## Ważne informacje

Palone 3.0 jest niezależnym projektem. **Nie jest oficjalną aplikacją
EduPage ani szkoły i nie jest z nimi powiązane.**

Dane prezentowane przez aplikację pochodzą ze źródeł udostępnianych
przez szkołę. Mogą być niekompletne, nieaktualne lub opóźnione. W
przypadku ważnych informacji zawsze sprawdzaj oficjalne komunikaty
szkoły.

## Wsparcie i zgłaszanie błędów

Znalazłeś błąd lub masz pomysł na usprawnienie? Otwórz zgłoszenie
(*Issue*) w repozytorium GitHub, podając: - krótki opis problemu, -
kroki pozwalające go odtworzyć, - model urządzenia i wersję Androida, -
wersję aplikacji.

Nie umieszczaj w zgłoszeniach danych osobowych ani prywatnych danych
logowania.

## Licencja

Projekt udostępniany jest na licencji **MIT**. Pełny tekst licencji znajduje się w pliku [`LICENSE`](LICENSE).

Korzystając z kodu lub rozwijając projekt na bazie [Palone 2.0](https://github.com/PaloneAppEnjoyer/PaloneApp2.0), pamiętaj o zachowaniu informacji o prawach autorskich i treści licencji MIT zgodnie z jej postanowieniami.