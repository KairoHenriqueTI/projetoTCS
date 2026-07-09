# Estrutura do projeto vounarea

Este projeto e um app Android feito em Kotlin com Jetpack Compose. Ele funciona como um app de viagens: cadastro/login, criacao de viagens, lista de viagens, roteiros com IA, fotos, relatorio e tela inicial splash.

## Raiz do projeto

- `settings.gradle.kts`: define o nome do projeto Gradle (`vounarea`) e inclui o modulo `:app`.
- `build.gradle.kts`: configuracao Gradle de nivel raiz.
- `gradle/libs.versions.toml`: catalogo de versoes das dependencias, como Android Gradle Plugin, Compose, Room, Retrofit e KSP.
- `local.properties`: configuracoes locais da maquina. Aqui ficam `sdk.dir`, `GEMINI_API_KEY` e `OPENROUTER_API_KEY`. Nao deve ir para Git.
- `app/build.gradle.kts`: configuracao principal do app Android: `namespace`, `applicationId`, `compileSdk`, dependencias, Compose, Room, Retrofit e `BuildConfig` das chaves de API.

## Manifest e recursos

- `app/src/main/AndroidManifest.xml`: declara permissoes e a `MainActivity`.
  - Permissoes importantes: localizacao, internet e FileProvider para fotos.
  - O nome exibido do app vem de `@string/app_name`.
- `app/src/main/res/values/strings.xml`: textos globais, incluindo `app_name` (`vounarea`).
- `app/src/main/res/values/themes.xml`: tema Android base usado pela Activity.
- `app/src/main/res/xml/file_paths.xml`: configuracao do FileProvider para salvar/abrir fotos.

## Entrada do app

- `app/src/main/java/com/senac/travelapp/MainActivity.kt`: ponto de entrada Android. Chama `TravelAppTheme` e `AppNavigation`.
- `app/src/main/java/com/senac/travelapp/ui/navigation/AppNavigation.kt`: define todas as rotas/telas do app.
- `app/src/main/java/com/senac/travelapp/ui/navigation/Screen.kt`: lista os nomes das rotas, como `login`, `menu`, `new_trip`, `my_trips`, `itinerary`, `report` e `photos/{tripId}`.

Fluxo inicial:

1. `SplashScreen`
2. `LoginScreen`
3. `MenuScreen`
4. A partir do menu, o usuario acessa viagens, roteiro, relatorio e fotos.

## Tema e visual

Pasta: `app/src/main/java/com/senac/travelapp/ui/theme`

- `Color.kt`: paleta de cores do app. Atualmente esta em tema dark.
- `Theme.kt`: configura o `MaterialTheme`, cores do status bar e dark color scheme.
- `Type.kt`: tipografia do Compose.

## Splash screen

Pasta: `app/src/main/java/com/senac/travelapp/ui/Splash`

- `SplashScreen.kt`: tela inicial animada com o texto `vounarea`.
- `SkyBackground.kt`: fundo animado/estrelado.
- `PlaneAnimation.kt`: animacao do aviao.
- `SplashColors.kt`: cores do splash.
- `TypeWriter.kt`: efeito de texto digitando.

## Login, cadastro e usuario

Pasta principal: `app/src/main/java/com/senac/travelapp/ui/screen/login`

- `LoginScreen.kt`: tela de login.
- `LoginViewModel.kt`: valida login usando o banco local.
- `register/RegisterScreen.kt`: tela de cadastro.
- `register/RegisterViewModel.kt`: cria usuario no banco local.
- `forgotpassword/ForgotPasswordScreen.kt`: tela de recuperar senha.
- `forgotpassword/ForgotPasswordModelView.kt`: ViewModel da recuperacao.
- `UserSession.kt`: guarda dados do usuario logado em memoria, como `userId` e `userName`.

