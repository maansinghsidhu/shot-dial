import os
import xml.etree.ElementTree as ET

BASE_DIR = r"D:\App Factory\apps\shot-dial"

# Supported languages with their Android values qualifier, fastlane folder, and doc lang code
LOCALES = [
    {"code": "es", "android": "values-es", "fastlane": "es-ES"},
    {"code": "pt-BR", "android": "values-pt-rBR", "fastlane": "pt-BR"},
    {"code": "fr", "android": "values-fr", "fastlane": "fr-FR"},
    {"code": "de", "android": "values-de", "fastlane": "de-DE"},
    {"code": "it", "android": "values-it", "fastlane": "it-IT"},
    {"code": "ja", "android": "values-ja", "fastlane": "ja-JP"},
    {"code": "ko", "android": "values-ko", "fastlane": "ko-KR"},
    {"code": "zh-CN", "android": "values-zh-rCN", "fastlane": "zh-CN"},
    {"code": "hi", "android": "values-hi", "fastlane": "hi-IN"},
    {"code": "id", "android": "values-in", "fastlane": "id"},
    {"code": "tr", "android": "values-tr", "fastlane": "tr-TR"},
    {"code": "ar", "android": "values-ar", "fastlane": "ar"},
]

TRANSLATIONS = {
    "es": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratorio de Extracción Cuarto Oscuro &amp; Micras",
        "qs_tile_label": "Temporizador ShotDial",
        "qs_tile_subtitle": "Cronógrafo Espresso",
        "widget_label": "Café Activo ShotDial",
        "widget_description": "Muestra tu grano activo, edad de tueste y objetivo calibrado de molienda en clics/micras.",
        "shortcut_timer_short": "Cronómetro",
        "shortcut_timer_long": "Iniciar cronómetro de espresso instantáneo",
        "shortcut_compass_short": "Brújula EY",
        "shortcut_compass_long": "Abrir Brújula de Extracción 2D",
        "nav_timer": "Cronómetro",
        "nav_compass": "Brújula",
        "nav_grinder": "Molinillo",
        "nav_vault": "Bóveda",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Iniciar Extracción",
        "btn_stop_shot": "Detener",
        "btn_resume_shot": "Reanudar",
        "btn_mark_first_drop": "Primera Gota",
        "btn_next_pour": "Siguiente Vertido",
        "btn_reset": "Restablecer",
        "btn_log_shot_and_compass": "Registrar Shot &amp; Abrir Brújula",
        "cd_pro_status": "Estado ShotDial Pro",
        "cd_open_settings": "Abrir Preferencias de Estudio",
        "badge_pro_active": "PRO",
        "badge_go_pro": "HAZTE PRO",
        "timer_label_dose": "DOSIS",
        "timer_label_target_yield": "RENDIMIENTO OBJETIVO",
        "timer_label_temp": "TEMP",
        "timer_pre_infusion_fmt": "Preinfusión: %1$s",
        "timer_first_drop_fmt": "Primera gota: %1$s",
        "compass_strong": "FUERTE",
        "compass_weak": "SUAVE",
        "compass_sour": "ÁCIDO",
        "compass_bitter": "AMARGO",
        "compass_label_ey": "RENDIMIENTO DE EXTRACCIÓN",
        "compass_label_ratio": "RATIO DE EXTRACCIÓN",
        "compass_label_tds": "FUERZA TDS",
        "compass_apply_micron_fmt": "Aplicar %1$s µm al Molinillo Activo",
        "compass_formula": "EY = (TDS% × Bebida) / Dosis",
        "compass_input_dose": "Dosis (g)",
        "compass_input_yield": "Rendimiento (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "Resolver EY &amp; Graficar Brújula",
        "grinder_active_section": "PERFIL DE MUELA ACTIVO",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Compensar %1$s µm por Edad de Tueste",
        "grinder_clicks_fmt": "%1$s clics",
        "grinder_particle_target_fmt": "Objetivo de partícula %1$d µm",
        "grinder_translator_title": "TRADUCTOR DE PASOS DE MUELA",
        "grinder_translator_badge": "1:1 Gratis · Matriz Pro",
        "grinder_translator_row_fmt": "%1$s clics (%2$d µm)",
        "grinder_equivalent_fmt": "Equivalente %1$s: %2$s clics (%3$d µm)",
        "grinder_unlock_matrix_btn": "Desbloquear Matriz Completa de 6 Molinillos (Pro)",
        "degas_header": "DESGASIFICACIÓN CO2 &amp; VENTANA ÓPTIMA",
        "degas_day_fmt": "Día %1$d (%2$s)",
        "degas_peak_fmt": "Pico %1$s-%2$dd",
        "vault_beans_header_fmt": "BÓVEDA DE CAFÉ (%1$d)",
        "vault_add_bean_btn": "Añadir Grano",
        "vault_export_header": "EXPORTACIÓN &amp; ESTUDIO SOP",
        "vault_export_csv": "Shots CSV",
        "vault_share_card": "Tarjeta de Receta",
        "vault_export_json": "Copia de Seguridad JSON",
        "vault_import_json": "Importar JSON",
        "vault_export_pdf_pro": "PDF SOP de Cafetería",
        "vault_export_pdf_locked": "PDF SOP (Pro)",
        "vault_logs_header_fmt": "REGISTROS DE SHOTS (%1$d)",
        "vault_no_shots_empty": "Aún no hay shots registrados. Extrae un shot en el Cronógrafo para registrar telemetría.",
        "vault_ai_title": "Escáner IA de Etiquetas (Gemini 2.5)",
        "vault_ai_pro_active": "PRO ACTIVO",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Extrae tostador, origen, proceso, fecha de tueste y micras iniciales de molienda desde cualquier foto.",
        "vault_ai_scanning": "Analizando etiqueta con Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Escanear Foto de Bolsa",
        "vault_ai_sample_scan": "Cargar Escaneo de Muestra",
        "vault_ai_notes_fmt": "Notas: %1$s",
        "vault_ai_save_bean": "Guardar Grano en Bóveda",
        "vault_ai_dismiss": "Descartar",
        "vault_bean_meta_fmt": "%1$dd desde tueste · %2$s · Objetivo %3$d µm",
        "vault_cd_delete_bean_fmt": "Eliminar %1$s",
        "vault_trend_header": "TENDENCIA HISTÓRICA DE EY%",
        "vault_unlock_pro": "Desbloquear Pro",
        "vault_trend_need_two": "Registra al menos 2 shots con TDS% para trazar tu curva de tendencia de extracción.",
        "vault_trend_pro_upsell": "Actualiza a ShotDial Pro para desbloquear analíticas históricas de EY% y archivado de múltiples granos.",
        "vault_cd_delete_shot": "Eliminar shot",
        "vault_dialog_add_bean_title": "Añadir Grano de Café",
        "vault_field_bean_name": "Nombre del Grano / Lote*",
        "vault_field_roaster": "Tostador",
        "vault_field_origin": "Origen",
        "vault_field_process": "Proceso",
        "vault_field_days": "Días",
        "vault_field_target_microns": "Micras Objetivo",
        "vault_field_notes": "Notas de Cata",
        "vault_dialog_save": "Guardar",
        "vault_dialog_cancel": "Cancelar",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Desbloquea escaneo IA de etiquetas (Gemini 2.5), sincronización en la nube, PDFs SOP y matriz de 6 molinillos.",
        "pro_highlight_ocr": "OCR de Etiquetas IA &amp; Extractor de Origen/Molienda",
        "pro_highlight_cloud": "Bóveda Cloud Multi-Dispositivo vía Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Hojas de SOP de Extracción Compartibles para Cafeterías",
        "pro_highlight_analytics": "Archivo ilimitado de granos &amp; gráficos de tendencia histórica EY%",
        "pro_pending_notice": "Tu compra de Google Play está pendiente. Pro se desbloqueará al confirmarse.",
        "pro_msg_play_unavailable": "La facturación de Google Play no está disponible en este dispositivo/build.",
        "pro_msg_canceled": "Compra cancelada.",
        "pro_msg_restored": "Derechos Pro restaurados.",
        "pro_msg_none_found": "No se encontraron compras activas de ShotDial Pro.",
        "pro_msg_error": "No se pudo procesar la solicitud de Google Play Billing.",
        "pro_plan_monthly": "Studio Mensual",
        "pro_plan_yearly": "Studio Anual · MEJOR VALOR",
        "pro_plan_lifetime": "Desbloqueo de Tostador de Por Vida",
        "pro_btn_active": "Activo",
        "pro_btn_select": "Seleccionar",
        "pro_restore_btn": "Restaurar Compras de Google Play",
        "pro_preview_title": "Modo Vista Previa Pro Offline",
        "pro_preview_subtitle": "Prueba las herramientas Pro localmente sin conexión",
        "pro_close_btn": "Cerrar",
        "settings_title": "Preferencias de Estudio &amp; Bóveda Cloud",
        "settings_cloud_header": "SINCRONIZACIÓN CLOUD OPCIONAL",
        "settings_signed_in_fmt": "Sesión iniciada: %1$s",
        "settings_offline_mode": "No ha iniciado sesión (modo local 100% offline activo)",
        "settings_sign_in_google": "Iniciar sesión con Google",
        "settings_syncing": "Sincronizando...",
        "settings_sync_now": "Sincronizar Bóveda Ahora",
        "settings_sign_out": "Cerrar Sesión",
        "settings_appearance_header": "APARIENCIA",
        "settings_dynamic_title": "Color Dinámico Material You",
        "settings_dynamic_subtitle": "Sustituir paleta Darkroom Studio con colores del fondo de pantalla",
        "settings_haptics_title": "Hápticos de Transición de Fase",
        "settings_haptics_subtitle": "Pulso táctil en fases de infusión, primera gota &amp; extracción",
        "settings_privacy_policy": "Política de Privacidad (Northfield Software LTD)",
        "settings_done_btn": "Listo",
        "widget_header": "SHOTDIAL // GRANO ACTIVO",
        "widget_roast_days_fmt": "TOSTE %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "pt-BR": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratório de Extração Darkroom &amp; Mícrons",
        "qs_tile_label": "Temporizador ShotDial",
        "qs_tile_subtitle": "Cronógrafo Espresso",
        "widget_label": "Grão Ativo ShotDial",
        "widget_description": "Exibe seu grão ativo, idade da torra e alvo calibrado de moagem em cliques/mícrons.",
        "shortcut_timer_short": "Cronômetro",
        "shortcut_timer_long": "Iniciar cronômetro de espresso instantâneo",
        "shortcut_compass_short": "Bússola EY",
        "shortcut_compass_long": "Abrir Bússola de Extração 2D",
        "nav_timer": "Cronômetro",
        "nav_compass": "Bússola",
        "nav_grinder": "Moedor",
        "nav_vault": "Cofre",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Iniciar Extração",
        "btn_stop_shot": "Parar",
        "btn_resume_shot": "Retomar",
        "btn_mark_first_drop": "Primeira Gota",
        "btn_next_pour": "Próximo Despejo",
        "btn_reset": "Redefinir",
        "btn_log_shot_and_compass": "Registrar Shot &amp; Abrir Bússola",
        "cd_pro_status": "Status ShotDial Pro",
        "cd_open_settings": "Abrir Preferências do Studio",
        "badge_pro_active": "PRO",
        "badge_go_pro": "SEJA PRO",
        "timer_label_dose": "DOSE",
        "timer_label_target_yield": "RENDIMENTO ALVO",
        "timer_label_temp": "TEMP",
        "timer_pre_infusion_fmt": "Pré-infusão: %1$s",
        "timer_first_drop_fmt": "Primeira gota: %1$s",
        "compass_strong": "FORTE",
        "compass_weak": "FRACO",
        "compass_sour": "ÁCIDO",
        "compass_bitter": "AMARGO",
        "compass_label_ey": "RENDIMENTO DE EXTRAÇÃO",
        "compass_label_ratio": "PROPORÇÃO DE EXTRAÇÃO",
        "compass_label_tds": "FORÇA TDS",
        "compass_apply_micron_fmt": "Aplicar %1$s µm ao Moedor Ativo",
        "compass_formula": "EY = (TDS% × Bebida) / Dose",
        "compass_input_dose": "Dose (g)",
        "compass_input_yield": "Rendimento (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "Resolver EY &amp; Plotar Bússola",
        "grinder_active_section": "PERFIL DE MÓS ATIVO",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Compensar %1$s µm pela Idade da Torra",
        "grinder_clicks_fmt": "%1$s cliques",
        "grinder_particle_target_fmt": "Alvo de partículas de %1$d µm",
        "grinder_translator_title": "TRADUTOR DE PASSOS DE MÓS",
        "grinder_translator_badge": "1:1 Grátis · Matriz Pro",
        "grinder_translator_row_fmt": "%1$s cliques (%2$d µm)",
        "grinder_equivalent_fmt": "Equivalente %1$s: %2$s cliques (%3$d µm)",
        "grinder_unlock_matrix_btn": "Desbloquear Matriz Completa de 6 Moedores (Pro)",
        "degas_header": "DESGÁS CO2 &amp; JANELA IDEAL",
        "degas_day_fmt": "Dia %1$d (%2$s)",
        "degas_peak_fmt": "Pico %1$s-%2$dd",
        "vault_beans_header_fmt": "COFRE DE GRÃOS (%1$d)",
        "vault_add_bean_btn": "Adicionar Grão",
        "vault_export_header": "EXPORTAÇÃO &amp; STUDIO SOP",
        "vault_export_csv": "Shots CSV",
        "vault_share_card": "Cartão de Receita",
        "vault_export_json": "Backup JSON",
        "vault_import_json": "Importar JSON",
        "vault_export_pdf_pro": "PDF SOP Cafeteria",
        "vault_export_pdf_locked": "PDF SOP (Pro)",
        "vault_logs_header_fmt": "REGISTROS DE SHOTS (%1$d)",
        "vault_no_shots_empty": "Nenhum shot registrado ainda. Extraia um shot no Cronógrafo para registrar telemetria.",
        "vault_ai_title": "Scanner IA de Rótulos (Gemini 2.5)",
        "vault_ai_pro_active": "PRO ATIVO",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Extraia torrefador, origem, processo, data de torra e mícrons iniciais de qualquer foto.",
        "vault_ai_scanning": "Analisando rótulo com Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Escanear Foto do Pacote",
        "vault_ai_sample_scan": "Carregar Exemplo de Escaneamento",
        "vault_ai_notes_fmt": "Notas: %1$s",
        "vault_ai_save_bean": "Salvar Grão no Cofre",
        "vault_ai_dismiss": "Dispensar",
        "vault_bean_meta_fmt": "%1$dd da torra · %2$s · Alvo %3$d µm",
        "vault_cd_delete_bean_fmt": "Excluir %1$s",
        "vault_trend_header": "TENDÊNCIA HISTÓRICA DE EY%",
        "vault_unlock_pro": "Desbloquear Pro",
        "vault_trend_need_two": "Registre pelo menos 2 shots com TDS% para traçar sua curva de tendência de extração.",
        "vault_trend_pro_upsell": "Atualize para o ShotDial Pro para desbloquear análises históricas de EY% e arquivo multi-grãos.",
        "vault_cd_delete_shot": "Excluir shot",
        "vault_dialog_add_bean_title": "Adicionar Grão de Café",
        "vault_field_bean_name": "Nome do Grão / Lote*",
        "vault_field_roaster": "Torrefador",
        "vault_field_origin": "Origem",
        "vault_field_process": "Processo",
        "vault_field_days": "Dias",
        "vault_field_target_microns": "Mícrons Alvo",
        "vault_field_notes": "Notas de Prova",
        "vault_dialog_save": "Salvar",
        "vault_dialog_cancel": "Cancelar",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Desbloqueie scanner IA (Gemini 2.5), sincronização em nuvem, PDFs SOP e matriz de 6 moedores.",
        "pro_highlight_ocr": "OCR de Rótulo IA &amp; Extractor de Origem/Moagem",
        "pro_highlight_cloud": "Cofre Cloud Multi-Dispositivo via Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Fichas SOP de Extração Compartilháveis para Cafeterias",
        "pro_highlight_analytics": "Arquivo ilimitado de grãos &amp; gráficos de tendência EY%",
        "pro_pending_notice": "Sua compra do Google Play está pendente. O Pro será desbloqueado ao confirmar.",
        "pro_msg_play_unavailable": "O Google Play Billing não está disponível neste dispositivo/build.",
        "pro_msg_canceled": "Compra cancelada.",
        "pro_msg_restored": "Vantagens Pro restauradas.",
        "pro_msg_none_found": "Nenhuma compra ativa do ShotDial Pro encontrada.",
        "pro_msg_error": "Não foi possível processar a solicitação do Google Play Billing.",
        "pro_plan_monthly": "Studio Mensal",
        "pro_plan_yearly": "Studio Anual · MELHOR VALOR",
        "pro_plan_lifetime": "Desbloqueio Vitalício do Torrefador",
        "pro_btn_active": "Ativo",
        "pro_btn_select": "Selecionar",
        "pro_restore_btn": "Restaurar Compras do Google Play",
        "pro_preview_title": "Modo Pré-visualização Pro Offline",
        "pro_preview_subtitle": "Teste ferramentas Pro localmente sem conexão",
        "pro_close_btn": "Fechar",
        "settings_title": "Preferências do Studio &amp; Cofre Cloud",
        "settings_cloud_header": "SINCRONIZAÇÃO CLOUD OPCIONAL",
        "settings_signed_in_fmt": "Conectado: %1$s",
        "settings_offline_mode": "Não conectado (modo local 100% offline ativo)",
        "settings_sign_in_google": "Entrar com Google",
        "settings_syncing": "Sincronizando...",
        "settings_sync_now": "Sincronizar Cofre Agora",
        "settings_sign_out": "Sair",
        "settings_appearance_header": "APARÊNCIA",
        "settings_dynamic_title": "Cor Dinâmica Material You",
        "settings_dynamic_subtitle": "Substituir paleta Darkroom Studio pelas cores do papel de parede",
        "settings_haptics_title": "Hápticos de Transição de Fase",
        "settings_haptics_subtitle": "Pulso tátil na infusão, primeira gota &amp; extração",
        "settings_privacy_policy": "Política de Privacidade (Northfield Software LTD)",
        "settings_done_btn": "Concluído",
        "widget_header": "SHOTDIAL // GRÃO ATIVO",
        "widget_roast_days_fmt": "TORRA %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "fr": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratoire d'Extraction Café &amp; Microns",
        "qs_tile_label": "Minuteur ShotDial",
        "qs_tile_subtitle": "Chronomètre Espresso",
        "widget_label": "Café Actif ShotDial",
        "widget_description": "Affiche votre grain actif, l'âge de torréfaction et la cible de mouture calibrée en clics/microns.",
        "shortcut_timer_short": "Minuteur",
        "shortcut_timer_long": "Lancer le minuteur espresso instantané",
        "shortcut_compass_short": "Boussole EY",
        "shortcut_compass_long": "Ouvrir la boussole d'extraction 2D",
        "nav_timer": "Minuteur",
        "nav_compass": "Boussole",
        "nav_grinder": "Moulin",
        "nav_vault": "Coffre",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Lancer l'Extraction",
        "btn_stop_shot": "Arrêter",
        "btn_resume_shot": "Reprendre",
        "btn_mark_first_drop": "Première Goutte",
        "btn_next_pour": "Versement Suivant",
        "btn_reset": "Réinitialiser",
        "btn_log_shot_and_compass": "Enregistrer Shot &amp; Ouvrir Boussole",
        "cd_pro_status": "Statut ShotDial Pro",
        "cd_open_settings": "Ouvrir les Préférences du Studio",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PASSER PRO",
        "timer_label_dose": "DOSE",
        "timer_label_target_yield": "RENDEMENT CIBLE",
        "timer_label_temp": "TEMP",
        "timer_pre_infusion_fmt": "Pré-infusion : %1$s",
        "timer_first_drop_fmt": "Première goutte : %1$s",
        "compass_strong": "FORT",
        "compass_weak": "FAIBLE",
        "compass_sour": "ACIDE",
        "compass_bitter": "AMER",
        "compass_label_ey": "RENDEMENT D'EXTRACTION",
        "compass_label_ratio": "RATIO D'EXTRACTION",
        "compass_label_tds": "FORCE TDS",
        "compass_apply_micron_fmt": "Appliquer %1$s µm au moulin actif",
        "compass_formula": "EY = (TDS% × Boisson) / Dose",
        "compass_input_dose": "Dose (g)",
        "compass_input_yield": "Rendement (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "Calculer EY &amp; Tracer la Boussole",
        "grinder_active_section": "PROFIL DE MEULES ACTIF",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Compenser %1$s µm pour l'âge de torréfaction",
        "grinder_clicks_fmt": "%1$s clics",
        "grinder_particle_target_fmt": "Cible de particules %1$d µm",
        "grinder_translator_title": "TRADUCTEUR DE CRANS DE MEULES",
        "grinder_translator_badge": "1:1 Gratuit · Matrice Pro",
        "grinder_translator_row_fmt": "%1$s clics (%2$d µm)",
        "grinder_equivalent_fmt": "Équivalent %1$s : %2$s clics (%3$d µm)",
        "grinder_unlock_matrix_btn": "Débloquer la Matrice de 6 Moulins (Pro)",
        "degas_header": "DÉGAZAGE CO2 &amp; FENÊTRE OPTIMALE",
        "degas_day_fmt": "Jour %1$d (%2$s)",
        "degas_peak_fmt": "Pic %1$s-%2$dd",
        "vault_beans_header_fmt": "COFFRE À GRAINS (%1$d)",
        "vault_add_bean_btn": "Ajouter un Grain",
        "vault_export_header": "EXPORTATION &amp; STUDIO SOP",
        "vault_export_csv": "Shots CSV",
        "vault_share_card": "Fiche de Recette",
        "vault_export_json": "Sauvegarde JSON",
        "vault_import_json": "Importer JSON",
        "vault_export_pdf_pro": "PDF SOP de Café",
        "vault_export_pdf_locked": "PDF SOP (Pro)",
        "vault_logs_header_fmt": "HISTORIQUE DES SHOTS (%1$d)",
        "vault_no_shots_empty": "Aucun shot enregistré. Extrayez un shot dans le chronomètre pour enregistrer la télémétrie.",
        "vault_ai_title": "Scanner IA de Paquet (Gemini 2.5)",
        "vault_ai_pro_active": "PRO ACTIF",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Extrayez torréfacteur, origine, processus, date et finesse de mouture à partir d'une photo.",
        "vault_ai_scanning": "Analyse de l'étiquette avec Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Scanner la Photo du Paquet",
        "vault_ai_sample_scan": "Charger un Exemple",
        "vault_ai_notes_fmt": "Notes : %1$s",
        "vault_ai_save_bean": "Enregistrer le Grain dans le Coffre",
        "vault_ai_dismiss": "Ignorer",
        "vault_bean_meta_fmt": "%1$dd post-torréfaction · %2$s · Cible %3$d µm",
        "vault_cd_delete_bean_fmt": "Supprimer %1$s",
        "vault_trend_header": "TENDANCE HISTORIQUE EY%",
        "vault_unlock_pro": "Débloquer Pro",
        "vault_trend_need_two": "Enregistrez au moins 2 shots avec TDS% pour tracer votre courbe de tendance d'extraction.",
        "vault_trend_pro_upsell": "Passez à ShotDial Pro pour débloquer l'historique EY% et l'archivage multi-grains.",
        "vault_cd_delete_shot": "Supprimer le shot",
        "vault_dialog_add_bean_title": "Ajouter un Grain de Café",
        "vault_field_bean_name": "Nom du Grain / Lot*",
        "vault_field_roaster": "Torréfacteur",
        "vault_field_origin": "Origine",
        "vault_field_process": "Processus",
        "vault_field_days": "Jours",
        "vault_field_target_microns": "Microns Cibles",
        "vault_field_notes": "Notes de Dégustation",
        "vault_dialog_save": "Enregistrer",
        "vault_dialog_cancel": "Annuler",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Débloquez le scanner IA (Gemini 2.5), la synchro Cloud, les PDF SOP et la matrice de 6 moulins.",
        "pro_highlight_ocr": "OCR d'étiquette IA &amp; Extracteur d'origine/mouture",
        "pro_highlight_cloud": "Coffre Cloud Multi-Appareil via Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Fiches SOP de réglage partageables pour cafés",
        "pro_highlight_analytics": "Archive illimitée de grains &amp; graphiques de tendance EY%",
        "pro_pending_notice": "Votre achat Google Play est en attente. Le mode Pro s'activera à la confirmation.",
        "pro_msg_play_unavailable": "La facturation Google Play n'est pas disponible sur cet appareil.",
        "pro_msg_canceled": "Achat annulé.",
        "pro_msg_restored": "Avantages Pro restaurés.",
        "pro_msg_none_found": "Aucun achat ShotDial Pro actif trouvé.",
        "pro_msg_error": "Impossible de traiter la demande de facturation Google Play.",
        "pro_plan_monthly": "Studio Mensuel",
        "pro_plan_yearly": "Studio Annuel · MEILLEUR PRIX",
        "pro_plan_lifetime": "Déblocage Torréfacteur à vie",
        "pro_btn_active": "Actif",
        "pro_btn_select": "Sélectionner",
        "pro_restore_btn": "Restaurer les Achats Google Play",
        "pro_preview_title": "Mode Aperçu Pro Hors-Ligne",
        "pro_preview_subtitle": "Testez les outils Pro localement sans connexion",
        "pro_close_btn": "Fermer",
        "settings_title": "Préférences du Studio &amp; Coffre Cloud",
        "settings_cloud_header": "SYNCHRONISATION CLOUD OPTIONNELLE",
        "settings_signed_in_fmt": "Connecté : %1$s",
        "settings_offline_mode": "Non connecté (mode local 100% hors-ligne actif)",
        "settings_sign_in_google": "Se connecter avec Google",
        "settings_syncing": "Synchronisation...",
        "settings_sync_now": "Synchroniser le Coffre",
        "settings_sign_out": "Se Déconnecter",
        "settings_appearance_header": "APPARENCE",
        "settings_dynamic_title": "Couleur Dynamique Material You",
        "settings_dynamic_subtitle": "Remplacer la palette Darkroom Studio par les couleurs du fond d'écran",
        "settings_haptics_title": "Haptique de Transition de Phase",
        "settings_haptics_subtitle": "Impulsion tactile à la pré-infusion, première goutte &amp; extraction",
        "settings_privacy_policy": "Politique de Confidentialité (Northfield Software LTD)",
        "settings_done_btn": "Terminé",
        "widget_header": "SHOTDIAL // GRAIN ACTIF",
        "widget_roast_days_fmt": "TORRÉFACTION %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "de": {
        "app_name": "ShotDial",
        "hud_subtitle": "Darkroom Extraktions- &amp; MIKRON-Labor",
        "qs_tile_label": "ShotDial Timer",
        "qs_tile_subtitle": "Espresso-Chronograph",
        "widget_label": "ShotDial Aktive Bohne",
        "widget_description": "Zeigt Ihre aktive Kaffeebohne, das Röstalter und das kalibrierte Mahlgrad-Mikron-Ziel an.",
        "shortcut_timer_short": "Shot-Timer",
        "shortcut_timer_long": "Sofortigen Espresso-Shot-Timer starten",
        "shortcut_compass_short": "EY-Kompass",
        "shortcut_compass_long": "2D-Extraktionskompass öffnen",
        "nav_timer": "Timer",
        "nav_compass": "Kompass",
        "nav_grinder": "Mühle",
        "nav_vault": "Tresor",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Bezirk starten",
        "btn_stop_shot": "Stopp",
        "btn_resume_shot": "Fortsetzen",
        "btn_mark_first_drop": "Erster Tropfen",
        "btn_next_pour": "Nächster Guss",
        "btn_reset": "Zurücksetzen",
        "btn_log_shot_and_compass": "Shot loggen &amp; Kompass öffnen",
        "cd_pro_status": "ShotDial Pro Status",
        "cd_open_settings": "Studio-Einstellungen öffnen",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PRO WERDEN",
        "timer_label_dose": "DOSE",
        "timer_label_target_yield": "ZIEL-AUSBEUTE",
        "timer_label_temp": "TEMP",
        "timer_pre_infusion_fmt": "Präinfusion: %1$s",
        "timer_first_drop_fmt": "Erster Tropfen: %1$s",
        "compass_strong": "STARK",
        "compass_weak": "SCHWACH",
        "compass_sour": "SAUER",
        "compass_bitter": "BITTER",
        "compass_label_ey": "EXTRAKTIONSRATE",
        "compass_label_ratio": "BRÜHVERHÄLTNIS",
        "compass_label_tds": "STÄRKE TDS",
        "compass_apply_micron_fmt": "%1$s µm auf aktive Mühle anwenden",
        "compass_formula": "EY = (TDS% × Getränk) / Dose",
        "compass_input_dose": "Dose (g)",
        "compass_input_yield": "Ausbeute (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "EY berechnen &amp; Kompass plotten",
        "grinder_active_section": "AKTIVES MAHLSCHEIBEN-PROFIL",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "%1$s µm für Röstalter kompensieren",
        "grinder_clicks_fmt": "%1$s Klicks",
        "grinder_particle_target_fmt": "%1$d µm Partikelziel",
        "grinder_translator_title": "MAHLSCHEIBEN-SCHRITT-ÜBERSETZER",
        "grinder_translator_badge": "1:1 Kostenlos · Matrix Pro",
        "grinder_translator_row_fmt": "%1$s Klicks (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s Äquivalent: %2$s Klicks (%3$d µm)",
        "grinder_unlock_matrix_btn": "Vollständige 6-Mühlen-Matrix freischalten (Pro)",
        "degas_header": "CO2-ENTGASUNG &amp; OPTIMALES FENSTER",
        "degas_day_fmt": "Tag %1$d (%2$s)",
        "degas_peak_fmt": "Peak %1$s-%2$dd",
        "vault_beans_header_fmt": "BOHNENTRESOR (%1$d)",
        "vault_add_bean_btn": "Bohne hinzufügen",
        "vault_export_header": "EXPORT &amp; SOP STUDIO",
        "vault_export_csv": "CSV Shots",
        "vault_share_card": "Rezeptkarte",
        "vault_export_json": "Backup JSON",
        "vault_import_json": "JSON importieren",
        "vault_export_pdf_pro": "Cafe SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "SHOT-PROTOKOOLLE (%1$d)",
        "vault_no_shots_empty": "Noch keine Shots aufgezeichnet. Ziehen Sie einen Shot im Timer, um Telemetrie zu protokollieren.",
        "vault_ai_title": "KI-Bohnenbeutel-Scanner (Gemini 2.5)",
        "vault_ai_pro_active": "PRO AKTIV",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Extrahieren Sie Rösterei, Herkunft, Aufbereitung, Röstdatum und Mahlziel aus jedem Beutelfoto.",
        "vault_ai_scanning": "Scanne Etikett mit Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Beutelfoto scannen",
        "vault_ai_sample_scan": "Beispielscan laden",
        "vault_ai_notes_fmt": "Notizen: %1$s",
        "vault_ai_save_bean": "Bohne im Tresor speichern",
        "vault_ai_dismiss": "Verwerfen",
        "vault_bean_meta_fmt": "%1$dd nach Röstung · %2$s · Ziel %3$d µm",
        "vault_cd_delete_bean_fmt": "%1$s löschen",
        "vault_trend_header": "HISTORISCHER EY%-TREND",
        "vault_unlock_pro": "Pro freischalten",
        "vault_trend_need_two": "Protokollieren Sie mindestens 2 Shots mit TDS%, um Ihre Extraktionstrendkurve zu zeichnen.",
        "vault_trend_pro_upsell": "Upgrade auf ShotDial Pro, um historische EY%-Analysen und Multi-Bohnen-Archivierung freizuschalten.",
        "vault_cd_delete_shot": "Shot löschen",
        "vault_dialog_add_bean_title": "Kaffeebohne hinzufügen",
        "vault_field_bean_name": "Bohnen- / Chargenname*",
        "vault_field_roaster": "Rösterei",
        "vault_field_origin": "Herkunft",
        "vault_field_process": "Aufbereitung",
        "vault_field_days": "Tage",
        "vault_field_target_microns": "Ziel-µm",
        "vault_field_notes": "Geschmacksnotizen",
        "vault_dialog_save": "Speichern",
        "vault_dialog_cancel": "Abbrechen",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Schalten Sie KI-Etikettenscanner (Gemini 2.5), Cloud-Sync, Cafe-SOP-PDFs und die 6-Mühlen-Matrix frei.",
        "pro_highlight_ocr": "KI-Kaffeebeutel-OCR &amp; Herkunfts-/Mahlgrad-Extractor",
        "pro_highlight_cloud": "Multi-Device Cloud Vault über Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Teilbare Cafe-Grade PDF-Dial-In SOP-Blätter",
        "pro_highlight_analytics": "Unbegrenztes Bohnenarchiv &amp; historische EY%-Trenddiagramme",
        "pro_pending_notice": "Ihr Google Play-Kauf wartet auf Bestätigung. Pro schaltet sich automatisch frei.",
        "pro_msg_play_unavailable": "Google Play Billing ist auf diesem Gerät/Build nicht verfügbar.",
        "pro_msg_canceled": "Kauf abgebrochen.",
        "pro_msg_restored": "Pro-Berechtigung wiederhergestellt.",
        "pro_msg_none_found": "Keine aktiven ShotDial Pro-Käufe gefunden.",
        "pro_msg_error": "Google Play Billing-Anfrage konnte nicht verarbeitet werden.",
        "pro_plan_monthly": "Monatliches Studio",
        "pro_plan_yearly": "Jährliches Studio · BESTES PREIS-LEISTUNGS-VERHÄLTNIS",
        "pro_plan_lifetime": "Lebenslanger Röstmeister",
        "pro_btn_active": "Aktiv",
        "pro_btn_select": "Auswählen",
        "pro_restore_btn": "Google Play Käufe wiederherstellen",
        "pro_preview_title": "Offline Pro Vorschau-Modus",
        "pro_preview_subtitle": "Testen Sie Pro-Werkzeuge offline lokal",
        "pro_close_btn": "Schließen",
        "settings_title": "Studio-Einstellungen &amp; Cloud-Tresor",
        "settings_cloud_header": "OPTIONALE CLOUD-TRESOR-SYNCHRONISATION",
        "settings_signed_in_fmt": "Angemeldet als: %1$s",
        "settings_offline_mode": "Nicht angemeldet (100% lokaler Offline-Modus aktiv)",
        "settings_sign_in_google": "Mit Google anmelden",
        "settings_syncing": "Synchronisiere...",
        "settings_sync_now": "Tresor jetzt synchronisieren",
        "settings_sign_out": "Abmelden",
        "settings_appearance_header": "DARSTELLUNG",
        "settings_dynamic_title": "Material You Dynamische Farben",
        "settings_dynamic_subtitle": "Darkroom Studio Palette mit Hintergrundbild-Farben überschreiben",
        "settings_haptics_title": "Phasenübergangs-Haptik",
        "settings_haptics_subtitle": "Taktiler Impuls bei Blüte, erstem Tropfen &amp; Extraktionsphasen",
        "settings_privacy_policy": "Datenschutzrichtlinie (Northfield Software LTD)",
        "settings_done_btn": "Fertig",
        "widget_header": "SHOTDIAL // AKTIVE BOHNE",
        "widget_roast_days_fmt": "RÖSTUNG %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "it": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratorio di Estrazione Darkroom &amp; Micron",
        "qs_tile_label": "Timer ShotDial",
        "qs_tile_subtitle": "Cronografo Espresso",
        "widget_label": "Caffè Attivo ShotDial",
        "widget_description": "Mostra il tuo chicco attivo, età di torrefazione e target di macinatura calibrato in clic/micron.",
        "shortcut_timer_short": "Timer Shot",
        "shortcut_timer_long": "Avvia timer espresso istantaneo",
        "shortcut_compass_short": "Bussola EY",
        "shortcut_compass_long": "Apri Bussola di Estrazione 2D",
        "nav_timer": "Timer",
        "nav_compass": "Bussola",
        "nav_grinder": "Macinacaffè",
        "nav_vault": "Caveau",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Avvia Estrazione",
        "btn_stop_shot": "Ferma",
        "btn_resume_shot": "Riprendi",
        "btn_mark_first_drop": "Prima Goccia",
        "btn_next_pour": "Prossimo Versamento",
        "btn_reset": "Ripristina",
        "btn_log_shot_and_compass": "Registra Shot &amp; Apri Bussola",
        "cd_pro_status": "Stato ShotDial Pro",
        "cd_open_settings": "Apri Preferenze Studio",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PASSA A PRO",
        "timer_label_dose": "DOSE",
        "timer_label_target_yield": "RESA OBIETTIVO",
        "timer_label_temp": "TEMP",
        "timer_pre_infusion_fmt": "Pre-infusione: %1$s",
        "timer_first_drop_fmt": "Prima goccia: %1$s",
        "compass_strong": "FORTE",
        "compass_weak": "DEBOLE",
        "compass_sour": "ACIDO",
        "compass_bitter": "AMARO",
        "compass_label_ey": "RESA DI ESTRAZIONE",
        "compass_label_ratio": "RAPPORTO DI ESTRAZIONE",
        "compass_label_tds": "FORZA TDS",
        "compass_apply_micron_fmt": "Applica %1$s µm al macinino attivo",
        "compass_formula": "EY = (TDS% × Bevanda) / Dose",
        "compass_input_dose": "Dose (g)",
        "compass_input_yield": "Resa (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "Calcola EY &amp; Traccia Bussola",
        "grinder_active_section": "PROFILO MACINE ATTIVO",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Compensa %1$s µm per età torrefazione",
        "grinder_clicks_fmt": "%1$s clic",
        "grinder_particle_target_fmt": "Target particelle %1$d µm",
        "grinder_translator_title": "TRADUTTORE SCATTI MACINE",
        "grinder_translator_badge": "1:1 Gratis · Matrice Pro",
        "grinder_translator_row_fmt": "%1$s clic (%2$d µm)",
        "grinder_equivalent_fmt": "Equivalente %1$s: %2$s clic (%3$d µm)",
        "grinder_unlock_matrix_btn": "Sblocca Matrice Completa 6 Macinini (Pro)",
        "degas_header": "DEGASSAMENTO CO2 &amp; FINESTRA OTTIMALE",
        "degas_day_fmt": "Giorno %1$d (%2$s)",
        "degas_peak_fmt": "Picco %1$s-%2$dd",
        "vault_beans_header_fmt": "CAVEAU CAFFÈ (%1$d)",
        "vault_add_bean_btn": "Aggiungi Chicco",
        "vault_export_header": "ESPORTAZIONE &amp; STUDIO SOP",
        "vault_export_csv": "Shots CSV",
        "vault_share_card": "Scheda Ricetta",
        "vault_export_json": "Backup JSON",
        "vault_import_json": "Importa JSON",
        "vault_export_pdf_pro": "PDF SOP Caffetteria",
        "vault_export_pdf_locked": "PDF SOP (Pro)",
        "vault_logs_header_fmt": "REGISTRO SHOT (%1$d)",
        "vault_no_shots_empty": "Nessuno shot registrato. Estrai uno shot nel Timer per registrare la telemetria.",
        "vault_ai_title": "Scanner IA Etichette (Gemini 2.5)",
        "vault_ai_pro_active": "PRO ATTIVO",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Estrai torrefattore, origine, processo, data torrefazione e micron iniziali da qualsiasi foto.",
        "vault_ai_scanning": "Scansione etichetta con Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Scansiona Foto Pacchetto",
        "vault_ai_sample_scan": "Carica Scansione di Esempio",
        "vault_ai_notes_fmt": "Note: %1$s",
        "vault_ai_save_bean": "Salva Chicco nel Caveau",
        "vault_ai_dismiss": "Ignora",
        "vault_bean_meta_fmt": "%1$dd dalla torrefazione · %2$s · Target %3$d µm",
        "vault_cd_delete_bean_fmt": "Elimina %1$s",
        "vault_trend_header": "TENDENZA STORICA EY%",
        "vault_unlock_pro": "Sblocca Pro",
        "vault_trend_need_two": "Registra almeno 2 shot con TDS% per tracciare la curva di tendenza.",
        "vault_trend_pro_upsell": "Passa a ShotDial Pro per sbloccare l'analisi storica EY% e l'archiviazione multi-chicco.",
        "vault_cd_delete_shot": "Elimina shot",
        "vault_dialog_add_bean_title": "Aggiungi Chicco di Caffè",
        "vault_field_bean_name": "Nome Chicco / Lotto*",
        "vault_field_roaster": "Torrefattore",
        "vault_field_origin": "Origine",
        "vault_field_process": "Processo",
        "vault_field_days": "Giorni",
        "vault_field_target_microns": "Micron Target",
        "vault_field_notes": "Note di Degustazione",
        "vault_dialog_save": "Salva",
        "vault_dialog_cancel": "Annulla",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Sblocca scanner IA etichette (Gemini 2.5), Cloud Vault, PDF SOP e matrice 6 macinini.",
        "pro_highlight_ocr": "OCR IA Etichette &amp; Estrattore Origine/Macinatura",
        "pro_highlight_cloud": "Cloud Vault Multi-Dispositivo via Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Fogli SOP di Estrazione Condivisibili per Caffetterie",
        "pro_highlight_analytics": "Archivio illimitato chicchi &amp; grafici tendenza EY%",
        "pro_pending_notice": "Il tuo acquisto Google Play è in attesa. Pro si sbloccherà alla conferma.",
        "pro_msg_play_unavailable": "Google Play Billing non è disponibile su questo dispositivo/build.",
        "pro_msg_canceled": "Acquisto annullato.",
        "pro_msg_restored": "Vantaggi Pro ripristinati.",
        "pro_msg_none_found": "Nessun acquisto ShotDial Pro attivo trovato.",
        "pro_msg_error": "Impossibile elaborare la richiesta Google Play Billing.",
        "pro_plan_monthly": "Studio Mensile",
        "pro_plan_yearly": "Studio Annuale · MIGLIOR VALORE",
        "pro_plan_lifetime": "Sblocco Torrefattore a Vita",
        "pro_btn_active": "Attivo",
        "pro_btn_select": "Seleziona",
        "pro_restore_btn": "Ripristina Acquisti Google Play",
        "pro_preview_title": "Modalità Anteprima Pro Offline",
        "pro_preview_subtitle": "Prova gli strumenti Pro in locale senza connessione",
        "pro_close_btn": "Chiudi",
        "settings_title": "Preferenze Studio &amp; Cloud Vault",
        "settings_cloud_header": "SINCRONIZZAZIONE CLOUD FACOLTATIVA",
        "settings_signed_in_fmt": "Accesso effettuato: %1$s",
        "settings_offline_mode": "Accesso non effettuato (modalità locale 100% offline attiva)",
        "settings_sign_in_google": "Accedi con Google",
        "settings_syncing": "Sincronizzazione...",
        "settings_sync_now": "Sincronizza Caveau Ora",
        "settings_sign_out": "Esci",
        "settings_appearance_header": "ASPETTO",
        "settings_dynamic_title": "Colore Dinamico Material You",
        "settings_dynamic_subtitle": "Sostituisci tavolozza Darkroom Studio con i colori dello sfondo",
        "settings_haptics_title": "Aptica di Transizione di Fase",
        "settings_haptics_subtitle": "Impuls tattile a pre-infusione, prima goccia &amp; estrazione",
        "settings_privacy_policy": "Informativa sulla Privacy (Northfield Software LTD)",
        "settings_done_btn": "Fatto",
        "widget_header": "SHOTDIAL // CHICCO ATTIVO",
        "widget_roast_days_fmt": "TORR %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "ja": {
        "app_name": "ShotDial",
        "hud_subtitle": "ダークルーム抽出 &amp; ミクロンラボ",
        "qs_tile_label": "ShotDial タイマー",
        "qs_tile_subtitle": "エスプレッソクロノグラフ",
        "widget_label": "ShotDial アクティブ豆",
        "widget_description": "現在のアクティブなコーヒー豆、焙煎経過日数、調整済みグラインダーの目標ミクロンを表示します。",
        "shortcut_timer_short": "ショットタイマー",
        "shortcut_timer_long": "エスプレッソタイマーを即座に開始",
        "shortcut_compass_short": "EY コンパス",
        "shortcut_compass_long": "2D 抽出コンパスを開く",
        "nav_timer": "タイマー",
        "nav_compass": "コンパス",
        "nav_grinder": "グラインダー",
        "nav_vault": "セーフティ",
        "method_espresso": "エスプレッソ",
        "method_pourover": "ハンドドリップ",
        "btn_start_shot": "抽出開始",
        "btn_stop_shot": "停止",
        "btn_resume_shot": "再開",
        "btn_mark_first_drop": "ファーストドロップ",
        "btn_next_pour": "次の注ぎ",
        "btn_reset": "リセット",
        "btn_log_shot_and_compass": "ショットを記録 &amp; コンパスを開く",
        "cd_pro_status": "ShotDial Pro ステータス",
        "cd_open_settings": "スタジオ設定を開く",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PRO にアップグレード",
        "timer_label_dose": "粉量",
        "timer_label_target_yield": "目標抽出量",
        "timer_label_temp": "水温",
        "timer_pre_infusion_fmt": "プリインフュージョン: %1$s",
        "timer_first_drop_fmt": "ファーストドロップ: %1$s",
        "compass_strong": "ストロング",
        "compass_weak": "マイルド",
        "compass_sour": "酸味",
        "compass_bitter": "苦味",
        "compass_label_ey": "抽出効率 (EY)",
        "compass_label_ratio": "ブリュウ比率",
        "compass_label_tds": "濃度 (TDS)",
        "compass_apply_micron_fmt": "アクティブグラインダーに %1$s µm を適用",
        "compass_formula": "EY = (TDS% × 抽出量) / 粉量",
        "compass_input_dose": "粉量 (g)",
        "compass_input_yield": "抽出量 (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "EY を計算 &amp; コンパスにプロット",
        "grinder_active_section": "アクティブな刃プロファイル",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "焙煎経過日数に合わせて %1$s µm 補正",
        "grinder_clicks_fmt": "%1$s クリック",
        "grinder_particle_target_fmt": "目標粒子サイズ %1$d µm",
        "grinder_translator_title": "グラインダーステップ変換",
        "grinder_translator_badge": "1:1 無料 · マトリックス Pro",
        "grinder_translator_row_fmt": "%1$s クリック (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s 相当: %2$s クリック (%3$d µm)",
        "grinder_unlock_matrix_btn": "6グラインダーマトリックスを解放 (Pro)",
        "degas_header": "CO2 脱ガス &amp; 最適な抽出ウィンドウ",
        "degas_day_fmt": "%1$d 日目 (%2$s)",
        "degas_peak_fmt": "ピーク %1$s-%2$d日",
        "vault_beans_header_fmt": "ビーンボルト (%1$d)",
        "vault_add_bean_btn": "豆を追加",
        "vault_export_header": "エクスポート &amp; SOP スタジオ",
        "vault_export_csv": "CSV ショット",
        "vault_share_card": "レシピカード",
        "vault_export_json": "JSON バックアップ",
        "vault_import_json": "JSON インポート",
        "vault_export_pdf_pro": "カフェ SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "ショットログ (%1$d)",
        "vault_no_shots_empty": "ショットがまだ記録されていません。タイマー画面でショットを抽出してテレメトリーを記録してください。",
        "vault_ai_title": "AI コーヒー豆袋スキャナー (Gemini 2.5)",
        "vault_ai_pro_active": "PRO アクティブ",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "パッケージの写真からロースター、産地、精製方法、焙煎日、初期挽き目を自動抽出します。",
        "vault_ai_scanning": "Gemini 2.5 Flash でラベルをスキャン中...",
        "vault_ai_scan_photo": "豆袋の写真をスキャン",
        "vault_ai_sample_scan": "サンプルスキャンを読み込む",
        "vault_ai_notes_fmt": "メモ: %1$s",
        "vault_ai_save_bean": "ボルトに豆を保存",
        "vault_ai_dismiss": "閉じる",
        "vault_bean_meta_fmt": "焙煎後 %1$dd · %2$s · 目標 %3$d µm",
        "vault_cd_delete_bean_fmt": "%1$s を削除",
        "vault_trend_header": "過去の EY% トレンド",
        "vault_unlock_pro": "Pro を解放",
        "vault_trend_need_two": "抽出トレンド曲線を描くには、TDS% 付きのショットを 2 つ以上記録してください。",
        "vault_trend_pro_upsell": "ShotDial Pro にアップグレードして、過去の EY% トレンド分析と複数豆のアーカイブを解放しましょう。",
        "vault_cd_delete_shot": "ショットを削除",
        "vault_dialog_add_bean_title": "コーヒー豆を追加",
        "vault_field_bean_name": "豆 / ロット名*",
        "vault_field_roaster": "ロースター",
        "vault_field_origin": "産地",
        "vault_field_process": "精製方法",
        "vault_field_days": "日数",
        "vault_field_target_microns": "目標 µm",
        "vault_field_notes": "カッピングノート",
        "vault_dialog_save": "保存",
        "vault_dialog_cancel": "キャンセル",
        "pro_sheet_title": "ShotDial Pro スタジオ",
        "pro_sheet_subtitle": "AI ラベルスキャナー (Gemini 2.5)、クラウド同期、カフェ SOP PDF、6グラインダーマトリックスを解放します。",
        "pro_highlight_ocr": "AI コーヒー豆袋 OCR &amp; 産地/挽き目抽出",
        "pro_highlight_cloud": "Tenant Auth &amp; Firestore によるマルチデバイス同期",
        "pro_highlight_pdf": "共有可能なカフェ品質の PDF SOP シート",
        "pro_highlight_analytics": "無制限の豆アーカイブ &amp; 過去の EY% トレンドグラフ",
        "pro_pending_notice": "Google Play の購入確認待ちです。確認され次第 Pro が自動で有効になります。",
        "pro_msg_play_unavailable": "この端末/ビルドでは Google Play 課金を利用できません。",
        "pro_msg_canceled": "購入がキャンセルされました。",
        "pro_msg_restored": "Pro の購入権限が復元されました。",
        "pro_msg_none_found": "有効な ShotDial Pro の購入が見つかりませんでした。",
        "pro_msg_error": "Google Play 課金リクエストを処理できませんでした。",
        "pro_plan_monthly": "月額スタジオ",
        "pro_plan_yearly": "年間スタジオ · 最得プラン",
        "pro_plan_lifetime": "ロースター永久アンロック",
        "pro_btn_active": "有効",
        "pro_btn_select": "選択",
        "pro_restore_btn": "Google Play の購入を復元",
        "pro_preview_title": "オフライン Pro プレビューモード",
        "pro_preview_subtitle": "オフラインやテスト時に Pro 機能をローカルでお試しいただけます",
        "pro_close_btn": "閉じる",
        "settings_title": "スタジオ設定 &amp; クラウドボルト",
        "settings_cloud_header": "オプショナル クラウドボルト同期",
        "settings_signed_in_fmt": "サインイン中: %1$s",
        "settings_offline_mode": "未サインイン (100% オフラインローカルモード稼働中)",
        "settings_sign_in_google": "Google でサインイン",
        "settings_syncing": "同期中...",
        "settings_sync_now": "今すぐボルトを同期",
        "settings_sign_out": "サインアウト",
        "settings_appearance_header": "外観",
        "settings_dynamic_title": "Material You ダイナミックカラー",
        "settings_dynamic_subtitle": "ダークルームスタジオのパレットを壁紙の色で上書き",
        "settings_haptics_title": "抽出ステージ移行ハプティクス",
        "settings_haptics_subtitle": "蒸らし、最初のドロップ &amp; 抽出フェーズでの触覚パルス",
        "settings_privacy_policy": "プライバシーポリシー (Northfield Software LTD)",
        "settings_done_btn": "完了",
        "widget_header": "SHOTDIAL // アクティブ豆",
        "widget_roast_days_fmt": "焙煎 %1$d日",
        "widget_microns_fmt": "%1$s µm",
    },
    "ko": {
        "app_name": "ShotDial",
        "hud_subtitle": "암실 추출 &amp; 미크론 Lab",
        "qs_tile_label": "ShotDial 타이머",
        "qs_tile_subtitle": "에스프레소 크로노그래프",
        "widget_label": "ShotDial 활성 원두",
        "widget_description": "현재 활성 원두, 로스팅 경과 일수, 캘리브레이션된 분쇄도 미크론 목표를 표시합니다.",
        "shortcut_timer_short": "샷 타이머",
        "shortcut_timer_long": "즉시 에스프레소 샷 타이머 실행",
        "shortcut_compass_short": "EY 컴퍼스",
        "shortcut_compass_long": "2D 추출 컴퍼스 열기",
        "nav_timer": "타이머",
        "nav_compass": "컴퍼스",
        "nav_grinder": "그라인더",
        "nav_vault": "볼트",
        "method_espresso": "에스프레소",
        "method_pourover": "푸어오버",
        "btn_start_shot": "추출 시작",
        "btn_stop_shot": "중지",
        "btn_resume_shot": "재개",
        "btn_mark_first_drop": "첫 방울",
        "btn_next_pour": "다음 푸어",
        "btn_reset": "초기화",
        "btn_log_shot_and_compass": "샷 기록 &amp; 컴퍼스 열기",
        "cd_pro_status": "ShotDial Pro 상태",
        "cd_open_settings": "스튜디오 환경설정 열기",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PRO 업그레이드",
        "timer_label_dose": "도징량",
        "timer_label_target_yield": "목표 추출량",
        "timer_label_temp": "수온",
        "timer_pre_infusion_fmt": "사전 인퓨전: %1$s",
        "timer_first_drop_fmt": "첫 방울: %1$s",
        "compass_strong": "진함",
        "compass_weak": "연함",
        "compass_sour": "신맛",
        "compass_bitter": "쓴맛",
        "compass_label_ey": "추출 수율 (EY)",
        "compass_label_ratio": "브루잉 비율",
        "compass_label_tds": "농도 (TDS)",
        "compass_apply_micron_fmt": "활성 그라인더에 %1$s µm 적용",
        "compass_formula": "EY = (TDS% × 추출량) / 도징량",
        "compass_input_dose": "도징 (g)",
        "compass_input_yield": "추출량 (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "EY 계산 &amp; 컴퍼스 프로롯",
        "grinder_active_section": "활성 버(Burr) 프로필",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "로스팅 경과일에 따라 %1$s µm 보정",
        "grinder_clicks_fmt": "%1$s 클릭",
        "grinder_particle_target_fmt": "입자 목표 %1$d µm",
        "grinder_translator_title": "버 단계 번역기",
        "grinder_translator_badge": "1:1 무료 · 매트릭스 Pro",
        "grinder_translator_row_fmt": "%1$s 클릭 (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s 호환: %2$s 클릭 (%3$d µm)",
        "grinder_unlock_matrix_btn": "전체 6개 그라인더 매트릭스 잠금 해제 (Pro)",
        "degas_header": "CO2 디개싱 &amp; 최적 추출 구간",
        "degas_day_fmt": "%1$d일차 (%2$s)",
        "degas_peak_fmt": "피크 %1$s-%2$d일",
        "vault_beans_header_fmt": "원두 볼트 (%1$d)",
        "vault_add_bean_btn": "원두 추가",
        "vault_export_header": "내보내기 &amp; SOP 스튜디오",
        "vault_export_csv": "CSV 샷 기록",
        "vault_share_card": "레시피 카드",
        "vault_export_json": "JSON 백업",
        "vault_import_json": "JSON 가져오기",
        "vault_export_pdf_pro": "카페 SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "샷 로그 (%1$d)",
        "vault_no_shots_empty": "기록된 샷이 없습니다. 타이머 탭에서 샷을 추출하여 텔레메트리를 기록하세요.",
        "vault_ai_title": "AI 원두 패키지 스캐너 (Gemini 2.5)",
        "vault_ai_pro_active": "PRO 활성화",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "패키지 사진에서 로스터, 산지, 가공 방식, 로스팅 일자 및 초기 분쇄도를 자동 추출합니다.",
        "vault_ai_scanning": "Gemini 2.5 Flash로 라벨 스캔 중...",
        "vault_ai_scan_photo": "패키지 사진 스캔",
        "vault_ai_sample_scan": "샘플 스캔 불러오기",
        "vault_ai_notes_fmt": "노트: %1$s",
        "vault_ai_save_bean": "볼트에 원두 저장",
        "vault_ai_dismiss": "닫기",
        "vault_bean_meta_fmt": "로스팅 후 %1$dd · %2$s · 목표 %3$d µm",
        "vault_cd_delete_bean_fmt": "%1$s 삭제",
        "vault_trend_header": "역대 EY% 트렌드",
        "vault_unlock_pro": "Pro 잠금 해제",
        "vault_trend_need_two": "추출 트렌드 곡선을 그리려면 TDS%가 포함된 샷을 2개 이상 기록하세요.",
        "vault_trend_pro_upsell": "ShotDial Pro로 업그레이드하여 역대 EY% 트렌드 분석 및 다중 원두 아카이빙을 잠금 해제하세요.",
        "vault_cd_delete_shot": "샷 삭제",
        "vault_dialog_add_bean_title": "커피 원두 추가",
        "vault_field_bean_name": "원두 / 로트 이름*",
        "vault_field_roaster": "로스터리",
        "vault_field_origin": "산지",
        "vault_field_process": "가공 방식",
        "vault_field_days": "일수",
        "vault_field_target_microns": "목표 µm",
        "vault_field_notes": "커핑 노트",
        "vault_dialog_save": "저장",
        "vault_dialog_cancel": "취소",
        "pro_sheet_title": "ShotDial Pro 스튜디오",
        "pro_sheet_subtitle": "AI 라벨 스캐너(Gemini 2.5), 클라우드 볼트 동기화, 카페 SOP PDF 및 6개 그라인더 매트릭스를 잠금 해제하세요.",
        "pro_highlight_ocr": "AI 커피 패키지 OCR &amp; 산지/분쇄도 추출기",
        "pro_highlight_cloud": "Tenant Auth &amp; Firestore 기반 멀티 디바이스 클라우드 볼트",
        "pro_highlight_pdf": "공유 가능한 카페 등급 PDF 추출 SOP 시트",
        "pro_highlight_analytics": "무제한 원두 아카이브 &amp; 역대 EY% 트렌드 차트",
        "pro_pending_notice": "Google Play 구매 승인 대기 중입니다. 확인되면 Pro가 자동으로 활성화됩니다.",
        "pro_msg_play_unavailable": "이 기기/빌드에서는 Google Play 결제를 사용할 수 없습니다.",
        "pro_msg_canceled": "구매가 취소되었습니다.",
        "pro_msg_restored": "Pro 권한이 복원되었습니다.",
        "pro_msg_none_found": "활성화된 ShotDial Pro 구매 내역이 없습니다.",
        "pro_msg_error": "Google Play 결제 요청을 처리할 수 없습니다.",
        "pro_plan_monthly": "월간 스튜디오",
        "pro_plan_yearly": "연간 스튜디오 · 최적 가성비",
        "pro_plan_lifetime": "평생 로스터 영구 소장",
        "pro_btn_active": "활성",
        "pro_btn_select": "선택",
        "pro_restore_btn": "Google Play 구매 복원",
        "pro_preview_title": "오프라인 Pro 미리보기 모드",
        "pro_preview_subtitle": "오프라인 또는 테스트 시 로컬에서 Pro 도구를 미리 체험하세요",
        "pro_close_btn": "닫기",
        "settings_title": "스튜디오 환경설정 &amp; 클라우드 볼트",
        "settings_cloud_header": "선택적 클라우드 볼트 동기화",
        "settings_signed_in_fmt": "로그인됨: %1$s",
        "settings_offline_mode": "로그인되지 않음 (100% 오프라인 로컬 모드 활성)",
        "settings_sign_in_google": "Google 계정으로 로그인",
        "settings_syncing": "동기화 중...",
        "settings_sync_now": "지금 볼트 동기화",
        "settings_sign_out": "로그아웃",
        "settings_appearance_header": "외관",
        "settings_dynamic_title": "Material You 다이내믹 컬러",
        "settings_dynamic_subtitle": "다크룸 스튜디오 팔레트를 배경화면 색상으로 대체",
        "settings_haptics_title": "추출 단계 전환 햅틱",
        "settings_haptics_subtitle": "뜸 들이기, 첫 방울 &amp; 추출 단계에서의 촉각 펄스",
        "settings_privacy_policy": "개인정보 처리방침 (Northfield Software LTD)",
        "settings_done_btn": "완료",
        "widget_header": "SHOTDIAL // 활성 원두",
        "widget_roast_days_fmt": "로스팅 %1$d일",
        "widget_microns_fmt": "%1$s µm",
    },
    "zh-CN": {
        "app_name": "ShotDial",
        "hud_subtitle": "暗房萃取 &amp; 微米实验室",
        "qs_tile_label": "ShotDial 计时器",
        "qs_tile_subtitle": "意式浓缩计时器",
        "widget_label": "ShotDial 活跃咖啡豆",
        "widget_description": "显示您的当前咖啡豆、烘焙天数以及校准后的研磨微米目标。",
        "shortcut_timer_short": "萃取计时",
        "shortcut_timer_long": "快速启动意式浓缩计时器",
        "shortcut_compass_short": "EY 罗盘",
        "shortcut_compass_long": "打开 2D 萃取罗盘",
        "nav_timer": "计时器",
        "nav_compass": "罗盘",
        "nav_grinder": "磨豆机",
        "nav_vault": "豆库",
        "method_espresso": "意式浓缩",
        "method_pourover": "手冲咖啡",
        "btn_start_shot": "开始萃取",
        "btn_stop_shot": "停止",
        "btn_resume_shot": "恢复",
        "btn_mark_first_drop": "第一滴",
        "btn_next_pour": "下一次注水",
        "btn_reset": "重置",
        "btn_log_shot_and_compass": "记录 Shot &amp; 打开罗盘",
        "cd_pro_status": "ShotDial Pro 状态",
        "cd_open_settings": "打开工作室偏好设置",
        "badge_pro_active": "PRO",
        "badge_go_pro": "升级 PRO",
        "timer_label_dose": "粉量",
        "timer_label_target_yield": "目标萃取量",
        "timer_label_temp": "水温",
        "timer_pre_infusion_fmt": "预浸泡: %1$s",
        "timer_first_drop_fmt": "第一滴: %1$s",
        "compass_strong": "过浓",
        "compass_weak": "过淡",
        "compass_sour": "偏酸",
        "compass_bitter": "偏苦",
        "compass_label_ey": "萃取率 (EY)",
        "compass_label_ratio": "粉水比",
        "compass_label_tds": "浓度 (TDS)",
        "compass_apply_micron_fmt": "应用 %1$s µm 到当前磨豆机",
        "compass_formula": "EY = (TDS% × 萃取液重) / 粉量",
        "compass_input_dose": "粉量 (g)",
        "compass_input_yield": "萃取量 (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "计算 EY &amp; 绘制罗盘",
        "grinder_active_section": "当前刀盘配置",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "根据烘焙天数补偿 %1$s µm",
        "grinder_clicks_fmt": "%1$s 格",
        "grinder_particle_target_fmt": "目标粒径 %1$d µm",
        "grinder_translator_title": "磨豆机刻度转换器",
        "grinder_translator_badge": "1:1 免费 · 矩阵 Pro",
        "grinder_translator_row_fmt": "%1$s 格 (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s 相当: %2$s 格 (%3$d µm)",
        "grinder_unlock_matrix_btn": "解锁完整 6 款磨豆机矩阵 (Pro)",
        "degas_header": "CO2 排气期 &amp; 最佳萃取窗口",
        "degas_day_fmt": "第 %1$d 天 (%2$s)",
        "degas_peak_fmt": "峰值期 %1$s-%2$d天",
        "vault_beans_header_fmt": "咖啡豆库 (%1$d)",
        "vault_add_bean_btn": "添加咖啡豆",
        "vault_export_header": "导出 &amp; SOP 工作室",
        "vault_export_csv": "CSV 记录",
        "vault_share_card": "配方卡片",
        "vault_export_json": "JSON 备份",
        "vault_import_json": "导入 JSON",
        "vault_export_pdf_pro": "咖啡馆 SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "萃取记录 (%1$d)",
        "vault_no_shots_empty": "暂无萃取记录。在计时器中拉取一杯意式浓缩来记录遥测数据。",
        "vault_ai_title": "AI 豆袋标签扫描仪 (Gemini 2.5)",
        "vault_ai_pro_active": "PRO 已激活",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "从任意豆袋照片中智能提取烘焙商、产地、处理法、烘焙日期及初始研磨微米建议。",
        "vault_ai_scanning": "正在使用 Gemini 2.5 Flash 扫描标签...",
        "vault_ai_scan_photo": "扫描豆袋照片",
        "vault_ai_sample_scan": "加载示例扫描",
        "vault_ai_notes_fmt": "备注: %1$s",
        "vault_ai_save_bean": "保存咖啡豆到豆库",
        "vault_ai_dismiss": "忽略",
        "vault_bean_meta_fmt": "烘焙后 %1$dd · %2$s · 目标 %3$d µm",
        "vault_cd_delete_bean_fmt": "删除 %1$s",
        "vault_trend_header": "历史 EY% 趋势",
        "vault_unlock_pro": "解锁 Pro",
        "vault_trend_need_two": "记录至少 2 个带 TDS% 的萃取以绘制您的萃取趋势曲线。",
        "vault_trend_pro_upsell": "升级至 ShotDial Pro 以解锁历史 EY% 趋势分析和多豆库归档。",
        "vault_cd_delete_shot": "删除记录",
        "vault_dialog_add_bean_title": "添加咖啡豆",
        "vault_field_bean_name": "咖啡豆 / 批次名称*",
        "vault_field_roaster": "烘焙商",
        "vault_field_origin": "产地",
        "vault_field_process": "处理法",
        "vault_field_days": "天数",
        "vault_field_target_microns": "目标微米",
        "vault_field_notes": "风味描述",
        "vault_dialog_save": "保存",
        "vault_dialog_cancel": "取消",
        "pro_sheet_title": "ShotDial Pro 工作室",
        "pro_sheet_subtitle": "解锁 AI 豆袋标签扫描 (Gemini 2.5)、云端豆库同步、咖啡馆 SOP PDF 及 6 款磨豆机矩阵。",
        "pro_highlight_ocr": "AI 咖啡豆袋 OCR &amp; 产地/研磨度提取",
        "pro_highlight_cloud": "基于 Tenant Auth &amp; Firestore 的多设备云端同步",
        "pro_highlight_pdf": "可分享的咖啡馆级 PDF 萃取 SOP 报表",
        "pro_highlight_analytics": "无限豆库归档 &amp; 历史 EY% 趋势图表",
        "pro_pending_notice": "您的 Google Play 购买正在等待确认。确认后 Pro 将自动解锁。",
        "pro_msg_play_unavailable": "当前设备/构建版本不可使用 Google Play 计费。",
        "pro_msg_canceled": "购买已取消。",
        "pro_msg_restored": "Pro 权益已恢复。",
        "pro_msg_none_found": "未找到有效的 ShotDial Pro 购买记录。",
        "pro_msg_error": "无法处理 Google Play 计费请求。",
        "pro_plan_monthly": "月度工作室",
        "pro_plan_yearly": "年度工作室 · 超值首选",
        "pro_plan_lifetime": "永久烘焙师解锁",
        "pro_btn_active": "已激活",
        "pro_btn_select": "选择",
        "pro_restore_btn": "恢复 Google Play 购买",
        "pro_preview_title": "离线 Pro 预览模式",
        "pro_preview_subtitle": "在离线或测试时本地预览 Pro 工具",
        "pro_close_btn": "关闭",
        "settings_title": "工作室偏好设置 &amp; 云端豆库",
        "settings_cloud_header": "可选的云端豆库同步",
        "settings_signed_in_fmt": "已登录: %1$s",
        "settings_offline_mode": "未登录 (100% 离线本地模式运行中)",
        "settings_sign_in_google": "使用 Google 登录",
        "settings_syncing": "同步中...",
        "settings_sync_now": "立即同步豆库",
        "settings_sign_out": "退出登录",
        "settings_appearance_header": "外观",
        "settings_dynamic_title": "Material You 动态取色",
        "settings_dynamic_subtitle": "使用壁纸颜色覆盖暗房工作室调色板",
        "settings_haptics_title": "阶段过渡触觉反馈",
        "settings_haptics_subtitle": "在预浸泡、第一滴及萃取阶段提供触觉脉冲",
        "settings_privacy_policy": "隐私政策 (Northfield Software LTD)",
        "settings_done_btn": "完成",
        "widget_header": "SHOTDIAL // 活跃咖啡豆",
        "widget_roast_days_fmt": "烘焙 %1$d天",
        "widget_microns_fmt": "%1$s µm",
    },
    "hi": {
        "app_name": "ShotDial",
        "hud_subtitle": "डार्करूम निष्कर्षण &amp; माइक्रो लैब",
        "qs_tile_label": "ShotDial टाइमर",
        "qs_tile_subtitle": "एस्प्रेसो क्रोनograph",
        "widget_label": "ShotDial सक्रिय बीन",
        "widget_description": "आपकी सक्रिय कॉफी बीन, रोस्ट आयु और कैलिब्रेटेड ग्राइंडर माइक्रोन लक्ष्य को प्रदर्शित करता है।",
        "shortcut_timer_short": "शॉट टाइमर",
        "shortcut_timer_long": "त्वरित एस्प्रेसो शॉट टाइमर लॉन्च करें",
        "shortcut_compass_short": "EY कम्पास",
        "shortcut_compass_long": "2D निष्कर्षण कम्पास खोलें",
        "nav_timer": "टाइमर",
        "nav_compass": "कम्पास",
        "nav_grinder": "ग्राइंडर",
        "nav_vault": "वॉल्ट",
        "method_espresso": "एस्प्रेसो",
        "method_pourover": "पोर-ओवर",
        "btn_start_shot": "निकासी शुरू करें",
        "btn_stop_shot": "रोकें",
        "btn_resume_shot": "पुनः आरंभ करें",
        "btn_mark_first_drop": "पहली बूंद",
        "btn_next_pour": "अगला पौर",
        "btn_reset": "रीसेट",
        "btn_log_shot_and_compass": "शॉट लॉग करें &amp; कम्पास खोलें",
        "cd_pro_status": "ShotDial प्रो स्थिति",
        "cd_open_settings": "स्टूडियो प्राथमिकताएं खोलें",
        "badge_pro_active": "प्रो",
        "badge_go_pro": "प्रो बनें",
        "timer_label_dose": "डोज़",
        "timer_label_target_yield": "लक्ष्य उपज",
        "timer_label_temp": "तापमान",
        "timer_pre_infusion_fmt": "प्री-इन्फ्यूजन: %1$s",
        "timer_first_drop_fmt": "पहली बूंद: %1$s",
        "compass_strong": "मजबूत",
        "compass_weak": "हल्का",
        "compass_sour": "खट्टा",
        "compass_bitter": "कड़वा",
        "compass_label_ey": "निष्कर्षण उपज (EY)",
        "compass_label_ratio": "ब्रू अनुपात",
        "compass_label_tds": "ताकत TDS",
        "compass_apply_micron_fmt": "सक्रिय ग्राइंडर पर %1$s µm लागू करें",
        "compass_formula": "EY = (TDS% × पेय) / डोज़",
        "compass_input_dose": "डोज़ (g)",
        "compass_input_yield": "उपज (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "EY हल करें &amp; कम्पास प्लॉट करें",
        "grinder_active_section": "सक्रिय बुर प्रोफाइल",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "रोस्ट आयु के लिए %1$s µm क्षतिपूर्ति करें",
        "grinder_clicks_fmt": "%1$s क्लिक",
        "grinder_particle_target_fmt": "%1$d µm कण लक्ष्य",
        "grinder_translator_title": "बुर स्टेप ट्रांसलेटर",
        "grinder_translator_badge": "1:1 मुफ़्त · मैट्रिक्स प्रो",
        "grinder_translator_row_fmt": "%1$s क्लिक (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s समतुल्य: %2$s क्लिक (%3$d µm)",
        "grinder_unlock_matrix_btn": "पूर्ण 6-ग्राइंडर मैट्रिक्स अनलॉक करें (प्रो)",
        "degas_header": "CO2 डीगासिंग &amp; पीक विंडो",
        "degas_day_fmt": "दिन %1$d (%2$s)",
        "degas_peak_fmt": "पीक %1$s-%2$dd",
        "vault_beans_header_fmt": "बीन वॉल्ट (%1$d)",
        "vault_add_bean_btn": "बीन जोड़ें",
        "vault_export_header": "निर्यात &amp; SOP स्टूडियो",
        "vault_export_csv": "CSV शॉट्स",
        "vault_share_card": "रेसिपी कार्ड",
        "vault_export_json": "बैकअप JSON",
        "vault_import_json": "JSON आयात करें",
        "vault_export_pdf_pro": "कैफे SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (प्रो)",
        "vault_logs_header_fmt": "शॉट लॉग (%1$d)",
        "vault_no_shots_empty": "अभी तक कोई शॉट रिकॉर्ड नहीं किया गया है। टेलीमेट्री लॉग करने के लिए टाइमर में शॉट निकालें।",
        "vault_ai_title": "AI बीन बैग लेबल स्कैनर (Gemini 2.5)",
        "vault_ai_pro_active": "प्रो सक्रिय",
        "vault_ai_pro_badge": "प्रो",
        "vault_ai_subtitle": "किसी भी बैग की फोटो से रोस्टर, मूल, प्रक्रिया, रोस्ट तिथि और प्रारंभिक ग्राइंड माइक्रोन निकालें।",
        "vault_ai_scanning": "Gemini 2.5 Flash के साथ लेबल स्कैन हो रहा है...",
        "vault_ai_scan_photo": "बैग फोटो स्कैन करें",
        "vault_ai_sample_scan": "नमूना स्कैन लोड करें",
        "vault_ai_notes_fmt": "नोट्स: %1$s",
        "vault_ai_save_bean": "वॉल्ट में बीन सहेजें",
        "vault_ai_dismiss": "खारिज करें",
        "vault_bean_meta_fmt": "रोस्ट से %1$dd · %2$s · लक्ष्य %3$d µm",
        "vault_cd_delete_bean_fmt": "%1$s हटाएं",
        "vault_trend_header": "ऐतिहासिक EY% प्रवृत्ति",
        "vault_unlock_pro": "प्रो अनलॉक करें",
        "vault_trend_need_two": "अपनी निष्कर्षण प्रवृत्ति वक्र प्लॉट करने के लिए TDS% के साथ कम से कम 2 शॉट लॉग करें।",
        "vault_trend_pro_upsell": "ऐतिहासिक EY% प्रवृत्ति विश्लेषिकी और बहु-बीन संग्रह अनलॉक करने के लिए ShotDial Pro में अपग्रेड करें।",
        "vault_cd_delete_shot": "शॉट हटाएं",
        "vault_dialog_add_bean_title": "कॉफी बीन जोड़ें",
        "vault_field_bean_name": "बीन / लॉट का नाम*",
        "vault_field_roaster": "रोस्टर",
        "vault_field_origin": "मूल (Origin)",
        "vault_field_process": "प्रक्रिया (Process)",
        "vault_field_days": "दिन",
        "vault_field_target_microns": "लक्ष्य µm",
        "vault_field_notes": "टेस्टिंग नोट्स",
        "vault_dialog_save": "सहेजें",
        "vault_dialog_cancel": "रद्द करें",
        "pro_sheet_title": "ShotDial प्रो स्टूडियो",
        "pro_sheet_subtitle": "AI बैग लेबल स्कैनिंग (Gemini 2.5), क्लाउड वॉल्ट सिंक, कैफे SOP PDF और 6-ग्राइंडर मैट्रिक्स अनलॉक करें।",
        "pro_highlight_ocr": "AI कॉफी-बैग लेबल OCR &amp; ओरिजिन/ग्राइंड एक्सट्रैक्टर",
        "pro_highlight_cloud": "Tenant Auth &amp; Firestore के माध्यम से मल्टी-डिफ़ाइस क्लाउड वॉल्ट",
        "pro_highlight_pdf": "साझा करने योग्य कैफे-ग्रेड PDF डायल-इन SOP शीट",
        "pro_highlight_analytics": "असीमित बीन संग्रह &amp; ऐतिहासिक EY% प्रवृत्ति चार्ट",
        "pro_pending_notice": "आपका Google Play खरीद पुष्टिकरण लंबित है। पुष्टि होने पर प्रो स्वचालित रूप से अनलॉक हो जाता है।",
        "pro_msg_play_unavailable": "इस डिवाइस/बिल्ड पर Google Play बिलिंग उपलब्ध नहीं है।",
        "pro_msg_canceled": "खरीद रद्द कर दी गई।",
        "pro_msg_restored": "प्रो अधिकार बहाल किए गए।",
        "pro_msg_none_found": "कोई सक्रिय ShotDial Pro खरीद नहीं मिली।",
        "pro_msg_error": "Google Play बिलिंग अनुरोध संसाधित करने में असमर्थ।",
        "pro_plan_monthly": "मासिक स्टूडियो",
        "pro_plan_yearly": "वार्षिक स्टूडियो · सर्वोत्तम मूल्य",
        "pro_plan_lifetime": "आजीवन रोस्टर अनलॉक",
        "pro_btn_active": "सक्रिय",
        "pro_btn_select": "चुनें",
        "pro_restore_btn": "Google Play खरीदारी पुनर्स्थापित करें",
        "pro_preview_title": "ऑफ़लाइन प्रो पूर्वावलोकन मोड",
        "pro_preview_subtitle": "ऑफ़लाइन या परीक्षण करते समय स्थानीय रूप से प्रो टूल का पूर्वावलोकन करें",
        "pro_close_btn": "बंद करें",
        "settings_title": "स्टूडियो प्राथमिकताएं &amp; क्लाउड वॉल्ट",
        "settings_cloud_header": "वैकल्पिक क्लाउड वॉल्ट सिंक",
        "settings_signed_in_fmt": "साइन इन किया गया: %1$s",
        "settings_offline_mode": "साइन इन नहीं किया गया (100% ऑफ़लाइन स्थानीय मोड सक्रिय)",
        "settings_sign_in_google": "Google के साथ साइन इन करें",
        "settings_syncing": "सिंक हो रहा है...",
        "settings_sync_now": "वॉल्ट अभी सिंक करें",
        "settings_sign_out": "साइन आउट",
        "settings_appearance_header": "रूप-रंग",
        "settings_dynamic_title": "मटेरियल यू डायनेमिक कलर",
        "settings_dynamic_subtitle": "वॉलपेपर रंगों के साथ डार्कroom स्टूडियो पैलेट को ओवरराइड करें",
        "settings_haptics_title": "चरण संक्रमण हैप्टिक्स",
        "settings_haptics_subtitle": "ब्लूम, पहली बूंद &amp; निष्कर्षण चरणों पर स्पर्श पल्स",
        "settings_privacy_policy": "गोपनीयता नीति (Northfield Software LTD)",
        "settings_done_btn": "हो गया",
        "widget_header": "SHOTDIAL // सक्रिय बीन",
        "widget_roast_days_fmt": "रोस्ट %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "id": {
        "app_name": "ShotDial",
        "hud_subtitle": "Laboratorium Ekstraksi Darkroom &amp; Mikron",
        "qs_tile_label": "Pengatur Waktu ShotDial",
        "qs_tile_subtitle": "Kronograf Espresso",
        "widget_label": "Biji Kopi Aktif ShotDial",
        "widget_description": "Menampilkan biji kopi aktif Anda, usia roasting, dan target mikron gilingan yang terkalibrasi.",
        "shortcut_timer_short": "Timer Shot",
        "shortcut_timer_long": "Mulai timer shot espresso instan",
        "shortcut_compass_short": "Kompas EY",
        "shortcut_compass_long": "Buka Kompas Ekstraksi 2D",
        "nav_timer": "Timer",
        "nav_compass": "Kompas",
        "nav_grinder": "Grinder",
        "nav_vault": "Brankas",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Mulai Ekstraksi",
        "btn_stop_shot": "Berhenti",
        "btn_resume_shot": "Lanjutkan",
        "btn_mark_first_drop": "Tetesan Pertama",
        "btn_next_pour": "Tuangan Berikutnya",
        "btn_reset": "Atur Ulang",
        "btn_log_shot_and_compass": "Catat Shot &amp; Buka Kompas",
        "cd_pro_status": "Status ShotDial Pro",
        "cd_open_settings": "Buka Pengaturan Studio",
        "badge_pro_active": "PRO",
        "badge_go_pro": "JADI PRO",
        "timer_label_dose": "DOSIS",
        "timer_label_target_yield": "TARGET YIELD",
        "timer_label_temp": "SUHU",
        "timer_pre_infusion_fmt": "Pre-infusi: %1$s",
        "timer_first_drop_fmt": "Tetesan pertama: %1$s",
        "compass_strong": "KUAT",
        "compass_weak": "LEMAH",
        "compass_sour": "ASAM",
        "compass_bitter": "PAHIT",
        "compass_label_ey": "EXTRACTION YIELD",
        "compass_label_ratio": "RASIO SEDUH",
        "compass_label_tds": "KEKUATAN TDS",
        "compass_apply_micron_fmt": "Terapkan %1$s µm ke Grinder Aktif",
        "compass_formula": "EY = (TDS% × Minuman) / Dosis",
        "compass_input_dose": "Dosis (g)",
        "compass_input_yield": "Yield (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "Selesaikan EY &amp; Plot Kompas",
        "grinder_active_section": "PROFIL BURR AKTIF",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Kompensasi %1$s µm untuk Usia Roasting",
        "grinder_clicks_fmt": "%1$s klik",
        "grinder_particle_target_fmt": "Target partikel %1$d µm",
        "grinder_translator_title": "TRANSLATOR LANGKAH BURR",
        "grinder_translator_badge": "1:1 Gratis · Matriks Pro",
        "grinder_translator_row_fmt": "%1$s klik (%2$d µm)",
        "grinder_equivalent_fmt": "Setara %1$s: %2$s klik (%3$d µm)",
        "grinder_unlock_matrix_btn": "Buka Matriks 6 Grinder Penuh (Pro)",
        "degas_header": "DEGASING CO2 &amp; JENDELA OPTIMAL",
        "degas_day_fmt": "Hari %1$d (%2$s)",
        "degas_peak_fmt": "Puncak %1$s-%2$dd",
        "vault_beans_header_fmt": "BRANKAS BIJI (%1$d)",
        "vault_add_bean_btn": "Tambah Biji Kopi",
        "vault_export_header": "EKSPOR &amp; STUDIO SOP",
        "vault_export_csv": "Shot CSV",
        "vault_share_card": "Kartu Resep",
        "vault_export_json": "Cadangan JSON",
        "vault_import_json": "Impor JSON",
        "vault_export_pdf_pro": "PDF SOP Kedai",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "CATATAN SHOT (%1$d)",
        "vault_no_shots_empty": "Belum ada shot yang dicatat. Tarik shot di Timer HUD untuk mencatat telemetri.",
        "vault_ai_title": "Pemindai Label AI (Gemini 2.5)",
        "vault_ai_pro_active": "PRO AKTIF",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Ekstrak roaster, asal, proses, tanggal roasting &amp; mikron gilingan dari foto kemasan.",
        "vault_ai_scanning": "Memindai label dengan Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "Pindai Foto Kemasan",
        "vault_ai_sample_scan": "Muat Contoh Pemindaian",
        "vault_ai_notes_fmt": "Catatan: %1$s",
        "vault_ai_save_bean": "Simpan Biji ke Brankas",
        "vault_ai_dismiss": "Tutup",
        "vault_bean_meta_fmt": "%1$dd pasca-roast · %2$s · Target %3$d µm",
        "vault_cd_delete_bean_fmt": "Hapus %1$s",
        "vault_trend_header": "TREN HISTORIS EY%",
        "vault_unlock_pro": "Buka Pro",
        "vault_trend_need_two": "Catat setidaknya 2 shot dengan TDS% untuk memplot kurva tren ekstraksi Anda.",
        "vault_trend_pro_upsell": "Upgrade ke ShotDial Pro untuk membuka analitik tren EY% historis &amp; arsip banyak biji.",
        "vault_cd_delete_shot": "Hapus shot",
        "vault_dialog_add_bean_title": "Tambah Biji Kopi",
        "vault_field_bean_name": "Nama Biji / Lot*",
        "vault_field_roaster": "Roaster",
        "vault_field_origin": "Asal",
        "vault_field_process": "Proses",
        "vault_field_days": "Hari",
        "vault_field_target_microns": "Target µm",
        "vault_field_notes": "Catatan Rasa",
        "vault_dialog_save": "Simpan",
        "vault_dialog_cancel": "Batal",
        "pro_sheet_title": "ShotDial Pro Studio",
        "pro_sheet_subtitle": "Buka pemindai label AI (Gemini 2.5), sinkronisasi Cloud, PDF SOP Kedai, dan Matriks 6 Grinder.",
        "pro_highlight_ocr": "OCR Label Kopi AI &amp; Ekstraktor Asal/Gilingan",
        "pro_highlight_cloud": "Cloud Vault Multi-Perangkat via Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "Lembar SOP Dial-In Berstandar Kafe yang Dapat Dibagikan",
        "pro_highlight_analytics": "Arsip Biji Tak Terbatas &amp; Grafik Tren EY% Historis",
        "pro_pending_notice": "Pembelian Google Play Anda sedang menunggu konfirmasi. Pro terbuka otomatis setelah dikonfirmasi.",
        "pro_msg_play_unavailable": "Google Play Billing tidak tersedia di perangkat/build ini.",
        "pro_msg_canceled": "Pembelian dibatalkan.",
        "pro_msg_restored": "Hak istimewa Pro dipulihkan.",
        "pro_msg_none_found": "Tidak ditemukan pembelian ShotDial Pro yang aktif.",
        "pro_msg_error": "Tidak dapat memproses permintaan Google Play Billing.",
        "pro_plan_monthly": "Studio Bulanan",
        "pro_plan_yearly": "Studio Tahunan · NILAI TERBAIK",
        "pro_plan_lifetime": "Buka Kunci Roaster Selamanya",
        "pro_btn_active": "Aktif",
        "pro_btn_select": "Pilih",
        "pro_restore_btn": "Pulihkan Pembelian Google Play",
        "pro_preview_title": "Mode Pratinjau Pro Offline",
        "pro_preview_subtitle": "Pratinjau alat Pro secara lokal saat offline atau menguji",
        "pro_close_btn": "Tutup",
        "settings_title": "Pengaturan Studio &amp; Cloud Vault",
        "settings_cloud_header": "SINKRONISASI CLOUD VAULT OPSIONAL",
        "settings_signed_in_fmt": "Masuk sebagai: %1$s",
        "settings_offline_mode": "Belum masuk (mode lokal 100% offline aktif)",
        "settings_sign_in_google": "Masuk dengan Google",
        "settings_syncing": "Menyelaraskan...",
        "settings_sync_now": "Sinkronkan Brankas Sekarang",
        "settings_sign_out": "Keluar",
        "settings_appearance_header": "TAMPILAN",
        "settings_dynamic_title": "Warna Dinamis Material You",
        "settings_dynamic_subtitle": "Timpa palet Darkroom Studio dengan warna wallpaper",
        "settings_haptics_title": "Haptik Transisi Tahap",
        "settings_haptics_subtitle": "Denyut taktil pada tahap bloom, tetesan pertama &amp; ekstraksi",
        "settings_privacy_policy": "Kebijakan Privasi (Northfield Software LTD)",
        "settings_done_btn": "Selesai",
        "widget_header": "SHOTDIAL // BIJI AKTIF",
        "widget_roast_days_fmt": "ROAST %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "tr": {
        "app_name": "ShotDial",
        "hud_subtitle": "Darkroom Ekstraksiyon &amp; Mikron Laboratuvarı",
        "qs_tile_label": "ShotDial Zamanlayıcı",
        "qs_tile_subtitle": "Espresso Kronometresi",
        "widget_label": "ShotDial Aktif Çekirdek",
        "widget_description": "Aktif kahve çekirdeğinizi, kavurma yaşınızı ve kalibre edilmiş öğütme mikron hedefinizi gösterir.",
        "shortcut_timer_short": "Shot Zamanlayıcı",
        "shortcut_timer_long": "Anında Espresso Shot Zamanlayıcısını Başlat",
        "shortcut_compass_short": "EY Pusulası",
        "shortcut_compass_long": "2D Ekstraksiyon Pusulasını Aç",
        "nav_timer": "Zamanlayıcı",
        "nav_compass": "Pusula",
        "nav_grinder": "Öğütücü",
        "nav_vault": "Kasa",
        "method_espresso": "Espresso",
        "method_pourover": "Pour-Over",
        "btn_start_shot": "Ekstraksiyonu Başlat",
        "btn_stop_shot": "Durdur",
        "btn_resume_shot": "Devam Et",
        "btn_mark_first_drop": "İlk Damla",
        "btn_next_pour": "Sonraki Döküş",
        "btn_reset": "Sıfırla",
        "btn_log_shot_and_compass": "Shot'u Kaydet &amp; Pusulayı Aç",
        "cd_pro_status": "ShotDial Pro Durumu",
        "cd_open_settings": "Stüdyo Tercihlerini Aç",
        "badge_pro_active": "PRO",
        "badge_go_pro": "PRO'YA GEÇ",
        "timer_label_dose": "DOZ",
        "timer_label_target_yield": "HEDEF VERİM",
        "timer_label_temp": "SICAKLIK",
        "timer_pre_infusion_fmt": "Ön demleme: %1$s",
        "timer_first_drop_fmt": "İlk damla: %1$s",
        "compass_strong": "SERT",
        "compass_weak": "ZAYIF",
        "compass_sour": "EKŞİ",
        "compass_bitter": "ACI",
        "compass_label_ey": "EKSTRAKSİYON VERİMİ (EY)",
        "compass_label_ratio": "DEMLEME ORANI",
        "compass_label_tds": "GÜÇ TDS",
        "compass_apply_micron_fmt": "Aktif Öğütücüye %1$s µm Uygula",
        "compass_formula": "EY = (TDS% × İçecek) / Doz",
        "compass_input_dose": "Doz (g)",
        "compass_input_yield": "Verim (g)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "EY'yi Çöz &amp; Pusulayı Çiz",
        "grinder_active_section": "AKTİF BIÇAK PROFİLİ",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "Kavurma Yaşı İçin %1$s µm Telafi Et",
        "grinder_clicks_fmt": "%1$s tık",
        "grinder_particle_target_fmt": "%1$d µm parçacık hedefi",
        "grinder_translator_title": "BIÇAK ADIMI ÇEVİRİCİ",
        "grinder_translator_badge": "1:1 Ücretsiz · Matris Pro",
        "grinder_translator_row_fmt": "%1$s tık (%2$d µm)",
        "grinder_equivalent_fmt": "%1$s eşdeğeri: %2$s tık (%3$d µm)",
        "grinder_unlock_matrix_btn": "Tam 6 Öğütücü Matrisini Aç (Pro)",
        "degas_header": "CO2 GAZ ATIMI &amp; İDEAL PENCERE",
        "degas_day_fmt": "Gün %1$d (%2$s)",
        "degas_peak_fmt": "Tepe %1$s-%2$dd",
        "vault_beans_header_fmt": "ÇEKİRDEK KASASI (%1$d)",
        "vault_add_bean_btn": "Çekirdek Ekle",
        "vault_export_header": "DIŞA AKTARIM &amp; SOP STÜDYOSU",
        "vault_export_csv": "CSV Shot'ları",
        "vault_share_card": "Reçete Kartı",
        "vault_export_json": "Yedek JSON",
        "vault_import_json": "JSON İçe Aktar",
        "vault_export_pdf_pro": "Kafe SOP PDF",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "SHOT GEÇMİŞİ (%1$d)",
        "vault_no_shots_empty": "Henüz shot kaydedilmedi. Telemetri kaydetmek için zamanlayıcıda bir shot çekin.",
        "vault_ai_title": "Yapay Zeka Paket Etiket Tarayıcı (Gemini 2.5)",
        "vault_ai_pro_active": "PRO AKTİF",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "Herhangi bir paket fotoğrafından kavurucu, menşe, süreç, kavurma tarihi ve başlangıç öğütme mikronunu çıkarın.",
        "vault_ai_scanning": "Gemini 2.5 Flash ile etiket taranıyor...",
        "vault_ai_scan_photo": "Paket Fotoğrafını Tara",
        "vault_ai_sample_scan": "Örnek Taramayı Yükle",
        "vault_ai_notes_fmt": "Notlar: %1$s",
        "vault_ai_save_bean": "Çekirdeği Kasaya Kaydet",
        "vault_ai_dismiss": "Kapat",
        "vault_bean_meta_fmt": "Kavurmadan %1$dd · %2$s · Hedef %3$d µm",
        "vault_cd_delete_bean_fmt": "%1$s sil",
        "vault_trend_header": "GEÇMİŞ EY% EĞİLİMİ",
        "vault_unlock_pro": "Pro'yu Aç",
        "vault_trend_need_two": "Ekstraksiyon eğrisi grafiği için TDS% içeren en az 2 shot kaydedin.",
        "vault_trend_pro_upsell": "Geçmiş EY% analitiği ve çoklu çekirdek arşivlemenin kilidini açmak için ShotDial Pro'ya yükseltin.",
        "vault_cd_delete_shot": "Shot'u sil",
        "vault_dialog_add_bean_title": "Kahve Çekirdeği Ekle",
        "vault_field_bean_name": "Çekirdek / Parti Adı*",
        "vault_field_roaster": "Kavurucu",
        "vault_field_origin": "Menşe",
        "vault_field_process": "İşlem",
        "vault_field_days": "Gün",
        "vault_field_target_microns": "Hedef µm",
        "vault_field_notes": "Tadım Notları",
        "vault_dialog_save": "Kaydet",
        "vault_dialog_cancel": "İptal",
        "pro_sheet_title": "ShotDial Pro Stüdyo",
        "pro_sheet_subtitle": "Yapay zeka etiket tarayıcı (Gemini 2.5), bulut kasa senkronizasyonu, kafe SOP PDF'leri ve 6'lı öğütücü matrisinin kilidini açın.",
        "pro_highlight_ocr": "Yapay Zeka Kahve Paketi OCR &amp; Menşe/Öğütme Çıkarıcı",
        "pro_highlight_cloud": "Tenant Auth &amp; Firestore ile Çoklu Cihaz Bulut Kasası",
        "pro_highlight_pdf": "Paylaşılabilir Kafe Sınıfı PDF Demleme SOP Sayfaları",
        "pro_highlight_analytics": "Sınırsız Çekirdek Arşivi &amp; Geçmiş EY% Trend Grafikleri",
        "pro_pending_notice": "Google Play satın alımınız onay bekliyor. Onaylandığında Pro otomatik olarak açılır.",
        "pro_msg_play_unavailable": "Google Play Faturalandırma bu cihazda/build'de kullanılamıyor.",
        "pro_msg_canceled": "Satın alım iptal edildi.",
        "pro_msg_restored": "Pro hakları geri yüklendi.",
        "pro_msg_none_found": "Aktif ShotDial Pro satın alımı bulunamadı.",
        "pro_msg_error": "Google Play Faturalandırma isteği işlenemedi.",
        "pro_plan_monthly": "Aylık Stüdyo",
        "pro_plan_yearly": "Yıllık Stüdyo · EN İYİ DEĞER",
        "pro_plan_lifetime": "Ömür Boyu Kavurucu Kilidi",
        "pro_btn_active": "Aktif",
        "pro_btn_select": "Seç",
        "pro_restore_btn": "Google Play Satın Alımlarını Geri Yükle",
        "pro_preview_title": "Çevrimdışı Pro Önizleme Modu",
        "pro_preview_subtitle": "Çevrimdışıyken veya test ederken Pro araçlarını yerel olarak önizleyin",
        "pro_close_btn": "Kapat",
        "settings_title": "Stüdyo Tercihleri &amp; Bulut Kasa",
        "settings_cloud_header": "İSTEĞE BAĞLI BULUT KASA SENKRONİZASYONU",
        "settings_signed_in_fmt": "Oturum açıldı: %1$s",
        "settings_offline_mode": "Oturum açılmadı (%100 çevrimdışı yerel mod aktif)",
        "settings_sign_in_google": "Google ile Oturum Aç",
        "settings_syncing": "Senkronize ediliyor...",
        "settings_sync_now": "Kasayı Şimdi Senkronize Et",
        "settings_sign_out": "Oturumu Kapat",
        "settings_appearance_header": "GÖRÜNÜM",
        "settings_dynamic_title": "Material You Dinamik Renk",
        "settings_dynamic_subtitle": "Darkroom Stüdyo paletini duvar kağıdı renkleriyle geçersiz kıl",
        "settings_haptics_title": "Aşama Geçişi Dokunma Geri Bildirimi",
        "settings_haptics_subtitle": "Ön demleme, ilk damla &amp; ekstraksiyon aşamalarında dokunsal titreşim",
        "settings_privacy_policy": "Gizlilik Politikası (Northfield Software LTD)",
        "settings_done_btn": "Bitti",
        "widget_header": "SHOTDIAL // AKTİF ÇEKİRDEK",
        "widget_roast_days_fmt": "KAVURMA %1$dd",
        "widget_microns_fmt": "%1$s µm",
    },
    "ar": {
        "app_name": "ShotDial",
        "hud_subtitle": "مختبر الاستخلاص المظلم والميكرون",
        "qs_tile_label": "مؤقت ShotDial",
        "qs_tile_subtitle": "كرونوغراف الإسبريسو",
        "widget_label": "حبوب القهوة النشطة ShotDial",
        "widget_description": "يعرض حبوب القهوة النشطة وعمر التحميص وهدف الطحن المعاير بالميكرون.",
        "shortcut_timer_short": "مؤقت الشوت",
        "shortcut_timer_long": "بدء مؤقت شوت الإسبريسو الفوري",
        "shortcut_compass_short": "بوصلة EY",
        "shortcut_compass_long": "فتح بوصلة الاستخلاص ثنائية الأبعاد",
        "nav_timer": "المؤقت",
        "nav_compass": "البوصلة",
        "nav_grinder": "المطحنة",
        "nav_vault": "الخزنة",
        "method_espresso": "إسبريسو",
        "method_pourover": "تقطير",
        "btn_start_shot": "بدء الاستخلاص",
        "btn_stop_shot": "إيقاف",
        "btn_resume_shot": "استئناف",
        "btn_mark_first_drop": "القطرة الأولى",
        "btn_next_pour": "الصبة التالية",
        "btn_reset": "إعادة تعيين",
        "btn_log_shot_and_compass": "تسجيل الشوت &amp; فتح البوصلة",
        "cd_pro_status": "حالة ShotDial Pro",
        "cd_open_settings": "فتح إعدادات الاستوديو",
        "badge_pro_active": "PRO",
        "badge_go_pro": "ترقية PRO",
        "timer_label_dose": "الجرعة",
        "timer_label_target_yield": "العائد المستهدف",
        "timer_label_temp": "الحرارة",
        "timer_pre_infusion_fmt": "الترطيب المسبق: %1$s",
        "timer_first_drop_fmt": "القطرة الأولى: %1$s",
        "compass_strong": "قوي",
        "compass_weak": "خفيف",
        "compass_sour": "حامض",
        "compass_bitter": "مر",
        "compass_label_ey": "نسبة الاستخلاص (EY)",
        "compass_label_ratio": "نسبة التحضير",
        "compass_label_tds": "القوة TDS",
        "compass_apply_micron_fmt": "تطبيق %1$s ميكرون على المطحنة النشطة",
        "compass_formula": "EY = (TDS% × المشروب) / الجرعة",
        "compass_input_dose": "الجرعة (جم)",
        "compass_input_yield": "العائد (جم)",
        "compass_input_tds": "TDS %",
        "compass_solve_btn": "حساب EY &amp; رسم البوصلة",
        "grinder_active_section": "ملف الشفرات النشط",
        "grinder_degas_co2_fmt": "%1$s · %2$d%% CO2",
        "grinder_compensate_degas_fmt": "تعويض %1$s ميكرون لعمر التحميص",
        "grinder_clicks_fmt": "%1$s طكة",
        "grinder_particle_target_fmt": "هدف الجسيمات %1$d ميكرون",
        "grinder_translator_title": "مترجم خطوات المطحنة",
        "grinder_translator_badge": "1:1 مجاني · مصفوفة Pro",
        "grinder_translator_row_fmt": "%1$s طكة (%2$d ميكرون)",
        "grinder_equivalent_fmt": "مكافئ %1$s: %2$s طكة (%3$d ميكرون)",
        "grinder_unlock_matrix_btn": "فتح مصفوفة المطاحن الست الكاملة (Pro)",
        "degas_header": "تغريز CO2 &amp; نافذة الاستخلاص المثالية",
        "degas_day_fmt": "اليوم %1$d (%2$s)",
        "degas_peak_fmt": "ذروة %1$s-%2$dd",
        "vault_beans_header_fmt": "خزنة حبوب القهوة (%1$d)",
        "vault_add_bean_btn": "إضافة حبوب",
        "vault_export_header": "التصدير &amp; استوديو SOP",
        "vault_export_csv": "CSV الشوتات",
        "vault_share_card": "بطاقة الوصفة",
        "vault_export_json": "نسخة احتياطية JSON",
        "vault_import_json": "استيراد JSON",
        "vault_export_pdf_pro": "PDF SOP للمقاهي",
        "vault_export_pdf_locked": "SOP PDF (Pro)",
        "vault_logs_header_fmt": "سجلات الشوتات (%1$d)",
        "vault_no_shots_empty": "لم يتم تسجيل أي شوت بعد. استخلص شوتًا في مؤقت المراقبة لتسجيل القياسات.",
        "vault_ai_title": "ماسح ملصقات الأكياس بالذكاء الاصطناعي (Gemini 2.5)",
        "vault_ai_pro_active": "PRO مفعل",
        "vault_ai_pro_badge": "PRO",
        "vault_ai_subtitle": "استخرج المحمصة، المنشأ، المعالجة، تاريخ التحميص وتوصية الطحن من أي صورة كيس.",
        "vault_ai_scanning": "جاري مسح الملصق باستخدام Gemini 2.5 Flash...",
        "vault_ai_scan_photo": "مسح صورة الكيس",
        "vault_ai_sample_scan": "تحميل نموذج مسح",
        "vault_ai_notes_fmt": "ملاحظات: %1$s",
        "vault_ai_save_bean": "حفظ الحبوب في الخزنة",
        "vault_ai_dismiss": "إلغاء",
        "vault_bean_meta_fmt": "%1$dd من التحميص · %2$s · الهدف %3$d ميكرون",
        "vault_cd_delete_bean_fmt": "حذف %1$s",
        "vault_trend_header": "اتجاه EY% التاريخي",
        "vault_unlock_pro": "فتح Pro",
        "vault_trend_need_two": "سجل شوتارين على الأقل مع TDS% لرسم منحنى اتجاه الاستخلاص الخاص بك.",
        "vault_trend_pro_upsell": "قم الترقية إلى ShotDial Pro لفتح تحليلات EY% التاريخية وأرشفة الحبوب المتعددة.",
        "vault_cd_delete_shot": "حذف الشوت",
        "vault_dialog_add_bean_title": "إضافة حبوب قهوة",
        "vault_field_bean_name": "اسم الحبوب / الدفعة*",
        "vault_field_roaster": "المحمصة",
        "vault_field_origin": "المنشأ",
        "vault_field_process": "المعالجة",
        "vault_field_days": "الأيام",
        "vault_field_target_microns": "الميكرون المستهدف",
        "vault_field_notes": "ملاحظات التذوق",
        "vault_dialog_save": "حفظ",
        "vault_dialog_cancel": "إلغاء",
        "pro_sheet_title": "استوديو ShotDial Pro",
        "pro_sheet_subtitle": "افتح ماسح الملصقات بالذكاء الاصطناعي (Gemini 2.5)، المزامنة السحابية، ملفات SOP للمقاهي، ومصفوفة المطاحن الست.",
        "pro_highlight_ocr": "OCR ملصقات القهوة &amp; مستخرج المنشأ والطحن بالذكاء الاصطناعي",
        "pro_highlight_cloud": "خزنة سحابية متعددة الأجهزة عبر Tenant Auth &amp; Firestore",
        "pro_highlight_pdf": "ورق SOP لاستخلاص القهوة قابل للمشاركة بمستوى المقاهي",
        "pro_highlight_analytics": "أرشفة غير محدودة للحبوب &amp; رسوم بيانية لاتجاه EY% التاريخي",
        "pro_pending_notice": "عملية الشراء عبر Google Play قيد التأكيد. سيتم فتح Pro تلقائيًا بمجرد التأكيد.",
        "pro_msg_play_unavailable": "نظام فواتير Google Play غير متوفر على هذا الجهاز/النسخة.",
        "pro_msg_canceled": "تم إلغاء الشراء.",
        "pro_msg_restored": "تم استعادة مميزات Pro بنجاح.",
        "pro_msg_none_found": "لم يتم العثور على مشتريات نشطة لـ ShotDial Pro.",
        "pro_msg_error": "تعذر معالجة طلب فواتير Google Play.",
        "pro_plan_monthly": "الاستوديو الشهري",
        "pro_plan_yearly": "الاستوديو السنوي · القيمة الأفضل",
        "pro_plan_lifetime": "فتح المحمصة مدى الحياة",
        "pro_btn_active": "نشط",
        "pro_btn_select": "تحديد",
        "pro_restore_btn": "استعادة مشتريات Google Play",
        "pro_preview_title": "وضع معاينة Pro دون اتصال",
        "pro_preview_subtitle": "معاينة أدوات Pro محليًا عند عدم الاتصال أو الاختبار",
        "pro_close_btn": "إغلاق",
        "settings_title": "إعدادات الاستوديو &amp; الخزنة السحابية",
        "settings_cloud_header": "مزامنة الخزنة السحابية الاختيارية",
        "settings_signed_in_fmt": "تم تسجيل الدخول: %1$s",
        "settings_offline_mode": "غير مسجل الدخول (وضع العمل المحلي بدون إنترنت 100% نشط)",
        "settings_sign_in_google": "تسجيل الدخول بواسطة Google",
        "settings_syncing": "جاري المزامنة...",
        "settings_sync_now": "مزامنة الخزنة الآن",
        "settings_sign_out": "تسجيل الخروج",
        "settings_appearance_header": "المظهر",
        "settings_dynamic_title": "ألوان Material You الديناميكية",
        "settings_dynamic_subtitle": "استبدال لوحة ألوان Darkroom Studio بألوان خلفية الشاشة",
        "settings_haptics_title": "اهتزازات انتقال المراحل",
        "settings_haptics_subtitle": "نبضات لمسية عند التبلل، القطرة الأولى &amp; مراحل الاستخلاص",
        "settings_privacy_policy": "سياسة الخصوصية (Northfield Software LTD)",
        "settings_done_btn": "تم",
        "widget_header": "SHOTDIAL // الحبوب النشطة",
        "widget_roast_days_fmt": "تحميص %1$dd",
        "widget_microns_fmt": "%1$s µm",
    }
}

