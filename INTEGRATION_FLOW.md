# Integración MDM — Flujo Completo

## 🎯 Objetivo
Cuando el usuario abre `pegasusinvesment.configurador`, descarga e instala automáticamente `com.controlflota.work` desde GCS sin diálogos innecesarios.

---

## 📱 Flujo en la App

```
SetupActivity (Launcher)
    ↓
1. Usuario toca "Iniciar"
    ↓
2. SetupActivity.startSetup()
    ├─ Llama: ApiClient.fetchMdmApkUrl()
    ↓
3. ApiClient hace GET a pegasus-wallet-api
    ├─ URL: https://api.pegasusinvesment.com/api/v1/app-files/app-android
    ├─ Header: Authorization: Bearer {TOKEN}
    └─ Espera: {"url": "https://storage.googleapis.com/...", "version": "1.0.0"}
    ↓
4. MdmInstaller.downloadAndInstall(context, url)
    ├─ Descarga APK desde GCS
    ├─ Crea sesión PackageInstaller
    ├─ Instala con USER_ACTION_NOT_REQUIRED (API 31+)
    └─ Llama: session.commit(InstallReceiver)
    ↓
5. InstallReceiver recibe resultado
    ├─ Si STATUS_SUCCESS → lanza: Intent(ACTION_MAIN, "com.controlflota.work")
    └─ Si STATUS_PENDING_USER_ACTION → muestra diálogo (API 26-30)
    ↓
✅ com.controlflota.work inicia automáticamente
```

---

## 🔧 Componentes

### SetupActivity
- **Archivo**: `app/src/main/java/.../SetupActivity.kt`
- **Rol**: Orquesta la descarga e instalación
- **Entrada**: Usuario toca "Iniciar"
- **Salida**: Llama a MdmInstaller

### ApiClient
- **Archivo**: `app/src/main/java/.../ApiClient.kt`
- **Rol**: Obtiene URL del APK desde pegasus-wallet-api
- **Entrada**: none
- **Salida**: String? (URL del APK)
- **Headers**: Authorization: Bearer {TOKEN}
- **Respuesta esperada**: 
  ```json
  {"url": "https://storage.googleapis.com/pegasus-mdm-apks/controlflota-work-v1.0.0.apk", "version": "1.0.0"}
  ```

### MdmInstaller
- **Archivo**: `app/src/main/java/.../MdmInstaller.kt`
- **Rol**: Descarga e instala sin Intent.ACTION_VIEW
- **Entrada**: context, apkUrl
- **Salida**: sesión PackageInstaller iniciada
- **API**: 31+ (USER_ACTION_NOT_REQUIRED) | 26-30 (diálogo estándar)

### InstallReceiver
- **Archivo**: `app/src/main/java/.../InstallReceiver.kt`
- **Rol**: Recibe resultado de instalación
- **Entrada**: PackageInstaller.EXTRA_STATUS
- **Salida**: Lanza com.controlflota.work si exitoso
- **Registered**: AndroidManifest.xml

---

## 📋 Requisitos Backend (pegasus-wallet-api)

```
Endpoint: GET /api/v1/app-files/app-android
Auth: Bearer token (opcional, pero configurado)
Response:
{
  "url": "https://storage.googleapis.com/pegasus-mdm-apks/controlflota-work-v1.0.0.apk",
  "version": "1.0.0",
  "size_mb": 2.24
}
```

---

## 📦 APK de Flota

**Ubicación**: `D:/Developer/control_empleados_logistica/releases/controlflota-work-v1.0.0.apk`

**GCS**: `gs://pegasus-mdm-apks/controlflota-work-v1.0.0.apk`

**URL pública** (para devolver en endpoint):
```
https://storage.googleapis.com/pegasus-mdm-apks/controlflota-work-v1.0.0.apk
```

---

## ✅ Checklist de Integración

- [x] pegasusinvesment.configurador lee endpoint `/api/v1/app-files/app-android`
- [x] ApiClient soporta autenticación Bearer
- [x] MdmInstaller descarga e instala sin ACTION_VIEW
- [x] InstallReceiver lanza app MDM en éxito
- [x] APK de flota generado y versionado (`controlflota-work-v1.0.0.apk`)
- [ ] APK subido a `gs://pegasus-mdm-apks/`
- [ ] Endpoint pegasus-wallet-api devuelve URL correcta
- [ ] Testeado end-to-end

---

## 🚀 Próximos Pasos

1. **Backend**: Verificar que `/api/v1/app-files/app-android` devuelve la URL
2. **GCS**: Subir `controlflota-work-v1.0.0.apk` a `gs://pegasus-mdm-apks/`
3. **Test**: Instalar pegasusinvesment → toca "Iniciar" → instala flota automáticamente
4. **Prod**: Cuando aprueben pegasusinvesment en Play Store, está listo para usar