## Menu principal

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/menu`

- `MenuScreen.kt`: tela principal depois do login. Contem drawer lateral e barra inferior.
- `MenuViewModel.kt`: carrega localizacao atual e verifica se existe viagem em andamento.

No menu lateral ficam atalhos para:

- Nova Viagem
- Minhas Viagens
- Roteiro com IA
- Relatorio
- Sobre
- Sair

Na barra inferior ha atalhos como fotos e relatorio.

## Viagens

### Nova viagem

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/newtrip`

- `NewTripScreen.kt`: formulario para criar uma viagem.
- `NewTripViewModel.kt`: valida destino, datas, tipo e orcamento, depois salva no banco.

Campos principais:

- destino
- tipo (`Lazer` ou `Negocios`)
- data de inicio
- data de fim
- orcamento

### Minhas viagens

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/mytrips`

- `MyTripsScreen.kt`: lista as viagens do usuario.
- `MyTripsViewModel.kt`: busca, atualiza e exclui viagens.

Recursos:

- listar viagens cadastradas;
- editar viagem com clique longo;
- excluir por gesto horizontal;
- mostrar orcamento formatado.

## Roteiros com IA

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/itinerary`

- `ItineraryScreen.kt`: tela para gerar roteiro com IA a partir das viagens cadastradas.
- `ItineraryViewModel.kt`: carrega viagens, chama o repositorio de IA, salva e abre roteiros salvos.

Como funciona:

1. O usuario cria uma viagem.
2. Entra em `Roteiro com IA`.
3. Escolhe uma viagem salva.
4. O app gera um roteiro usando destino, datas, tipo, interesses e orcamento.
5. O usuario pode salvar o roteiro.
6. Roteiros salvos ficam em `SharedPreferences` com chave por usuario/viagem.

Importante: os roteiros salvos nao estao no Room; estao em `SharedPreferences` chamado `saved_itineraries`.