UNFORMATTED_KEYS = {
    "compass_formula",
    "compass_input_tds",
    "vault_trend_header",
    "vault_trend_need_two",
    "vault_trend_pro_upsell",
    "pro_highlight_analytics",
    "settings_offline_mode"
}

def generate_strings_xml():
    base_strings_path = os.path.join(BASE_DIR, "app/src/main/res/values/strings.xml")
    base_tree = ET.parse(base_strings_path)
    base_root = base_tree.getroot()

    for loc in LOCALES:
        code = loc["code"]
        res_dir = os.path.join(BASE_DIR, f"app/src/main/res/{loc['android']}")
        os.makedirs(res_dir, exist_ok=True)
        xml_path = os.path.join(res_dir, "strings.xml")

        trans = TRANSLATIONS[code]

        lines = ['<?xml version="1.0" encoding="utf-8"?>', '<resources>']
        for elem in base_root:
            if elem.tag == 'string':
                name = elem.get('name')
                val = trans.get(name, elem.text or "")
                fmt = elem.get('formatted')
                
                attrs = f' name="{name}"'
                if fmt == 'false' or name in UNFORMATTED_KEYS:
                    attrs += ' formatted="false"'
                
                lines.append(f'    <string{attrs}>{val}</string>')
        lines.append('</resources>')

        with open(xml_path, 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines) + '\n')
    print("Generated all 12 Android strings.xml files.")

