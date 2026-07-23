## 1. 사전 준비
1. `malicious.html`을 로컬 테스트 HTTP 서버로 호스팅합니다.
   개발 PC에서 간단히 띄우는 방법 (Python이 설치되어 있다면):
   ```
   cd test/malicious_page
   python -m http.server 8000
   ```
2. 에뮬레이터에서 개발 PC의 로컬 서버에 접근하려면 `10.0.2.2`를 사용합니다.
   예: `http://10.0.2.2:8000/malicious.html`


## 2. 딥링크로 공격 페이지 열기 (ADB)
```
adb shell am start -W -a android.intent.action.VIEW \
    -d "vulnmemo://open?url=http://10.0.2.2:8000/malicious.html" \
    com.example.vulnmemo
```


## 3. 브라우저에서 딥링크 열기 (실제 사용자 클릭 시나리오)
에뮬레이터 브라우저에서 아래 URL을 직접 입력하거나, 테스트용 HTML에
`<a href="vulnmemo://open?url=http://10.0.2.2:8000/malicious.html">클릭</a>` 링크를 만들어 클릭합니다.


## 4. 예상 결과
- 로그인 여부와 무관하게 NoticeWebViewActivity가 malicious.html을 로드합니다.
- 페이지 내 스크립트가 vulnBridge.getToken()을 호출해 SharedPreferences에 저장된 토큰 값을 화면에 표시합니다.
- 이는 앱이 신뢰할 수 없는 외부 콘텐츠에 네이티브 인터페이스를 그대로 노출했을 때 발생하는 실제 위험을 보여줍니다.


## 5. 다음 학습 단계
- targetUrl에 대한 도메인 화이트리스트 검증 추가 후 동일 테스트 재실행
- addJavascriptInterface 제거 또는 민감 메서드 제거 후 재비교
- 두 조치를 각각 적용했을 때 공격이 차단되는지 확인하고 문서화