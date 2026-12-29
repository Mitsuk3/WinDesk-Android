# WinDesk Android — V0.4.0

Launcher Android em paisagem com desktop, menu Iniciar, barra de tarefas e aplicativos internos redesenhados com linguagem visual do Windows 11, inspirado nos dois vídeos enviados.

## O que entrou na V0.4.0

- Tela de bloqueio visual no estilo Windows 11, com wallpaper, relógio, data e usuário local.
- Autenticação para desbloquear o WinDesk usando o `BiometricPrompt` do Android: biometria forte ou credencial do dispositivo (PIN, padrão ou senha) em Android 11 ou superior.
- Em versões antigas, o fluxo oferece biometria e encaminha a opção de credencial para a tela de confirmação do Android.
- Botão de bloqueio na barra de tarefas, no Menu Iniciar e no painel rápido.
- Configuração para ativar/desativar a tela de bloqueio do WinDesk e pré-visualizá-la.
- O app não lê, recebe nem armazena PIN, padrão, senha ou dados biométricos.

## Recursos mantidos da V0.3.0

- Área de trabalho horizontal, wallpaper azul, atalhos no estilo Windows e barra de tarefas centralizada.
- Menu Iniciar com pesquisa e grade de aplicativos instalados.
- Toque longo em um aplicativo no Menu Iniciar para fixar/desafixar na área de trabalho.
- Janelas internas móveis, minimizáveis, maximizáveis e fecháveis.
- Explorador de Arquivos no padrão visual do Windows, com “Este PC” e unidade “Armazenamento interno (C:)”.
- Navegação pelas pastas reais do armazenamento compartilhado do telefone: DCIM, Download, Documents, Pictures, Music, Movies, Android/media e outras pastas visíveis.
- Abertura de arquivos com os aplicativos Android compatíveis; compartilhar, renomear, excluir e criar pastas.
- Navegador interno baseado em WebView, com barra de endereço e botões voltar/avançar/atualizar.
- Configurações do WinDesk com ação para escolher o WinDesk como tela inicial padrão do Android.
- Tentativa de abrir aplicativos Android externos em janelas flutuantes via ActivityOptions, como best-effort.

## Acesso ao armazenamento do telefone

O Explorador usa a permissão especial **Gerenciar todos os arquivos** do Android 11 ou superior (`MANAGE_EXTERNAL_STORAGE`). Na primeira utilização, toque em **Permitir acesso ao armazenamento** e ative a autorização do WinDesk na tela do Android. Essa permissão é necessária para que “Este PC” mostre o armazenamento interno em formato de unidade, como no vídeo de referência.

- O acesso é local no próprio telefone: o ícone “Este PC” do desktop do WinDesk abre o armazenamento do POCO X7.
- O Android ainda bloqueia diretórios privados de outros aplicativos, especialmente `Android/data` e `Android/obb`, em versões recentes.
- Em Android 8–10, a aplicação solicita as permissões antigas de leitura/gravação.
- A permissão é especial e explícita; o WinDesk não a ativa silenciosamente.
- A permissão ampla de arquivos pode ter restrições para publicação na Google Play. Esta compilação é preparada para instalação e testes diretos (sideload).

## Substituir a tela inicial do celular

O aplicativo declara os intents `HOME` e `DEFAULT`. Em **Configurações do WinDesk → Sistema → Substituir a tela inicial do celular → Escolher**, o Android abre a confirmação de app HOME. Escolha WinDesk para que o botão Home volte ao desktop. O Android continua controlando a tela de bloqueio nativa, notificações e barra de status. A tela Windows do WinDesk é uma proteção da sessão do launcher; ela usa o diálogo seguro de autenticação do Android, mas não substitui o Keyguard do aparelho nem bloqueia os outros aplicativos. Para bloquear todo o telefone, use o botão físico de energia ou o comando de bloqueio do próprio Android.

## Janelas flutuantes de aplicativos Android

Em **Configurações → Multitarefa**, a tentativa automática fica ativada por padrão. O WinDesk solicita limites menores usando `ActivityOptions.setLaunchBounds()` em dispositivos com suporte público freeform e tenta o mesmo em dispositivos Xiaomi/POCO. O HyperOS pode ignorar o pedido. Ative também, no POCO X7, as opções de desenvolvedor que aparecem em **Gerenciamento de janelas**: “Forçar atividades a serem redimensionáveis” e “Ativar recursos não redimensionáveis em várias janelas”. Isso aumenta a compatibilidade, mas não obriga todos os aplicativos a funcionar em janela.

## Gerar APK pelo GitHub

1. Crie um repositório vazio em https://github.com/new.
2. Envie o conteúdo desta pasta para a raiz do repositório, preservando `.github/workflows/android-build.yml`.
3. Abra a aba **Actions**. O workflow **Build WinDesk Android APK** compila `app-debug.apk`.
4. Abra a execução concluída e baixe o artefato `WinDesk-Android-v0.4.0-debug-apk`.
5. Extraia o ZIP do artefato e instale `app-debug.apk` no POCO X7.

## Compilação local

Requisitos: JDK 17, Android SDK 35 e Gradle 8.9.

```bash
gradle --no-daemon :app:assembleDebug
```

APK de saída: `app/build/outputs/apk/debug/app-debug.apk`.

## Identificadores

- Nome: WinDesk
- Pacote: `com.mitsuk3.windesk`
- Versão: `0.4.0`
- minSdk: 26
- targetSdk: 35


## Usar a tela de bloqueio Windows + Android

1. Configure um PIN, padrão ou senha em Configurações do Android → Segurança/Bloqueio de tela. Cadastre biometria no próprio Android caso queira usá-la.
2. No WinDesk, abra Configurações → Tela de bloqueio e deixe a opção ativada.
3. Para bloquear a sessão do launcher, use o cadeado na barra de tarefas, o cadeado do Menu Iniciar ou o botão no painel rápido.
4. A tela visual do WinDesk mostra hora, data, wallpaper e perfil. Toque em **Desbloquear**.
5. O Android abre o `BiometricPrompt`, que verifica a biometria forte ou permite usar a credencial do aparelho. Após a confirmação bem-sucedida, o WinDesk retorna à área de trabalho. Se cancelar ou falhar, a sessão permanece bloqueada.

**Limite de segurança:** a tela visual é um bloqueio da sessão do WinDesk, não uma nova tela de bloqueio do sistema. O PIN/biometria são confirmados pelo Android, nunca digitados dentro do WinDesk. A proteção global do telefone continua sendo a tela de bloqueio nativa do HyperOS.
