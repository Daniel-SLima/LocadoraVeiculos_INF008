# Sistema de Locadora de Veículos - INF008
## Disciplina: INF008 - Programação Orientada a Objetos

### Professor: Sandro Santos Andrade

### Alunos:
#### Daniel Santana Lima
#### Jonathas Gabriel Ferreira

### Precisa ter instalado:
#### Java JDK 25
#### Maven
#### Docker & Docker Compose

### Como rodar o nosso projeto:
Como nosso sistema usa arquitetura Microkernel, os plugins (carros e relatórios) são arquivos separados carregados dinamicamente. Por isso, a ordem dos comandos abaixo é importante.

### 1. Subir o Banco de Dados:
Na pasta raiz do projeto, rode o comando do Docker.

```docker-compose up -d```

Obs.: Espere uns 30 segundos depois do comando para garantir que o MariaDB inicializou e criou as tabelas certinho.

### 2. Gerar os Plugins:
O comando abaixo vai compilar o código e gerar os arquivos .jar dentro da pasta target/plugins. Sem isso, o sistema não acha os carros.

```mvn clean package```

### 3. Abrir o Sistema
Com o build feito, é só rodar:

```mvn javafx:run```

### Testando a Remoção Física:

Garanta que você já rodou o mvn clean package uma vez.

Vá até a pasta target/plugins no seu computador.

Apague um arquivo (SUVPlugin-SUV.jar ou o de Relatório).

Rode o sistema de novo apenas com o comando ```mvn javafx:run```.

Tente usar a função que você deletou. O sistema vai mostrar um alerta visual avisando que o plugin sumiu, mas o resto vai continuar funcionando normalmente.

### Vídeo Explicativo
Gravamos um vídeo rápido mostrando a arquitetura, as decisões de código

https://youtu.be/dRCPB1eNYs8