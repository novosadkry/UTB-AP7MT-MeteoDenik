# Dekompilační protokol – cvičení 4.1

Soubor: `app/src/main/java/cz/utb/meteodenik/cv04/pitva/Pitva.kt`
Postup: Build › Assemble Project → Tools › Kotlin › Show Kotlin Bytecode → Decompile
(ověřeno i přes `javap -p` na zkompilovaných `.class` souborech).

## Tabulka

| # | Co jsem napsal (Kotlin) | Co kompilátor vygeneroval (přesný podpis) | Řádků ručně v Javě |
|---|---|---|---|
| 1 | `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final class Zapis` s poli `private final String mesto; private final double teplota; private final String poznamka;`, konstruktory `Zapis(String, double, String)` a `Zapis(String, double, String, int, DefaultConstructorMarker)`, metody `getMesto()`, `getTeplota()`, `getPoznamka()`, `component1()`, `component2()`, `component3()`, `copy(String, double, String)`, `static copy$default(Zapis, String, double, String, int, Object)`, `toString()`, `hashCode()`, `equals(Object)` | ~70 |
| 2 | `object Prevody { const val ABSOLUTNI_NULA = -273.15; fun naFahrenheita(...) }` | `public final class Prevody` s `public static final Prevody INSTANCE;`, `public static final double ABSOLUTNI_NULA = -273.15;`, `private Prevody()`, `public final double naFahrenheita(double)` a `static {}` blokem, který vytvoří `INSTANCE` | ~12 |
| 3 | `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny)` ve třídě `PitvaKt` | ~5 |
| 4 | `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(List<Zapis> zapisy, Function1<? super Zapis, Double> vyber)` ve třídě `PitvaKt`; uvnitř `Intrinsics.checkNotNullParameter`, cyklus přes `Iterator` (rozbalené `sumOf`) a `vyber.invoke(...)` | ~12 |
| 5 | `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final Object nactiPoZdrzeni(List<Zapis> zapisy, Continuation<? super List<Zapis>> $completion)` + vnitřní třída `PitvaKt$nactiPoZdrzeni$1 extends ContinuationImpl` s poli `Object L$0`, `Object result`, `int label` a metodou `invokeSuspend(Object)`; v těle `switch (label)` a porovnání s `IntrinsicsKt.getCOROUTINE_SUSPENDED()` | ~40 |

Poznámka: `Zapis` i `Prevody` mají navíc pole `public static final int $stable` – to nepřidává Kotlin sám, ale Compose compiler plugin (značka stability pro Compose).

## Odpovědi

**1. Kolik metod má dekompilovaná třída `Zapis` a které nemají ve zdrojáku ani náznak?**
Má 11 metod (bez dvou konstruktorů a statického inicializátoru): 3 gettery, `component1()`–`component3()`, `copy`, statickou `copy$default`, `toString`, `hashCode` a `equals`. Gettery aspoň odpovídají `val` v konstruktoru, ale `componentN()`, `copy`, `copy$default`, `toString`, `hashCode` a `equals` ve zdrojáku vůbec nejsou – vygeneroval je kompilátor jen kvůli slovu `data`.

**2. Proč má `Zapis` konstruktor navíc s parametry `int` a `DefaultConstructorMarker`?**
Souvisí to s výchozí hodnotou `poznamka: String = ""`. JVM výchozí hodnoty parametrů nezná, a tak kompilátor vytvoří syntetický konstruktor, kde `int` je bitová maska, které parametry volající nevyplnil (bit 0b100 → `poznamka = ""`), a pak zavolá hlavní konstruktor. `DefaultConstructorMarker` je jen značka (vždy `null`), aby se podpis nemohl srazit s žádným „normálním“ konstruktorem. Ze stejného důvodu existuje `copy$default`. Po smazání výchozí hodnoty syntetický konstruktor zmizí.

**3. Jaký je první parametr metody `zaokrouhlenoNaDesetiny` a co z toho plyne pro polymorfismus?**
První (a jediný) parametr je `double $this$zaokrouhlenoNaDesetiny` – příjemce (receiver) se předává jako obyčejný argument statické metody v `PitvaKt`. Extension funkce tedy nepřidává do třídy `Double` žádnou metodu, jen se tak tváří syntaxí. Protože jde o statickou metodu, volání se rozhoduje podle deklarovaného typu už při překladu, ne podle skutečného typu objektu za běhu – extension funkce nejsou polymorfní (virtuální).

**4. Jaký typ má druhý parametr `prumer` a co to prozrazuje o funkcích jako hodnotách?**
Typ je `kotlin.jvm.functions.Function1<? super Zapis, Double>` a v těle se na něm volá `vyber.invoke(zapis)`. JVM nemá funkční typy, takže lambda je objekt implementující rozhraní `Function1` s jedinou metodou `invoke`. Navíc je vidět, že `Double` se v generice stává objektem `java.lang.Double` a výsledek se rozbaluje přes `Number.doubleValue()` (boxing).

**5. Co se stalo s návratovým typem `nactiPoZdrzeni` a proč se objevil `switch`?**
Návratový typ je `Object` místo `List<Zapis>` a funkce dostala navíc parametr `Continuation`. `Object` je proto, že funkce vrací buď skutečný výsledek, nebo značku `COROUTINE_SUSPENDED`, když se uspí (v `delay`). Kompilátor tělo převedl na stavový automat: stav (kde se pokračuje) je v poli `label` objektu `PitvaKt$nactiPoZdrzeni$1`, lokální proměnné se ukládají do `L$0` a `switch (label)` při obnovení skočí na správné místo (0 = začátek, 1 = po `delay`).
