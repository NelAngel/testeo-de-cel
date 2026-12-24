# Protocolo Bluetooth observado

Observaciones estáticas obtenidas con REA/JADX sobre `base.apk` del XAPK
`com.czw.freefit-876_arm64-v8a.xapk`. Solo observaciones; no se ejecutó la app
ni el dispositivo.

## Identidad analizada

- Paquete: `com.czw.freefit` ("Fere fit"), versión `V 5.6.76` (876), minSdk 24, targetSdk 36.
- `base.apk` SHA-256: `3e3d267756dc5bc9c2e533d65cb552a8416fb27769cfba8fcc2b066ac69cc570`.
- Evidencia de paquete: `ev_32eef504ce975c98e16890bf2637be5fb91f1dd46f06411f1b7014ae41457b45`.

## Familias de dispositivo encontradas

La app contiene varios stacks, probablemente para distintos modelos de reloj:

- **FreeFit propio**: `com.czw.freefit.device.FreeFitDevice`, comandos en
  `com.czw.freefit.device.inter.IFreeFitCommand`.
- **ZK**: `com.czw.freefit.blue.ZKSendDataUtil`, `ZKParseDataUtil` y métodos
  `...ByZk`/`...zk` dentro de `FreeFitDevice`.
- **JieLi (JL)**: SDK `com.jieli.*` (`bluetooth_connect`, `jl_bt_ota`,
  `jl_rcsp`) y clases `com.czw.freefit.device.jl`.
- **BLE genérico**: `com.czw.bluetoothlib` y `com.zwzn.fitble`.
- **SPP clásico**: `com.czw.freefit.blue.ConnectBlueDevice` usa
  `BluetoothDevice.createRfcommSocketToServiceRecord(UUID)` y streams.

Todavía no se sabe cuál usa el dispositivo físico; hay que probar con él.

## Comandos FreeFit observados (`IFreeFitCommand`)

