# [제출2-0] Spring Boot 프로젝트

Spring Boot 4.0.10 / Java 17 / Maven / JAR / properties 설정이다.
Spring Initializr의 지정 항목에 맞춰 구성한 프로젝트이며 웹사이트에서 직접 생성한 기록은 아니다.
Admin Client는 참고 프로젝트와 같은 4.0.4를 사용한다.

## 구현 파일

| 과제 | 파일 |
| --- | --- |
| 1-1 의존성·버전 | pom.xml |
| 1-2 배너 | src/main/resources/banner.txt |
| 1-3 설정 | src/main/resources/application.properties |
| 1-4, 1-8 @Value·로그 | runner/MyPropRunner.java |
| 1-5 Properties Bean | properties/MyPropProperties.java |
| 1-6 환경 Bean | config/MyEnvironment.java, ProdConfig.java, TestConfig.java |
| 1-7 프로파일 로그 | application-prod.properties, application-test.properties |

Java 경로는 src/main/java/com/inspirecamp7/myspringboot4lab 아래이다.
과제 1-8의 MyPropsRunner는 앞 항목의 MyPropRunner를 수정하는 의미로 보고 하나로 작성했다.

## Windows CMD 빌드와 실행

압축을 풀고 pom.xml이 있는 폴더에서 실행한다. JDK 17 이상을 사용하며 컴파일 대상은 Java 17이다.

```bat
mvnw.cmd clean package
java -jar target\MySpringBoot4LabProject-0.0.1-SNAPSHOT.jar
```

기본 test에서는 개발환경과 DEBUG·INFO 로그가 예상된다. 종료는 Ctrl+C이다.

### 서버 포트와 username 변경

```bat
java -Dserver.port=8083 -jar target\MySpringBoot4LabProject-0.0.1-SNAPSHOT.jar --myprop.username=Springfw
```

### 운영 프로파일, WARN 로그

```bat
java -Dlogging.level.com.inspirecamp7.myspringboot4lab=WARN -jar target\MySpringBoot4LabProject-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

Runner의 DEBUG와 INFO 로그는 표시되지 않는다. 다른 패키지의 로그는 계속 표시될 수 있다.

### 운영 프로파일, INFO 로그

```bat
java -Dlogging.level.com.inspirecamp7.myspringboot4lab=INFO -jar target\MySpringBoot4LabProject-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

운영환경과 INFO 로그가 예상된다.

### 설정 우선순위 확인

```bat
java -Dmyprop.username=SystemValue -jar target\MySpringBoot4LabProject-0.0.1-SNAPSHOT.jar --myprop.username=ArgumentValue
```

이 경우 명령행 인수 > JVM 시스템 프로퍼티 > 설정 파일 순으로 적용되어 ArgumentValue가 예상된다.
`-D`는 JVM 옵션이므로 `-jar` 앞에, `--속성=값`은 JAR 뒤에 둔다.
`myprop.port`는 사용자 정의 값이며 실제 웹 서버 포트인 `server.port`와 다르다.
`${random.int(1,100)}`은 1 이상 100 미만이다. @Value와 ConfigurationProperties가 별도로 난수를 조회하므로 두 port 값이 같다는 전제를 두지 않는다.

## 실행 참고

- 프로파일을 바꿔 실행하기 전에 기존 서버를 Ctrl+C로 종료한다.
- prod와 test는 하나씩 활성화한다. 동시에 선택하면 같은 이름의 환경 Bean이 충돌한다.
- 외부 DB가 필요 없는 설정·프로파일 과제이므로 H2를 사용한다.
- Admin 서버 주소가 제공되지 않아 클라이언트 의존성만 포함했다.

## 검증 범위

파일 구조와 pom.xml의 버전·의존성·Java 17 설정을 확인했다. Maven package는 이 작업 환경에서 repo.maven.apache.org의 DNS 조회가 실패해 의존성 다운로드 단계에서 중단되었다. 컴파일·실행 성공과 실제 로그 출력은 아직 확인하지 못했다. 인터넷 연결이 가능한 환경에서 위 CMD 명령으로 빌드·실행 확인이 필요하다.