FASTLANE_TRANSLATIONS = {
    "es-ES": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Temporizador pro de espresso, brújula de extracción 2D y calibrador offline.",
        "full_desc": """Domina tu extracción de café con ShotDial, el laboratorio barista inspirado en cuartos oscuros diseñado para entusiastas del espresso y pour-over de precisión. Ya sea calibrando un origen único de tueste claro o extrayendo ristrettos clásicos, ShotDial te equipa con telemetría profesional.

CARACTERÍSTICAS CLAVE:
- Temporizador de Shot de Precisión: Cronógrafo multietapa con avisos hápticos para preinfusión, primera gota, rampa y tiempo total de extracción.
- Brújula de Extracción 2D: Diagnostica instantáneamente sobre-extracción, sub-extracción, canalización y equilibrio con la cuadrícula de Barista Hustle.
- Conversor de Micras de Molinillo: Calibra clics a pasos exactos de micras en muelas legendarias como Comandante C40, 1Zpresso, Niche Zero y DF64.
- Curva de Desgasificación y Frescura: Rastrea fechas de tueste y curvas de madurez para ventanas de extracción óptimas.
- Widget Quick Settings y Glance: Inicia temporizadores o visualiza el grano activo directamente desde tu pantalla de inicio.
- Escáner IA de Bolsas Pro: Escanea etiquetas de café usando Firebase AI Logic (Gemini 2.5) para extraer origen, perfil y molienda inicial.
- Sincronización Cloud Vault: Sincroniza de forma segura tu archivo de granos y notas entre dispositivos mediante Firebase Auth y Cloud Firestore.

GARANTÍA DE PRIVACIDAD Y OFFLINE:
ShotDial funciona 100% offline sin registros obligatorios. Política de privacidad: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 lanzamiento inicial: Temporizador de shot de precisión, brújula de extracción 2D, conversor de micras de molinillo y widget de Configuración Rápida."
    },
    "pt-BR": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Timer pro de espresso, bússola de extração 2D e conversor de micras offline.",
        "full_desc": """Domine sua extração de café com o ShotDial, o laboratório de barista inspirado em darkroom projetado para entusiastas de espresso e pour-over de precisão. Seja calibrando um microlote de torra clara ou extraindo ristrettos clássicos, o ShotDial equipa você com telemetria profissional.

PRINCIPAIS RECURSOS:
- Timer de Shot de Precisão: Cronógrafo multi-etapa com dicas hápticas para pré-infusión, primeira gota, rampa e tempo total.
- Bússola de Extração 2D: Diagnostique instantaneamente sub-extração, super-extração, canalização e balanço com a grade Barista Hustle.
- Conversor de Micras de Moedor: Calibre cliques em passos exatos de micras em mós lendárias como Comandante C40, 1Zpresso, Niche Zero e DF64.
- Curva de Degaseificação e Frescor: Acompanhe datas de torra e curvas de maturação para janelas ideais de extração.
- Widget Quick Settings e Glance: Inicie timers ou visualize o grão ativo diretamente na tela inicial.
- Scanner IA de Pacotes Pro: Escaneie rótulos usando Firebase AI Logic (Gemini 2.5) para extrair origem, perfil e moagem inicial.
- Sincronização Cloud Vault: Sincronize com segurança seu cofre de grãos e notas entre dispositivos via Firebase Auth e Cloud Firestore.

GARANTIA DE PRIVACIDAD E OFFLINE:
O ShotDial funciona 100% offline sem cadastros obrigatórios. Política de privacidade: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 lançamento inicial: Timer de shot de precisão, bússola de extração 2D, conversor de micras de moedor e widget de Configurações Rápidas."
    },
    "fr-FR": {
        "title": "ShotDial : Espresso & Filtre",
        "short_desc": "Minuteur pro espresso, boussole d'extraction 2D et convertisseur de microns.",
        "full_desc": """Maîtrisez l'extraction de votre café avec ShotDial, le laboratoire de barista inspiré des chambres noires conçu pour les passionnés d'espresso et de méthodes douces de précision. Que vous régliez un single-origin à torréfaction claire ou un ristretto classique, ShotDial vous offre une télémétrie professionnelle.

FONCTIONNALITÉS CLÉS :
- Minuteur de Shot de Précision : Chronographe multi-étapes avec retours haptiques pour la pré-infusion, la première goutte, la rampe et le temps total.
- Boussole d'Extraction 2D : Diagnostiquez instantanément la sur-extraction, la sous-extraction et la canalisation via la grille Barista Hustle.
- Convertisseur de Microns : Calibrez les clics en microns exacts pour les meules légendaires telles que Comandante C40, 1Zpresso, Niche Zero et DF64.
- Courbe de Dégazage & Fraîcheur : Suivez les dates de torréfaction pour une extraction optimale.
- Widget Quick Settings & Glance : Lancez des minuteurs ou consultez le grain actif directement depuis votre écran d'accueil.
- Scanner IA Pro : Scannez les paquets de café via Firebase AI Logic (Gemini 2.5) pour extraire l'origine, le profil et la mouture.
- Synchro Cloud Vault : Synchronisez votre coffre à grains et vos notes en toute sécurité via Firebase Auth et Cloud Firestore.

GARANTIE HORS-LIGNE ET CONFIDENTIALITÉ :
ShotDial fonctionne 100% hors-ligne sans inscription obligatoire. Politique de confidentialité : https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 première version : Minuteur de shot de précision, boussole d'extraction 2D, convertisseur de microns et widget de paramètres rapides."
    },
    "de-DE": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Pro Espresso-Timer, 2D-Extraktionskompass & Mikron-Mühlenkonverter.",
        "full_desc": """Perfektioniere deine Kaffeeextraktion mit ShotDial, dem von Dunkelkammern inspirierten Barista-Labor für Präzisions-Espresso und Pour-Over. Egal ob hell gerösteter Single-Origin oder klassischer Ristretto – ShotDial liefert professionelle Telemetrie.

HAUPTMERKMALE:
- Präzisions-Shot-Timer: Mehrstufiger Chronograph mit haptischem Feedback für Präinfusion, ersten Tropfen, Rampe und Gesamtdauer.
- 2D-Extraktionskompass: Diagnostiziere Unterextraktion, Überextraktion und Channeling sofort im Barista-Hustle-Gitter.
- Mühlen-Mikron-Konverter: Kalibriere Klicks auf exakte Mikron-Schritte für legendäre Mahlscheiben wie Comandante C40, 1Zpresso, Niche Zero und DF64.
- Entgasungskurve & Frische: Verfolge Röstdaten und Reifekurven für perfekte Extraktionsfenster.
- Quick Settings Kachel & Glance Widget: Starte Timer oder sehe aktive Bohnen direkt auf dem Startbildschirm.
- KI-Bohnenbeutel-Scanner Pro: Scanne Beutel mit Firebase AI Logic (Gemini 2.5) zur automatischen Erkennung von Herkunft und Mahlgrad.
- Cloud Vault Synchronisation: Synchronisiere deinen Bohnentresor sicher über Firebase Auth und Cloud Firestore.

DATENSCHUTZ- & OFFLINE-GARANTIE:
ShotDial arbeitet zu 100% offline ohne Zwangsanmeldung. Datenschutzrichtlinie: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 Erstveröffentlichung: Präzisions-Shot-Timer, 2D-Extraktionskompass, Mühlen-Mikron-Konverter und Schnellwechseleinstellungen."
    },
    "it-IT": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Timer espresso pro, bussola d'estrazione 2D e convertitore micron offline.",
        "full_desc": """Padroneggia l'estrazione del caffè con ShotDial, il laboratorio da barista ispirato alla camera oscura progettato per gli appassionati di espresso e pour-over di precisione. Che tu stia tarando un'origine singola a torrefazione chiara o un ristretto classico, ShotDial ti offre telemetria professionale.

CARATTERISTICHE PRINCIPALI:
- Timer Shot di Precisione: Cronografo multi-stadio con feedback aptico per pre-infusione, prima goccia e tempo totale.
- Bussola d'Estrazione 2D: Diagnostica istantaneamente sovra-estrazione, sotto-estrazione e channeling con la griglia Barista Hustle.
- Convertitore Micron per Macinino: Calibra i clic in micron esatti su macine leggendarie come Comandante C40, 1Zpresso, Niche Zero e DF64.
- Curva di Degasaggio & Freschezza: Monitora le date di torrefazione per finestre di estrazione ottimali.
- Widget Quick Settings e Glance: Avvia timer o visualizza il chicco attivo direttamente dalla schermata iniziale.
- Scanner IA per Pacchetti Pro: Scansiona le etichette con Firebase AI Logic (Gemini 2.5) per estrarre origine, profilo e macinatura.
- Sincronizzazione Cloud Vault: Sincronizza in modo sicuro il tuo caveau di chicchi tramite Firebase Auth e Cloud Firestore.

GARANZIA DI PRIVACY E OFFLINE:
ShotDial funziona al 100% offline senza registrazioni obbligatorie. Informativa sulla privacy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 rilascio iniziale: Timer di precisione, bussola 2D, convertitore micron e widget Quick Settings."
    },
    "ja-JP": {
        "title": "ShotDial: エスプレッソ & ドリップ",
        "short_desc": "プロ仕様のエスプレッソタイマー、2D抽出コンパス、オフラインミクロン変換。",
        "full_desc": """ダークルームにインスパイアされた本格的なバリスタラボ「ShotDial」で、コーヒー抽出の精度を極めましょう。浅煎りのシングルオリジンからクラシックなリストレットまで、プロフェッショナルなテレメトリーで完璧な一杯をサポートします。

