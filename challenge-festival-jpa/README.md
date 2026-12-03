# Challenge — Festival line-up, deel 2: de database

**Tijd:** 3 uur · **Leerstof:** hoofdstuk 8 t/m 10 (3-lagenarchitectuur, Spring Data JPA, relaties)

In deel 1 bouwde je een REST API voor de line-up van een festival. De acts zaten in een
`HashMap`: herstart je de applicatie, dan is elke wijziging weg. In deel 2 zet je de line-up in
een **database** met Spring Data JPA en breid je het model uit met **relaties**.

De opdracht bestaat uit **twee niveaus en een bonus**. Werk ze in volgorde af: een afgewerkt
niveau 4 is meer waard dan twee half afgewerkte niveaus.

---

## Starten

1. Het startproject staat in je repository, in de map **`challenge-festival-jpa/`**.
   Haal het binnen met **`git pull`** voor je iets anders doet.
2. Open de map `challenge-festival-jpa` in IntelliJ als Maven-project (rechtsklik op `pom.xml` →
   *Add as Maven Project*) en start `FestivalApplication`.
3. Surf naar <http://localhost:8080/api/acts>: je ziet 18 acts in JSON.
4. Werk in deze map; maak geen nieuw project aan.

**Wat je krijgt:** de volledige oplossing van deel 1 (niveau 1 t/m 3 en de bonus), met tests.
Alle endpoints van deel 1 werken al, met een `HashMap` in `LineupService`.

In de `pom.xml` staan al **Spring Data JPA**, de **H2-database** en de **H2-console**. In
`application.properties` staat de database al ingesteld:

- De tabellen worden bij elke start opnieuw aangemaakt (`ddl-auto=create-drop`).
- De SQL die Hibernate uitvoert, zie je in de console (`show-sql`).
- `open-in-view` staat **bewust uit** (cursus 10.3): een lazy relatie kan je enkel laden binnen
  een transactie. Daar kom je in niveau 5 op uit.
- De H2-console vind je op <http://localhost:8080/h2-console>. De JDBC-URL staat in de log bij
  het opstarten: `Database available at 'jdbc:h2:mem:...'`. Gebruiker `sa`, geen wachtwoord.

Commit na elk niveau (`"challenge 2: niveau 4 af"` …) en push op het einde.

---

## Niveau 4 — Van HashMap naar database (H8–H9)

**Belangrijk:** de API verandert niet. Alle endpoints van deel 1 geven na je aanpassing exact
hetzelfde antwoord als ervoor: dezelfde JSON-velden, dezelfde statuscodes, dezelfde volgorde.
Gebruik `festival.http` en `LineupControllerTest` om dat te controleren.

1. **Entity.** Maak van `Act` een JPA-entity: `@Entity`, een tabel `acts`, een `@Id` die de
   database toekent (`@GeneratedValue(strategy = GenerationType.IDENTITY)`) en de enums als
   tekst (`@Enumerated(EnumType.STRING)`).
2. **Repository.** Maak `ActRepository` die `JpaRepository<Act, Long>` uitbreidt. De `HashMap`
   en de teller `nextId` verdwijnen uit de service.
3. **Startdata.** De 18 acts komen bij het opstarten in de database via een klasse die
   `CommandLineRunner` implementeert. Ze moeten in dezelfde volgorde id 1 t/m 18 krijgen.
4. **DTO's.** De controller werkt niet meer rechtstreeks met de entity:
   - `ActRequest` (een `record`) is wat de client opstuurt bij `POST` en `PUT`. De
     validatie-annotaties uit deel 1 verhuizen van `Act` naar `ActRequest`.
   - `ActResponse` (een `record`) is wat de API teruggeeft, met dezelfde velden als in deel 1.
5. **Query-methodes.** Laat Spring de queries maken op basis van de naam van de methode:
   - de acts van één dag, gesorteerd op startuur (voor `GET /api/acts?day=` en `/poster`);
   - de acts van één dag op één podium (voor `/delay`);
   - de **headlinerregel** uit deel 1 (409): bestaat er al een headliner op die dag en dat
     podium? Gebruik een `existsBy…`-methode. Let op bij `PUT`: een headliner die zichzelf
     aanpast, mag zijn eigen plaats houden.
6. **Eigen query.** Schrijf met `@Query` (JPQL) een query die de **totale gage** berekent en
   een query die de **gage per dag** groepeert. Gebruik ze in `/stats`.
7. **Transacties.** `POST /api/acts/delay` verschuift het startuur met je `Consumer<Act>` uit
   deel 1. Zorg dat die wijziging in de database terechtkomt **zonder** `save()` op te roepen
   (cursus 9.6 en 9.9). Doe hetzelfde voor `PUT`.

Pas ook de tests aan: `LineupServiceTest` maakt de service aan met `new LineupService()`, en dat
lukt niet meer zodra de service een repository nodig heeft. Laat Spring de service injecteren
(`@SpringBootTest` + `@Autowired`) en zet `@Transactional` op de testklasse, zodat elke test
met de startdata begint.

**Tip:** start de applicatie na elke stap. Krijg je bij het opstarten
`Table "ACTS" not found`, scroll dan in de log naar boven: de echte fout staat bij het
aanmaken van de tabel.

## Niveau 5 — Relaties (H10)

