# 🎵 Audio Player 2 - Modern Music Player

Um player de áudio moderno e elegante para Android, desenvolvido com **Kotlin** e **Jetpack Compose**.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-1.0.0-green.svg)](https://developer.android.com/jetpack/compose)

---

## ✨ Funcionalidades

### Player de Música
- ▶️ **Controles completos**: Play, Pause, Próxima, Anterior
- 🎚️ **Barra de progresso interativa**: Permite navegar para qualquer ponto da música
- 🔊 **Controle de volume** integrado
- 🔀 **Shuffle**: Reprodução aleatória
- 🔁 **Repeat**: Modos de repetição (Off, All, One)
- 🎨 **Visualização de waveform**: Animação visual durante a reprodução

### Biblioteca Musical
- 🎵 **Músicas**: Lista completa de todas as faixas do dispositivo
- 💿 **Álbuns**: Visualização agrupada por álbum com contagem de faixas
- 🎤 **Artistas**: Listagem de artistas com estatísticas
- 📁 **Pastas**: Organização por diretórios do sistema de arquivos

### Interface
- 🌙 **Tema escuro**: Design moderno baseado na imagem de referência
- 🎨 **Cores personalizáveis**: Destaque em rosa vibrante
- ✨ **Animações suaves**: Transições e efeitos visuais elegantes
- 📱 **Navegação fluida**: Transições entre telas com animações

## 🏗️ Arquitetura

O projeto segue os princípios da **Modern Android Development**:

### Camadas
```
📦 UI Layer (Compose Screens)
   ↓
📦 ViewModel Layer (State Management)
   ↓
📦 Repository Layer (Data Access)
   ↓
📦 Service Layer (Media Playback)
```

### Componentes Principais

- **Model**: `AudioTrack`, `AlbumInfo`, `ArtistInfo`
- **Repository**: `AudioRepository` - Busca áudios do dispositivo via MediaStore
- **Service**: `AudioPlayerService` - Serviço de reprodução com MediaSession
- **ViewModel**: `PlayerViewModel` - Gerencia estado e lógica do player
- **UI**: 
  - `LibraryScreen` - Tela da biblioteca com abas
  - `PlayerScreen` - Tela do player (Now Playing)
  - `AppNavigation` - Navegação entre telas

## 🛠️ Tecnologias

- **Linguagem**: Kotlin
- **UI Framework**: Jetpack Compose
- **Navegação**: Navigation Compose
- **Áudio**: Media3 (ExoPlayer)
- **Imagens**: Coil (Async Image Loader)
- **Arquitetura**: MVVM com Repository Pattern
- **Gerenciamento de Estado**: Kotlin Flow + StateFlow

## 📱 Permissões

O app requer as seguintes permissões:
- `READ_MEDIA_AUDIO` (Android 13+) ou `READ_EXTERNAL_STORAGE` (Android 12-)
- `FOREGROUND_SERVICE` e `FOREGROUND_SERVICE_MEDIA_PLAYBACK`

##  Design

- Fundo escuro (#1A1A1A)
- Cor de destaque rosa (#FF5C78)
- Botão play central com efeito de glow
- Visualização de waveform animada
- Tipografia moderna e limpa

## 📂 Estrutura do Projeto

```
app/src/main/java/com/example/audioplayer2/
├── model/          # Modelos de dados
├── navigation/     # Navegação
├── repository/     # Repositório de dados
├── service/        # Serviço de reprodução
├── ui/
│   ├── screens/    # Telas Compose
│   └── theme/      # Tema e cores
└── viewmodel/      # ViewModels
```

## 🚀 Como Usar

1. **Instale o app** no seu dispositivo Android
2. **Conceda as permissões** de acesso ao armazenamento
3. **Navegue pela biblioteca** usando as abas (Músicas, Álbuns, Artistas, Pastas)
4. **Toque em uma música** para iniciar a reprodução
5. **Deslize para cima** ou acesse o player para controles completos
6. **Use os controles**:
   - Botão central: Play/Pause
   - Botões laterais: Próxima/Anterior
   - Barra de progresso: Navegar na música
   - Slider inferior: Controle de volume

## 🔧 Build

Para compilar o projeto:

```bash
./gradlew assembleDebug
```

Para executar os testes:

```bash
./gradlew test
```

## 📸 Screenshots

O app apresenta:
- **Tela da Biblioteca**: Lista organizada com divisões por categoria
- **Tela do Player**: Interface elegante com capa do álbum, controles e waveform

## 🎯 Funcionalidades Futuras

- [ ] Suporte a playlists personalizadas
- [ ] Equalizador de áudio
- [ ] Busca de letras de músicas
- [ ] Integração com serviços de streaming
- [ ] Modo de economia de bateria
- [ ] Suporte a casting para dispositivos Bluetooth

## 🤝 Contribuindo

Contribuições são sempre bem-vindas! Veja o [CONTRIBUTING.md](CONTRIBUTING.md) para detalhes.

1. Faça um **fork** do projeto
2. Crie sua branch da feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um **Pull Request**

## 📄 Licença

Este projeto está sob a Licença MIT - veja o arquivo [LICENSE](LICENSE) para detalhes.

---

**Desenvolvido com ❤️ usando Jetpack Compose**