主な機能：
- 高精度ショットタイマー：蒸らし、ファーストドロップ、抽出終了までの各ステージをハプティックでお知らせ。
- 2D抽出コンパス：抽出不足、過抽出、チャネリングをBarista Hustleグリッドで瞬時に診断。
- グラインダースミクロンコンバーター：Comandante C40、1Zpresso、Niche Zero、DF64などの名機に対応。
- 脱ガス曲線と新鮮度トラッキング：最適な抽出ウィンドウを管理。
- クイック設定タイル & グランスウィジェット：ホーム画面からワンタップでタイマー起動。
- AI豆袋スキャナーPro：Gemini 2.5を活用して産地や挽き目を自動抽出。
- クラウドボルト同期：Firebase Auth & Firestoreでマルチデバイス同期。

プライバシーとオフラインの保証：
ShotDialは完全オフラインで動作し、強制的なアカウント登録は不要です。プライバシーポリシー：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 初回リリース：高精度ショットタイマー、2D抽出コンパス、ミクロンコンバーター、クイック設定タイルを搭載。"
    },
    "ko-KR": {
        "title": "ShotDial: 에스프레소 & 푸어오버",
        "short_desc": "프로 에스프레소 타이머, 2D 추출 컴퍼스 및 오프라인 미크론 환산기.",
        "full_desc": """암실 감성의 바리스타 연구소 ShotDial로 커피 추출의 완성도를 높이세요. 약배전 싱글 오리진부터 클래식 리스트레토까지 완벽한 추출을 위한 프로페셔널 텔레메트리를 제공합니다.

주요 기능:
- 정밀 샷 타이머: 사전 인퓨전, 첫 방울, 추출 단계별 햅틱 피드백을 제공하는 다중 스테이지 크로노그래프.
- 2D 추출 컴퍼스: Barista Hustle 그리드를 통해 과소/과다 추출 및 채널링을 즉시 진단.
- 그라인더 미크론 컨버터: Comandante C40, 1Zpresso, Niche Zero, DF64 등 명품 버(Burr) 미크론 교정.
- CO2 디개싱 & 신선도 추적: 최적의 추출 시기를 관리.
- 퀵 설정 타일 및 글랜스 위젯: 홈 화면에서 즉시 타이머 실행 및 활성 원두 확인.
- AI 원두 백 스캐너 Pro: Gemini 2.5를 활용해 로스터, 산지 및 초기 분쇄도 자동 추출.
- 클라우드 볼트 동기화: Firebase Auth 및 Firestore를 통한 안전한 멀티 디바이스 백업.

프라이버시 및 오프라인 보장:
ShotDial은 강제 가입 없이 100% 오프라인으로 작동합니다. 개인정보 처리방침: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 최초 출시: 정밀 샷 타이머, 2D 추출 컴퍼스, 그라인더 미크론 컨버터 및 퀵 설정 위젯 포함."
    },
    "zh-CN": {
        "title": "ShotDial: 意式与手冲咖啡",
        "short_desc": "专业意式计时器、2D萃取罗盘与离线微米转换工具。",
        "full_desc": """使用 ShotDial 掌控您的咖啡萃取。这款受暗房美学启发的专业咖啡实验室专为意式和手冲爱好者打造。无论是调试浅烘单一产地豆还是萃取经典 Ristretto，ShotDial 都能为您提供专业的遥测数据支持。

核心功能：
- 精准萃取计时器：多阶段计时与触觉反馈，精准把控预浸泡、第一滴及总萃取时间。
- 2D 萃取罗盘：基于 Barista Hustle 坐标网格，即时诊断过萃、欠萃及通道效应。
- 磨豆机微米转换器：精准校准 Comandante C40、1Zpresso、Niche Zero 及 DF64 等经典刀盘。
- 排气期与新鲜度曲线：追踪烘焙日期，锁定最佳赏味期。
- 快捷设置卡片与桌面小组件：在主屏幕快速启动计时器或查看活跃豆况。
- AI 豆袋扫描 Pro：利用 Gemini 2.5 智能提取烘焙商、产地、处理法及初始研磨建议。
- 云端豆库同步：通过 Firebase Auth 与 Cloud Firestore 在多设备间安全同步您的豆库与记录。

隐私与离线保证：
ShotDial 100% 离线可用，无需强制注册。隐私政策：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 初始版本发布：精准萃取计时器、2D 萃取罗盘、磨豆机微米转换器及快捷设置小组件。"
    },
    "hi-IN": {
        "title": "ShotDial: एस्प्रेसो और पोर-ओवर",
        "short_desc": "प्रो एस्प्रेसो टाइमर, 2D निष्कर्षण कम्पास और ऑफ़लाइन माइक्रोन कनवर्टर।",
        "full_desc": """ShotDial के साथ अपनी कॉफी निष्कर्षण में महारत हासिल करें, जो सटीक एस्प्रेसो और पोर-ओवर प्रेमियों के लिए डिज़ाइन की गई डार्करूम-प्रेरित barista लैब है। चाहे लाइट रोस्ट सिंगल-ओरिजिन कैलिब्रेट करना हो या क्लासिक रिस्ट्रेंटो, ShotDial आपको पेशेवर टेलीमेट्री प्रदान करता है।

मुख्य विशेषताएं:
- सटीक शॉट टाइमर: प्री-इन्फ्यूजन, पहली बूंद और कुल समय के लिए हैप्टिक संकेतों के साथ मल्टी-स्टेज क्रोनograph।
- 2D निष्कर्षण कम्पास: बारिस्ता हसल ग्रिड के साथ ओवर-एक्सट्रक्शन, अंडर-एक्सट्रक्शन और चैनलिंग का तुरंत निदान करें।
- ग्राइंडर माइक्रोन कनवर्टर: Comandante C40, 1Zpresso, Niche Zero और DF64 जैसे बुर पर क्लिक को सटीक माइक्रोन चरणों में कैलिब्रेट करें।
- डीगासिंग वक्र और ताजगी: इष्टतम निष्कर्षण विंडो के लिए रोस्ट तिथियों को ट्रैक करें।
- क्विक सेटिंग्स टाइल और विजيت: होम स्क्रीन से सीधे शॉट टाइमर लॉन्च करें।
- AI बीन बैग स्कैनर प्रो: रोस्टर, मूल और ग्राइंड अनुशंसाएं निकालने के लिए Gemini 2.5 का उपयोग करें।
- क्लाउड वॉल्ट सिंक: Firebase Auth और Cloud Firestore के माध्यम से सुरक्षित रूप से सिंक करें।

गोपनीयता और ऑफ़लाइन गारंटी:
ShotDial शून्य जबरन पंजीकरण के साथ 100% ऑफ़लाइन काम करता है। गोपनीयता नीति: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 प्रारंभिक रिलीज़: सटीक शॉट टाइमर, 2D निष्कर्षण कम्पास, ग्राइंडर माइक्रोन कनवर्टर और क्विक सेटिंग्स टाइल।"
    },
    "id": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Timer espresso pro, kompas ekstraksi 2D & konverter mikron offline.",
        "full_desc": """Kuasai ekstraksi kopi Anda dengan ShotDial, lab barista bertema darkroom yang dirancang untuk penggemar espresso dan pour-over presisi. Baik saat mengkalibrasi light roast single-origin maupun menarik ristretto klasik, ShotDial melengkapi Anda dengan telemetri profesional.

FITUR UTAMA:
- Timer Shot Presisi: Kronograf multi-tahap dengan isyarat haptik untuk pre-infusi, tetesan pertama, ramp, dan total waktu ekstraksi.
- Kompas Ekstraksi 2D: Diagnosis instan over-ekstraksi, under-ekstraksi, channeling, dan keseimbangan dengan grid Barista Hustle.
- Konverter Mikron Grinder: Kalibrasi klik ke langkah mikron persis pada burr legendaris seperti Comandante C40, 1Zpresso, Niche Zero, dan DF64.
- Kurva Degassing & Kesegaran: Lacak tanggal sangrai untuk jendela ekstraksi yang optimal.
- Widget Quick Settings & Glance: Mulai timer shot atau lihat biji aktif langsung dari layar beranda.
- Pemindai Kantong AI Pro: Pindai label kemasan kopi menggunakan Gemini 2.5 untuk mengekstrak asal, profil, dan rekomendasi gilingan.
- Sinkronisasi Cloud Vault: Sinkronkan brankas biji dan catatan Anda dengan aman melalui Firebase Auth dan Cloud Firestore.

GARANSI PRIVASI & OFFLINE:
ShotDial bekerja 100% offline tanpa wajib registrasi akun. Kebijakan privasi: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 rilis awal: Timer shot presisi, kompas ekstraksi 2D, konverter mikron grinder, dan ubin Quick Settings."
    },
    "tr-TR": {
        "title": "ShotDial: Espresso & Pour-Over",
        "short_desc": "Pro espresso zamanlayıcı, 2D ekstraksiyon pusulası & mikron dönüştürücü.",
        "full_desc": """Hassas espresso ve pour-over tutkunları için tasarlanan koyu oda (darkroom) esintili barista laboratuvarı ShotDial ile kahve ekstraksiyonunuzda ustalaşın. İster açık kavrum tek menşei kalibre edin ister klasik ristretto çekin, ShotDial sizi profesyonel telemetriyle donatır.

TEMEL ÖZELLİKLER:
- Hassas Shot Zamanlayıcı: Ön demleme, ilk damla ve toplam süre için dokunsal geri bildirimli çok aşamalı kronometre.
- 2D Ekstraksiyon Pusulası: Barista Hustle kılavuzuyla aşırı ekstraksiyon, yetersiz ekstraksiyon ve kanallaşmayı anında teşhis edin.
- Öğütücü Mikron Dönüştürücü: Comandante C40, 1Zpresso, Niche Zero ve DF64 gibi efsanevi bıçaklarda tıklamaları tam mikrona kalibre edin.
- Gaz Atım Eğrisi & Tazelik: Optimum ekstraksiyon pencereleri için kavurma tarihlerini takip edin.
- Quick Settings Kutucuğu & Glance Widget: Ana ekranınızdan anında zamanlayıcı başlatın.
- Yapay Zeka Paket Tarayıcı Pro: Kavurucu, menşe ve başlangıç öğütme önerilerini çıkarmak için Gemini 2.5 kullanın.
- Bulut Kasa Senkronizasyonu: Çekirdek arşivinizi Firebase Auth & Cloud Firestore ile güvenle senkronize edin.

GİZLİLİK VE ÇEVRİMDIŞI GARANTİSİ:
ShotDial, zorunlu kayıt olmaksızın %100 çevrimdışı çalışır. Gizlilik politikası: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 ilk sürüm: Hassas shot zamanlayıcı, 2D ekstraksiyon pusulası, öğütücü mikron dönüştürücü ve Hızlı Ayarlar widget'ı."
    },
    "ar": {
        "title": "ShotDial: إسبريسو وتقطير",
        "short_desc": "مؤقت إسبريسو احترافي، بوصلة استخلاص 2D ومحول ميكرون دون إنترنت.",
        "full_desc": """أتقن استخلاص قهوتك مع ShotDial، مختبر الباريستا المستوحى من الغرفة المظلمة والمصمم لعشاق الإسبريسو والتقطير بدقة. سواء كنت تقوم بمعايرة محصول مفرد التحميص الفاتح أو استخلاص ريستريتو كلاسيكي، يزودك ShotDial بقياسات احترافية.

الميزات الرئيسية:
- مؤقت شوت دقيق: كرونوغراف متعدد المراحل مع تنبيهات لمسية للترطيب المسبق، القطرة الأولى، والوقت الإجمالي.
- بوصلة الاستخلاص ثنائية الأبعاد: تشخيص الاستخلاص الزائد والناقص وقنوات التدفق فورياً عبر شبكة Barista Hustle.
- محول ميكرون المطاحن: معايرة الطكات بدقة ميكرونية لشفرات أسطورية مثل Comandante C40 و 1Zpresso و Niche Zero و DF64.
- منحنى التغريز والنضارة: تتبع تواريخ التحميص لنوافذ الاستخلاص المثالية.
- زر الإعدادات السريعة ووجيت Glance: ابدأ المؤقت أو اعرض الحبوب النشطة مباشرة من الشاشة الرئيسية.
- ماسح أكياس القهوة بالذكاء الاصطناعي Pro: استخدم Gemini 2.5 لاستخراج المحمصة والمنشأ وتوصيات الطحن تلقائياً.
- مزامنة الخزنة السحابية: مزامنة أرشيف الحبوب وسجلاتك بأمان عبر Firebase Auth و Cloud Firestore.

ضمان الخصوصية والعمل بدون إنترنت:
يعمل ShotDial بدون إنترنت 100% وبدون قيود تسجيل اجبارية. سياسة الخصوصية: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial""",
        "changelog": "v1.0.0 الإصدار الأول: مؤقت شوت دقيق، بوصلة استخلاص 2D، محول ميكرون المطاحن، ووجيت الإعدادات السريعة."
    }
}

def generate_fastlane_metadata():
    for loc in LOCALES:
        code = loc["code"]
        f_dir = loc["fastlane"]
        base_path = os.path.join(BASE_DIR, f"fastlane/metadata/android/{f_dir}")
        os.makedirs(os.path.join(base_path, "changelogs"), exist_ok=True)
        
        trans = FASTLANE_TRANSLATIONS[f_dir]
        
        with open(os.path.join(base_path, "title.txt"), "w", encoding="utf-8") as f:
            f.write(trans["title"])
        with open(os.path.join(base_path, "short_description.txt"), "w", encoding="utf-8") as f:
            f.write(trans["short_desc"])
        with open(os.path.join(base_path, "full_description.txt"), "w", encoding="utf-8") as f:
            f.write(trans["full_desc"])
        with open(os.path.join(base_path, "changelogs/10000.txt"), "w", encoding="utf-8") as f:
            f.write(trans["changelog"])
    print("Generated all 12 Fastlane metadata folders.")

DOC_TRANSLATIONS = {
    "es": {
        "readme": """# ShotDial (`shot-dial`)

Temporizador de espresso de precisión, brújula de extracción 2D, conversor de micras de molinillo y bóveda de granos de café diseñados con estética de estudio Darkroom.

## Aspectos Destacados de Diseño y Arquitectura
- **Arquetipo de Diseño:** Darkroom Studio (superficies ricas en carbón `#11100F`, reflejos de papel cálido `#FBF8F3`, terracota `#8C3B1E` y acentos verde bosque `#355E4B`).
- **Tipografía:** Fraunces (Display) + IBM Plex Mono (temporizadores tabulares y números TDS/EY).
- **Dual Flavors:** Variante `foss` 100% de código abierto (sin rastreadores, offline) y variante `play` con inicio de sesión de Google opcional y sincronización con Firebase Cloud Firestore.
- **Superpoderes Android Nativos:** Tile de Configuración Rápida para cronógrafo de espresso instantáneo y widget Glance de grano activo.

## Funciones Free vs Pro
- **Versión Free:** Temporizador de espresso y pour-over 100% offline, brújula de extracción 2D, conversor de clics de molinillo a micras y seguimiento de frescura por edad de tueste.
- **Versión Pro:** Escáner de etiquetas de bolsas de café por IA (Firebase AI Logic Gemini 2.5), sincronización de bóveda en la nube multidispositivo, exportación de PDF SOP para cafeterías y gráficos históricos de tendencia de extracción.

## Compilación y Pruebas
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantía de Privacidad
ShotDial funciona 100% offline sin registro obligatorio.
Política de Privacidad: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Todos los derechos reservados.""",
        "privacy": """# Política de Privacidad de ShotDial

**Fecha de vigencia:** Diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, UK  
**Correo de contacto / facturación:** maanindersinghsidhu@gmail.com  
**Teléfono:** +447821354276

## 1. Funcionamiento Offline y Almacenamiento Local
ShotDial está diseñado con un enfoque offline-first. Tu bóveda de granos de café, registros de extracción, cálculos de refractómetro TDS/EY, calibraciones de muelas y preferencias se almacenan localmente en tu dispositivo mediante Android Room y DataStore. Las funciones principales no requieren cuenta ni conexión a internet.

## 2. Sincronización Cloud Opcional y Autenticación de Google
Si decides explícitamente iniciar sesión con Google en las Preferencias del Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial se autentica mediante Google Credential Manager y la plataforma de identidad de Firebase aislada por inquilino (`shot-dial-8qdbo`). Solo tus perfiles de granos, calibraciones y registros de extracción se sincronizan en tu documento de usuario privado en Cloud Firestore (`shot-dial`). Puedes cerrar sesión en cualquier momento y seguir usando ShotDial 100% de forma local.

## 3. Escáner IA de Etiquetas de Café
Cuando tocas **Escanear Foto de Bolsa** bajo el desbloqueo Pro, la imagen seleccionada se transmite de forma segura a Firebase AI Logic (Gemini 2.5 Flash) únicamente para extraer el tostador, origen, proceso, fecha de tueste, altitud y notas de cata. No se produce acceso continuo a la cámara ni recopilación en segundo plano.

## 4. Pagos y Google Play Billing
Las suscripciones y desbloqueos Pro de por vida se procesan exclusivamente a través de Google Play Billing. Northfield Software LTD no recopila ni almacena datos de tarjetas de pago.

## 5. Exportaciones y Control del Usuario
Puedes exportar tus registros de granos y shots en cualquier momento como CSV, respaldo JSON, tarjetas de receta en Markdown o hojas SOP en PDF, o eliminar granos y registros individuales dentro de la app.

## 6. Contacto
Para consultas de privacidad o solicitudes de eliminación de datos, contacta a **maanindersinghsidhu@gmail.com**."""
    },
    "pt-BR": {
        "readme": """# ShotDial (`shot-dial`)

Temporizador de espresso de precisão, bússola de extração 2D, conversor de micras de moedor e cofre de grãos projetados em estética Darkroom Studio.

## Destaques de Design e Arquitetura
- **Arquétipo de Design:** Darkroom Studio (superfícies ricas em carvão `#11100F`, destaques em papel quente `#FBF8F3`, terracota `#8C3B1E` e verde floresta `#355E4B`).
- **Tipografia:** Fraunces (Display) + IBM Plex Mono (cronômetros tabulares e números TDS/EY).
- **Dual Flavors:** Variante 100% open-source `foss` (sem rastreadores, offline) e variante `play` com login opcional do Google e sincronização com Firebase Cloud Firestore.
- **Superpoderes Android Nativos:** Tile de Configurações Rápidas para cronógrafo instantâneo e widget Glance de grão ativo.

## Recursos Free vs Pro
- **Versão Free:** Timer de espresso e pour-over 100% offline, bússola de extração 2D, conversor de cliques em micras e rastreamento de frescor por idade da torra.
- **Versão Pro:** Scanner de rótulos por IA (Firebase AI Logic Gemini 2.5), sincronização de cofre em nuvem multi-dispositivo, exportação de PDF SOP para cafeterias e gráficos históricos de extração.

## Compilação e Testes
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantia de Privacidade
O ShotDial funciona 100% offline sem cadastros obrigatórios.
Política de Privacidade: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Todos os direitos reservados.""",
        "privacy": """# Política de Privacidade do ShotDial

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
Para dúvidas de privacidade ou exclusão de dados, entre em contato com **maanindersinghsidhu@gmail.com**."""
    },
    "fr": {
        "readme": """# ShotDial (`shot-dial`)

Minuteur d'espresso de précision, boussole d'extraction 2D, convertisseur de microns et coffre à grains conçus dans l'esthétique Darkroom Studio.

## Points Clés du Design et de l'Architecture
- **Archétype de Design :** Darkroom Studio (surfaces charbon riches `#11100F`, reflets papier chaud `#FBF8F3`, terracotta `#8C3B1E` et accents vert forêt `#355E4B`).
- **Typographie :** Fraunces (Display) + IBM Plex Mono (compteurs tabulaires et chiffres TDS/EY).
- **Dual Flavors :** Variante 100% open-source `foss` (sans traqueurs, hors-ligne) et variante `play` avec connexion Google optionnelle et synchronisation Firebase Cloud Firestore.
- **Superpouvoirs Android Natifs :** Tuile de paramètres rapides pour chronographe instantané et widget Glance du grain actif.

## Fonctionnalités Free vs Pro
- **Version Free :** Minuteur espresso et pour-over 100% hors-ligne, boussole d'extraction 2D, convertisseur de clics en microns et suivi de la fraîcheur.
- **Version Pro :** Scanner de paquets par IA (Firebase AI Logic Gemini 2.5), synchro Cloud multi-appareil, export PDF SOP pour cafés et graphiques de tendance historiques.

## Compilation et Tests
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garantie de Confidentialité
ShotDial fonctionne 100% hors-ligne sans inscription obligatoire.
Politique de Confidentialité : https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tous droits réservés.""",
        "privacy": """# Politique de Confidentialité de ShotDial

**Date d'entrée en vigueur :** Décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, UK  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**Téléphone :** +447821354276

## 1. Stockage Local et Mode Hors-Ligne
ShotDial est conçu pour fonctionner principalement hors-ligne. Votre coffre à grains, vos historiques d'extraction, vos calculs TDS/EY, vos calibres de meules et vos préférences sont stockés localement sur votre appareil via Android Room et DataStore. Les fonctionnalités principales ne nécessitent ni compte ni connexion internet.

## 2. Synchronisation Cloud Optionnelle et Authentification Google
Si vous choisissez explicitement de vous connecter avec Google dans les Préférences du Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial s'authentifie via Google Credential Manager et Firebase Identity Platform (`shot-dial-8qdbo`). Seuls vos profils de grains, calibres de mouture et historiques de shots sont synchronisés dans votre document utilisateur privé sur Cloud Firestore (`shot-dial`). Vous pouvez vous déconnecter à tout moment et continuer à utiliser ShotDial 100% localement.

## 3. Scanner IA de Paquets de Café
Lorsque vous appuyez sur **Scanner la Photo du Paquet** (déblocage Pro), l'image sélectionnée est transmise de manière sécurisée à Firebase AI Logic (Gemini 2.5 Flash) uniquement pour extraire le torréfacteur, l'origine, le processus, la date de torréfaction et les notes de dégustation. Aucun accès persistant à la caméra ou collecte en arrière-plan n'a lieu.

## 4. Paiements et Google Play Billing
Les abonnements et déblocages Pro à vie sont traités exclusivement par Google Play Billing. Northfield Software LTD ne collecte ni ne stocke aucune donnée de carte bancaire.

## 5. Exportations et Contrôle Utilisateur
Vous pouvez exporter à tout moment vos historiques de shots et votre coffre sous forme de CSV, sauvegarde JSON, fiches de recettes en Markdown ou feuilles SOP en PDF, ou supprimer des éléments directement dans l'application.

## 6. Contact
Pour toute question relative à la confidentialité ou demande de suppression de données, contactez **maanindersinghsidhu@gmail.com**."""
    },
    "de": {
        "readme": """# ShotDial (`shot-dial`)

Präzisions-Espresso-Timer, 2D-Extraktionskompass, Mühlen-Mikron-Konverter und Bohnentresor in Darkroom-Studio-Ästhetik.

## Design- & Architektur-Highlights
- **Design-Archetyp:** Darkroom Studio (dunkle Kohle-Oberflächen `#11100F`, warme Papier-Highlights `#FBF8F3`, Terrakotta `#8C3B1E` und Waldgrün `#355E4B`).
- **Typografie:** Fraunces (Display) + IBM Plex Mono (tabellarische Timer und TDS/EY-Werte).
- **Dual Flavors:** 100% Open-Source `foss`-Variante (keine Tracker, offline) und `play`-Variante mit optionalem Google-Login und Firebase Cloud Firestore-Sync.
- **Native Android-Superkräfte:** Schnelleinstellungskachel für den Espresso-Chronographen und Glance-Widget für aktive Bohnen.

## Free vs. Pro Funktionen
- **Free-Stufe:** 100% Offline-Espresso- & Pour-Over-Timer, 2D-Extraktionskompass, Mühlen-Mikron-Konverter und Frischeverfolgung.
- **Pro-Stufe:** KI-Kaffeebeutel-Scanner (Firebase AI Logic Gemini 2.5), Multi-Device-Cloud-Tresor-Sync, Cafe-SOP-PDF-Export und historische EY%-Trenddiagramme.

## Kompilierung & Tests
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Datenschutzgarantie
ShotDial arbeitet zu 100% offline ohne Zwangsanmeldung.
Datenschutzrichtlinie: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Alle Rechte vorbehalten.""",
        "privacy": """# ShotDial Datenschutzrichtlinie

**Gültigkeitsdatum:** Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Telefon:** +447821354276

## 1. Lokale Speicherung & Offline-Fokus
ShotDial ist offline-first konzipiert. Ihr Bohnentresor, Extraktionsprotokolle, TDS/EY-Berechnungen, Mahlscheiben-Kalibrierungen und Einstellungen werden lokal auf Ihrem Gerät mittels Android Room und DataStore gespeichert. Kernfunktionen erfordern weder ein Konto noch eine Internetverbindung.

## 2. Optionale Cloud-Synchronisation & Google-Anmeldung
Wenn Sie sich in den Studio-Einstellungen (`OPTIONAL CLOUD VAULT SYNC`) explizit für die Anmeldung mit Google entscheiden, authentifiziert sich ShotDial über den Google Credential Manager und die isolierte Firebase Identity Platform (`shot-dial-8qdbo`). Nur Ihre Bohnenprofile, Mahlkalibrierungen und Shot-Protokolle werden in Ihrem privaten Benutzerdokument in Cloud Firestore (`shot-dial`) synchronisiert. Sie können sich jederzeit abmelden und ShotDial zu 100% lokal weiterverwenden.

## 3. KI-Kaffeebeutel-Scanner
Wenn Sie auf **Beutelfoto scannen** tippen (Pro-Freischaltung), wird das ausgewählte Bild sicher an Firebase AI Logic (Gemini 2.5 Flash) übertragen, ausschließlich um Rösterei, Herkunft, Aufbereitung, Röstdatum und Verkostungsnotizen zu extrahieren. Es findet kein permanenter Kamerazugriff oder Hintergrund-Tracking statt.

## 4. Zahlungen & Google Play Billing
Abonnements und lebenslange Pro-Freischaltungen werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erfasst oder speichert keine Zahlungskartendaten.

## 5. Exporte & Benutzerkontrolle
Sie können Ihre Shot-Protokolle und Bohnen jederzeit als CSV, JSON-Backup, Markdown-Rezeptkarten oder PDF-SOP-Blätter exportieren oder einzelne Einträge in der App löschen.

## 6. Kontakt
Für Datenschutzanfragen oder Löschungsanträge kontaktieren Sie **maanindersinghsidhu@gmail.com**."""
    },
    "it": {
        "readme": """# ShotDial (`shot-dial`)

Timer espresso di precisione, bussola d'estrazione 2D, convertitore micron per macinino e caveau di chicchi in estetica Darkroom Studio.

## Punti Salienti di Design e Architettura
- **Archetipo di Design:** Darkroom Studio (superfici carbone profondo `#11100F`, riflessi caldi in carta `#FBF8F3`, terracotta `#8C3B1E` e verde bosco `#355E4B`).
- **Tipografia:** Fraunces (Display) + IBM Plex Mono (timer tabulari e valori TDS/EY).
- **Dual Flavors:** Variante `foss` 100% open-source (zero tracker, offline) e variante `play` con login Google opzionale e sincronizzazione Firebase Cloud Firestore.
- **Superpoteri Android Nativi:** Tile Quick Settings per cronografo istantaneo e widget Glance per il chicco attivo.

## Funzionalità Free vs Pro
- **Versione Free:** Timer espresso e pour-over 100% offline, bussola d'estrazione 2D, convertitore clic-micron e tracciamento freschezza.
- **Versione Pro:** Scanner etichette IA (Firebase AI Logic Gemini 2.5), sincronizzazione cloud multi-dispositivo, export PDF SOP e grafici storici EY%.

## Compilazione e Test
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Garanzia di Privacy
ShotDial funziona al 100% offline senza registrazione obbligatoria.
Informativa sulla Privacy: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tutti i diritti riservati.""",
        "privacy": """# Informativa sulla Privacy di ShotDial

**Data di Efficacia:** Dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, UK  
**E-mail di Contatto:** maanindersinghsidhu@gmail.com  
**Telefono:** +447821354276

## 1. Memorizzazione Locale e Approccio Offline
ShotDial è progettato con un'architettura offline-first. Il caveau dei chicchi, i registri di estrazione, i calcoli TDS/EY, le calibrazioni delle macine e le preferenze sono memorizzati localmente sul dispositivo tramite Android Room e DataStore. Le funzioni principali non richiedono account né connessione a Internet.

## 2. Sincronizzazione Cloud Facoltativa e Autenticazione Google
Se scegli esplicitamente di accedere con Google nelle Preferenze dello Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial si autentica tramite Google Credential Manager e la piattaforma Firebase isolata (`shot-dial-8qdbo`). Solo i profili dei chicchi, le calibrazioni e i registri degli shot vengono sincronizzati nel tuo documento utente privato su Cloud Firestore (`shot-dial`). Puoi disconnetterti in qualsiasi momento e continuare a usare ShotDial al 100% in locale.

## 3. Scanner IA per Etichette di Caffè
Quando tocchi **Scansiona Foto Pacchetto** (sblocco Pro), l'immagine selezionata viene trasmessa in modo sicuro a Firebase AI Logic (Gemini 2.5 Flash) esclusivamente per estrarre torrefattore, origine, processo, data di torrefazione e note di degustazione. Non si verificano accessi continui alla fotocamera né raccolte in background.

## 4. Pagamenti e Google Play Billing
Gli abbonamenti e gli sblocchi Pro a vita sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non raccoglie né memorizza dati di carte di pagamento.

## 5. Esportazioni e Controllo Utente
Puoi esportare in qualsiasi momento i registri degli shot e il caveau in formato CSV, backup JSON, schede ricetta in Markdown o fogli SOP in PDF, oppure eliminare singoli elementi all'interno dell'app.

## 6. Contatto
Per richieste sulla privacy o cancellazione dei dati, contatta **maanindersinghsidhu@gmail.com**."""
    },
    "ja": {
        "readme": """# ShotDial (`shot-dial`)

ダークルームスタジオのエステティックでデザインされた、高精度エスプレッソタイマー、2D抽出コンパス、グラインダミクロンコンバーター、コーヒー豆ボルト。

## デザインとアーキテクチャのハイライト
- **デザインアーキタイプ：** Darkroom Studio（リッチなチャコール表面 `#11100F`、温かみのあるペーパーハイライト `#FBF8F3`、テラコッタ `#8C3B1E`、フォレストグリーン `#355E4B`）。
- **タイポグラフィ：** Fraunces (ディスプレイ) + IBM Plex Mono (表形式タイマーおよびTDS/EY数値)。
- **デュアルフレーバー：** 100%オープンソースの `foss` バリアント（トラッカーなし、オフライン）と、オプションのGoogleサインインおよびFirebase Cloud Firestore同期を備えた `play` バリアント。
- **ネイティブAndroidスーパーパワー：** 瞬時クロノグラフ用のクイック設定タイルと、アクティブ豆を表示するGlanceウィジェット。

## Free vs Pro 機能
- **Freeプラン：** 100%オフラインのエスプレッソ＆ハンドドリップタイマー、2D抽出コンパス、グラインダークリックミクロンコンバーター、焙煎経過日数による鮮度トラッキング。
- **Proプラン：** AIコーヒー豆袋スキャナー（Firebase AI Logic Gemini 2.5）、マルチデバイスクラウドボルト同期、カフェSOP PDFエクスポート、過去の抽出トレンドチャート。

## ビルドとテスト
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## プライバシー保証
ShotDialは強制的なアカウント登録なしで100%オフラインで動作します。
プライバシーポリシー：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. All rights reserved.""",
        "privacy": """# ShotDial プライバシーポリシー

**発効日：** 2026年12月  
**開発者：** Northfield Software LTD (Maani Singh)  
**登録住所：** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス：** maanindersinghsidhu@gmail.com  
**電話番号：** +447821354276

## 1. オフラインファーストとローカルデータストレージ
ShotDialはオフラインファーストで構築されています。コーヒー豆のボルト、抽出ログ、屈折計TDS/EY計算、グラインダーの刃のキャリブレーション、環境設定は、Android RoomとDataStoreを使用してデバイス上にローカルに保存されます。コア機能にアカウントやインターネット接続は必要ありません。

## 2. オプションのクラウド同期とGoogle認証
スタジオ環境設定（`OPTIONAL CLOUD VAULT SYNC`）でGoogleサインインを明示的に選択した場合、ShotDialはGoogle Credential Managerとテナント分離されたFirebase Identity Platform（`shot-dial-8qdbo`）を使用して認証を行います。Cloud Firestore上のプライベートユーザードキュメント（`shot-dial`）には、コーヒー豆のプロファイル、グラインダーのキャリブレーション、抽出ログのみが同期されます。いつでもサインアウトして、ShotDialを引き続き100%ローカルで使用できます。

## 3. AIコーヒー豆袋スキャナー
Proアンロック時に**豆袋の写真をスキャン**をタップすると、選択した画像はロースター、産地、精製方法、焙煎日、カッピングノートの抽出のみを目的として、Firebase AI Logic（Gemini 2.5 Flash）に安全に送信されます。バックグラウンドでの常時カメラアクセスやデータ収集は行われません。

## 4. 決済とGoogle Play Billing
サブスクリプションおよび永続的なProアンロックは、Google Play Billingを通じてのみ処理されます。Northfield Software LTDは決済カード情報を収集・保存しません。

## 5. エクスポートとユーザーコントロール
抽出ログや豆ボルトはいつでもCSV、JSONバックアップ、Markdownレシピカード、PDF SOPシートとしてエクスポートできるほか、アプリ内で個別の豆やログを削除できます。

## 6. 連絡先
プライバシーに関するお問い合わせやデータ削除のご要望は、**maanindersinghsidhu@gmail.com**までご連絡ください。"""
    },
    "ko": {
        "readme": """# ShotDial (`shot-dial`)

다크룸 스튜디오 감성으로 디자인된 정밀 에스프레소 샷 타이머, 2D 추출 컴퍼스, 그라인더 미크론 환산기 및 원두 볼트.

## 디자인 및 아키텍처 하이라이트
- **디자인 아키타입:** Darkroom Studio (풍부한 차콜 표면 `#11100F`, 따뜻한 페이퍼 하이라이트 `#FBF8F3`, 테라코타 `#8C3B1E`, 포레스트 그린 `#355E4B`).
- **타이포그래피:** Fraunces (디스플레이) + IBM Plex Mono (표 형태 타이머 및 TDS/EY 수치).
- **듀얼 플레이버:** 100% 오픈소스 `foss` 버전(추적기 없음, 오프라인) 및 선택적 Google 로그인과 Firebase Cloud Firestore 동기화가 포함된 `play` 버전.
- **네이티브 안드로이드 슈퍼파워:** 즉시 에스프레소 크로노그래프를 위한 퀵 설정 타일 및 활성 원두 Glance 위젯.

## Free vs Pro 기능
- **Free 티어:** 100% 오프라인 에스프레소 & 푸어오버 타이머, 2D 추출 컴퍼스, 그라인더 클릭 미크론 환산기, 로스팅 일자 신선도 추적.
- **Pro 티어:** AI 커피 패키지 스캐너(Firebase AI Logic Gemini 2.5), 멀티 디바이스 클라우드 볼트 동기화, 카페 SOP PDF 내보내기, 역대 추출 트렌드 차트.

## 빌드 및 테스트
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## 프라이버시 보장
ShotDial은 강제 회원가입 없이 100% 오프라인으로 작동합니다.
개인정보 처리방침: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. All rights reserved.""",
        "privacy": """# ShotDial 개인정보 처리방침

**시행일:** 2026년 12월  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**전화번호:** +447821354276

## 1. 오프라인 우선 및 로컬 데이터 저장
ShotDial은 오프라인 우선(offline-first) 아키텍처로 구축되었습니다. 원두 볼트, 추출 로그,굴절계 TDS/EY 계산, 그라인더 버 캘리브레이션 및 환경설정은 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다. 핵심 기능은 계정이나 인터넷 연결을 필요로 하지 않습니다.

## 2. 선택적 클라우드 동기화 및 Google 인증
스튜디오 환경설정(`OPTIONAL CLOUD VAULT SYNC`)에서 Google 로그인을 명시적으로 선택하면, ShotDial은 Google Credential Manager 및 테넌트 격리된 Firebase Identity Platform(`shot-dial-8qdbo`)을 사용하여 인증합니다. Cloud Firestore(`shot-dial`)의 비공개 사용자 문서에는 원두 프로필, 그라인더 캘리브레이션, 샷 로그만 동기화됩니다. 언제든지 로그아웃하고 ShotDial을 100% 로컬로 계속 사용할 수 있습니다.

## 3. AI 원두 패키지 스캐너
Pro 잠금 해제 상태에서 **패키지 사진 스캔**을 탭하면, 선택한 이미지가 로스터, 산지, 가공 방식, 로스팅 일자, 커핑 노트를 추출할 목적으로만 Firebase AI Logic(Gemini 2.5 Flash)으로 안전하게 전송됩니다. 백그라운드에서의 상시 카메라 접근이나 데이터 수집은 발생하지 않습니다.

## 4. 결제 및 Google Play Billing
구독 및 평생 Pro 잠금 해제는 Google Play Billing을 통해서만 처리됩니다. Northfield Software LTD는 결제 카드 정보를 수집하거나 저장하지 않습니다.

## 5. 내보내기 및 사용자 제어
언제든지 샷 로그와 원두 볼트를 CSV, JSON 백업, Markdown 레시피 카드, PDF SOP 시트로 내보내거나 앱 내에서 개별 항목을 삭제할 수 있습니다.

## 6. 문의
프라이버시 관련 문의나 데이터 삭제 요청은 **maanindersinghsidhu@gmail.com**으로 연락해 주세요."""
    },
    "zh-CN": {
        "readme": """# ShotDial (`shot-dial`)

采用暗房工作室（Darkroom Studio）美学设计的精算意式计时器、2D 萃取罗盘、磨豆机微米换算器与咖啡豆库。

## 设计与架构亮点
- **设计原型：** Darkroom Studio（丰富的碳灰色表面 `#11100F`、温暖的纸质高光 `#FBF8F3`、 terracotta 陶土色 `#8C3B1E` 以及森林绿 `#355E4B`）。
- **排版：** Fraunces（标题展示）+ IBM Plex Mono（表格化计时器及 TDS/EY 数值）。
- **双版本（Dual Flavors）：** 100% 开源的 `foss` 版本（无跟踪器、离线可用）以及带有可选 Google 登录和 Firebase Cloud Firestore 同步的 `play` 版本。
- **原生 Android 超能力：** 用于即时意式 chronometer 的快捷设置卡片与活跃豆库 Glance 小组件。

## 免费版 vs 专业版功能
- **免费版：** 100% 离线意式与手冲计时器、2D 萃取罗盘、磨豆机刻度微米转换器及烘焙天数新鲜度追踪。
- **专业版：** AI 咖啡豆袋扫描仪（Firebase AI Logic Gemini 2.5）、多设备云端豆库同步、咖啡馆 SOP PDF 导出及历史萃取趋势图表。

## 构建与测试
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## 隐私保证
ShotDial 100% 离线运行，无需强制注册。
隐私政策：https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. 保留所有权利。""",
        "privacy": """# ShotDial 隐私政策

**生效日期：** 2026 年 12 月  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**电话：** +447821354276

## 1. 离线优先与本地数据存储
ShotDial 采用离线优先架构构建。您的咖啡豆库、萃取日志、折光仪 TDS/EY 计算、磨豆机刀盘校准以及偏好设置均通过 Android Room 和 DataStore 本地存储在您的设备上。核心功能无需账户或互联网连接。

## 2. 可选云端同步与 Google 认证
如果您在工作室偏好设置（`OPTIONAL CLOUD VAULT SYNC`）中明确选择使用 Google 登录，ShotDial 将通过 Google Credential Manager 和独立隔离的 Firebase Identity Platform（`shot-dial-8qdbo`）进行身份验证。只有您的咖啡豆配置文件、研磨校准和萃取日志会同步到您在 Cloud Firestore（`shot-dial`）上的私有用户文档中。您可以随时退出登录并继续 100% 本地使用 ShotDial。

## 3. AI 咖啡豆袋扫描仪
当您在解锁专业版后点击**扫描豆袋照片**时，所选图片将被安全传输至 Firebase AI Logic（Gemini 2.5 Flash），其目的仅限于提取烘焙商、产地、处理法、烘焙日期及风味描述。不会进行任何后台常驻相机访问或数据收集。

## 4. 支付与 Google Play 计费
订阅和永久专业版解锁均通过 Google Play 计费独家处理。Northfield Software LTD 不会收集或存储任何支付卡信息。

## 5. 导出与用户控制
您可以随时将萃取日志和咖啡豆库导出为 CSV、JSON 备份、Markdown 配方卡片或 PDF SOP 报表，也可以直接在应用内删除单条咖啡豆或萃取记录。

## 6. 联系我们
如需隐私咨询或数据删除请求，请联系 **maanindersinghsidhu@gmail.com**。"""
    },
    "hi": {
        "readme": """# ShotDial (`shot-dial`)

डार्करूम स्टूडियो सौंदर्यशास्त्र के साथ डिज़ाइन किया गया सटीक एस्प्रेसो शॉट टाइमर, 2D निष्कर्षण कम्पास, ग्राइंडर माइक्रोन कनवर्टर और कॉफी बीन वॉल्ट।

## डिज़ाइन और वास्तुकला की मुख्य विशेषताएं
- **डिज़ाइन Archetype:** Darkroom Studio (समृद्ध चारकोल सतहें `#11100F`, गर्म पेपर हाइलाइट्स `#FBF8F3`, टेराकोटा `#8C3B1E` और फ़ॉरेस्ट ग्रीन `#355E4B`)।
- **टाइपोग्राफी:** Fraunces (डिस्प्ले) + IBM Plex Mono (सारणीबद्ध टाइमर और TDS/EY नंबर)।
- **डुअल फ्लेवर:** 100% ओपन-सोर्स `foss` संस्करण (शून्य ट्रैकर्स, ऑफ़लाइन) और वैकल्पिक Google लॉगिन और Firebase Cloud Firestore सिंक के साथ `play` संस्करण।
- **मूल एंड्रॉइड सुपरपावर:** तत्काल एस्प्रेसो क्रोनograph के लिए क्विक सेटिंग्स टाइल और एक्टिव बीन Glance विजेट।

## फ्री बनाम प्रो सुविधाएँ
- **फ्री टियर:** 100% ऑफ़लाइन एस्प्रेसो और पोर-ओवर टाइमर, 2D निष्कर्षण कम्पास, ग्राइंडर क्लिक माइक्रोन कनवर्टर, और रोस्ट आयु ताज़ापन ट्रैकिंग।
- **प्रो टियर:** AI कॉफी बैग लेबल स्कैनर (Firebase AI Logic Gemini 2.5), मल्टी-डिवाइस क्लाउड वॉल्ट सिंक, कैफे SOP PDF निर्यात, और ऐतिहासिक निष्कर्षण प्रवृत्ति चार्ट।

## निर्माण और परीक्षण
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## गोपनीयता की गारंटी
ShotDial शून्य जबरन पंजीकरण के साथ 100% ऑफ़लाइन काम करता है।
गोपनीयता नीति: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. सर्वाधिकार सुरक्षित।""",
        "privacy": """# ShotDial गोपनीयता नीति

**प्र प्रभावी तिथि:** दिसंबर 2026  
**डेवलपर:** Northfield Software LTD (Maani Singh)  
**पंजीकृत पता:** 89 Queens Head Road, Birmingham, UK  
**संपर्क ईमेल:** maanindersinghsidhu@gmail.com  
**फ़ोन:** +447821354276

## 1. ऑफ़लाइन-प्रथम और स्थानीय डेटा संग्रहण
ShotDial को ऑफ़लाइन-प्रथम वास्तुकला के साथ बनाया गया है। आपकी कॉफी बीन वॉल्ट, निष्कर्षण लॉग, रिफ्रैक्टोमीटर TDS/EY गणना, ग्राइंडर बुर कैलिब्रेशन और प्राथमिकताएं Android Room और DataStore का उपयोग करके आपके डिवाइस पर स्थानीय रूप से संग्रहीत की जाती हैं। मुख्य सुविधाओं के लिए किसी खाते या इंटरनेट कनेक्शन की आवश्यकता नहीं होती है।

## 2. वैकल्पिक क्लाउड सिंक और Google प्रमाणीकरण
यदि आप स्टूडियो प्राथमिकताओं (`OPTIONAL CLOUD VAULT SYNC`) में स्पष्ट रूप से Google के साथ साइन इन करना चुनते है, तो ShotDial Google Credential Manager और tenant-isolated Firebase Identity Platform (`shot-dial-8qdbo`) का उपयोग करके प्रमाणित करता है। केवल आपकी बीन प्रोफ़ाइल, ग्राइंड कैलिब्रेशन और शॉट लॉग Cloud Firestore (`shot-dial`) पर आपके निजी उपयोगकर्ता दस्तावेज़ में सिंक किए जाते हैं। आप किसी भी समय साइन आउट कर सकते हैं और 100% स्थानीय रूप से ShotDial का उपयोग जारी रख सकते हैं।

## 3. AI कॉफी-बैग लेबल स्कैनर
जब आप प्रो अनलॉक के तहत **बैग फोटो स्कैन करें** पर टैप करते हैं, तो चयनित छवि को रोस्टर, मूल, प्रक्रिया, रोस्ट तिथि और टेस्टिंग नोट्स निकालने के लिए विशेष रूप से Firebase AI Logic (Gemini 2.5 Flash) पर सुरक्षित रूप से प्रेषित किया जाता है। कोई पृष्ठभूमि कैमरा एक्सेस या निरंतर संग्रह नहीं होता है।

## 4. भुगतान और Google Play बिलिंग
सदस्यता और आजीवन प्रो अनलॉक विशेष रूप से Google Play बिलिंग के माध्यम से संसाधित किए जाते हैं। Northfield Software LTD भुगतान कार्ड विवरण एकत्र या संग्रहीत नहीं करता है।

## 5. निर्यात और उपयोगकर्ता नियंत्रण
आप किसी भी समय अपने शॉट लॉग और बीन वॉल्ट को CSV, JSON बैकअप, Markdown रेसिपी कार्ड, या PDF SOP शीट के रूप में निर्यात कर सकते हैं, या ऐप के भीतर व्यक्तिगत बीन्स और शॉट रिकॉर्ड हटा सकते हैं।

## 6. संपर्क
गोपनीयता पूछताछ या डेटा हटाने के अनुरोधों के लिए, **maanindersinghsidhu@gmail.com** पर संपर्क करें।"""
    },
    "id": {
        "readme": """# ShotDial (`shot-dial`)

Timer espresso presisi, kompas ekstraksi 2D, konverter mikron grinder, dan brankas biji kopi yang dirancang dengan estetika Darkroom Studio.

## Sorotan Desain & Arsitektur
- **Arketipe Desain:** Darkroom Studio (permukaan arang kaya `#11100F`, sorotan kertas hangat `#FBF8F3`, terakota `#8C3B1E`, dan hijau hutan `#355E4B`).
- **Tipografi:** Fraunces (Tampilan) + IBM Plex Mono (timer tabular dan angka TDS/EY).
- **Dual Flavors:** Varian 100% open-source `foss` (tanpa pelacak, offline) dan varian `play` dengan login Google opsional dan sinkronisasi Firebase Cloud Firestore.
- **Superpower Android Asli:** Ubin Quick Settings untuk kronograf espresso instan dan widget Glance biji aktif.

## Fitur Free vs Pro
- **Tier Free:** Timer espresso & pour-over 100% offline, kompas ekstraksi 2D, konverter klik grinder ke mikron, dan pelacakan kesegaran usia sangrai.
- **Tier Pro:** Pemindai label kemasan kopi AI (Firebase AI Logic Gemini 2.5), sinkronisasi brankas cloud multi-perangkat, ekspor PDF SOP kafe, dan grafik tren ekstraksi historis.

## Build & Pengujian
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Jaminan Privasi
ShotDial bekerja 100% offline tanpa wajib registrasi akun.
Kebijakan Privasi: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Seluruh hak cipta dilindungi undang-undang.""",
        "privacy": """# Kebijakan Privasi ShotDial

**Tanggal Efektif:** Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**Telepon:** +447821354276

## 1. Penyimpanan Lokal & Berorientasi Offline
ShotDial dibangun dengan arsitektur offline-first. Brankas biji kopi, catatan ekstraksi, perhitungan TDS/EY, kalibrasi burr grinder, dan preferensi Anda disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Fitur inti tidak memerlukan akun atau koneksi internet.

## 2. Sinkronisasi Cloud Opsional & Autentikasi Google
Jika Anda secara eksplisit memilih untuk masuk dengan Google di Pengaturan Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial mengautentikasi menggunakan Google Credential Manager dan platform identitas Firebase terisolasi (`shot-dial-8qdbo`). Hanya profil biji, kalibrasi gilingan, dan log shot Anda yang disinkronkan ke dokumen pengguna pribadi Anda di Cloud Firestore (`shot-dial`). Anda dapat keluar kapan saja dan terus menggunakan ShotDial 100% secara lokal.

## 3. Pemindai Label Kantong Kopi AI
Saat Anda mengetuk **Pindai Foto Kemasan** pada buka kunci Pro, gambar yang dipilih dikirimkan secara aman ke Firebase AI Logic (Gemini 2.5 Flash) semata-mata untuk mengekstrak roaster, asal, proses, tanggal sangrai, dan catatan rasa. Tidak ada akses kamera latar belakang atau pengumpulan berkelanjutan yang terjadi.

## 4. Pembayaran & Google Play Billing
Langganan dan pembukaan kunci Pro seumur hidup diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Ekspor & Kontrol Pengguna
Anda dapat mengekspor catatan shot dan brankas biji Anda kapan saja sebagai CSV, cadangan JSON, kartu resep Markdown, atau lembar SOP PDF, atau menghapus item satu per satu di dalam aplikasi.

## 6. Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data, hubungi **maanindersinghsidhu@gmail.com**."""
    },
    "tr": {
        "readme": """# ShotDial (`shot-dial`)

Darkroom Studio estetiğiyle tasarlanmış hassas espresso shot zamanlayıcısı, 2D ekstraksiyon pusulası, öğütücü mikron dönüştürücüsü ve çekirdek kasası.

## Tasarım ve Mimari Öne Çıkanlar
- **Tasarım Arketipi:** Darkroom Studio (zengin kömür yüzeyler `#11100F`, sıcak kağıt vurguları `#FBF8F3`, pişmiş toprak `#8C3B1E` ve orman yeşili `#355E4B`).
- **Tipografi:** Fraunces (Görüntü) + IBM Plex Mono (tablo zamanlayıcıları ve TDS/EY sayıları).
- **Çift Sürüm (Dual Flavors):** %100 açık kaynaklı `foss` varyantı (izleyici yok, çevrimdışı) ve isteğe bağlı Google oturum açma ile Firebase Cloud Firestore senkronizasyonuna sahip `play` varyantı.
- **Yerel Android Süper Güçleri:** Anında espresso kronometresi için Hızlı Ayarlar kutucuğu ve aktif çekirdek Glance widget'ı.

## Free vs Pro Özellikleri
- **Free Sürüm:** %100 çevrimdışı espresso ve pour-over zamanlayıcısı, 2D ekstraksiyon pusulası, öğütücü tıklama mikron dönüştürücüsü ve kavurma yaşı tazelik takibi.
- **Pro Sürüm:** Yapay zeka kahve paketi tarayıcısı (Firebase AI Logic Gemini 2.5), çoklu cihaz bulut kasa senkronizasyonu, kafe SOP PDF dışa aktarımı ve geçmiş ekstraksiyon trend grafikleri.

## Derleme ve Test
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## Gizlilik Garantisi
ShotDial, zorunlu kayıt olmaksızın %100 çevrimdışı çalışır.
Gizlilik Politikası: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. Tüm hakları saklıdır.""",
        "privacy": """# ShotDial Gizlilik Politikası

**Yürürlük Tarihi:** Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Telefon:** +447821354276

## 1. Çevrimdışı Öncelikli ve Yerel Veri Depolama
ShotDial, çevrimdışı öncelikli mimariyle kurulmuştur. Kahve çekirdeği kasanız, ekstraksiyon kayıtlarınız, TDS/EY hesaplamalarınız, öğütücü bıçak kalibrasyonlarınız ve tercihleriniz Android Room and DataStore kullanılarak cihazınızda yerel olarak saklanır. Temel özellikler hesap veya internet bağlantısı gerektirmez.

## 2. İsteğe Bağlı Bulut Senkronizasyonu ve Google Kimlik Doğrulama
Stüdyo Tercihlerinde (`OPTIONAL CLOUD VAULT SYNC`) Google ile oturum açmayı açıkça seçerseniz, ShotDial Google Credential Manager ve izole edilmiş Firebase Identity Platform (`shot-dial-8qdbo`) kullanarak kimlik doğrular. Yalnızca çekirdek profilleriniz, öğütme kalibrasyonlarınız ve shot günlükleriniz Cloud Firestore (`shot-dial`) üzerindeki özel kullanıcı belgenizle senkronize edilir. İstediğiniz zaman oturumu kapatabilir ve ShotDial'ı %100 yerel olarak kullanmaya devam edebilirsiniz.

## 3. Yapay Zeka Kahve Paketi Tarayıcısı
Pro kilit açma altında **Paket Fotoğrafını Tara** seçeneğine dokunduğunuzda, seçilen görüntü kavurucu, menşe, süreç, kavurma tarihi ve tadım notlarını çıkarmak amacıyla güvenli bir şekilde Firebase AI Logic'e (Gemini 2.5 Flash) iletilir. Arka planda sürekli kamera erişimi veya veri toplama gerçekleşmez.

## 4. Ödemeler ve Google Play Billing
Abonelikler ve ömür boyu Pro kilit açmaları yalnızca Google Play Billing aracılığıyla işlenir. Northfield Software LTD ödeme kartı bilgilerini toplamaz veya saklamaz.

## 5. Dışa Aktarımlar ve Kullanıcı Kontrolü
Shot günlüklerinizi ve çekirdek kasanızı istendiğinde CSV, JSON yedekleme, Markdown reçete kartları veya PDF SOP sayfaları olarak dışa aktarabilir ya da uygulama içinde tekil öğeleri silebilirsiniz.

## 6. İletişim
Gizlilik sorguları veya veri silme talepleri için **maanindersinghsidhu@gmail.com** adresine ulaşın."""
    },
    "ar": {
        "readme": """# ShotDial (`shot-dial`)

مؤقت شوت إسبريسو دقيق، بوصلة استخلاص ثنائية الأبعاد، محول ميكرون للمطاحن، وخزنة حبوب قهوة مصممة بجمالية Darkroom Studio.

## أبرز التصميم والهندسة
- **نمط التصميم:** Darkroom Studio (أسطح فحمية غنية `#11100F`, إضاءات ورقية دافئة `#FBF8F3`, تيراكوتا `#8C3B1E`, وأخضر غابات `#355E4B`).
- **الخطوط:** Fraunces (عناوين) + IBM Plex Mono (مؤقتات جدولية وأرقام TDS/EY).
- **الإصدارات الثنائية (Dual Flavors):** نسخة `foss` مفتوحة المصدر 100% (بدون تعقب، بدون إنترنت) ونسخة `play` مع تسجيل دخول Google اختياري ومزامنة Firebase Cloud Firestore.
- **قوى أندرويد الأصلية:** زر إعدادات سريعة لكرونوغراف الإسبريسو ووجيت Glance للحبوب النشطة.

## ميزات Free مقابل Pro
- **النسخة المجانية:** مؤقت إسبريسو وتقطير بدون إنترنت 100%、 بوصلة استخلاص 2D، محول طكات المطحنة إلى ميكرون، وتتبع نضارة عمر التحميص.
- **نسخة Pro:** ماسح ملصقات أكياس القهوة بالذكاء الاصطناعي (Firebase AI Logic Gemini 2.5)، مزامنة الخزنة السحابية عبر الأجهزة، تصدير ملفات SOP PDF للمقاهي، ورسوم بيانية لاتجاه الاستخلاص التاريخي.

## البناء والاختبار
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## ضمان الخصوصية
يعمل ShotDial بدون إنترنت 100% وبدون قيود تسجيل اجبارية.
سياسة الخصوصية: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. جميع الحقوق محفوظة.""",
        "privacy": """# سياسة خصوصية ShotDial

**تاريخ النفاذ:** ديسمبر 2026  
**المطور:** Northfield Software LTD (Maani Singh)  
**العنوان المسجل:** 89 Queens Head Road, Birmingham, UK  
**البريد الإلكتروني للتواصل:** maanindersinghsidhu@gmail.com  
**الهاتف:** +447821354276

## 1. التخزين المحلي والتركيز على عدم الاتصال
تم بناء ShotDial بهندسة تعتمد على عدم الاتصال أولاً (offline-first). يتم تخزين خزنة حبوب القهوة، سجلات الاستخلاص، حسابات TDS/EY، معايرات المطاحن، والفضيلات محليًا على جهازك باستخدام Android Room و DataStore. لا تتطلب الميزات الأساسية أي حساب أو اتصال بالإنترنت.

## 2. المزامنة السحابية الاختيارية المصادقة عبر Google
إذا اخترت بشكل صريح تسجيل الدخول باستخدام Google في إعدادات الاستوديو (`OPTIONAL CLOUD VAULT SYNC`)، يقوم ShotDial بالمصادقة باستخدام Google Credential Manager ومنصة Firebase Identity Platform المعزولة (`shot-dial-8qdbo`). يتم مزامنة ملفات حبوب القهوة ومعايرات الطحن وسجلات الشوتات فقط إلى مستند المستخدم الخاص بك على Cloud Firestore (`shot-dial`). يمكنك تسجيل الخروج في أي وقت ومتابعة استخدام ShotDial محليًا 100%.

## 3. ماسح ملصقات أكياس القهوة بالذكاء الاصطناعي
عند النقر فوق **مسح صورة الكيس** تحت فتح ميزة Pro، يتم إرسال الصورة المحددة بشكل آمن إلى Firebase AI Logic (Gemini 2.5 Flash) حصريًا لاستخراج المحمصة، المنشأ، المعالجة، تاريخ التحميص، وملاحظات التذوق. لا يوجد وصول مستمر للكاميرا أو جمع بيانات في الخلفية.

## 4. المدفوعات وفواتير Google Play
تتم معالجة الاشتراكات وفتح ميزات Pro مدى الحياة حصريًا عبر Google Play Billing. لا تقوم Northfield Software LTD بجمع أو تخزين تفاصيل بطاقات الدفع.

## 5. التصدير والتحكم للمستخدم
يمكنك تصدير سجلات الشوتات وخزنة الحبوب في أي وقت كملفات CSV، أو نسخة احتياطية JSON، أو بطاقات وصفات Markdown، أو صفحات SOP بصيغة PDF، أو حذف العناصر الفردية داخل التطبيق.

## 6. الاتصال
للاستفسارات المتعلقة بالخصوصية أو طلبات حذف البيانات، تواصل عبر **maanindersinghsidhu@gmail.com**."""
    }
}

def generate_docs_i18n():
    i18n_dir = os.path.join(BASE_DIR, "docs/i18n")
    os.makedirs(i18n_dir, exist_ok=True)
    
    for loc in LOCALES:
        code = loc["code"]
        if code not in DOC_TRANSLATIONS:
            continue
        trans = DOC_TRANSLATIONS[code]
        
        readme_path = os.path.join(i18n_dir, f"README.{code}.md")
        with open(readme_path, "w", encoding="utf-8") as f:
            f.write(trans["readme"])
            
        privacy_path = os.path.join(i18n_dir, f"PRIVACY_POLICY.{code}.md")
        with open(privacy_path, "w", encoding="utf-8") as f:
            f.write(trans["privacy"])
            
    print("Generated all 24 documentation files under docs/i18n/.")

if __name__ == "__main__":
    generate_strings_xml()
    generate_fastlane_metadata()
    generate_docs_i18n()
    print("All i18n localization generation complete successfully!")