## Relatorio

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/report`

- `ReportScreen.kt`: tela de relatorio.
- `ReportViewModel.kt`: carrega viagens do usuario para gerar resumo.

O relatorio usa as viagens cadastradas para mostrar:

- total de viagens;
- orcamento total;
- quantidade de viagens de lazer e negocios;
- media de orcamento por viagem;
- maior orcamento;
- lista das viagens cadastradas.

## Fotos

Pasta: `app/src/main/java/com/senac/travelapp/ui/screen/login/photos`

- `PhotoScreen.kt`: tela de fotos de uma viagem.
- `PhotoViewModel.kt`: gerencia fotos associadas a uma viagem.

A rota de fotos recebe `tripId`:

```text
photos/{tripId}
```

## Banco de dados local

Pasta: `app/src/main/java/com/senac/travelapp/data/local`

- `AppDatabase.kt`: banco Room principal.
- `dao/UserDao.kt`: operacoes de usuario.
- `dao/TripDao.kt`: operacoes de viagens.
- `dao/PhotoDao.kt`: operacoes de fotos.
- `entity/UserEntity.kt`: tabela de usuarios.
- `entity/TripEntity.kt`: tabela de viagens.
- `entity/PhotoEntity.kt`: tabela de fotos.

Banco usado:

```text
travelapp.db
```

Entidades atuais:

- `UserEntity`
- `TripEntity`
- `PhotoEntity`

## Repositorios

Pasta: `app/src/main/java/com/senac/travelapp/data/repository`

- `UserRepository.kt`: cadastro/login de usuarios.
- `TripRepository.kt`: criar, listar, atualizar e excluir viagens.
- `PhotoRepository.kt`: salvar/listar fotos.
- `LocationRepository.kt`: pega localizacao/cidade.
- `ItineraryRepository.kt`: gera roteiro usando IA.

Os ViewModels chamam os repositories. Os repositories conversam com Room ou APIs externas.

## APIs externas e IA

Pasta: `app/src/main/java/com/senac/travelapp/data/remote`

- `RetrofitClient.kt`: configura Retrofit e OkHttp.
- `GeminiApiService.kt`: chamada para Gemini.
- `OpenRouterApiService.kt`: chamada para OpenRouter.
- `dto/InteractionRequest.kt`: DTOs do Gemini.
- `dto/InteractionResponse.kt`: resposta do Gemini.
- `dto/OpenRouterChat.kt`: request/response do OpenRouter.

Fluxo da IA em `ItineraryRepository.kt`:

1. Tenta gerar com Gemini.
2. Se Gemini falhar, tenta OpenRouter.
3. OpenRouter usa modelos gratuitos configurados no repository.

Chaves:

- `GEMINI_API_KEY` em `local.properties`.
- `OPENROUTER_API_KEY` em `local.properties`.

Essas chaves entram no app via `BuildConfig`, configurado em `app/build.gradle.kts`.

## Utilitarios

- `MaskUtils.kt`: funcoes para mascara de telefone, moeda e conversao decimal.
- `UserSession.kt`: sessao simples em memoria do usuario logado.

## Onde mexer para cada coisa

- Mudar cor do app: `ui/theme/Color.kt`.
- Mudar tema global/status bar: `ui/theme/Theme.kt`.
- Mudar nome do app: `res/values/strings.xml`.
- Mudar rotas: `ui/navigation/Screen.kt` e `AppNavigation.kt`.
- Adicionar item no menu: `ui/screen/login/menu/MenuScreen.kt`.
- Mudar formulario de nova viagem: `newtrip/NewTripScreen.kt` e `NewTripViewModel.kt`.
- Mudar lista de viagens: `mytrips/MyTripsScreen.kt`.
- Mudar prompt da IA: `data/repository/ItineraryRepository.kt`.
- Mudar modelos Gemini/OpenRouter: `data/repository/ItineraryRepository.kt`.
- Mudar relatorio: `report/ReportScreen.kt` e `ReportViewModel.kt`.
- Mudar banco/tabelas: `data/local/entity`, `data/local/dao` e `AppDatabase.kt`.

## Comando de build

No Windows/WSL, o build que tem funcionado e:

```bash
cmd.exe /C gradlew.bat assembleDebug
```

Se o Android Studio reclamar de sincronizacao, confira:

- `gradle/libs.versions.toml`
- `app/build.gradle.kts`
- `local.properties`

## Observacoes importantes

- O app ainda usa `applicationId = "com.senac.travelapp"`. Isso e tecnico e nao precisa ser igual ao nome visual `vounarea`.
- Varios ViewModels criam o Room diretamente. Funciona, mas em um projeto maior seria melhor centralizar isso com injeção de dependencias ou um provider unico.
- Roteiros salvos hoje ficam em `SharedPreferences`; se precisar sincronizar/exportar/relacionar melhor, vale criar uma tabela Room `ItineraryEntity`.
- `local.properties` contem chaves sensiveis e nao deve ser enviado para repositorio.

## Banco de dados em detalhes

O app usa Room como banco local SQLite. A configuracao central fica em:

```text
app/src/main/java/com/senac/travelapp/data/local/AppDatabase.kt
```

O banco se chama:

```text
travelapp.db
```

A versao atual do banco e:

```kotlin
version = 2
```

As tabelas registradas no Room sao:

```kotlin
entities = [UserEntity::class, TripEntity::class, PhotoEntity::class]
```

### Tabela `users`

Arquivo:

```text
app/src/main/java/com/senac/travelapp/data/local/entity/UserEntity.kt
```

Definicao:

```kotlin
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val password: String
)
```

Campos:

- `id`: chave primaria, gerada automaticamente.
- `name`: nome do usuario.
- `email`: email usado no login.
- `phone`: telefone do usuario.
- `password`: senha salva localmente.

DAO:

```text
app/src/main/java/com/senac/travelapp/data/local/dao/UserDao.kt
```

Funcoes/queries:

```kotlin
@Insert
suspend fun insert(user: UserEntity)
```

Insere um usuario novo.

```kotlin
@Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
suspend fun login(email: String, password: String): UserEntity?
```

Busca usuario pelo email e senha para login.

```kotlin
@Query("SELECT * FROM users WHERE email = :email LIMIT 1")
suspend fun findByEmail(email: String): UserEntity?
```

Verifica se ja existe usuario com aquele email.

Repository que chama esse DAO:

```text
app/src/main/java/com/senac/travelapp/data/repository/UserRepository.kt
```

ViewModels que usam usuario:

- `RegisterViewModel.kt`: cadastra usuario.
- `LoginViewModel.kt`: faz login.

Fluxo do cadastro:

```text
RegisterScreen -> RegisterViewModel -> UserRepository -> UserDao.insert -> tabela users
```

Fluxo do login:

```text
LoginScreen -> LoginViewModel -> UserRepository -> UserDao.login -> tabela users
```

Quando o login da certo, o app guarda temporariamente o usuario em:

```text
UserSession.kt
```

Com:

```kotlin
UserSession.userId
UserSession.userName
```

### Tabela `trips`

Arquivo:

```text
app/src/main/java/com/senac/travelapp/data/local/entity/TripEntity.kt
```

Definicao:

```kotlin
@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val destination: String,
    val type: String,
    val startDate: String,
    val endDate: String,
    val budget: Double,
    val userId: Int
)
```

Campos:

- `id`: chave primaria da viagem.
- `destination`: destino da viagem.
- `type`: tipo da viagem, normalmente `Lazer` ou `Negocios`.
- `startDate`: data inicial em texto.
- `endDate`: data final em texto.
- `budget`: orcamento da viagem em `Double`.
- `userId`: id do usuario dono da viagem.

Observacao: `userId` liga a viagem ao usuario, mas nao existe uma anotacao `@ForeignKey` declarada. A ligacao e feita manualmente pelas queries.

DAO:

```text
app/src/main/java/com/senac/travelapp/data/local/dao/TripDao.kt
```

Funcoes/queries:

```kotlin
@Insert
suspend fun insert(trip: TripEntity)
```

Cria uma nova viagem.

```kotlin
@Update
suspend fun update(trip: TripEntity)
```

Atualiza uma viagem existente.

```kotlin
@Delete
suspend fun delete(trip: TripEntity)
```

Remove uma viagem.

```kotlin
@Query("SELECT * FROM trips WHERE userId = :userId")
suspend fun getTripsByUser(userId: Int): List<TripEntity>
```

Lista todas as viagens de um usuario.

```kotlin
@Query("""
    SELECT * FROM trips 
    WHERE userId = :userId 
    AND LOWER(destination) LIKE LOWER('%' || :city || '%')
    LIMIT 1
""")
suspend fun findTripByCityAndUser(userId: Int, city: String): TripEntity?
```

Procura uma viagem do usuario pelo nome da cidade/destino. Isso e usado para detectar viagem em andamento com base na localizacao.

Repository que chama esse DAO:

```text
app/src/main/java/com/senac/travelapp/data/repository/TripRepository.kt
```

ViewModels que usam viagens:

- `NewTripViewModel.kt`: cria viagem.
- `MyTripsViewModel.kt`: lista, edita e exclui viagens.
- `MenuViewModel.kt`: verifica viagem em andamento pela cidade atual.
- `ItineraryViewModel.kt`: lista viagens para gerar roteiro.
- `ReportViewModel.kt`: lista viagens para gerar relatorio.

Fluxo para criar viagem:

```text
NewTripScreen -> NewTripViewModel -> TripRepository.insert -> TripDao.insert -> tabela trips
```

Fluxo para listar minhas viagens:

```text
MyTripsScreen -> MyTripsViewModel -> TripRepository.getTripsByUser -> TripDao.getTripsByUser -> tabela trips
```

Fluxo para gerar roteiro:

```text
ItineraryScreen -> ItineraryViewModel -> TripRepository.getTripsByUser -> TripDao.getTripsByUser -> tabela trips
```

Depois que escolhe uma viagem, o app manda os dados da viagem para `ItineraryRepository`, que chama Gemini/OpenRouter.

Fluxo para relatorio:

```text
ReportScreen -> ReportViewModel -> TripRepository.getTripsByUser -> TripDao.getTripsByUser -> tabela trips
```

### Tabela `photos`

Arquivo:

```text
app/src/main/java/com/senac/travelapp/data/local/entity/PhotoEntity.kt
```

Definicao:

```kotlin
@Entity(tableName = "photos")
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tripId: Int,
    val filePath: String,
    val createdAt: Long = System.currentTimeMillis()
)
```

Campos:

- `id`: chave primaria da foto.
- `tripId`: id da viagem relacionada.
- `filePath`: caminho local do arquivo da foto.
- `createdAt`: timestamp de criacao.

Observacao: `tripId` liga a foto a viagem, mas tambem nao existe `@ForeignKey` declarada. A associacao e feita pela query.

DAO:

```text
app/src/main/java/com/senac/travelapp/data/local/dao/PhotoDao.kt
```

Funcoes/queries:

```kotlin
@Insert
suspend fun insert(photo: PhotoEntity)
```

Salva uma foto no banco.

```kotlin
@Delete
suspend fun delete(photo: PhotoEntity)
```

Remove uma foto do banco.

```kotlin
@Query("SELECT * FROM photos WHERE tripId = :tripId ORDER BY createdAt DESC")
suspend fun getPhotosByTrip(tripId: Int): List<PhotoEntity>
```

Lista fotos de uma viagem, da mais recente para a mais antiga.

Repository que chama esse DAO:

```text
app/src/main/java/com/senac/travelapp/data/repository/PhotoRepository.kt
```

ViewModel que usa fotos:

- `PhotoViewModel.kt`

Fluxo das fotos:

```text
PhotoScreen -> PhotoViewModel -> PhotoRepository -> PhotoDao -> tabela photos
```

### Onde os DAOs entram no AppDatabase

Arquivo:

```text
AppDatabase.kt
```

Trecho principal:

```kotlin
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tripDao(): TripDao
    abstract fun photoDao(): PhotoDao
}
```

Isso permite que os ViewModels criem o banco e acessem cada DAO assim:

```kotlin
val db = Room.databaseBuilder(
    application,
    AppDatabase::class.java,
    "travelapp.db"
).fallbackToDestructiveMigration(dropAllTables = true).build()

