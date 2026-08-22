# FirebaseCrud

Aplicativo Android desenvolvido em Kotlin para praticar operações CRUD com Firebase Cloud Firestore. O sistema permite cadastrar e gerenciar funcionários e setores.

## Funcionalidades

### Funcionários

- cadastrar funcionário;
- listar nomes cadastrados;
- visualizar nome, e-mail e cargo;
- editar dados;
- excluir com confirmação.

Os documentos são salvos na coleção `funcionarios` com os campos `nome`, `email` e `cargo`.

### Setores

- cadastrar setor;
- listar setores;
- visualizar nome, sigla e descrição;
- editar informações;
- excluir com confirmação.

Os documentos são salvos na coleção `setores` com os campos `nome`, `sigla` e `desc`.

## Fluxo do aplicativo

```text
MainActivity
	├── Cadastro de funcionário
	├── Lista de funcionários
	└── Cadastro de setor
			 └── Lista de setores
```

As listas usam `ListView`. Um toque em um item abre as opções de detalhes ou alteração; um toque longo inicia a confirmação de exclusão.

## Tecnologias

- Kotlin;
- Android SDK;
- Firebase Cloud Firestore;
- AndroidX Core KTX, AppCompat e Activity;
- Material Components;
- ConstraintLayout;
- Gradle Kotlin DSL;
- JUnit e Espresso.

## Estrutura do projeto

```text
FirebaseCrud/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/firebase2/
│       │   │   ├── MainActivity.kt       # Cadastro de funcionários
│       │   │   ├── TelaListaFunc.kt      # Lista e CRUD de funcionários
│       │   │   ├── CadSetor.kt            # Cadastro de setores
│       │   │   ├── TelaListaSet.kt        # Lista e CRUD de setores
│       │   │   ├── Funcionario.kt        # Modelo de funcionário
│       │   │   └── Setor.kt               # Modelo de setor
│       │   └── res/layout/                # Layouts das telas e diálogos
│       ├── test/                          # Testes unitários
│       └── androidTest/                   # Testes instrumentados
└── README.md
```

## Requisitos

- Android Studio;
- Android SDK com compileSdk 36;
- JDK compatível com Java 11;
- dispositivo ou emulador com Android 7.0 (API 24) ou superior;
- projeto Firebase com Cloud Firestore habilitado.

Configuração principal:

```text
Namespace: com.example.firebase2
Application ID: com.example.firebase2
Min SDK: 24
Target SDK: 36
Versão: 1.0 (versionCode 1)
```

## Configuração do Firebase

O arquivo `app/google-services.json` vincula o aplicativo ao projeto Firebase. Para configurar uma nova instalação:

1. Crie ou selecione um projeto no Firebase Console.
2. Adicione um aplicativo Android com o package `com.example.firebase2`.
3. Baixe o `google-services.json`.
4. Coloque o arquivo dentro de `app/`.
5. Habilite o Cloud Firestore.
6. Configure as regras de segurança do Firestore para o ambiente desejado.

O aplicativo usa `Firebase.firestore` diretamente e não possui backend próprio.

## Como executar

1. Abra a pasta `FirebaseCrud` no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Confirme a configuração do Firebase e do arquivo `google-services.json`.
4. Conecte um dispositivo Android ou inicie um emulador com API 24 ou superior.
5. Execute a configuração `app` pelo botão **Run**.

Também é possível gerar o APK de debug pelo terminal.

### Windows

```powershell
.\gradlew.bat assembleDebug
```

### Linux ou macOS

```bash
./gradlew assembleDebug
```

O APK será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Testes

Testes unitários:

```bash
./gradlew test
```

Testes instrumentados:

```bash
./gradlew connectedAndroidTest
```

No Windows, use `./gradlew.bat` no lugar de `./gradlew`.

## Observações

- Os dados são persistidos no Cloud Firestore e dependem de conexão com a internet.
- O aplicativo não implementa autenticação de usuários.
- As regras atuais de segurança devem ser configuradas no Firebase Console.
- Os modelos `Funcionario` e `Setor` possuem campos adicionais opcionais (`senha` e `id`), mas o cadastro atual grava apenas os campos usados nas telas.
- Não publique credenciais ou configurações de Firebase fora do contexto apropriado; revise as regras do Firestore antes de disponibilizar o app.

## Objetivo

Praticar desenvolvimento Android com Kotlin, navegação entre Activities, `ListView`, diálogos de edição e operações de criação, leitura, atualização e exclusão no Firestore.