| Comando | Byte | Nombre |
| --- | --- | --- |
| 0x00 | 0 | `MEASURE_TYPE_HEART_RATE` |
| 0x01 | 1 | `MEASURE_TYPE_BLOOD_PRESSURE` |
| 0x02 | 2 | `DEVICE_RAISE`, `MEASURE_TYPE_BLOOD_OXYGEN` |
| 0x03 | 3 | `DEVICE_ALARM`, `MEASURE_TYPE_ALL`, `MEASURE_TYPE_BLOOD_SUGAR` |
| 0x04 | 4 | `DEVICE_LOSE` |
| 0x05 | 5 | `DEVICE_NAME` |
| 0x06 | 6 | `GPS_INFO`, `SHOW_GPS` |
| 0x0D | 13 | `DEVICE_REQUEST_SYNC_TIME` |
| 0x17 | 23 | `GET_DEVICE_SHOW_BODY_MEASURE` |
| 0x41 | 65 | `MUSIC_VOLUME` |
| 0x53 | 83 | `FIND_PHONE` |
| 0x54 | 84 | `CONNECTED_BT` |
| 0x55 | 85 | `CALL_PHONE` |
| 0x72 | 114 | `LOW_BATTERY` |
| 0x73 | 115 | `MSG_PUSH` |
| 0x81 | -127 | `SYNC_TIME_ANSWER` |
| 0x82 | -126 | `DEVICE_FEEDBACK_INFO_DATA` |
| 0x83 | -125 | `FUNCTION_LIST` |
| 0x85 | -123 | `ANSWER_WEATHER` |
| 0x90 | -112 | `ANSWER_WEATHER_JL` |
| 0x91 | -111 | `METRIC_SYSTEM` |
| 0x93 | -109 | `SPORT_DETAIL` |
| 0x94 | -108 | `BATTERY` |
| 0x95 | -107 | `SLEEP_DETAIL_DATA_LIST` |
| 0x96 | -106 | `DEVICE_MEASURE_DETAIL_DATA_LIST` |
| 0x97 | -105 | `DEVICE_SHOW_BODY_MEASURE` |
| 0x98 | -104 | `DIAL_SET` |
| 0x99 | -103 | `MUSIC_CONTROL` |
| 0x9B | -101 | `HISTORY_SPORT` |
| 0x9D | -99 | `SPORT_STATUS_CONTROL` |
| 0x9F | -97 | `VERSION` |
| 0xA0 | -96 | `GET_QR_CODE_INFO` |
| 0xA1 | -95 | `SET_QR_CODE_INFO` |
| 0xA2 | -94 | `CAMERA_SHOT` |
| 0xA3 | -93 | `GET_COMMON_PARAMET_INFO` |
| 0xA4 | -92 | `HEALTH_DIAGNOSIS_STATE` |
| 0xA5 | -91 | `ANSWER_WEATHER_zk` |
| 0xA6 | -90 | `HEALTH_DIAGNOSIS_UP_LOAD_DATA` |
| 0xA7 | -89 | `HEALTH_DIAGNOSIS_UP_STATE` |
| 0xA8 | -88 | `HEALTH_DIAGNOSIS_RESULT` |
| 0xA9 | -87 | `HEALTH_DIAGNOSIS_RECORD` |
| 0xAB | -85 | `GAME_SWITCH` |
| 0xAC | -84 | `GAME_DATA` |
| 0xB1 | -79 | `DEVICE_REAL_TIME_STEP_SWITCH` |
| 0xB2 | -78 | `DEVICE_REAL_TIME_DATA` |
| 0xB3 | -77 | `DEVICE_REAL_TIME_STEPS` |
| 0xB5 | -75 | `GET_ALTITUDE_INFO` |
| 0xB6 | -74 | `AI_OPUS` |
| 0xB7 | -73 | `GAME_READY` |
| 0xB9 | -71 | `WK_STRING` |
| 0xBA | -70 | `SHOW_QIBLA_DIRECTION` |
| 0xBB | -69 | `BARRAGE` |
| 0xBC | -68 | `STICKER` |
| 0xBD | -67 | `AI_OPUS_NEW` |
| 0xBE | -66 | `DEVICE_OPUS_RECORD` |
| 0xC0 | -64 | `ZWSVIBECAMERA` |
| 0xD1 | -47 | `FIND_BAND` |
| 0xDD | -35 | `GPS` |
| 0xE0 | -32 | `DEVICE_REAL_TIME_MEASURE_TYPE_SWITCH` |
| 0xE1 | -31 | `UPLOAD_REAL_TIME_HEART_RATE_DATA` |
| 0xE2 | -30 | `BODY_TEMP` |
| 0xE3 | -29 | `BODY_TEMP_RES` |
| 0xE4 | -28 | `ZK_DIAL` |
| 0xF0 | -16 | `DEVICE_ANTI_LOST` |
| 0xF3 | -13 | `ON_ALIPAY_PAGE` |
| 0xFA | -6 | `IS_OTA_STATE` |
| 0xFB | -5 | `ZWSVIBE` |

`initStart()` envía `9C 00` (evidencia de método `FreeFitDevice.initStart`).

## Marcos observados

- `FreeFitDevice.getNewPacket(String, int)` construye un paquete de notificación:
  `9A 01 <seqHi> <seqLo> <len> <payload...> <suma8>`, donde la secuencia es
  `indice + 1` y la suma es de 8 bits sobre todos los bytes anteriores al checksum.
- `SendDataUtil.addCheckSun(byte[])` añade al final dos bytes de checksum
  little-endian con la suma de los bytes sin signo. No está confirmado si este
  marco pertenece a otro stack.
- `ParseDataUtil.checkData(byte[])` exige al menos 3 bytes y que `data[2]` sea
  `2` o `3`.
- `ConnectBlueDevice` abre RFCOMM (`createRfcommSocketToServiceRecord`) y usa
  `InputStream`/`OutputStream`; detecta datos por un hilo y notifica con
  `CallBack`.

## Pendiente de identificar

- Modelo exacto del dispositivo y familia de protocolo.
- UUIDs de servicio/características GATT o UUID RFCOMM usados por el modelo.
- Formato completo de los marcos de solicitud/respuesta por comando.
- Protocolo de las funciones JL/ZK y de las esferas personalizadas.
- Semántica de los paquetes de salud/deporte y cifrado/autenticación si existe.