### 5.1 `@OneToOne` — de tech rider

Elke act kan een **tech rider** hebben: de technische fiche voor het podium. Maak een entity
`TechRider` met `musicians` (aantal muzikanten), `backline` (tekst, bv. `"drumstel, 2
gitaarversterkers"`) en `setupMinutes` (opbouwtijd). Een act heeft hoogstens één tech rider,
een tech rider hoort bij één act.

| Methode | Pad | Wat | Status |
|---|---|---|---|
| `PUT` | `/api/acts/{id}/techrider` | tech rider toevoegen, of vervangen als er al een is | 200 |
| `GET` | `/api/acts/{id}/techrider` | de tech rider van een act | 200, of **404** als de act er (nog) geen heeft |

Beide geven de tech rider terug: `{ "musicians": 5, "backline": "drumstel", "setupMinutes": 30 }`.
Validatie: `musicians` tussen 1 en 50, `setupMinutes` niet negatief → anders 400.

### 5.2 `@ManyToOne` en `@OneToMany` — reviews

Bezoekers geven een act een score. Maak een entity `Review` met `score` (1 t/m 5) en `comment`
(optioneel, hoogstens 500 tekens). Een act heeft veel reviews, een review hoort bij één act.
Maak de relatie **bidirectioneel**: `Review` heeft een `@ManyToOne` naar `Act`, `Act` een
`@OneToMany(mappedBy = ...)` naar zijn reviews.

| Methode | Pad | Wat | Status |
|---|---|---|---|
| `POST` | `/api/acts/{id}/reviews` | review toevoegen | **201** |
| `GET` | `/api/acts/{id}/reviews` | alle reviews van een act | 200 |
| `GET` | `/api/acts/top-rated?limit=3` | de acts met de hoogste gemiddelde score | 200 |

`POST` geeft de nieuwe review terug (`id`, `score`, `comment`), `GET …/reviews` een lijst
daarvan. Een onbekende act geeft 404, een score buiten 1–5 geeft 400.

`top-rated` geeft per act `actId`, `name`, `averageScore` en `numberOfReviews`, gesorteerd op
de hoogste gemiddelde score. Acts zonder reviews staan er niet in. `limit` is optioneel
(standaard 3). Bereken het gemiddelde **in de database** met een `@Query`, niet in Java.

### 5.3 `@ManyToMany` — mijn timetable

Een bezoeker stelt een eigen timetable samen. Maak een entity `Visitor` met een `name` en een
verzameling favoriete acts. Een bezoeker heeft veel favorieten, een act is favoriet van veel
bezoekers.

| Methode | Pad | Wat | Status |
|---|---|---|---|
| `POST` | `/api/visitors` | nieuwe bezoeker, body `{ "name": "Lotte" }` | **201** |
| `GET` | `/api/visitors/{id}` | de bezoeker met de timetable | 200 |
| `POST` | `/api/visitors/{id}/favorites/{actId}` | act toevoegen aan de timetable | 200 |
| `DELETE` | `/api/visitors/{id}/favorites/{actId}` | act uit de timetable halen | **204** |

`POST /api/visitors`, `GET /api/visitors/{id}` en `POST …/favorites/{actId}` geven alle drie de
bezoeker terug, met de timetable chronologisch (dag, dan startuur):

```json
{ "id": 1, "name": "Lotte", "timetable": [ { "id": 4, "name": "The Velvet Owls", ... } ] }
```

Een onbekende bezoeker of act geeft **404**.

**Uitdaging:** je kan niet op twee plaatsen tegelijk zijn. Overlapt een nieuwe favoriet in tijd
met een act die al in de timetable staat (zelfde dag), dan geeft dat **409 Conflict**:

```json
{ "message": "Saffron Skies overlapt met The Velvet Owls in je timetable" }
```

Een act die eindigt op het moment dat de volgende begint (21:30 + 90 min = 23:00 en een act
om 23:00), overlapt **niet**. Schrijf de controle als `Predicate<Act>` in `LineupFilters`.

**Tot slot:** een act verwijderen (`DELETE /api/acts/{id}`) moet blijven werken, ook als die act
reviews of een tech rider heeft of in iemands timetable staat.

## Bonus

Eén van deze drie is genoeg voor het bonuspunt.

- **N+1 (cursus 10.2).** Maak `GET /api/visitors`: alle bezoekers met hun timetable. Kijk in de
  SQL-log hoeveel queries dat geeft met drie bezoekers. Los het op met één query (`join fetch`
  of `@EntityGraph`).
- **MySQL (cursus 9.3).** Voeg een profiel `mysql` toe (`application-mysql.properties` + de
  MySQL-driver in de `pom.xml`), zodat de applicatie met `--spring.profiles.active=mysql`
  tegen een MySQL-database draait.
- **`@DataJpaTest`.** Test je query-methodes en `@Query`'s los, met eigen testdata.

---

## Afspraken

- Je cursus, je eigen oefeningen en de Spring-documentatie mag je gebruiken.
- **AI-tools zijn niet toegestaan:** geen ChatGPT, Claude, Copilot, Gemini, de AI-assistent in
  IntelliJ of gelijkaardige tools. Zet AI-code-aanvulling in je IDE uit voor je begint.
- Werk alleen.
- Na 3 uur push je wat je hebt, ook als het niet af is.
