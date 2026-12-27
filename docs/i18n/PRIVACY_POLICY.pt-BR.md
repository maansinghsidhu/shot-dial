# Política de Privacidade do ShotDial

**Data de Vigência:** Dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço Registrado:** 89 Queens Head Road, Birmingham, UK  
**E-mail de Contato / Cobrança:** maanindersinghsidhu@gmail.com  
**Telefone:** +447821354276

## 1. Armazenamento Local e Foco Offline
O ShotDial é construído com foco offline-first. Seu cofre de grãos, registros de extração, cálculos TDS/EY, calibrações de mós e preferências são armazenados localmente no dispositivo usando Android Room e DataStore. Recursos principais não exigem conta nem internet.

## 2. Sincronização em Nuvem Opcional e Autenticação Google
Se você optar explicitamente por entrar com o Google nas Preferências do Studio (`OPTIONAL CLOUD VAULT SYNC`), o ShotDial se autentica via Google Credential Manager e Firebase Identity Platform isolado (`shot-dial-8qdbo`). Apenas seus perfis de grãos, calibrações e logs de shots são sincronizados no seu documento privado no Cloud Firestore (`shot-dial`). Você pode sair a qualquer momento e continuar usando o ShotDial 100% localmente.

## 3. Scanner IA de Rótulos de Café
Ao tocar em **Escanear Foto do Pacote** no desbloqueio Pro, a imagem selecionada é transmitida com segurança para o Firebase AI Logic (Gemini 2.5 Flash) exclusivamente para extrair torrefador, origem, processo, data de torra, altitude e notas de prova. Não ocorre acesso contínuo à câmera ou coleta em segundo plano.

## 4. Pagamentos e Google Play Billing
Assinaturas e desbloqueios Pro vitalícios são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena dados de cartão de pagamento.

## 5. Exportações e Controle do Usuário
Você pode exportar seus logs de extração e cofre de grãos a cada momento como CSV, backup JSON, cartões de receita em Markdown ou folhas SOP em PDF, ou excluir itens individualmente no app.

## 6. Contato
Para dúvidas de privacidade ou exclusão de dados, entre em contato com **maanindersinghsidhu@gmail.com**.