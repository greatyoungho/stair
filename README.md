# 계단 대시

무한의 계단에서 영감을 받은 작은 Android 게임 프로젝트입니다. 화면 왼쪽 또는 오른쪽을 탭해 계단을 오르고, 제한 시간과 목숨 안에서 점수를 높여 보세요.

## 저장소 구성

- `app/src/main/`: Android 앱의 Java 소스와 매니페스트
- `artifacts/계단대시.apk`: 현재 설치 가능한 디버그 APK
- `build.ps1`: 설치된 Android SDK로 APK를 다시 만드는 스크립트

## 실행 및 빌드

1. Android Studio의 Device Manager에서 에뮬레이터를 시작합니다.
2. `artifacts/계단대시.apk`를 에뮬레이터에 끌어다 놓아 설치하거나, USB 디버깅을 켠 휴대폰에 설치합니다.
3. Windows PowerShell에서 `./build.ps1`을 실행하면 APK를 다시 생성합니다.

빌드 스크립트는 `ANDROID_HOME` 또는 `ANDROID_SDK_ROOT` 환경 변수를 우선 사용하고, 없으면 기본 Android SDK 설치 위치를 사용합니다. Android SDK Build Tools, Android 플랫폼 `android-37.0`, Android Studio에 포함된 Java가 필요합니다.

## 조작

게임 중 왼쪽 또는 오른쪽 화면을 탭합니다. 현재 계단 방향과 맞으면 점수가 오르고, 틀리면 목숨이 줄어듭니다. 게임이 끝난 뒤 화면을 탭하면 다시 시작합니다.