val repository = TripRepository(db.tripDao())
```

### Pontos importantes sobre o banco atual

1. O banco e local no aparelho. Nao existe backend remoto para usuarios/viagens/fotos.
2. O login e local, usando a tabela `users`.
3. As viagens sao filtradas por `UserSession.userId`.
4. Fotos sao ligadas a viagem por `tripId`.
5. Roteiros salvos nao estao em tabela Room. Eles ficam em `SharedPreferences`.
6. Muitos ViewModels usam `fallbackToDestructiveMigration(dropAllTables = true)`. Isso pode apagar tabelas se a versao do banco mudar sem migracao. Para um app final, o correto seria criar migrations.

### Roteiros salvos: fora do Room

Os roteiros salvos ficam aqui:

```text
ItineraryViewModel.kt
```

Ele usa:

```kotlin
application.getSharedPreferences("saved_itineraries", Context.MODE_PRIVATE)
```

A chave usada para salvar e:

```kotlin
"trip_${UserSession.userId}_$tripId"
```

Ou seja:

- cada roteiro salvo pertence a um usuario;
- cada roteiro salvo pertence a uma viagem;
- o texto do roteiro fica salvo como `String` no `SharedPreferences`.

Fluxo para salvar roteiro:

```text
ItineraryScreen -> ItineraryViewModel.saveCurrentItinerary -> SharedPreferences saved_itineraries
```

Fluxo para abrir roteiro salvo:

```text
ItineraryScreen -> ItineraryViewModel.openSavedItinerary -> SharedPreferences saved_itineraries
```

Se no futuro quiser que roteiro salvo apareca em relatorio, seja exportado ou fique mais organizado, o ideal e criar uma tabela nova, por exemplo:

```kotlin
@Entity(tableName = "itineraries")
data class ItineraryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val userId: Int,
    val content: String,
    val createdAt: Long
)
```
