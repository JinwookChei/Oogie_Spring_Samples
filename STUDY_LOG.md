# STUDY_LOG.md — 맛집 노트 학습 기록

실습하면서 직접 한 작업, 튜터와 대화하며 배운 개념, 내가 답한 질문과 피드백, 겪은 문제와 해결법을 챕터(마일스톤)별로 기록한다.
챕터가 끝나면 이 기록을 Notion에 옮긴다.

---

## M1. 프로젝트 세팅 — ✅ 완료 (2026-11-14) · [Notion](https://app.notion.com/p/4186412b0acd81698c28ef73831807a6)

### ✅ 한 일

- STS 5.0.1에서 `File > New > Spring Starter Project`로 `MatzipNote` 생성 (Maven, Java 21, Boot 4.1.2, 패키지 `com.study.matzip`)
- 의존성: Spring Web, DevTools, MySQL Driver, Lombok → 이후 MyBatis, JSP(Jasper + JSTL 2개), MyBatis Test를 `pom.xml`에 직접 추가
- 실험: MyBatis를 넣고 / 빼고 실행해서 Auto Configuration 동작 확인

### 📚 배운 개념

**1. 내장 Tomcat — Tomcat은 설치하는 게 아니라 의존성이다**
- `spring-boot-starter-webmvc`(Spring Web) 안에 `spring-boot-starter-tomcat`이 들어 있다.
- Boot는 `main()` → `SpringApplication.run()`이 먼저 실행되고, **Spring이 Tomcat을 직접 만들어 켠 뒤** DispatcherServlet을 등록한다.
- 예전(Servlet/JSP 실습): Tomcat이 먼저 뜨고 내 앱을 올림 → **WAS가 주인**. Boot: **Spring이 주인** (주도권 역전).

**2. 의존성 버전 관리 — 왜 MyBatis만 버전을 적을까?**
- `<parent>` = 자바의 `extends`. 내 `pom.xml`엔 안 보여도 부모 설정을 전부 물려받는다.
- 상속 구조: 내 pom → `spring-boot-starter-parent` → `spring-boot-dependencies` (⭐ 서로 맞춰 본 버전 목록, BOM)
- 목록에 있으면 버전 생략 가능 (Lombok 1.18.48, MySQL 9.7.0, Tomcat 11.0.27). MyBatis 스타터는 MyBatis 팀이 따로 배포해서 목록에 없음 → **직접 버전(4.0.1) 지정**.
- STS에서 확인: 부모 이름 `Ctrl + 클릭` / POM 편집기의 **Effective POM** 탭(상속 합친 최종본) / **Dependency Hierarchy** 탭(누가 누구를 데려왔나)

**3. Maven 저장소 — 라이브러리는 어디서 오나**
- `pom.xml`에 좌표(groupId:artifactId:version)를 적고 저장하면 Maven이 알아서:
  내 창고(`C:\Users\SSAFY\.m2\repository`) 확인 → 없으면 **Maven Central**에서 다운로드 → 내 창고에 저장
- 좌표 = 폴더 경로 (`org.mybatis.spring.boot` → `org/mybatis/spring/boot/`)
- `.m2` 창고는 컴퓨터 전체에 하나 → 한 번 받으면 모든 프로젝트가 공유
- 좌표 찾기: mvnrepository.com
- **전이 의존성**: starter 하나가 필요한 라이브러리(autoconfigure, mybatis, HikariCP 등)를 줄줄이 데려온다.
- 다운로드가 실패하면 `.lastUpdated` 실패 기록이 남아 재시도를 안 함 → `Alt + F5` + **Force Update** 또는 해당 폴더 삭제

**4. JSP 의존성**
- 내장 Tomcat은 기본적으로 Servlet만 실행 → JSP를 Servlet으로 변환하는 엔진 **Jasper**(`tomcat-embed-jasper`)를 추가해야 함
- JSTL은 스펙(`jakarta.servlet.jsp.jstl-api`) + 구현체(`org.glassfish.web:jakarta.servlet.jsp.jstl`) 두 개

**5. Auto Configuration — 의존성만 넣었는데 DB를 찾는 이유**

| 실험 | MyBatis | DB url 설정 | 결과 |
|---|---|---|---|
| A | 있음 | 없음 | ❌ `Failed to configure a DataSource: 'url' attribute is not specified` |
| B | 없음 | 없음 | ✅ 정상 실행 |
| C | 있음 | 있음 | ✅ 정상 실행 (`Started MatzipNoteApplicationTests in 1.3s`) — 아직 `matzip` DB가 없어도 뜸: HikariCP는 실제로 연결이 필요할 때까지 접속을 미룸 |

- MyBatis가 HikariCP·JDBC를 데려옴 → Boot가 클래스패스를 보고 "DB 쓰려는구나" → DataSource 빈 자동 생성 시도 → url이 없어서 실패
- 내부 조건: `@ConditionalOnClass(DataSource.class ...)` — 클래스가 있을 때만 설정 동작
- **코드는 그대로인데 `pom.xml` 내용만으로 Spring 동작이 바뀐다** = Auto Configuration

**6. DataSource**
- "DB 연결(Connection)을 달라고 하면 내주는 객체"의 **Java 표준 인터페이스** (`javax.sql.DataSource`)
- 예전 `DBUtil.getConnection()`(매번 새 연결, 느림)을 대신함 → 커넥션 풀에서 **빌리고(getConnection) 반납(close)**
- 구현체: **HikariCP** (`HikariDataSource`, Boot 기본). Boot가 `application.properties`를 읽어 **빈으로 등록**, MyBatis가 주입받아 사용
- 우리 코드는 인터페이스만 앎 → 구현체가 바뀌어도 그대로 (**PSA**)

**7. `application.properties` 주의**
- 값 뒤에 주석 금지: `password=ssafy # 비번` → 비밀번호가 `ssafy # 비번`이 됨. 주석은 윗줄에.
- JDBC url 구조: `jdbc:mysql://서버주소:포트/DB이름?옵션=값&옵션=값` — `?` 뒤는 MySQL 드라이버(Connector/J) 옵션
- `serverTimezone=Asia/Seoul`: MySQL 서버의 시간대를 드라이버에 알려 줘서 날짜·시간을 올바르게 변환. 틀리면 `created_at`이 9시간 어긋나는 버그. 샘플은 `UTC`였지만 우리는 시간을 화면에 보여 주므로 로컬(KST)에 맞춤. 옵션 목록은 Connector/J "Configuration Properties" 문서
  - 왜 따로 알려 주나: 서버가 스스로 말하는 시간대 이름이 애매함(한국어 Windows는 `KST`/`대한민국 표준시` → Java가 해석 못 함, 예전 `'KST' is unrecognized` 에러의 원인). 클라우드면 서버와 앱 시간대가 원래 다름 → `Asia/Seoul` 같은 IANA 표준 이름으로 확정
  - 왜 url에 붙이나: Spring 설정이 아니라 **MySQL 드라이버 전용 옵션**이라서. Spring은 url을 해석하지 않고 드라이버에 그대로 넘김. 다른 방법: `spring.datasource.hikari.data-source-properties.옵션명` (HikariCP를 거쳐 드라이버에 전달)
- DB url의 DB 이름과 `schema.sql`의 `CREATE DATABASE` 이름은 반드시 같아야 함

**8. 설정 키는 어디서 찾나 (강의 자료 없이)**
1. **STS 자동 완성**: `spring.datasource.` 입력 후 `Ctrl + Space` → 키 목록, 마우스를 올리면 설명·기본값. 라이브러리 jar 안의 `META-INF/spring-configuration-metadata.json`을 STS가 읽어서 보여 줌 (MyBatis jar에도 있음)
2. **공식 문서**: Spring Boot 부록 "Common Application Properties" / MyBatis-Spring-Boot-Starter 문서의 Configuration 표 / MySQL Connector/J의 Connection URL Syntax. 프로젝트의 `HELP.md`에 내 버전(4.1.2)에 맞는 문서 링크가 있음
3. **Properties 클래스 직접 열기** (`Ctrl + Shift + T`): `DataSourceProperties`, `MybatisProperties`, `WebMvcProperties`. `@ConfigurationProperties("접두사")` + 필드 이름 = 키 이름 → 가장 정확한 정답지
4. **가이드·검색**: spring.io/guides. 블로그 글은 Boot 버전을 꼭 확인
- 실무 순서: 자동 완성 → 공식 문서 → Properties 클래스

**9. DB 스크립트 위치와 CHECK 제약**
- `schema.sql`은 `src/main/resources/scripts/`에 둔다. `resources/` 바로 아래의 `schema.sql`은 Spring Boot가 시작할 때 **자동 실행할 수 있는** 특별한 이름(SQL 초기화 Auto Configuration, 기본은 내장 DB일 때만) → 직접 실행할 스크립트는 하위 폴더로 분리
- 스크립트는 MySQL Workbench에서 직접 실행. 프로젝트에 두는 이유 = DB 구조를 코드와 함께 기록
- `CHECK (조건식)`: 조건이 참인 값만 허용하는 제약. NULL은 막지 못하므로 `NOT NULL`과 따로 건다. MySQL **8.0.16 미만은 검사하지 않음** (`SELECT VERSION();`으로 확인)
- 검증은 Service(친절한 메시지) + DB 제약(마지막 방어선) 둘 다
- FK에 `ON DELETE CASCADE`를 일부러 붙이지 않음 → M4 트랜잭션 실험을 위해
- Workbench에서 테이블 생성 완료 (MySQL 8.0.46 → CHECK 실제로 동작)

**10. 컬럼 길이 설계**
- MySQL `varchar(n)`의 n은 **글자 수** (utf8mb4에서 한글도 1글자 = 1)
- 첫 설계의 실수: email 20, title 10, content 20, image_name 20, password 10 → 실제 값이 안 들어감
  - 이메일 21자, 제목 15자, 본문 한두 문장, UUID 파일명(약 40자)에서 저장 실패
  - password는 나중에 해싱하면 60자 이상 → 샘플은 100으로 넉넉하게
- 긴 본문은 varchar 대신 긴 글 전용 타입 고려
- 길이를 고칠 땐 `ALTER TABLE`보다 **스크립트를 고치고 다시 실행** → 스크립트 맨 앞에 기존 DB를 지우는 줄이 필요 (재실행 가능한 스크립트)
- 데이터 insert 순서는 FK 때문에 **부모(member) → 자식(review)**
- 2차 수정: email 40, password 100, content → **TEXT**(긴 글 전용 타입), image_name 50 ✅ / title 10은 아직 짧음
- STS 편집기 탭 제목 앞의 `*` = 저장 안 됨. 스크립트 파일이 비어 있으면 DB를 다시 만들 때 수정 내용이 사라짐
- 3차 수정 ✅: `schema.sql` 저장 완료, title 20. 재실행 방식은 샘플(`DROP DATABASE`)과 다르게 직접 설계 → `CREATE DATABASE IF NOT EXISTS` + `DROP TABLE IF EXISTS`를 **자식(review) → 부모(member) 순서**로 (FK 때문에 부모를 먼저 못 지움)
- CHECK는 `BETWEEN` 대신 `1 <= rating AND rating <= 5`로 작성 → 같은 동작
- 테스트 데이터 insert SQL은 **튜터가 작성** (2026-11-14, 내가 요청). 회원 1명 + 리뷰 2개(하나는 `image_name` 없이). 포인트: 컬럼 목록에서 AUTO_INCREMENT·DEFAULT·NULL 허용 컬럼은 뺄 수 있다 / 컬럼 이름을 생략하면 모든 값을 테이블 순서대로 써야 해서 깨지기 쉽다 → 컬럼 이름을 적는 습관
- 재실행 문제: INSERT 부분만 Workbench에서 다시 실행 → 리뷰가 5개로 중복됨 (회원은 email UNIQUE 때문에 중복 안 됨). 해결 = INSERT를 **`schema.sql` 안에 넣고 항상 스크립트 전체를 실행** → DROP → CREATE → INSERT가 매번 같은 결과(회원 1, 리뷰 2). 튜터가 내 요청으로 파일에 추가하고 두 번 연속 실행해 검증함
- 테스트 데이터를 스크립트에 넣을 때: 테이블을 새로 만들면 AUTO_INCREMENT가 1부터 다시 시작 → 리뷰의 `mno` 값 결정에 영향. 일부러 실패시키는 insert(rating 6)는 스크립트에 넣지 않음 (실행이 멈춤)
- **rating 6 실험 결과**: `Error (3819): Check constraint 'review_chk_1' is violated.` → 행은 안 들어감(리뷰 2개 유지)
  - 1064 = 문법 에러, 3819 = 문법은 맞지만 값이 CHECK 규칙 위반
  - 이름을 안 붙이면 MySQL이 `테이블명_chk_번호`로 자동 이름 → 실무에선 `CONSTRAINT chk_review_rating CHECK (...)`처럼 의미 있는 이름
  - Java에선 스프링 예외(`DataIntegrityViolationException` 등)로 올라옴 → 사용자에겐 Service if 문으로 친절하게, DB 제약은 마지막 방어선
- SQL 문자열은 **작은따옴표**가 표준 (큰따옴표는 DB 설정에 따라 컬럼 이름으로 해석됨). 값 목록 키워드는 `VALUES`
- 실험 설계: **확인하고 싶은 조건 하나만** 틀리게 (rating만 6, mno는 실제 있는 1) → FK 에러가 아닌 CHECK 에러만 확인

**11. 로그 레벨 — 언제 무엇을 쓰나** (`trace` < `debug` < `info` < `warn` < `error`)

| 레벨 | 언제 | 맛집 노트 예 |
|---|---|---|
| `trace` | 아주 잘게 흐름 추적 (거의 안 씀) | 반복문 안의 값 하나하나 |
| `debug` | 개발 중 확인용: 들어온 값, 분기, 중간 결과 | "리뷰 검색 조건: keyword=냉면" |
| `info` | 운영에서도 남길 정상 이벤트 | "회원 가입 완료: mno=3", 서버 시작 |
| `warn` | 지금은 괜찮지만 확인이 필요한 상황 | 남의 리뷰 삭제 시도, 별점 범위 밖 입력 |
| `error` | 처리 실패, 사람이 봐야 하는 문제 | DB 연결 실패, 파일 저장 실패 (예외 객체도 함께) |

- 설정한 레벨 **이상만** 찍힘: `debug`로 두면 debug·info·warn·error 출력, trace는 안 찍힘
- 개발은 debug, 운영은 info가 보통. 코드는 그대로 두고 **설정만 바꿔서** 양을 조절
- 비밀번호 같은 민감 정보는 어떤 레벨에서도 찍지 않는다

**12. 메인 화면 요청 흐름과 DataSource 주입 테스트**
- `GET /` → DispatcherServlet → `@Controller`의 `@GetMapping("/")` 메서드 → 뷰 이름 `"index"` → ViewResolver(prefix + 이름 + suffix) → `/WEB-INF/views/index.jsp`
- `WEB-INF` 안의 JSP는 브라우저가 URL로 직접 못 연다 → 반드시 Controller를 거침
- JSP 인코딩: `pageEncoding`(JSP 파일을 읽을 때) + `contentType`(브라우저로 응답할 때) 둘 다 UTF-8
- 컴포넌트 스캔: `@SpringBootApplication`이 있는 패키지와 **하위 패키지**만 스캔 → `com.study.matzip.controller`는 자동으로 잡힘
- `ConfigTest`: `@SpringBootTest` + `@Autowired DataSource` → 실제 클래스 `com.zaxxer.hikari.HikariDataSource`. 내가 `new`하지 않음 = Auto Configuration이 만들고 컨테이너가 주입 (DI), 인터페이스로 받으니 구현체가 바뀌어도 코드 그대로 (PSA)
- `DataSource`는 `javax.sql` (JDK 표준이라 jakarta로 안 바뀜)
- **지연 연결**: 빈 생성 ≠ DB 접속. 실제 접속은 `getConnection()`이 처음 호출될 때 → "앱이 떴다 ≠ DB가 정상이다". DB 에러는 첫 DB 사용 시점에 드러난다

**13. `@SpringBootApplication` = 애너테이션 3개의 묶음** (`Ctrl + 클릭`으로 직접 확인)

| 애너테이션 | 기능 | M1에서 겪은 일 |
|---|---|---|
| `@SpringBootConfiguration` | 이 클래스는 **설정 클래스** (`@Configuration`과 같음 → 안에 `@Bean` 메서드를 둘 수 있음) | DI 교안의 `@Configuration` + `@Bean` |
| `@EnableAutoConfiguration` | 클래스패스를 보고 **필요한 빈을 자동으로 등록** (`@ConditionalOnClass` 등 조건 검사) | MyBatis만 넣었는데 DataSource를 찾음 (개념 5), `HikariDataSource` 자동 생성 |
| `@ComponentScan` | 이 클래스의 **패키지와 하위 패키지**에서 `@Component`류(`@Controller`, `@Service`...)를 찾아 빈으로 등록 | `MainController`가 자동으로 잡힘, 바깥 패키지면 404 |

- 애너테이션은 스스로 실행되지 않는 **표시**. 실제로 컨테이너를 띄우는 건 `main()` 안의 `SpringApplication.run()`
- **자동 설정이 빈을 만드는 사슬** (질문: `@AutoConfiguration` 때문에 빈이 등록된 건가?)
  1. `@EnableAutoConfiguration` → 각 jar 안의 목록 파일 `META-INF/spring/...AutoConfiguration.imports`를 읽음 (스위치)
  2. 목록에 있는 클래스들(예: `DataSourceAutoConfiguration`)에 붙은 것이 `@AutoConfiguration` = "나는 **자동 설정용 설정 클래스**" (`@Configuration`의 일종) (이름표)
  3. `@ConditionalOnClass` 등 **조건**이 맞으면 → 그 안의 `@Bean` 메서드가 실행돼 빈 생성 (조건 + 실제 생성)
  - 의존성의 클래스가 **전부** 빈이 되는 게 아님. 자동 설정 클래스가 `@Bean`으로 만들기로 정한 것만 (예: `HikariDataSource`는 빈, Hikari의 다른 내부 클래스는 아님)
  - 직접 만들기는 범위 밖, 구조만 이해

**10. AND/OR 우선순위와 괄호, 회귀 테스트**
- SQL에서 `AND`가 `OR`보다 먼저 묶인다 (× 가 + 보다 먼저인 것과 같음): `A AND B OR C` = `(A AND B) OR C`
- 검색에서 괄호가 없으면 → **별점 4 미만 + 제목에만 키워드**인 리뷰가 섞인다 (C 하나만 참이어도 통과)
- 괄호 위치: 연결어 `AND`는 괄호 **밖 맨 앞**(그래야 `<where>`가 지울 수 있음), 괄호는 묶을 두 조건만. `(AND ...`로 쓰면 `<where>`가 `(`로 시작해 AND를 못 지움 → 문법 에러
- DEBUG 로그의 `Preparing:`(만들어진 SQL) / `Parameters:`(`?`에 들어간 값)로 동적 SQL을 확인한다
- **회귀 테스트**: 고친 버그가 다시 생기면 빨간불이 켜지는 테스트. "괄호가 없을 때만 결과에 섞이는" 함정 데이터를 넣고, 결과에 **없어야 한다**고 검증 (`anyMatch` → `assertFalse`, `allMatch`). 로그만 찍는 테스트는 항상 초록
- `@BeforeEach`도 `@Transactional` 테스트와 **같은 트랜잭션** → 함께 rollback. 테스트가 기존 DB 데이터에 기대지 않게 필요한 데이터를 직접 만든다

**7. redirect 너머로 값 전달하기 (`RedirectAttributes`) — 샘플 FW_05 `SimpleController` TODO 10-2**
- Controller 파라미터에 `RedirectAttributes`를 받아 사용
- `addFlashAttribute("msg", 값)`: 값을 **세션에 잠깐** 맡겨 둠 → redirect된 **다음 요청 한 번**의 Model로 옮겨 줌 → 바로 삭제. 주소창에 안 보임. F5 하면 사라짐 = "한 번만 보여 줄 알림"에 딱 맞음
- `addAttribute("이름", 값)`(RedirectAttributes의 것): 주소 뒤 **쿼리 스트링**(`?byParam=dirty`)으로 붙음 → 주소창에 노출, 계속 남음
- 비교: `model.addAttribute` = redirect하면 사라짐 / `session.setAttribute` = 지울 때까지 계속 남음(알림이 계속 뜸) / flash = 딱 한 번
- JSP에서는 평소처럼 `${msg}` (다음 요청의 Model에 들어와 있으므로)

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| 어떤 의존성이 Tomcat을 데려오고, 왜 설치가 필요 없나? | Spring Web에 내장 Tomcat이 들어 있어 | ✅ 정답. 추가로 "Spring이 main()에서 Tomcat을 직접 만들어 켠다(주도권 역전)"까지 |
| 왜 MyBatis만 버전을 적어야 하나? | MyBatis는 Spring Boot에 없기 때문 | 🟡 방향은 맞음. 정확히는 "Boot의 **버전 관리 목록(BOM)**에 없기 때문". Lombok·MySQL도 Spring이 만든 건 아니지만 목록에 있어서 생략 가능 |
| 실험 C에서 `matzip` DB가 없는데 앱이 뜬 이유? | (1차) 빈 만드는 시점과 접속 시점이 다르다 → (2차) `getConnection()` 할 때까지 접속을 미루고, 실험 C에는 호출한 코드가 없어서 | ✅ 정답. 빈 생성 ≠ DB 접속 (지연 연결). DB 문제는 앱 시작이 아니라 **첫 DB 사용 시점**에 드러난다 |
| 메인 화면 Controller 로그 레벨은? | debug | ✅ 개발할 때만 필요한 로그 |
| 1-4 코드 리뷰 (`MainController`, `index.jsp`, `ConfigTest`) | 직접 작성 | ✅ 전부 통과. 💅 `Ctrl + Shift + F`로 포맷 정리(괄호 앞 공백, 빈 줄) |
| rating 6 insert 직접 작성 | `items(...)`, 큰따옴표, `created_at`+`Now()` | 🟡 `items` → `VALUES`, 문자열은 작은따옴표, `created_at`은 DEFAULT라 생략 가능. 👍 컬럼 명시 + 조건 하나만 틀리게 설계 |
| 셀프 퀴즈 1: `@SpringBootApplication`의 세 역할? | main 함수 실행, ?, ? | ❌ → 🟡 main 실행은 `SpringApplication.run()`의 일. 재도전: `Ctrl + 클릭`으로 직접 열어 세 애너테이션(`@SpringBootConfiguration`, `@EnableAutoConfiguration`, `@ComponentScan`)을 찾음 👍 → 각 기능은 개념 13 |
| 셀프 퀴즈 2: Controller를 `com.study.controller`에 두면? | 404. 메인 클래스 패키지의 하위만 스캔하기 때문 | ✅ 정답. 메인 클래스 패키지는 `com.study.matzip` (답에 `com.study.controller.matzip`으로 오타). 스캔 안 됨 → 빈 없음 → 매핑 없음 → 404 |
| 셀프 퀴즈 3: 왜 `HikariDataSource` 대신 `DataSource`로 받나? | 다른 라이브러리로 교체가 쉽게 | ✅ 정답 (PSA, 구현체에 묶이지 않음) |
| 의존성만 추가했는데 실행이 왜 실패하나? | DataSource url이 없다고 나와 | ✅ 정답. 직접 MyBatis를 빼고 실행해 보는 실험까지 함 👏 |
| `review.xml` search 4차 (2026-11-17) | 키워드 조건을 `(AND content ... OR title ...)`로 | 👍 괄호를 `<if>` **안**에 둔 것 정답. ❌ `AND`까지 괄호 안 → `<where>`가 AND를 못 지움(키워드만: `WHERE (AND ...`) + 둘 다: `rating >= ? (AND ...` 연결어 없음 → 둘 다 문법 에러 |
| `review.xml` search 5차 | `AND (content ... OR title ...)` | ✅ **통과**. 실행 로그 `WHERE rating >= ? AND (content LIKE ... OR title LIKE ...)`, `?` 3개, Total 2 |
| `review.xml` search 6차 | 별점 `test="minRating != null"` | ✅ **search 완성**. `Integer`라 null 검사 가능(지난번 선택이 효과), 잘못된 값(7)이 조용히 무시되지 않고 0건으로 드러남 |
| 괄호가 없으면 어떤 리뷰가 섞이나? | "`A AND (B OR C)`로 수정되지 않았어?" → 넘어감 | 🟡 지금 코드는 맞게 고쳐진 상태 ✅. 질문은 **고치기 전**을 묻는 것(회귀 테스트용) → 튜터 답: 별점 4 미만 + 제목에만 키워드 |
| `ReviewDaoTest` 재작성 | (튜터에게 작성 요청) | → 튜터 작성 (주석 포함): `@RequiredArgsConstructor` 제거, `@Transactional`, `@BeforeEach` 테스트 회원, 로그 대신 assert. 3개 통과 |
| 이해 확인: 함정을 본문에 넣으면? / `@BeforeEach` 회원이 안 남는 이유? | (넘어감) | → 본문에 넣으면 괄호 유무와 결과가 같아 버그를 못 잡음 / 같은 트랜잭션이라 rollback |
| M2 셀프 퀴즈 3개 | (넘어감) | → 튜터 답: Q1 `@ComponentScan` 범위(메인 클래스 패키지 하위) 안이어야 빈 / Q2 `@MapperScan` → MyBatis가 interface를 **구현한 프록시** 생성, namespace+id로 SQL 실행 / Q3 `#{}` = `?` 값 바인딩(PreparedStatement), `${}` = SQL에 그대로 붙음 → `' OR '1'='1` 입력 시 **SQL Injection** (`${}`는 컬럼명·정렬 방향처럼 값이 아닌 자리에 허용 목록 검사 후만) |

### 🛠️ 트러블슈팅

**`Cannot access session scope outside of a scoping block` (pom.xml, Maven Configuration Problem)**
- 증상: STS에서만 뜨고, 명령줄 `mvnw compile`은 정상 → STS 내장 Maven(m2e) 쪽 문제
- 해결 과정에서 발견한 실수: 컴파일 플러그인을 두 번 선언 / `spring-boot-maven-plugin`을 실수로 지움 / `Active Maven Profiles`에 `pom.xml`이 들어 있음
- 해결: `pom.xml` 정리 + `Alt + F5` → **Force Update of Snapshots/Releases**

**`Access denied for user 'ssafy'@'localhost' to database 'matzip'` (2026-11-14, 집 컴퓨터)**
- 증상: Workbench에서 `CREATE DATABASE`가 권한 부족으로 실패. `ssafy` 계정은 `enjoytrip`, `ssafy_mobile`에만 권한이 있음 (`SHOW GRANTS;`로 확인)
- 원인: `matzip` DB는 root로 만들어져 있었고, `ssafy`에는 권한이 없음 → 권한이 없으면 `SHOW DATABASES`에 DB가 **보이지도 않음**
- 배운 것:
  - Workbench는 로그아웃/로그인이 없다. **연결(Connection) 하나 = 계정 하나** → 홈 화면 `⊕`로 root 연결을 새로 만들거나, `Edit Connection`에서 Username을 바꾼다
  - 지금 계정 확인: `SELECT CURRENT_USER();` (`USER()`는 접속할 때 입력한 계정, `CURRENT_USER()`는 권한 검사에 실제로 쓰는 계정)
  - **최소 권한 원칙**: 실무에서는 앱 계정에 자기 DB 권한만 준다 (`GRANT ... ON DB.* TO ...`). 해킹이나 실수로 인한 피해가 그 DB에서 멈추게
- 해결(내 선택): 학습용 로컬이라 앱도 **root 계정**으로 접속하도록 `application.properties`를 수정 (`username=root`). 실무에서는 root를 쓰지 않고, 비밀번호는 git에 올리지 않게 환경 변수 등으로 분리한다

### ❓ 내가 한 질문

- 버전 목록이 `<parent>` 몇 줄밖에 안 보이는데 어디 있나? → 부모 pom에 있음 (상속)
- 의존성은 어떻게 추가하나? → `pom.xml`의 `<dependencies>` 안에 `<dependency>` 블록 추가 후 저장 + `Alt + F5`
- 라이브러리는 어디서 가져오나? / 인터넷 창고에서 가져오면 내 창고에도 자동 저장되나? → 그렇다 (Maven Central → `.m2`)
- DataSource가 뭔가? → 커넥션 풀의 대출 창구 인터페이스
- 강의 자료가 없으면 properties 키는 어디서 찾나? → STS 자동 완성 → 공식 문서 → Properties 클래스 (개념 8)
- rating을 1~5만 허용하려면? → `CHECK` 제약 조건 (개념 9)
- `schema.sql`은 어디에 저장하나? → `src/main/resources/scripts/` (개념 9)
- `CREATE DATABASE` 이름은 뭐로? → `application.properties` url의 DB 이름과 같게 (개념 7)
- `@Slf4j` + `log.debug` 문법은? / 우리 패키지 debug 설정은 어디 있나? → `@Slf4j`(Lombok)가 `log` 필드를 만들어 줌, `{}` 자리 표시자 / `application.properties`의 `logging.level.com.study=debug` (패키지 접두사 기준, 하위 패키지 전부 적용)
- url의 `serverTimezone=Asia/Seoul`은 뭔가? → 서버 시간대를 드라이버에 알려 주는 옵션 (개념 7)
- 그걸 왜 따로 쓰나? → 서버의 시간대 이름이 애매해서 표준 이름으로 확정 + Spring이 아니라 드라이버 옵션이라 url에 붙임 (개념 7)

### ⏭️ 남은 일

- [x] 1-1 `pom.xml` 의존성 추가 ✅
- [x] 1-2 `application.properties` 작성 → 실험 C ✅
- [x] 1-3 DB와 테이블 만들기 ✅
  - [x] `schema.sql` 작성·저장, 재실행 가능, 컬럼 길이 수정 완료
  - [x] **테스트 데이터 insert** (회원 1명 → 리뷰 2개, 하나는 image_name 없이) — 스크립트 마지막에 추가 ✅
  - [x] **rating 6 insert 실험** → `review_chk_1` 위반 (3819) ✅
- [x] 1-4 메인 화면 Controller + `index.jsp` + DataSource 주입 테스트
  - [x] `MainController`(`@Controller` + `@GetMapping("/")` + debug 로그), `index.jsp`, `ConfigTest` 작성 → 리뷰 통과
  - [x] `ConfigTest` 통과 → 로그에 `com.zaxxer.hikari.HikariDataSource` (인터페이스로 받았지만 실제 객체는 HikariCP = PSA)
  - [x] 브라우저 `http://localhost:8080/`에서 index.jsp 확인 + 콘솔 debug 로그 확인 ✅
- [x] 미답 질문: 실험 C에서 `matzip` DB가 없는데도 앱이 뜬 이유 ✅

### 📌 다음 세션 시작점

M1 완료 ✅ → M2 챕터로 이동

---

## M2. 회원가입 관통 + MyBatis CRUD — ✅ 완료 (2026-11-17, 일부 미룸) · [Notion](https://app.notion.com/p/41b6412b0acd81c6983aeffe279081f1)

### ✅ 한 일

- **리뷰 검색 완성** (2026-11-17): `review.xml` search 키워드 조건 괄호 `AND (content ... OR title ...)` + 별점 `minRating != null` → 실행 로그로 SQL 확인
- `ReviewDaoTest` 재작성 (교육생 요청으로 튜터 작성): `@BeforeEach` 테스트 회원 / `insertTest` / `searchTest`(괄호 회귀 테스트) / `searchWithoutConditionTest` → 3개 통과
- M2 마무리: join 상세·update·delete 테스트, `@MybatisTest`, `@Mapper` 실험은 **M3로 미룸** (교육생 결정)
- 리뷰 검색 진행 (2026-11-16): `ReviewSearch` DTO + `ReviewDao.search` 통과, `review.xml` search 작성(3차 리뷰, XML 파싱 통과 / OR 괄호 남음), `ReviewDaoTest` 초안 작성(리뷰 전)
- `MemberController` + `member/signup.jsp`(튜터 제공) + `index.jsp` 링크 → **브라우저에서 회원가입 → DB 저장 첫 관통** (2026-11-15)
- **2-1 완료** ✅: 브라우저 최종 확인 3가지 통과 (성공 redirect / 중복 에러 메시지 / F5 PRG)
- `Review` DTO 완성 (컬럼 7개 ↔ 필드 7개), 1차 리뷰 통과
- `ReviewDao` 완성 (2차 리뷰 통과: 오타 `selet` 수정, `update(Review)` 하나로) (2026-11-15)
- `review.xml` SQL 4개 1차 작성 → 리뷰 받음 (insert·update 수정 필요)

- `MemberService` + `MemberServiceImpl`(중복 검사 → insert, mno 반환) + `MemberServiceTest`(성공 / 중복 예외)

- `MemberDao`(insert, selectByEmail) + `mappers/member.xml` 완성
- `config/DBConfig` (`@Configuration` + `@MapperScan`) 완성

- `Member` DTO 완성 (`mno`, `email`, `password`, `name`, `LocalDateTime createdAt` + `@Data` `@NoArgsConstructor` `@AllArgsConstructor`), 3차 리뷰 통과
- `mybatis.configuration.map-underscore-to-camel-case=true` 추가

### 📚 배운 개념

**1. DTO (Data Transfer Object)**
- 계층(Controller ↔ Service ↔ DAO ↔ DB) 사이에서 데이터를 **담아 나르는 상자**. 필드 + getter/setter뿐
- 로직(검사·계산)은 넣지 않는다 → 로직은 **Service**의 몫. DTO는 "무엇을", Service는 "어떻게"
- 테이블 한 행 ↔ DTO 객체 하나 (컬럼 ↔ 필드)

**2. 컬럼명 ≠ 필드명 (`created_at` ↔ `createdAt`)**
- 이름이 다르면 MyBatis가 **에러 없이** 그 필드를 비워 둔다 (null) → 조용한 버그
- 해결 3가지 (교안 7장): ① SQL 별칭 `as createdAt` (쿼리마다) / ② `mybatis.configuration.map-underscore-to-camel-case=true` (한 번에, 우리 선택) / ③ resultMap (join에서 필수, 2-2에서)

**3. insert 후 PK 받아오기 & DEFAULT 함정**
- `useGeneratedKeys="true"` = DB가 만든 키를 받아 와라 / `keyProperty="mno"` = 그 키를 넘겨준 객체의 `mno` 필드에 넣어라
- PK는 반환값(영향받은 행 수)이 아니라 **넘겨준 객체 안에** 채워진다 → insert 후 `member.getMno()`
- DEFAULT는 **컬럼을 안 썼을 때만** 동작. `#{createdAt}`(null)을 쓰면 NULL을 직접 넣는 것 → 컬럼 목록·값 목록 둘 다에서 뺀다
- 이름(테이블·컬럼)은 따옴표 없이, 값(문자열)은 작은따옴표. `#{}`는 MyBatis가 `?`로 바꾸므로 따옴표 불필요

**4. 테스트와 트랜잭션**
- insert/update/delete 반환값 = **이번 SQL 한 번**으로 영향받은 행 수 (Workbench의 `1 row(s) affected`). 증가하는 값은 PK(`mno`)
- `@Rollback`은 "트랜잭션을 rollback으로 끝내라"는 옵션일 뿐 → 트랜잭션을 **시작**하는 건 `@Transactional`. 테스트의 `@Transactional`은 기본이 rollback
- 트랜잭션이 없으면 SQL마다 자동 commit → 테스트 데이터가 실제 DB에 남음 (실제로 겪음: test@, test1@, test2@ 저장)
- AUTO_INCREMENT는 실패·rollback돼도 번호를 되돌리지 않음 → **PK에 빈칸**(3, 4 건너뜀). PK는 "중복 없는 번호"이지 연속 번호가 아니다 → 테스트는 "정확히 +1"이 아니라 "더 큰지"로
- 테스트 클래스는 DAO를 **호출해서 검증**하는 쪽. `@Test` + `void` + 파라미터 없음

**5. Service의 회원가입 (정석)**
- 구조: `@Service` + `@RequiredArgsConstructor` + `private final MemberDao` → 생성자 주입. 싱글톤 빈은 상태를 갖지 않는다 (필드는 협력 객체만)
- **로그는 기록, `throw`는 흐름 정지** → 막아야 하는 경우는 `throw` (guard clause: 안 되는 경우를 먼저 막고 아래로 정상 흐름)
- insert 실패는 반환값 0이 아니라 예외(`DataAccessException`) → `res != 1` 검사 불필요
- 실패는 예외로 알리므로 반환은 성공 시 쓸모 있는 값(새 `mno`)
- Service 중복 검사 + DB UNIQUE 둘 다 필요: 친절한 메시지 / 동시 가입 경쟁 상황의 마지막 방어선
- 비밀번호는 로그에 남기지 않는다

**6. Service를 interface + 구현 클래스로 나누는 이유**
- 사용하는 쪽(Controller, 테스트)은 interface만 안다 → 구현을 바꿔도 사용하는 쪽 코드는 그대로 (DIP·OCP, `DataSource` ↔ `HikariDataSource`와 같은 원리, M5 `ImageStorage`에서 직접)
- 테스트에서 가짜 구현으로 바꿔 끼우기 쉬움 (M5 `@MockitoBean`)
- 역할(무엇을 하나: interface)과 구현(어떻게 하나: impl)이 분리되어 interface만 보면 기능 목록이 보임
- 참고: Spring은 클래스로도 프록시(`@Transactional`, AOP)를 만들 수 있어서, 구현이 하나뿐이면 interface를 생략하는 팀도 있음. 교안·샘플 관례를 따라 우리는 나눈다

**7. `resultMap` + `<association>` — 평평한 표를 2층 객체로**
- `resultType` = "이름 같은 칸에 알아서 넣어" → 한 층(`Review`)만 채움. join으로 온 `name`은 `Review`에 `setName()`이 없어 **에러 없이 버려짐**
- `resultMap` = **배치도**: `column`(결과 표 컬럼) → `property`(Java 필드). `<id>`는 PK 줄(같은 객체인지 구분 기준), 나머지는 `<result>`
- `<association property="writer" javaType="Member">` = "이 컬럼들은 `writer` 필드의 `Member` 객체 안으로" (has-a 한 개). select에는 `resultType` 대신 `resultMap="배치도 id"`
- 같은 이름 컬럼(`mno`, `created_at`)은 테이블 별칭 + `AS writer_mno`로 구분 → association의 `column`에 바뀐 이름
- `<association>`이 있으면 기본 설정상 자동 매핑이 꺼짐 → 필요한 컬럼은 전부 적는다
- update·delete에서 `WHERE`를 빠뜨리면 **모든 행**이 바뀜/삭제됨 (에러 없음)

**8. 동적 SQL — `<where>` + `<if>` (리뷰 검색)**
- 검색 조건은 사용자가 **입력한 것만** SQL에 들어가야 함: 둘 다 → `WHERE 키워드 AND 별점` / 키워드만 → `WHERE 키워드` / 둘 다 비움 → **`WHERE` 자체가 없음**(전체 목록)
- 문자열로 직접 이어 붙이면 생기는 문제: `WHERE AND rating >= 3`(앞에 남은 AND) / 내용 없이 끝나는 `WHERE` → 둘 다 SQL 문법 에러. 옛날 해결책은 `WHERE 1=1` 뒤에 `AND ...`를 붙이는 꼼수
- `<if test="조건">` = 조건이 참일 때만 안의 SQL 조각을 넣는다. `test` 안에서는 파라미터 객체의 **필드 이름**을 그대로 쓴다 (`#{}` 없이)
- `<where>` = 안에 들어간 내용이 **있을 때만** `WHERE`를 붙이고, 맨 앞의 `AND`/`OR`를 자동으로 지운다 → 그래서 모든 조건을 `AND ...`로 시작하게 써도 됨
- (개념 9) `<if test="조건식">SQL 조각</if>`: 조건식이 true면 조각을 넣고 false면 뺀다. 조건식은 Java가 아니라 **OGNL**: 필드 이름 그대로(`#{}` 없음), `and`/`or`, `==`/`!=`, 문자열은 작은따옴표 `''`(속성이 큰따옴표라서). 타입별 "입력했나?": String → `x != null and x != ''` / Integer → `x != null`. 값 범위 검증은 `test`에 넣지 않는다
- 빈 문자열 함정: 폼에서 키워드 칸을 비워 보내면 null이 아니라 `""` → `null` 검사만 하면 `LIKE '%%'`(전부 일치)가 들어감 → null과 빈 문자열을 **둘 다** 검사

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| DTO는 무엇을 위한 객체? 로직을 넣지 않는 이유? | 비즈니스 로직을 처리할 때 쓰이는 목적어 같은 역할 | 🟡 "목적어" 비유 좋음 (로직이 다루는 대상). 빠진 것: **계층 사이에서 데이터를 나르는** 용도, 로직은 Service에 두는 이유(역할 분리) |
| `created_at` ↔ `createdAt` 이름이 다르면? | (튜터에게 설명 요청) | → 개념 2 |
| `Member` DTO 1차 | `int mId`, 접근 제어자 없음, `String createdAt`, `@Data`+`@Getter`+`@Setter` | ❌ `mId` ≠ 컬럼 `mno` → 조용히 0 / 필드에 `private` 없음(package-private) / 날짜는 String 말고 `java.time` / `@Data`가 getter·setter 포함 → 중복. 👍 패키지 위치, 기본·전체 생성자, `createdAt` 카멜 케이스 |
| properties 1차 | `map-underscore-to-camel-case=True;` | ❌ `;`까지 값에 포함 → boolean 변환 실패로 앱 시작 실패. properties엔 문장 끝 기호 없음 |
| `Member` DTO 2차 | `mno`, `private`, `LocalDate`, `;` 삭제 | ✅ 4개 수정 완료 👍 / 🟡 `LocalDate`는 날짜만 → DATETIME의 **시간이 버려짐** → `LocalDateTime` / 💅 안 쓰는 import(`Getter`, `Setter`) 정리 |
| `Member` DTO 3차 | `LocalDateTime` + import 정리 | ✅ 완성. 타입 짝: DATE↔`LocalDate`, TIME↔`LocalTime`, DATETIME↔`LocalDateTime` |
| `MemberDao` | `int insert(Member)`, `Member selectByEmail(String)` | ✅ 통과. 💅 interface 메서드는 자동 public |
| `member.xml` namespace 1차 | `src.main.java.com...MemberDao` | ❌ 파일 경로가 아니라 **FQCN**(패키지 + 이름) → `com.study.matzip.model.dao.MemberDao` (튜터에게 값 요청). STS `Copy Qualified Name` |
| `member.xml` insert 1차 | 컬럼에 `'email'`, `created_at` + `#{createdAt}`, `keyProperty=""` | ❌ 컬럼 이름엔 따옴표 없음(값만 작은따옴표) / `#{createdAt}` = NULL을 직접 넣음 → **DEFAULT 무시, 가입일 NULL** (조용한 버그) / `keyProperty="mno"` / DOCTYPE 누락. 👍 namespace·id·resultType·select 정확 |
| `member.xml` 2차 | DOCTYPE, `keyProperty="mno"`, 따옴표·`created_at` 삭제 | ✅ 완성. 컬럼 3개 ↔ 값 3개 |
| Q3. interface뿐인 DAO의 객체는 누가 만드나? | MyBatis가 프록시로 상속받아 만든다. 그래서 `@Mapper`/`@MapperScan`으로 빈으로 만든다 | ✅ 거의 정답. 🟡 "상속(extends)"이 아니라 interface를 **구현(implements)**한 프록시. 메서드 호출 → namespace+id로 SQL 찾아 실행 |
| Q4. Java와 XML을 잇는 이름 두 개? | namespace: 인터페이스 이름, id: 메서드 | 🟡 id ✅ / namespace는 **패키지까지 포함한 전체 이름(FQCN)** — 직접 `src.main.java...`로 틀렸다 고친 그 부분 |
| `DBConfig` 1차 | `@MapperScan`만 | ❌ `@Configuration` 없음 → 설정 클래스로 안 읽혀 `@MapperScan` 무시 → DAO 빈 없음 (앱은 정상으로 뜸 = 조용한 버그) |
| `DBConfig` 2차 | `@Configuration` 추가 | ✅ 통과. 💅 정체(`@Configuration`)를 맨 위에 |
| `MemberDaoTest` 1차 | `@SpringBootTest`, insert만, 로그로 확인, `new Member().builder()`, 클래스에 `selectByEmail(String);` 선언 | ❌ 몸통 없는 메서드 선언 → 컴파일 에러 / `@Test` 없음 → 실행 안 됨 / `@Transactional` 없음 → 실제 저장, 재실행 시 UNIQUE 위반 / Assertions 없음 → 항상 초록. 💅 `builder()`는 static → `Member.builder()`. 👍 주입 구조, `{}` 로그, DTO에 `@Builder` 직접 추가 |
| `MemberDaoTest` 2차 | `@Test` + `@Rollback`, insert 2번, `assertEquals(2, res2)` | ❌ 반환값은 **이번 호출의 영향받은 행 수** → 둘 다 1 (누적 아님) / `@Rollback`만으로는 rollback 안 됨 → 트랜잭션을 여는 `@Transactional` 필요 → 테스트 회원 3명이 실제 저장됨 / 클래스에 `return` 없는 `Member selectByEmail(){}` → 컴파일 에러 |
| `MemberDaoTest` 3차 | `@Transactional`, 조회 테스트(있는/없는 이메일) | ✅ rollback 동작 (DB 1명 유지, AUTO_INCREMENT=4 → 2·3번 썼다가 되돌림). 🟡 `assertNotNull(m1)` 먼저 / ⭐ `createdAt` 검증 누락(camel-case 설정 증명) / 객체 전체 로그. 💅 `Member.builder()`, 테스트 하나에 확인 하나 |
| `MemberServiceImpl.signUp` 1차 | 중복이면 `log.debug`, `res != 1` 검사, `Boolean` 반환 + `return null` | 👍 `@Service` + `@RequiredArgsConstructor` + `private final` 구조는 정석. ❌ 로그는 흐름을 멈추지 않음 → 중복이어도 insert 실행 → DB UNIQUE 에러 / insert 실패는 0이 아니라 예외 / 항상 null 반환. → **정석 코드는 튜터가 작성** (내 요청, 이유 주석 포함): `throw new IllegalArgumentException`, 반환 `int`(mno), `log.info` |
| `MemberServiceImpl` 반영 | 정석 코드 반영, interface 반환 `int` | ✅ 💅 미사용 import(`lombok.extern.java.Log`), 탭/공백 섞임 → `Ctrl + Shift + F` |
| `MemberServiceTest` 1차 | 한 메서드에 두 경우, `try-catch`로 예외 잡아 로그 | 👍 `@Transactional`, **interface 타입으로 주입**. ❌ `= ms.signUp(...)` 컴파일 에러 / **try-catch로 예외를 삼키면 항상 초록** → 실패 케이스는 `assertThrows`, 성공 케이스는 try 없이 호출 + 검증 / `res`가 try 블록 안 → 검증 불가. 🟡 테스트 2개로 분리. 💅 `Member.builder()` (3번째) |
| `MemberServiceTest` 2차 | (튜터에게 작성 요청) | → 튜터 작성: `signUp_success`(try 없이 호출 + mno 검증), `signUp_duplicateEmail`(`assertThrows` + 메시지 검증), given/when/then. 실험: `throw` 주석 처리 시 빨간 막대 확인 |
| Q5. DAO와 Service의 단위? | DAO는 DB와 연결, Service는 비즈니스 로직을 처리하는 원자성 단위 | ✅ 👍 "원자성 단위" = 트랜잭션과 연결 (M4). 🟡 DAO는 "연결"보다 **쿼리 하나 단위**의 DB 접근 (연결은 HikariCP 몫) |
| Q6. Service를 interface + 구현으로 나누는 이유? | (튜터에게 설명 요청) | → 개념 6 |
| Q7. 가입 성공 후 forward가 아니라 redirect인 이유? | forward면 F5 때 주소가 안 바뀌어서 계속 회원가입 요청 발생 | ✅ 정답 (PRG: Post-Redirect-Get). redirect 후 브라우저 마지막 요청 = `GET /` → F5는 GET만 반복. 우리 앱에선 중복 POST가 가면 중복 검사 예외로 이어짐 |
| Q8. 폼 값 3개가 어떻게 `Member` 하나로? | `@RequestParam`으로 받아서 `Member`로 만든다 | 🟡 그것도 가능하지만 수동. **`@ModelAttribute`**는 기본 생성자로 객체를 만들고 파라미터 이름 = 필드 이름인 **setter**를 호출해 자동으로 채움 (`@RequestParam` = 값 하나, `@ModelAttribute` = 객체) |
| `MemberController` 1차 | `@RequestMapping("/member")` + `@Controller`, `@ModelAttribute`, try-catch | ✅ **브라우저 가입 → DB 저장 성공** (mno 5, created_at DEFAULT). ❌ `redirect:/index` → 404 / catch에서 Model에 error 안 담음 → 메시지 안 보임 / `catch (Exception)` → 진짜 장애까지 숨김 → `IllegalArgumentException`만. 🟡 URL `signUp-form`(앞 `/` 없음, 대문자) → GET·POST 같은 `/signup` 고려 / Service와 로그 중복 |
| `MemberController` 2차 | `redirect:/`, `Model`에 error, `IllegalArgumentException`만 catch, `public`, `@Controller` 맨 위 | ✅ 3개 모두 수정. 💅 안 쓰는 `int mno`. 💡 `@ModelAttribute` 객체는 자동으로 Model에 `member`로 담김 → `value="${member.name}"`로 입력값 유지 가능 |
| Q2-1. review와 member를 SQL에서 무엇으로 합치나? | `mno` | 🟡 `mno`는 **연결 고리(조인 키)**로 정답. 합치는 문법은 **`JOIN ... ON r.mno = m.mno`** → 두 테이블의 행을 옆으로 붙여 한 행으로 만듦 |
| Q2-2. 작성자 정보를 `Review` 객체에 어떻게 담나? | `mno` | ❌ `mno`는 숫자뿐 → 이름을 알려면 DB를 한 번 더 조회해야 함. 담는 방법 ① `writerName` 같은 String 필드 ② **`Member` 객체를 필드로**(객체 안에 객체, has-a) → MyBatis `<association>`이 ②를 채움 (join 단계) |
| `Review` DTO 1차 | 컬럼 7개 ↔ 필드 7개, `private`, `imageName`·`createdAt` 카멜 케이스, `LocalDateTime`, Lombok 4종 | ✅ **한 번에 통과**. M2 1차에서 짚은 것(접근 제어자, 이름 짝, 날짜 타입, import)을 전부 반영 👍 |
| Q3. `ReviewDao`를 만들면 `DBConfig`를 고쳐야 하나? | 그대로 둬도 됨, 같은 dao 패키지라서 | ✅ 정답. `@MapperScan`은 **패키지 단위**로 interface를 찾아 등록 (하위 패키지 포함). XML 쪽은 `mapper-locations`의 `mappers/**/*.xml`이 `review.xml`도 잡음 → **Java 쪽·XML 쪽 둘 다** 설정 변경 없음 |
| `ReviewDao` 1차 | `insert` / `seletByRno` / `update(int rno, Review review)` / `delete` | 👍 패키지 위치, 반환 타입(`int` 행 수 / 단건 `Review`). ❌ `selet` 오타 → XML id와 짝이 안 맞으면 호출할 때 `BindingException` / `update` 파라미터 2개 → `Review` 안에 `rno`가 이미 있음, 2개면 `@Param` 필요 |
| `ReviewDao` 2차 | `selectByRno`, `update(Review review)` | ✅ 통과. 💅 interface 메서드의 `public` 생략 가능 |
| `review.xml` 1차 | insert / select / update / delete 4개 | 👍 namespace, id 4개가 DAO와 정확히 짝, delete·select의 `WHERE rno`, DEFAULT 컬럼 `created_at` 뺌, `resultType="Review"` alias. ❌ `keyProperty="mno"` → 새 rno가 **작성자 mno 필드를 덮어씀** (조용한 버그) / `#{image_name}` → `#{}` 안은 **DTO 필드 이름** `imageName` (getter 없음 에러) / update에 `INSERT` 문법(`INTO`, `VALUES`) → UPDATE는 `SET 컬럼 = 값, ...` + 작성자 `mno`는 수정 대상 아님. 💅 SQL 끝 `;` 빼기 (한 태그 = 한 문장) |
| `review.xml` 2차 | `keyProperty="rno"`, `#{imageName}`, update를 `SET(컬럼들) VALUES(값들)`로 | ✅ insert 완성 (keyProperty, imageName 둘 다 수정). ❌ update는 아직 문법 에러: INSERT는 **컬럼 목록 + 값 목록을 순서로 짝짓기**, UPDATE는 **`컬럼 = 값` 쌍을 쉼표로 나열** (괄호·VALUES 없음) / `mno`(작성자)는 수정 대상 아님 → SET에서 제외 |
| `review.xml` 3차 | update를 `SET 컬럼 = #{필드}, ...` + `WHERE rno`로 | ✅ **UPDATE 문법 완성** (쉼표 앞에 두는 스타일 👍, WHERE 유지). ❌ `mno = #{mno}`가 아직 SET에 있음 → 작성자가 바뀔 수 있음 + 수정 폼에 mno가 없으면 0이 들어가 FK 에러 → SET에서 제외. 💅 `Set` → 키워드 대문자 `SET` 통일 |
| `review.xml` 4차 | update SET에서 `mno` 제거 | ✅ **SQL 4개 완성**. 수정 가능한 것만 SET, 대상은 WHERE rno. 튜터 확인: `MemberDaoTest` 실행 시 `review.xml` 파싱 포함 앱 컨텍스트 정상 로딩 |
| Q2-3. join 결과의 `name` 컬럼을 `resultType="Review"`만으로 받으면? | ① `Review`에는 `setName()`이 없다 ② MyBatis가 `Member`를 알아야 한다 | 🟡 ① ✅ 원인 정확. 빠진 것: 그 값은 **에러 없이 버려짐** (조용한 버그, `writer`는 null) ② 🟡 방향 맞음. 정확히는 "**`name` 컬럼은 `writer` 필드(`Member` 타입) 안의 `name`에 넣어라**" = 어느 필드로 + 어떤 타입으로 + 어느 컬럼을 → 이것이 `<association property javaType>` + `<result>` |
| 워밍업. update에서 `WHERE`를 빠뜨리면? | (답 안 함) | → 튜터 설명: **테이블의 모든 행**이 같은 값으로 바뀜 (리뷰 전부가 같은 제목). 에러 아님. DELETE도 같음 → 전부 삭제. Workbench는 Safe Updates 모드로 막아 주지만 JDBC/MyBatis는 안 막음 |
| 리뷰 상세 join | `Review`에 `Member writer` 필드, `ReviewDao.selectDetail(int rno)` 직접 작성 / `review.xml`은 **튜터에게 작성 요청** (주석 포함) | ✅ DTO·DAO 통과 (반환 `Review`: PK 조회라 최대 한 행). 튜터 작성: `reviewDetailMap`(`<id>` + `<result>` 6개 + `<association property="writer" javaType="Member">`) + join select (`m.mno AS writer_mno`, member `created_at`·`password` 제외). 💡 resultMap id를 select id와 같게(`selectDetail`) 했었음 → 허용은 되지만 헷갈려서 `...Map`으로 구분 |
| 복습. `m.mno`에 `AS writer_mno` 별칭이 없다면? | (튜터에게 설명 요청, 2026-11-16) | → 결과 표에 `mno` 컬럼이 **두 개** 생김. resultMap은 컬럼을 **이름**으로 찾으므로 둘을 구분할 수 없고, 보통 앞쪽 컬럼 값을 씀. 지금은 `ON r.mno = m.mno`라 두 값이 같아서 **우연히 맞음** → 값이 다른 컬럼(`created_at`)이었다면 리뷰 작성일 자리에 가입일이 들어가는 조용한 버그. 별칭은 이름을 하나로 정해 주는 것 |
| Q1·Q2. 키워드만 / 둘 다 비웠을 때 WHERE는? | (튜터에게 설명 요청) | → 키워드만이면 `AND rating ...`이 빠져야 하고, 둘 다 비면 `WHERE` 자체가 없어야 함. 직접 이어 붙이면 `WHERE AND ...`, 끝에 남은 `WHERE` → 문법 에러 → 개념 8 |
| `ReviewSearch` DTO + `ReviewDao.search` | `String keyword`, `Integer minRating`, Lombok 4종 / `List<Review> search(ReviewSearch)` | ✅ **한 번에 통과**. `Integer` 선택 정답: `int`는 비우면 0 → "비움"과 "0점 이상"을 구분 못 함 / `Integer`는 null → `<if test>`에서 null 검사로 구분. 반환 `List` = 여러 행 (0건이면 빈 List, null 아님). 💅 interface의 `public` 생략 가능(기존과 통일해 둬도 OK) |
| `review.xml` search 1차 | `<where>` + `<if>` 2개: `test="1 <= minRating and minRating <= 5"` → `rating = #{minRating}` / `keyword != null and keyword != ''` → `content LIKE CONCAT(...)` | 👍 `resultType="Review"`(한 행 타입), 키워드 test(null + 빈 문자열) 완벽, 조각을 `AND`로 시작, `CONCAT` 사용. ❌ **`test` 속성 안의 `<`** → XML 문법 위반, 파일 전체 파싱 실패(튜터 확인: 60행) → **앱 시작/모든 테스트 실패** → `&lt;` 또는 `lt`/`lte` 같은 OGNL 단어 연산자 / ❌ `rating =` → "최소 별점"이면 `>=` (= 은 정확히 그 별점만) / ❌ 키워드가 `content`만 검색 → 제목도 (`OR` + 괄호 함정, 답 대기) / 🟡 범위 검사(1~5)는 DAO가 아니라 입력 검증(Controller/Service) 몫, DAO의 `test`는 "조건이 **있나 없나**"(null 검사)만 / 💅 `ORDER BY` 최신순 |
| `review.xml` search 2차 | `test="1 &lte minRating and minRating &lte 5"`, `rating >= #{minRating}` | ✅ `>=` 수정. ❌ `&lte` = 두 방법을 섞음 → XML 엔티티는 `&이름;`(세미콜론 필수, `&lt;`= `<` 한 글자), OGNL 단어 연산자는 `&` 없이 `lte` → 아직 60행 파싱 실패(튜터 확인) / ❌ 키워드 `content`만 + 괄호 질문 미답 / 🟡 범위 검사 여전히 DAO에 → `minRating != null`이면 1번 문제 자체가 사라짐 |
| (요청) 어디를 바꿀지 주석으로 표시해 달라 | — | → 튜터가 `review.xml` search에 `TODO: 1`(test를 null 검사로) / `TODO: 2`(title OR content + 괄호) / `TODO: 3`(선택, ORDER BY 위치) 주석만 추가. 정답 코드는 넣지 않음. 고친 뒤 TODO 주석은 직접 지우기 |
| (질문) 60행 `test`를 어떻게 고치라는 건지? / 키워드에 `OR title LIKE` 추가(괄호 없음) | — | → `test`의 질문은 "값이 올바른가?"가 아니라 "**사용자가 입력했나?**" → 바로 아래 키워드 `test`의 앞부분과 같은 패턴(숫자라 빈 문자열 검사는 불필요). 🟡 OR 추가 👍, 하지만 괄호 없음 → `(content AND rating) OR title`로 묶여 별점 4 이상 검색에도 제목에 키워드만 있으면 1점 리뷰가 섞임 |
| `review.xml` search 3차 | `test="1 &lt;= minRating and minRating &lt;= 5"`, 키워드 `content ... OR title ...`(괄호 없음) | ✅ `&lt;=` 엔티티 정확 → **XML 파싱 통과**(튜터 확인). 🟡 동작은 함: OGNL이 비교할 때 null을 0으로 바꿔서 `1 <= 0` = false → 조건 빠짐. 하지만 ① "입력했나?"라는 의도가 안 보이고 null→0 변환에 숨어서 기댐 ② 7·0 같은 잘못된 값이 **에러 없이 무시**되어 전체 목록이 나옴(사용자는 모름) → `minRating != null` 권장, 범위는 M3 검증. ❌ OR 괄호 아직 없음 → 별점 필터가 title 쪽에 안 걸림 (테스트로 증명 예정) |

### 🛠️ 트러블슈팅

**`MemberDaoTest` 재실행 시 실패 — `Duplicate entry 'test1@test.com' for key 'member.email'`**
- 원인: `@Rollback`만 있고 `@Transactional`이 없어서 지난 실행의 insert가 commit됨 → 같은 이메일로 다시 insert → UNIQUE 위반
- 해결: ① `schema.sql` 전체 재실행으로 DB 청소 ② `@Transactional`로 매번 rollback (청소만 하면 다음 실행에서 또 실패)
- 교훈: 좋은 테스트 = **몇 번을 실행해도 같은 결과** (반복 가능성)

**STS에서 `application.properties` 한글 주석이 `í¨í¤ì§`처럼 깨짐 (2026-11-14)**
- 디스크의 파일은 UTF-8로 정상 → STS가 **읽는 인코딩**만 틀림
- 원인: Eclipse가 `.properties` 형식에 기본 인코딩 **ISO-8859-1**을 따로 지정 (옛날 Java가 properties를 ISO-8859-1로만 읽던 관례). 형식별 설정이 프로젝트 UTF-8 설정보다 먼저 적용됨
- 해결: `Window > Preferences > General > Content Types > Text > Java Properties File` → Default encoding `UTF-8` → Update (워크스페이스 전체 적용). 대안: 파일 `Properties > Resource > Text file encoding > Other: UTF-8`
- ⚠️ 깨진 채로 저장하면 파일이 진짜로 망가짐 → 저장하지 말고 닫은 뒤 설정부터
- 실제로 깨진 채 저장됨 → 튜터가 내 요청으로 한글 주석 복구 (UTF-8 바이트를 ISO-8859-1로 읽은 글자를 다시 UTF-8로 저장한 상태 = 이중 인코딩 → 역변환). 설정 값은 그대로

### ❓ 내가 한 질문

- `return "redirect:/index"`가 왜 메인으로 안 가나? → `redirect:` 뒤는 **URL**(브라우저가 새로 요청할 주소), 그냥 문자열은 **뷰 이름**(JSP 파일). `/index`를 받는 `@GetMapping`이 없어서 404. 메인 URL은 `MainController`의 `@GetMapping("/")` → `redirect:/`

- `<a href="..."></a>`가 왜 안 보이나? → 태그 사이에 글자가 없으면 크기 0 → 안 보임. `href`는 목적지, 사이의 내용이 화면 표시. 덤: `<c:set>`은 JSTL **taglib 선언**이 있어야 동작 (없으면 그냥 글자로 출력, `${root}`는 빈 값 → 우연히 동작). 그리고 `@Controller("/member")`의 괄호 값은 **빈 이름**이지 URL이 아님 → URL 앞부분은 `@RequestMapping`

- 명확성을 위해 `@Qualifier`를 항상 붙이는 게 낫지 않나? → 보통은 붙이지 않는다. ① 사용하는 쪽이 **구현 클래스 이름**(`"memberServiceImpl"`)을 알게 됨 → interface로 받는 의미(Q6)가 약해짐 ② 문자열이라 오타·클래스 이름 변경을 컴파일러가 못 잡음 ③ 구현을 바꾸면 사용하는 곳을 전부 찾아 고쳐야 함. 명확성은 **타입**(interface)이 주고, 어떤 구현을 쓸지는 구현·설정 쪽(`@Primary`, `@Profile`)에서 정한다. `@Qualifier`는 같은 타입이 여럿이고 **골라야 할 때만**

- `MemberService ms;`에 `@Qualifier`를 안 붙여도 되나? → 됨. `@Autowired`는 **타입**으로 찾고, `MemberService` 타입 빈이 `MemberServiceImpl` **하나뿐**이라 헷갈릴 게 없음. 같은 타입 빈이 2개 이상이면 `NoUniqueBeanDefinitionException` → `@Qualifier("빈 이름")`(사용하는 쪽에서 지목) 또는 `@Primary`(구현 쪽에서 기본값 지정). 빈 이름 기본값 = 클래스 이름 첫 글자 소문자(`memberServiceImpl`). M5 `ImageStorage`에서 직접

- `selectByEmail`로 조회되는 이메일이 없으면 null인가? → ✅ null (`MemberDaoTest`의 `assertNull`로 이미 증명). 단일 객체 반환: 0건 null / 1건 객체 / 2건 이상 `TooManyResultsException` (email UNIQUE라 불가능). List 반환은 0건이면 빈 List. 변수 이름 바꾸기 `Alt + Shift + R`

- 예외는 어떻게 던지나? → `throw new 예외클래스("메시지");` (`throw` = 던지는 문장, `new` = 예외도 객체). `throw` 아래 코드는 실행 안 됨 → if 안에서 던지면 else 불필요. RuntimeException 계열(unchecked)은 `throws` 선언 없이 던질 수 있음 (Spring의 `DataAccessException`도 같은 이유로 Runtime). 받는 쪽은 `try-catch` 또는 그대로 위로 전파 → M3에서 `@ControllerAdvice`가 한곳에서 처리

- `@Rollback`을 붙여도 실제 DB에 반영되는 이유? → `@Rollback`은 "트랜잭션을 어떻게 끝낼지" 정하는 **옵션**일 뿐, 트랜잭션을 만들지 않음 (장바구니 없이 "비워라"). 트랜잭션이 없으면 SQL마다 즉시 commit. `@Transactional`이 트랜잭션을 만들고, 테스트에서는 기본이 rollback → `@Rollback`은 기본값을 바꿀 때(`@Rollback(false)`)만. import는 `org.springframework.transaction.annotation.Transactional`

- member는 `@MapperScan`, review는 `@Mapper`로 섞어서 둘 다 공부해도 되나? → 섞지 말고 차례로. 같은 패키지면 `@MapperScan`이 이미 등록해서 `@Mapper`가 의미 없음 / 다른 패키지면 `@MapperScan`이 있는 순간 MyBatis 자동 설정의 `@Mapper` 탐색이 꺼짐(`@ConditionalOnMissingBean`) → 등록 안 됨. 2-2 테스트 통과 후 바꿔서 같은 테스트로 비교

- `DBConfig` 없이 `MemberDao`에 `@Component`를 붙이면 안 되나? → ❌ 안 됨. `@ComponentScan`은 **구체 클래스만** 빈 후보로 삼고 interface는 건너뜀 (interface는 `new` 불가, 구현도 없음) → 빈이 없어 주입 시 `NoSuchBeanDefinitionException`. interface에 붙여 쓸 수 있는 건 MyBatis의 **`@Mapper`** (MyBatis가 프록시를 만들어 빈 등록). `@Mapper`(DAO마다) vs `@MapperScan`(패키지 한 번) 중 하나 선택

- `<!DOCTYPE mapper PUBLIC ...>`은 뭔가? → 이 XML의 **문법 규칙서(DTD)**를 지정하는 선언. `mapper` = 최상위 태그 이름, `-//mybatis.org//DTD Mapper 3.0//EN` = 규칙서의 공식 이름, URL = 규칙서 위치. 규칙서에 어떤 태그(`insert`, `select`…)와 속성(`id`, `resultType`…)을 쓸 수 있는지 정해져 있음 → STS 자동 완성·오타 검사, MyBatis가 읽을 때 검증 (규칙서는 MyBatis jar 안에 있어 인터넷 없어도 됨). HTML의 `<!DOCTYPE html>`과 같은 역할. 외우지 말고 복사

- `useGeneratedKeys`는 어떤 기능이고 어떻게 동작하나? → JDBC 기능을 MyBatis가 대신 써 줌: `prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)` → `executeUpdate()` → `getGeneratedKeys()`(ResultSet) → `keyProperty` 필드의 setter 호출. MySQL은 **커넥션별로** 마지막 생성 키를 기억 → 동시에 여러 명이 가입해도 내 키만 받음 (`SELECT MAX(mno)`로 찾으면 위험). 지원 안 하는 DB용 대안: `<selectKey>`

- `mybatis.mapper-locations=classpath:mappers/**/*.xml` 해석? → `classpath:` = 빌드 후 클래스패스 루트(`src/main/resources`의 내용이 복사되는 곳) / `mappers/` 폴더 / `**` = 하위 폴더 몇 단계든(0단계 포함) / `*.xml` = 이름 상관없이 xml 전부 → `mappers/member.xml`, `mappers/review/review.xml` 모두 해당. MyBatis가 이 xml들을 읽어 namespace로 DAO와 연결

- `<where>` `<if>` 사용 예제를 보여 달라 (2026-11-16) → 맛집 노트와 다른 **상품(product) 검색** 예제로 설명: `<if test="name != null and name != ''">`, `AND`로 시작하는 조각, 입력 조합별로 만들어지는 SQL 3가지, `test`는 필드 이름·`and`/`or`·`==`/`!=`, XML에서 `<=`는 `&lt;=`. 샘플 `FW_07` `address.xml`의 `dynamicSelect`(`<trim prefix="where" prefixOverrides="or|and">` = `<where>`의 원리)와 `member.xml`의 `searchCondition`(`<sql>` + `<include>`)도 같은 패턴. ⚠️ OR 괄호 함정은 예제에서 빼고 직접 풀기로

- `<if test>` 문법을 다시 정리해 달라 → 📚 개념 9
- `&lt;`는 언제 어떻게 쓰나? → XML에서 `<`는 "태그 시작" 예약 문자 → 글자로서의 `<`가 필요하면 **엔티티** `&lt;`(less than)로 쓴다. 형식은 `&` + 이름 + `;`(세미콜론 필수). `<=`는 `&lt;=`. 자주 쓰는 것: `&lt;`(<) `&gt;`(>) `&amp;`(&). `>`는 그대로 써도 됨. 대안: SQL 조각 안에서는 `<![CDATA[ ... ]]>`(속성 안에서는 불가), `test` 안에서는 OGNL 단어 `lt`/`lte`/`gt`/`gte`. `&lte`는 둘을 섞은 것이라 오류. 지금 검색에서는 쓸 일 없음(null 검사만)

### ⏭️ 남은 일

- [x] 2-1 회원가입 한 줄 관통 ✅
  - [x] `Member` DTO ✅
  - [x] `MemberDao` + `member.xml` (insert + PK 받아오기, selectByEmail) + `@MapperScan` ✅
  - [x] `MemberDaoTest` (`@SpringBootTest` + `@Transactional`): insert / 있는 이메일 / 없는 이메일 → 통과, rollback 확인 ✅
    - [ ] (보강, 미룸) `assertNotNull(m1)`, **`createdAt` 검증**, `Member.builder()`, 미사용 import 정리
  - [x] `MemberService` (interface + impl), 생성자 주입, 이메일 중복 검사 ✅
  - [x] `MemberController` + `member/signup.jsp`(튜터 제공) + `index.jsp` 링크 → 브라우저 가입 → DB 저장 확인 ✅ (2차 리뷰 통과)
  - [x] 브라우저 최종 확인 3가지 ✅ (2026-11-15): 새 이메일 가입 → 메인 redirect / `kim@matzip.com` → 폼에 에러 메시지 / F5 → 회원 추가 안 됨 (PRG)
  - [ ] (💅 선택) 실패 시 입력값 유지(`value="${member.name}"`) (`int mno` 정리는 완료 ✅)
  - [ ] (미확인) `MemberServiceTest` 실행 결과 공유: 초록 2개, 로그의 mno·`createdAt`(insert 직후 객체엔 null인 이유), 예외 메시지
- [x] 2-2 리뷰 CRUD ✅ (`@MybatisTest`는 미룸)
  - [x] `Review` DTO ✅
  - [x] `ReviewDao` ✅
  - [x] `review.xml` SQL 4개 (insert / selectByRno / update / delete) ✅ (4차 리뷰 통과)
  - [x] 리뷰 상세 join: `Review.writer` + `selectDetail` + `reviewDetailMap` ✅ (XML은 튜터 작성)
  - [x] 리뷰 검색: `<where>` + `<if>` (키워드, 최소 별점) ✅ (2026-11-17)
    - [x] `ReviewSearch` DTO (`String keyword`, `Integer minRating`) + `ReviewDao.search` (`List<Review>`) ✅
    - [x] `review.xml` search: XML 파싱 통과 (`&lt;=`), `rating >=`, 키워드 test ✅
    - [x] 키워드 `content OR title` **괄호로 묶기** ✅ (2026-11-17 5차 리뷰 통과: `AND (... OR ...)`, 실행 로그 `WHERE rating >= ? AND (content LIKE ... OR title LIKE ...)` Total 2 확인)
      - (5차 세션 4차 리뷰) 괄호를 `<if>` 안에 넣은 건 ✅. 단 `(AND content ... OR title ...)`처럼 **`AND`까지 괄호 안** → `<where>`가 `(`로 시작해 AND를 못 지움(키워드만: `WHERE (AND ...` 에러) + 둘 다: `rating >= ? (AND ...` 연결어 없음 에러 → `AND`는 괄호 밖 맨 앞, 괄호는 두 LIKE만
    - [x] 🟡 별점 test를 범위 비교 → `minRating != null`로 ✅ (2026-11-17, `Integer`라 null 검사 가능, 실행 확인)
    - [ ] 💅 (선택) `ORDER BY` 최신순 (건너뜀)
    - 괄호 질문은 교육생이 넘어가길 원해 튜터가 답 제시 (2026-11-17): 괄호 없으면 `(A AND B) OR C` → **별점 4 미만 + 제목에만 키워드**인 리뷰가 섞임 → 회귀 테스트의 함정 리뷰로 사용
  - [x] `ReviewDaoTest` 재작성 ✅ (2026-11-17, **교육생 요청으로 튜터 작성**, 주석 포함): `@BeforeEach`로 테스트 회원 insert(rollback됨) / `insertTest` / `searchTest` 회귀(함정 리뷰) / `searchWithoutConditionTest`(WHERE 빠짐) → 3개 통과
    - [ ] 교육생 실험: 괄호 지우고 `searchTest` 빨간불 확인 → 원복
    - (실험·이해 확인 질문은 교육생이 넘김 → 튜터가 답 정리: 본문에 키워드면 괄호 유무와 결과 같아 버그 못 잡음 / `@BeforeEach`도 같은 트랜잭션이라 rollback)
    - [ ] ⏸️ (미룸, 2026-11-17 교육생 결정) `selectDetail` / update / delete 테스트 + `@MybatisTest` 전환 → M2 완료 기준(join 상세·delete 테스트) 미충족 상태, M3 `ReviewService` 때 보강 (교육생 작성, 요구사항 제시: writer not null·name·mno, createdAt not null(DB DEFAULT) / update 후 selectByRno로 다시 꺼내 비교 / delete 후 selectByRno null / 💅 insert 도우미 메서드)
  - (이전 기록) `ReviewDaoTest` 요구사항 (요구사항 제시: `@RequiredArgsConstructor` 제거, 클래스 `@Transactional`, `MemberDao.selectByEmail`로 mno 확보, `insertTest`(반환 1 + rno 채워짐), `searchTest` 회귀(함정 리뷰 insert → minRating 4 + "너무" → 함정 rno 없음 + 전부 rating≥4), 괄호 지워 빨간불 확인)
  - [x] 셀프 퀴즈(M2 PLAN) — 교육생이 넘김, 튜터 답은 🙋 표 (복습 권장): `@Component`만 붙이면 빈이 될까? / `@Mapper` interface는 왜 주입될까? / `#{}` 대신 `${}`를 쓰면?
  - [ ] ⏸️ (미룸 → M3) DAO 테스트 통과 후 실험: `@MapperScan` 주석 처리 → 두 DAO에 `@Mapper` → 같은 테스트 통과 확인 / (선택) 섞어 쓰면 `@Mapper` 쪽이 등록 안 되는 것 확인 → 하나로 정리

### 📌 다음 세션 시작점

M2 완료 ✅ (2026-11-17) → **M3 챕터로 이동**. M3 시작 전 확인할 미룬 일(⏭️ ⏸️ 표시):
- `ReviewDaoTest`: `selectDetail`(writer) / update / delete 테스트 → M3 `ReviewService`의 수정·삭제와 함께
- `@MybatisTest` 전환 + `@Mapper` 실험 (선택)
- 교육생 실험: 괄호 지우고 `searchTest` 빨간불 확인

#### (지난) 4차 세션 종료 시점 기록 (2026-11-16)

1. **`review.xml` search 마무리부터** (3차 리뷰까지 진행, 🙋 표 참고)
   - ❌ 키워드의 `content LIKE ... OR title LIKE ...`를 **괄호로 묶기** → 안 묶으면 `(rating AND content) OR title`로 해석되어 별점 필터가 title 쪽에 안 걸림
   - 🟡 별점 `test="1 &lt;= minRating and minRating &lt;= 5"`: 동작은 함(OGNL이 null을 0으로 비교) → 의도 표현·잘못된 값 조용히 무시 문제로 `minRating != null` 권장 (교육생 선택)
   - 💅 `ORDER BY` 최신순 (`</where>` 바깥)
   - ❓ 괄호 질문 답 아직 못 들음: "괄호 없이 쓰면 어떤 리뷰가 잘못 섞이나?"
2. **`ReviewDaoTest` 리뷰** — 교육생이 세션 중 **초안을 이미 작성**(아직 리뷰 전): `@SpringBootTest` + `searchTest`(keyword "너무", minRating 1, 결과 로그 출력)
   - 튜터 메모(리뷰 때 짚을 것): 필드 `@Autowired`인데 `@RequiredArgsConstructor` 붙음 → 의미 없음(테스트는 필드 주입 or 생성자에 `@Autowired`) / `assertNotNull(reviewDao)`만 있고 **결과 검증 없음** → 로그만으로는 항상 초록 / 괄호 버그 증명 테스트: 제목에만 키워드가 있는 1점 리뷰를 insert → minRating 4로 검색 → 결과에 없어야 함 (`@Transactional`로 rollback) / 키워드만·별점만·둘 다 비움 3경우 / 생성된 SQL을 DEBUG 로그로 확인
   - 이어서 insert(rno 채워짐) / `selectDetail`(`writer.name`) / update / delete
   - ⚠️ `@MybatisTest`로 바꿀 때: `DBConfig`의 `@MapperScan`을 안 읽을 수 있음 + 내장 DB 교체(`@AutoConfigureTestDatabase(replace = NONE)`) → `@Mapper` 실험과 연결
3. 그다음: 셀프 퀴즈 3개(`#{}` vs `${}`는 검색 LIKE와 연결) → M2 완료 기준 확인 → Notion 업로드
4. 환경 메모: 앱·Workbench **root/1234**. ⚠️ STS 저장(`Ctrl + S`) 확인. 튜터는 `review.xml` XML 문법을 파이썬 파서로 확인 중(DB 직접 조회는 권한 거부됨 → 필요하면 교육생이 Workbench로 확인)

#### (지난) 3차 세션 종료 시점 기록

1. **리뷰 검색 개념 질문부터** (답 대기 중): "키워드만 입력하고 별점은 비웠다면 `WHERE`절은 어떻게 달라져야 할까? 둘 다 비웠다면?"
   - 답을 들은 뒤 → `<where>` + `<if test="...">` 개념 (빈 조건이면 `WHERE` 자체가 빠짐, 앞의 `AND` 자동 정리)
2. **검색 작성**: 검색 조건을 담을 `ReviewSearch` DTO(키워드, 최소 별점) → `ReviewDao.search(ReviewSearch)`(반환 `List<Review>`) → `review.xml`에 동적 SQL (키워드는 `LIKE CONCAT('%', #{keyword}, '%')`, 별점은 `rating >=`)
   - 튜터 메모: 셀프 퀴즈 `#{}` vs `${}`를 LIKE에서 연결 (SQL Injection) / `test` 안의 빈 문자열 검사(`keyword != null and keyword != ''`) / `int minRating`이면 0이 기본값 → `Integer`로 null 검사할지, `> 0`으로 검사할지 고민
3. **`ReviewDaoTest`** (교육생 작성): insert(rno 채워짐) / `selectDetail`(`writer` not null, `writer.name`, `imageName`·`createdAt`) / 동적 검색 / update / delete → `@MybatisTest` 슬라이스 테스트
   - ⚠️ `@MybatisTest`는 `DBConfig`의 `@MapperScan`을 안 읽을 수 있음 + 기본으로 내장 DB로 바꾸려 함(`@AutoConfigureTestDatabase(replace = NONE)` 필요할 수 있음) → `@Mapper` 실험과 연결
4. 그다음: 셀프 퀴즈 3개 → M2 완료 기준 확인 → Notion 업로드
5. 환경 메모: 앱·Workbench 모두 **root/1234**. ⚠️ STS에서 **저장(`Ctrl + S`)** 확인. 이번 세션에 `review.xml` resultMap·join select는 교육생 요청으로 **튜터가 작성**(주석 포함) → 다음 세션에 주석 읽고 이해했는지 짧게 확인

#### (지난) 2차 세션 종료 시점 기록

1. **`ReviewDao` 리뷰부터**: 저장된 선언 4개(`insert` / `seletByRno` / `update(int rno, Review review)` / `delete`)를 한 줄씩 리뷰
   - 튜터 메모(리뷰 때 짚을 것): 메서드 이름 오타 `selet` → `id`와 짝이 맞아야 함 / `update`의 파라미터 2개 → `Review` 안에 이미 `rno`가 있음 + 파라미터가 2개 이상이면 MyBatis에서 `#{}` 이름을 어떻게 찾을지(`@Param`) / 💅 interface 메서드의 `public`은 생략 가능 (`MemberDao` 리뷰 때와 같음)
2. **`review.xml` SQL 4개** 작성: `insert` 한 쌍 먼저 → 리뷰 → 나머지 3개 (`keyProperty="rno"`, DEFAULT 컬럼 빼기, update·delete의 `WHERE` 필수, `resultType`은 alias `Review` 가능)
3. 그다음: 리뷰 상세 join(`resultMap` + `<association>`, `Review`에 `Member` 필드 추가: Q2-2 답) → 검색(`<where>` + `<if>`) → `@MybatisTest` DAO 테스트
   - ⚠️ `@MybatisTest`는 슬라이스 테스트라 별도 `@Configuration`(`DBConfig`)의 `@MapperScan`을 안 읽을 수 있음 → 이때 `@Mapper` 실험과 연결 (위 ⏭️ 참고)
4. 환경 메모: 이 컴퓨터는 앱·Workbench 모두 **root/1234**. STS의 `.properties` 인코딩은 UTF-8로 설정 완료. ⚠️ STS에서 작성 후 **저장(`Ctrl + S`)** 확인 (이번 세션에 미저장 상태로 리뷰 요청이 두 번 있었음)

---

## M3. MVC 요청 처리 — ✅ 완료 (2026-11-22) · [Notion](https://app.notion.com/p/41f6412b0acd815eaaedc11cfc01c322)

### ✅ 한 일

- M3 시작 (2026-11-17)
- **3-1 로그인·로그아웃 완료** ✅ (2026-11-17): `MemberService.login`(통합 실패 메시지, password null) + `MemberServiceTest` 5개(튜터 작성) + `MemberController`(`/member/signup`·`/member/login` GET/POST 통합, `POST /member/logout` + `invalidate()`) + `login.jsp` + `index.jsp`(`<c:choose>`, 로그아웃 POST 폼) → 브라우저 확인 4가지 통과
- **3-2-① 리뷰 목록(검색) 완료** ✅ (2026-11-17): `ReviewService`/`ReviewServiceImpl`(search 위임) + `ReviewController` `GET /review/list`(`@ModelAttribute ReviewSearch`, `addAttribute("reviewList")`) + `review/list.jsp`(GET 검색 폼, `<c:choose>` 0건, `<c:forEach>` + `varStatus`) + index 링크 → 2차 통과, 브라우저 확인 5가지 통과 (조건 없음·키워드만·별점만·둘 다·빈 별점)
- **3-2-② 리뷰 상세 완료** ✅ (2026-11-17): Service `selectDetail`(DAO `selectDetail` JOIN 재사용, null → `IllegalArgumentException`) + `GET /review/{rno}`(`@PathVariable int rno`, `IllegalArgumentException`만 catch → `error`) + `review/detail.jsp`(`<c:choose>`, `${review.writer.name}`) + 목록 제목 링크(`item.rno`) → 3차 통과, 브라우저 4가지 통과 (클릭·없는 번호·`abc` 400·`/list` 우선)
- **3-2-③ 리뷰 작성 완료** ✅ (2026-11-18): `GET·POST /review/write`, 작성자 mno는 세션 `loginUser`에서, 로그인 검사, insert 후 `getRno()` → `redirect:/review/` + rno (PRG), `addFlashAttribute("msg")` 등록 완료 메시지, `write.jsp`(`<textarea>`) → 3차 통과
- **3-3 작성자 검사 + 3-2-④ 삭제 완료** ✅ (2026-11-19): `ForbiddenException`, Service private `checkReviewMno`(DB 원본으로 비교) → `deleteReview`·`updateReview`, `POST /review/{rno}/delete`(없음 → 목록, 남의 글 → 상세, flash `msg`), 삭제 버튼 작성자에게만(`<c:if>`) → 5차 통과, 브라우저 4가지
- **3-2-④ 리뷰 수정 완료** ✅ (2026-11-22): 데스크탑 이동으로 초안 유실 → 튜터가 Service `getReviewForEdit`·`GET /{rno}/edit`·`edit.jsp` 작성, 교육생이 `POST /{rno}/edit` + 상세 수정 링크 작성 → 1차 리뷰(🔴 `updateReview` 두 번 호출) 후 튜터 수정 → 브라우저 5가지 통과 (리뷰 2 수정 포함)
- **`ReviewDaoTest` 보강** ✅ (2026-11-22, 튜터 작성): `selectDetail`(association)·`update`(다시 조회)·`delete`·없는 번호(행 수 0) → 전체 16개 초록
- 셀프 체크 3문제 (Q1·Q2 정답, Q3 보충)

### 📚 배운 개념

**1. 세션과 로그인**
- HTTP는 무상태 → 로그인 성공 시 Tomcat이 서버 메모리에 **세션 저장소**를 만들고 그 번호를 `JSESSIONID` 쿠키로 보냄 → 브라우저가 매 요청에 자동 첨부 → 서버가 번호로 저장소를 찾아 "같은 사람" 판단
- 세션 저장소는 Spring이 아니라 **WAS(Tomcat)** 영역. Controller는 `HttpSession`으로 넣고(`setAttribute`) 빼고(`getAttribute`) 끝낼(`invalidate`) 뿐
- 세션에는 필요한 것만: **`password`는 넣지 않는다** (로그인 비교 후 쓸 일 없음, `${loginUser}`·로그의 `toString()`으로 노출) → 세션에 넣기 전 `password`를 비움. 실무는 해시 저장(`PasswordEncoder`, 범위 밖)

**2. 실패 시 redirect하지 않는 이유 (Model의 수명)**
- `Model` = **요청 한 번**만 사는 메모지. 뷰를 바로 반환하면 같은 요청 안에서 JSP가 읽음 → 에러 보임
- redirect = 브라우저에 "이 주소로 다시 와" → **새 요청** → 새 Model → 에러 메시지 사라짐
- 성공 정보는 **세션**에 넣었으므로 redirect해도 유지 (PRG). 실패한 로그인은 DB를 안 바꿔서 F5 재전송도 무해
- redirect + 메시지 유지가 필요하면 `addFlashAttribute` (다음 요청 한 번만 유지, 3-3에서)

**3. 로그아웃은 `invalidate()` (호텔 방 비유)**
- 세션 = 호텔 방, JSESSIONID = 카드키, `loginUser` = 방 안 신분증
- `removeAttribute` = 신분증만 치움: 다른 값 남음(공용 PC 다음 사용자) / 값 늘 때마다 지울 목록 관리 / **같은 세션 ID 계속 유효**(탈취 시 위험)
- `invalidate()` = 체크아웃: 전부 비우고 ID 무효 → 다음 요청에 새 ID. 로그아웃 의도에 맞고 빠뜨릴 위험 없음
- `removeAttribute`는 로그인 유지 중 임시 값 하나 치울 때

**4. 경로 변수 `/review/3` (`@PathVariable`)**
- 주소 = `/review` + `/3`. 리뷰마다 주소가 따로 있는 게 아니라 **틀 하나**(`/review/{rno}`)로 받는다. `{rno}` = "이 자리는 아무 값, 이름은 rno"
- 받기: 메서드 파라미터에 `@PathVariable` + 중괄호 이름과 같은 변수 이름 → 주소의 `"3"`(글자)을 `int 3`으로 바꿔 줌
- `@RequestParam`과 비교: `?rno=3`의 이름표 붙은 값 vs 경로 **자리**의 값. 둘 다 이름 맞추기 + 자동 형 변환
- 만드는 쪽(JSP 링크): `${root}/review/${item.rno}` 처럼 번호를 경로에 이어 붙임

**5. 작성자는 폼이 아니라 세션에서 (클라이언트를 믿지 않는다)**
- 폼으로 온 값(hidden 포함)은 **사용자가 마음대로 바꿀 수 있다**: F12로 `value` 수정, Postman·curl로 직접 POST → `mno=1`로 바꾸면 남의 이름으로 리뷰 작성(사칭)
- hidden은 "화면에 안 보일 뿐" 보안이 아니다. 브라우저에서 온 값 = 전부 사용자가 만든 값
- 세션 값은 **서버 메모리**에 있어 사용자가 못 바꿈. 사용자가 가진 건 JSESSIONID(열쇠)뿐 → "누가"는 세션 `loginUser`에서, "무엇을 썼는지"(제목·내용·별점)만 폼에서
- 원칙: 권한·신원과 관련된 값은 서버가 아는 정보로 정한다 (수정·삭제 권한 검사도 같은 이유 → 3-3)

**6. PRG (Post → Redirect → Get)와 F5**
- F5(새로고침) = 브라우저가 **마지막으로 보낸 요청을 그대로 다시** 보냄
- POST 처리 후 뷰를 바로 반환 → 마지막 요청 = POST → F5마다 다시 INSERT (중복 글), 브라우저가 "양식 다시 제출?" 경고
- POST 처리 후 redirect → 브라우저가 GET으로 새 요청 → 마지막 요청 = GET(조회) → F5 해도 다시 보기만 함
- 그래서 **DB를 바꾸는 요청(작성·수정·삭제) 성공 후엔 redirect**. 실패(입력 오류)는 DB를 안 바꿨으니 뷰를 바로 반환해 Model로 에러 표시 (개념 2)

**7. `addFlashAttribute` (redirect 너머로 메시지 한 번 보내기)**
- `RedirectAttributes.addFlashAttribute("msg", …)` → redirect 직전 **세션에 잠깐 보관** → 다음 요청에서 Model로 옮겨지고 세션에서 바로 지워짐 → JSP에서 `${msg}`
- 그래서 F5(새 요청)하면 메시지가 사라짐. 실패·성공 모두 같은 이름 `msg`로 통일하면 받는 JSP가 하나의 `<c:if test="${not empty msg}">`로 충분
- redirect 주소의 `{rno}`는 Model이 아니라 **현재 요청의 경로 변수**로 채워짐 (`POST /review/{rno}/edit` 안에서는 `redirect:/review/{rno}` 가능, `/write`처럼 경로 변수가 없으면 500)

**8. 권한 검사는 Service에 (규칙의 주인)**
- "작성자 본인만 삭제" = 화면 규칙이 아니라 **비즈니스 규칙** → 비즈니스 규칙을 책임지는 계층 = Service
- Controller에 두면: 삭제를 부르는 곳(웹 화면, 나중의 REST API, 관리자 기능, 테스트…)이 늘 때마다 **같은 `if`를 복사** → 한 곳이라도 빠뜨리면 구멍
- Service에 두면: 누가 부르든 `deleteReview`를 거치므로 **한 곳에서 항상 지켜짐**. Controller는 "누가 요청했는지(세션 mno)"만 넘기고 판단은 Service가
- 비교 대상: 요청자 mno = 세션, 작성자 mno = **DB 재조회** (폼 값은 믿지 않음, 개념 5)
- 위반 시 **커스텀 예외**: `IllegalArgumentException`(입력이 잘못됨)과 뜻이 다름 → 이름만 보고 "권한 없음"을 알 수 있고, M5에서 `@ExceptionHandler`로 403 페이지에 연결
- `<c:if>`로 버튼을 숨기는 건 **화면 편의**일 뿐, 주소창에 직접 입력하면 그대로 요청됨 → 진짜 차단은 Service
- DAO는 없는 번호로 update·delete해도 예외 없이 **행 수 0**만 돌려줌 → Service가 먼저 조회해서 의미 있는 예외로 바꿈

**9. "동작한다 ≠ 맞다" (테스트 데이터 고르기)**
- 수정 POST에서 `updateReview(rno, review)`(mno 자리에 rno)를 한 번 더 부른 버그가 리뷰 1(rno 1 = mno 1)에서는 **우연히 통과** → 리뷰 2에서 500
- 서로 다른 의미의 값이 겹치지 않게, 성공 하나가 아니라 두 번째 데이터·남의 글·없는 번호까지 확인. 수정 테스트는 **원래 값과 확실히 다른 값**으로, 결과는 **DB에서 다시 꺼내** 비교

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| Q1. 무상태 HTTP에서 로그인한 사람을 어떻게 아나? | JSESSIONID 쿠키 값을 보낸다 | ✅ 정답. 보충: 세션 저장소는 Tomcat 메모리, 쿠키는 그 번호(열쇠) |
| Q2. `Member`를 그대로 세션에 넣으면 문제 필드는? | 모르겠어요 | → `password`. 세션은 로그인 내내 남고 `toString()`·`${loginUser}`로 노출 → 넣기 전에 비운다 |
| `MemberServiceImpl.login` 1차 | `mem == null \|\| !password.equals(...)` → `throw new IllegalArgumentException()`, `setPassword("")`, `log.info` | 👍 guard clause, 두 실패를 한 길로(계정 존재 여부 노출 방지), `\|\|` 순서(short-circuit로 NPE 방지), `equals`, 비밀번호 로그 없음. ❌ 예외 메시지 없음 → Controller `e.getMessage()`가 null, 폼에 메시지 안 뜸 → 통합 메시지 하나 / 🟡 `""` 대신 `null`(값 없음, 테스트도 null 검증) / 💅 `mem.getPassword().equals(password)`(DB NOT NULL 쪽 기준), 로그에 `mno=` 이름 |
| `MemberServiceImpl.login` 2차 | 통합 메시지 `"이메일 또는 비밀번호가 틀렸습니다."`, `setPassword(null)`, `mem.getPassword().equals(password)` | ✅ **통과**. 3가지 모두 반영 (계정 열거 방지 포함) |
| `MemberServiceTest` 로그인 1차 | `@BeforeEach`로 `setMem`(new@) 가입, `login_success`, 실패 2개는 try-catch + 로그 | 실행: 5개 중 **`signUp_duplicateEmail` 실패** (kim@matzip.com이 DB에 없는 듯 → 예외 안 남). 👍 `@BeforeEach` 직접 도입, `signUp_success` 이메일 분리, password null 검증. ❌ 실패 테스트 try-catch = 예외 삼킴 → **항상 초록**(M2 1차와 같은 실수) → `assertThrows` + 메시지(두 메시지 같은지) / ❌ duplicate 테스트가 DB 데이터에 의존 → `setMem` 이메일로 재가입 / 🟡 `assertNotNull` 먼저, `assertEquals(기대, 실제)` 순서 / 💅 `setMem.getEmail()` 재사용 |
| `MemberServiceTest` 로그인 2차 | (튜터에게 수정 요청) | → 튜터 작성(주석 포함): `setMno` 필드, `setUp` assert 제거, duplicate는 `setMem.getEmail()`로 재가입, `login_success` assert 순서(`assertNotNull` 먼저, 기대·실제), 실패 2개 `assertThrows` + 상수 `LOGIN_FAIL_MESSAGE`로 같은 메시지 검증 → **초록 5개** |
| `MemberController` 로그인·로그아웃 1차 | 회원가입 URL `/member/signup`으로 통합(+index 링크), `GET/POST /member/login`, `@RequestParam` 2개 + `HttpSession`, 실패 시 error + 뷰, 성공 시 `loginUser` + `redirect:/`, **`POST /member/logout`** + `invalidate()` | ✅ **통과**. 👍 URL 규칙 통일, `login` 파라미터 모양에 맞춘 `@RequestParam`, 성공 시에만 세션 저장, 로그아웃을 POST로(정석 선택). ⚠️ JSP에서 로그아웃은 링크가 아니라 POST 폼 (링크면 405). 💅 logout의 미사용 `Model`. 🤔 2개 미답: 실패 시 redirect 안 하는 이유 / `invalidate` vs `removeAttribute` |
| JSP 1차 (`login.jsp`, `index.jsp`) | `login.jsp`: signup 복사, name=email/password, `type=password`, error `<c:if>` / `index.jsp`: `<c:choose>` + `${empty loginUser}`, `${loginUser.name}`, 로그아웃 POST 폼 | `index.jsp` ✅ 통과 (💅 href 없는 `<a>` → `<span>`, 들여쓰기). ❌ `login.jsp`에 **taglib 선언 누락** → `<c:if>`·`<c:set>`이 글자로 출력(에러 없음): `<p>` 항상 렌더, `${root}` 빈 값인데 우연히 동작 (M2 ❓와 같은 상황, 페이지 소스 보기로 확인) / 💅 17행 주석 "Member의 필드" → `@RequestParam` 이름 |
| JSP 2차 + 브라우저 확인 | taglib 추가, 확인 4가지 모두 통과 | ✅ **3-1 완료** |
| 🤔 실패 시 redirect 안 하는 이유 / `invalidate` vs `removeAttribute` | 모르겠어, 쉽고 자세히 | → 개념 2·3 (Model 수명 그림, 호텔 방 비유) |
| 3-2-① 목록 1차 (`ReviewService`·`ReviewController`·`list.jsp`·index 링크) | Service 1메서드 위임, `GET /review/list` + `@ModelAttribute ReviewSearch`, `model.addAllAttributes(reviewList)`, `return "/review/list"`, JSP 검색폼(`required`) + `<c:choose>`/`<c:forEach>` | 👍 Service 계층 구조·생성자 주입, `@ModelAttribute`로 검색 DTO 바인딩, taglib·`${root}` 선언, 0건 처리, `varStatus`. ❌ **`addAllAttributes(리스트)`** = 원소마다 자동 이름(`review`)으로 넣음 → `reviewList`라는 이름은 Model에 없음 → `addAttribute("이름", 값)` / ❌ JSP 이름 3곳 불일치(`resultList`·`reviewList`·Controller) → 항상 "결과 없음" / ❌ `required` → 조건 없는 검색·한쪽만 검색 불가(선택 조건이라는 요구사항과 충돌) / 🟡 form `action`에 `${root}` 빠짐 / 🟡 `return "review/list"`(앞 `/` 빼는 관례) / 💅 "(아이디)" 복붙 주석, 별점 `min`/`max`, 검색값 유지(`${reviewSearch.keyword}`) / Q1 미답 |
| 3-2-① 목록 2차 | `addAttribute("reviewList", …)`, JSP 이름 통일, `required` 제거, `${root}` 추가, `"review/list"` | ✅ ❌3개·🟡2개 모두 반영 → 코드 통과. 💅(주석 "(아이디)", `min`/`max`, 검색값 유지)는 선택으로 남김 / Q1·브라우저 확인 5가지 대기 |
| 3-2 Q1. 상세는 왜 `/review/3`(경로), 검색은 왜 `?keyword=…`(쿼리 스트링)? | 모르겠어 | → **경로 = "어떤 것"(자원을 가리킴, 필수, 하나)**: 3번 리뷰라는 주소. **쿼리 스트링 = "어떻게 볼지"(걸러 보기·정렬·페이지, 선택, 여러 개 조합)**: 빼도 같은 목록 페이지. 검색 조건을 경로에 넣으면 빠질 때 `/review/list//4`처럼 깨지고 순서도 고정됨. 받는 쪽: 경로 → `@PathVariable`, 쿼리 → `@RequestParam`/`@ModelAttribute` |
| 3-2-② Q. 상세에는 `selectByRno` / `selectDetail` 중 무엇? | `selectDetail`, 작성자 이름이 필요해서 | ✅ 정답. `selectByRno`는 `review` 테이블만 → `writer`가 null. `selectDetail`은 JOIN + `<association>`으로 `writer`(Member)까지 채움 → `${review.writer.name}` |
| 3-2-② 상세 1차 (`detail.jsp` + 함께 본 Service·Controller·list 링크) | Service `selectDetail` 위임, `@GetMapping("/{rno}")` + `@PathVariable int rno`, `addAttribute("review")`, list 제목 `<a href="${root}/review/${item.rno}">`, detail.jsp 표에 `${title}`·`${writer.name}` 등 | 👍 경로 변수 매핑·이름 일치, 링크에 `status.count` 아닌 `rno`, taglib·`root`·목록 링크. ❌ JSP가 `${title}`처럼 **바로 필드 이름** → Model엔 `review` 하나뿐 → 모두 빈칸 (`list.jsp`의 `${item.title}`처럼 `review.`부터) / ❌ "점"이 본문(26행)에 붙고 별점엔 없음 / ❌ 없는 번호 흐름 3곳 모두 빠짐: Service null 검사·throw, Controller try-catch + `error`, JSP `<c:choose>` → 지금 `/review/9999`는 빈 표 / 💅 Service 메서드 이름 `selectDetail`은 DAO(SQL) 말투 → `getReview` 등 "하는 일" 이름, `<title>` 한글로 |
| 3-2-② 상세 2차 | Service null → `IllegalArgumentException("찾을 수 없는 리뷰 입니다.")`, Controller try-catch + `error`, JSP `${review.title}`… + `<c:if>` 에러 | 👍 Service guard clause·메시지, Controller 실패 시 error + 같은 뷰(로그인과 같은 흐름), `${review.writer.name}` 두 단계 점. ❌ "점"이 아직 본문(31행)에 붙어 있음 / 🟡 `<c:if>`가 `<table>` 안(`<thead>` 앞) → HTML상 표 안에 `<p>` 불가(브라우저가 표 밖으로 끌어내 우연히 보임) + 에러 때도 빈 표가 같이 나옴 → `<c:choose>`로 표를 otherwise에 / 🟡 `catch (Exception e)` → 너무 넓음: DB 오류 같은 진짜 버그도 "안내 메시지"로 삼켜짐 → Service가 던지는 `IllegalArgumentException`만 (MemberController처럼) + catch에 로그 / 💅 Service 26행 앞 공백+탭 섞임, 이름 `selectDetail`·`<title>` 그대로(선택) |
| 3-2-② 상세 3차 | "점" → 별점, `<c:choose>`(error / 표), `catch (IllegalArgumentException e)`, 포맷 정리 | ✅ **코드 통과**. 💅 catch 안 로그는 아직 없음(선택) / 브라우저 확인 4가지 결과 대기 |
| 3-2-② 브라우저 확인 | `/review/9999` → "찾을 수 없는 리뷰 입니다" / `/review/abc` → Whitelabel Error Page / `/review/list` → 목록 그대로 (이유는 미답) | ✅ 3개 기대대로. → `abc`: `int`로 못 바꿈 → **메서드 실행 전에** Spring이 400(타입 불일치) → 우리 try-catch까지 못 옴, Whitelabel = Boot 기본 에러 페이지(나중에 `@ExceptionHandler`로 바꿀 수 있음) / `list`: Spring은 **글자가 고정된 경로(`/list`)를 변수 경로(`/{rno}`)보다 먼저** 고름(더 구체적인 것 우선) → 앞으로 `/review/write`도 안전. 제목 클릭(1번)도 정상 → **3-2-② 완료** |
| 3-2-③ Q1. 작성자 `mno`를 폼 hidden으로 받으면 안 되는 이유? | 모르겠어요 | → 폼 값은 F12·Postman으로 **바꿔 보낼 수 있음** → 남의 mno로 사칭 작성. hidden은 숨김일 뿐 보안 X (개념 5) |
| 3-2-③ Q2. 그럼 mno는 어디서? | 세션에서 꺼내야 할까? | ✅ 정답. 로그인 성공 때 세션에 넣은 `loginUser`(Member)의 `mno`. 세션은 서버 메모리라 사용자가 못 바꿈 |
| 3-2-③ 작성 1차 (Service·Controller·`write.jsp`·list 링크) | Service `writeReview`: insert 결과 0이면 `IllegalArgumentException`, `return review.getRno()` / Controller GET·POST `/write`, try-catch, `return "redirect:/review/rno"` / JSP hidden `mno`(`${sessionScope.loginUser.mno}`), 입력 4개 `required` | 👍 `getRno()`로 새 번호(직전 질문 반영), GET·POST 같은 URL, taglib·`${root}`·`method="post"`, name = 필드 이름, 목록에 "리뷰 쓰기" 링크. 컴파일 OK. ❌ **hidden `mno`** = Q1에서 막자고 한 방식 그대로 → Controller에서 `HttpSession`의 `loginUser`로 `mno` 채우기 / ❌ `"redirect:/review/rno"` = 글자 "rno" → `/review/rno` → `int` 변환 실패 400 (변수를 문자열에 이어 붙여야) / ❌ 로그인 검사 없음 (GET·POST 둘 다) / 🟡 insert는 성공=1, 실패=DB 예외 → `res == 0`은 사실상 안 옴 + `IllegalArgumentException`은 "입력이 잘못됨" 뜻 → 검사·try-catch 빼고 위임만 / 🟡 `return "/review/write"` 앞 `/` / 🟡 이미지 입력 `required` → 업로드는 나중, 지금은 입력칸 빼기(`image_name` NULL 허용) / 🟡 내용 `<textarea>`, 별점 `min`/`max` 1~5 / 💅 디버그 로그 `CHECK!!!` 지우기 |
| 3-2-③ 작성 2차 | Controller GET·POST에 `HttpSession` + `loginUser == null` → `redirect:/member/login`, `review.setMno(loginUser.getMno())`, `"redirect:/review/{rno}"` / JSP hidden 삭제 | 👍 ❌1(hidden 삭제 + 세션에서 mno)·❌3(로그인 검사 2곳, guard clause, 형 변환) 해결. ❌ `"redirect:/review/{rno}"`도 여전히 **문자열 안의 글자** → Spring이 `{rno}`를 **Model**에서 찾음(지역 변수는 모름) → Model에 `rno` 없음 → `IllegalArgumentException: Model has no value for key 'rno'` **500** → `+`로 변수 이어 붙이기 / 🟡 4·5·6·7(Service `res == 0`·try-catch, `"/review/write"`, 이미지 입력칸, textarea·min/max) 아직 그대로 |
| 3-2-③ 작성 3차 | `"redirect:/review/" + rno`, Service 위임만(`insert` → `getRno()`), try-catch 제거, 이미지 칸 삭제, 별점 `min=1 max=5`, 제목·내용 `<input type="textarea">` | ✅ **코드 통과** (❌ 모두 해결, 컴파일 OK). 🟡 `<input type="textarea">`는 없는 type → 브라우저가 그냥 한 줄 text로 처리(에러 없음). 여러 줄은 **`<textarea>` 태그**(닫는 태그 있음, value 속성 대신 태그 사이가 값). 제목은 한 줄이라 `type="text"` 유지 / 💅 미사용 `Model` 파라미터, 속성 값 따옴표(`min="1"`) / 브라우저 확인 4가지 대기 |
| 3-2-③ 브라우저 4. 작성 직후 F5 → 글이 또 생기나? | 아니오, redirect 했기 때문 | ✅ 정답 (DB 확인: rno 12·13·14 mno=1, 중복 없음). 보충: F5 = **마지막 요청을 다시 보냄**. redirect 후 마지막 요청은 `GET /review/14`(조회) → 몇 번 눌러도 무해. 뷰를 바로 반환했다면 마지막 요청이 `POST /review/write` → F5마다 INSERT(브라우저 "양식 다시 제출" 경고) = **PRG**(Post → Redirect → Get). 참고: rno가 3~11을 건너뛴 건 테스트 롤백에도 AUTO_INCREMENT 번호는 되돌아가지 않기 때문 |
| 3-2-③-2 Q. redirect 직전 `model.addAttribute("msg")` → 상세에서 `${msg}` 보이나? | 안 보여요. redirect하면 새 요청이라 Model이 사라져서 | ✅ 정답 (개념 2와 연결). → 해결책 `addFlashAttribute` (개념 7) |
| 3-2-③-2 flash 1차 | `writeReview`에 `RedirectAttributes` 추가·`Model` 제거, redirect 직전 `addFlashAttribute("msg", "정상적으로 리뷰가 등록 되었습니다.")`, `detail.jsp` otherwise 안 표 위에 `<c:if test="${not empty msg}">` | ✅ **코드 통과** (컴파일 OK). 👍 담는 시점(저장 성공 후·redirect 직전), `not empty`, 위치(표 밖·error 아닐 때만), 일반적인 이름 `msg`. 💅 변수 오타 `rediectAttr` → `redirectAttr`(STS `Alt+Shift+R` 이름 바꾸기) / 🟡 `write.jsp` 내용 칸 아직 `<input type="textarea">` (2번째 지적) / 브라우저 확인 3가지 대기 |
| 3-2-③-2 flash 2차 | `redirectAttr`로 이름 수정, `write.jsp` 제목 `type="text"`·내용 `<textarea>` | ✅ **통과**. 남은 🟡·💅 모두 반영, DB에 rno 15·16 작성 확인 → **3-2-③ 작성 + 완료 메시지 완료** |
| 3-3 Q1. 작성자 비교에 필요한 두 `mno`는 어디서? | 세션 | 🟡 절반 정답. **요청한 사람** = 세션 `loginUser.mno` ✅ / **리뷰 쓴 사람** = **DB**에서 `selectByRno(rno)`로 다시 조회한 `mno` (폼으로 온 `review.mno`는 사칭 가능 → 믿지 않음) |
| 3-3 Q2. 권한 검사를 Controller가 아니라 Service에 두는 이유? | 모르겠어 | → 개념 8 (Service = 규칙의 주인, 호출하는 곳이 늘어도 한 곳에서 지켜짐) |
| 3-3 단계 A 1차 (`ForbiddenException` + Service `deleteReview`·`updateReview`) | 예외 `extends RuntimeException`(본문 비어 있음) / delete: `selectByRno` → null이면 `IllegalArgumentException` → `mno !=` 이면 `ForbiddenException` → `delete` / update: `review.setMno(mno)` 후 바로 `update` | 👍 `exception` 패키지·`RuntimeException`, delete 흐름 3단계 정확(`selectByRno` 선택, DB 원본으로 비교, `int`끼리 `!=` OK). ❌ **update에 검사 없음** → 로그인한 누구나 남의 리뷰 수정 가능 (UPDATE SQL의 WHERE는 `rno`뿐이라 `setMno`는 아무것도 막지 못함) / ❌ 예외에 **메시지 생성자 없음** → `e.getMessage()`가 null / 🟡 공통 흐름 `private` 메서드로 / 🟡 `log.warn` 없음 / 💅 파라미터 순서 통일(delete는 rno·mno, update는 mno·review), 이름 `loginMno`, 남은 주석 2줄 / 🤔 imageName 질문 미답 |
| 3-3 단계 B 1차 (삭제 Controller + detail 버튼) | `POST /{rno}/delete`, 로그인 검사, try에서 `deleteReview(rno, loginUser.getMno())`, catch 2개 → `addFlashAttribute("fail")`, 그 뒤 `addFlashAttribute("success", "삭제 완료")` → `redirect:/review/list` / detail.jsp 맨 아래 POST 폼 + 버튼 | 👍 URL·`@PostMapping`·`@PathVariable`, 로그인 검사, mno는 세션에서, 예외 2종 구분, 링크 대신 POST 폼, `${root}` + `${review.rno}`. ❌ **catch 뒤에도 코드가 계속 실행** → 실패해도 "삭제 완료"가 같이 담김 (catch 안에서 `return` 또는 성공 처리를 try 안으로) / ❌ `ForbiddenException`은 상세로 redirect해야 하는데 목록으로 감 / ❌ `list.jsp` 수정 없음 → 메시지가 안 보임 + 이름 `fail`·`success`는 detail.jsp(`msg`)와도 안 맞음 → 이름 정하고 받는 JSP와 맞추기 / 🟡 form 태그 `method="POST">>` → `>` 글자가 화면에 출력 / 🟡 폼이 `<c:choose>` 밖 → 없는 리뷰(error)일 때도 버튼이 나오고 action이 `/review//delete` → otherwise 안으로 / 💅 `rediAttr` → `redirectAttr`(write와 통일), 파라미터 사이 공백 2칸, 폼 `name` 불필요, `confirm` 선택 / 🤔 POST 이유·imageName 미답 |
| 3-3 단계 B 2차 | catch 2개 안에 `return "/+rno";` 추가 | 👍 ❌1 방향 맞음(catch 안 `return` → 실패 시 "삭제 완료" 안 담김). ❌ **`"/+rno"`는 전부 따옴표 안 = 글자 그대로** (변수 아님) + `redirect:` 없음 → **뷰 이름**으로 해석 → `/WEB-INF/views//+rno.jsp` 찾다 404. 3-2-③ 2차 `"redirect:/review/{rno}"`와 같은 실수 → `"redirect:/review/" + rno` 모양(writeReview 맨 아래 참고) / ❌ `IllegalArgumentException`도 상세로 보냄 → 없는 리뷰는 목록으로 / ❌3 `list.jsp`·flash 이름(`fail`/`success` vs `msg`) 그대로 / 🟡4 `>>`·🟡5 폼 위치 그대로 / 💅 그대로 |
| 3-3 단계 B 3차 | flash 이름 `msg`로 통일, `"redirect:/"+rno`, list.jsp `<c:if test="${empty msg}">`, detail.jsp `>>` 수정·폼을 `<c:otherwise>` 안으로 | 👍 변수를 따옴표 밖 + `redirect:`, `msg` 통일(detail.jsp 그대로 재사용), 🟡4·5 해결. ❌ `"redirect:/"+rno` → `/3` (`/review` 빠짐) → 매핑 없음 404 / ❌ `IllegalArgumentException`은 아직 상세로 → 목록으로 / ❌ list.jsp `empty msg` = **조건 반대** (메시지 없을 때만 빈 `<p>` 출력, 있을 때 숨김) → `not empty` / 💅 실패 메시지도 초록색(선택), `rediAttr`·공백 2칸·`name` 그대로 |
| 3-3 단계 B 4차 | `IllegalArgumentException` → `"redirect:/list"`, `ForbiddenException` → `"redirect:/review"+rno`, list.jsp `not empty msg` | 👍 list.jsp 조건 해결, 예외별 갈 곳 구분. DB에서 rno 12~16 삭제됨 → 본인 삭제 성공 경로는 동작한 듯. ❌ `/list` → `/review` 빠짐 (404) / ❌ `"/review"+rno` → `/review3` (`/` 하나 빠짐, 404). redirect 주소 = 앱 루트부터 전체 경로, 성공 줄 `"redirect:/review/list"`·writeReview 줄과 같은 모양으로 |
| 3-3 단계 B 5차 | `"redirect:/review/list"`, `"redirect:/review/"+rno` | ✅ **코드 통과** (컴파일 OK). 예외별 갈 곳·redirect 전체 경로 모두 맞음. 💅 `rediAttr`·공백 2칸·폼 `name` 그대로(선택) / 브라우저 확인 4가지 대기 |
| 3-3 단계 B 브라우저 확인 | 4가지 모두 통과 (본인 삭제·남의 글 차단·로그아웃 상태·F5) | ✅ **삭제 기능 완료**. DB 확인: rno 1·2(mno=1) 그대로 = test 계정의 삭제가 Service에서 막힘, AUTO_INCREMENT 23 = 새 리뷰를 써서 삭제까지 확인. F5 이유 설명은 대기 |
| 3-3 단계 B-④ `<c:if>` 1차 | `<c:if test="review.mno == {sessionScope.loginUser.mno}">` | 👍 비교할 두 값(리뷰 작성자 mno ↔ 세션 loginUser mno) 정확, `sessionScope.`로 어디서 꺼내는지 명시. ❌ **`$` 없음** → EL이 아니라 그냥 **글자** → `test`가 글자를 boolean으로 바꾸면 항상 `false` → 버튼이 **늘 숨겨짐** (에러 없음). 확인 2·3번은 우연히 통과, 1번(본인)에서만 드러남 / ❌ 식 전체를 `${ }` **하나**로 감싸야 함 (일부만 `{}`로 감싸는 문법 없음) |
| 3-3 단계 B-④ `<c:if>` 2차 | `test="${review.mno} == ${sessionScope.loginUser.mno}"` | 👍 `$` 붙임. ❌ `${ }`가 **두 개** → 각각 계산된 뒤 사이의 ` == `는 글자로 남아 **이어 붙인 문자열** `"1 == 1"`이 됨 → boolean 변환 시 `"true"`가 아니면 `false` → 여전히 버튼이 늘 숨겨짐. `==`(비교)는 `${ }` **안**에 있어야 계산됨 → 식 전체를 `${ }` 하나로 |
| 3-3 단계 B-④ `<c:if>` 3차 | `test="${review.mno == sessionScope.loginUser.mno}"` | ✅ **통과**. 연산자까지 `${ }` 하나 안 → true/false. 교훈: `${ }` 밖은 전부 글자, "보여야 하는 경우"(본인)도 꼭 확인 |
| Q. 로그아웃 상태에서 `${sessionScope.loginUser.mno}`는? | 다른 값이 됨 | 🟡 방향 맞음, 더 정확히: EL은 **null에 안전** → `loginUser`가 없으면 `.mno`에서 NPE 대신 **`null`** (화면 출력은 빈 문자열) → `1 == null` = `false` → 버튼 숨김. Java였다면 `loginUser.getMno()`에서 NullPointerException |
| Q. 삭제 직후 F5에서 일어난 일과 이유? | "삭제 완료" 문구가 사라짐, flash에 넣었기 때문 | ✅ 정답. 보충: flash = **redirect 다음 요청 한 번**만 살아 있고 꺼내면 지워짐 → F5 = `GET /review/list` 새 요청 → 이미 소비돼 없음. 그리고 PRG 덕분에 마지막 요청이 GET이라 **삭제가 다시 실행되지 않음**(이미 지운 rno로 재삭제 X) |
| 3-3 단계 C Q. 삭제는 POST 폼인데 "수정" 버튼은 링크(GET)여도 되는 이유? | 삭제는 데이터 변경이 발생, "수정" 버튼은 수정 폼으로 이동일 뿐 | ✅ 정답. 보충: 기준은 "버튼 이름"이 아니라 **그 요청이 DB를 바꾸는가**. 수정 링크 = 폼 **보여 주기**(조회) → GET, 실제 저장은 폼 제출 = `POST /review/{rno}/edit`. 💅 삭제 요청은 내용을 담지 않고 경로의 `rno`만 보냄 |
| 3-3 단계 B Q. 삭제를 GET 링크가 아니라 POST 폼으로 만드는 이유? | 데이터가 변경되는 요청이기 때문에 | ✅ 정답 (핵심). 보충: GET = "조회만 하는 안전한 요청"이라는 약속 → 브라우저 미리 불러오기·검색 로봇·주소 공유·방문 기록·`<img src="…/delete">` 한 줄로도 요청될 수 있음 → 삭제가 의도치 않게 실행. 로그아웃을 POST로 만든 이유와 같음 |
| 3-3 Q. 사진 있는 리뷰를 수정하면 `image_name`은? | `""`이 된다 | 🟡 절반 정답 (사진이 사라진다는 결론은 맞음). 다만 **`""`가 아니라 `null`**: 폼에 이미지 입력칸 자체가 없으면 파라미터가 아예 안 옴 → 바인딩이 setter를 안 부름 → 필드 기본값 `null` 그대로 (`""`는 입력칸이 있는데 비워서 보냈을 때) → UPDATE가 `image_name = NULL`로 덮어씀 → DB에서 사진 연결 끊김 + 디스크에 파일만 남음(고아 파일). 해결은 M5에서: UPDATE에서 `image_name` 빼기 / `<set>`+`<if>` 동적 SQL / Service에서 `checkReviewMno`가 돌려준 원본의 `imageName` 채우기 |
| 3-3 단계 A ❌1 (update 검사) | (튜터에게 작성 요청) | → 튜터 작성: `review.getRno()`로 `selectByRno` → null이면 `IllegalArgumentException` → 원본 `mno` ≠ 요청자면 `ForbiddenException` → `update`. `setMno(mno)` 줄 삭제(UPDATE SQL이 mno를 안 써서 의미 없음). 나머지(🟡 private 메서드·warn, 💅)는 교육생 몫. ❌2는 교육생이 같은 때 해결(`ForbiddenException(String msg)` + `super(msg)`, delete에 "접근 할 수 없습니다.") → update도 같은 메시지로 맞춤, 컴파일 OK |
| 3-3 단계 A 🟡 private 메서드 1차 | `private Review checkReviewMno(int rno, int mno)`: 조회 → null → 작성자 검사 → 원본 반환 | 👍 private, 검사 순서, **원본 반환**(단계 C 수정 폼 미리 채우기·M5 사진 파일 삭제에 재사용 가능). ❌ **만들기만 하고 호출하지 않음** → delete·update에 6줄 중복 그대로 (뽑은 목적 = 중복 제거) / 🟡 `log.warn` 아직 없음 / 💅 이름이 "무엇을 하는지"(mno 비교)보다 "왜"(작성자 확인) 쪽이면 더 좋음 (`checkOwner`, `findOwnedReview`), 파라미터 `loginMno`, 73행 끝 탭 공백 |
| 단계 C 퀴즈. 리뷰 1 수정은 멀쩡했는데 왜 버그? 테스트 데이터는? | (교육생 요청으로 튜터가 답함) | 결과가 맞아 보인 건 **rno 1 = mno 1이라는 우연** 때문. 코드는 "rno를 mno 자리에" 넘기는 틀린 일을 하고 있었고, 두 값이 같아서 안 드러났을 뿐 (UPDATE도 2번 실행). 데이터가 바뀌면(리뷰 2) 500. → **"동작한다 ≠ 맞다"**. 테스트 데이터는 **서로 다른 값끼리 헷갈릴 수 없게** 고른다: rno와 mno가 겹치지 않게, 성공 케이스 하나만이 아니라 다른 사람 글·없는 번호·두 번째 데이터까지. 테스트 코드의 고정값(1, 1, 1…)도 같은 함정 |
| M3 셀프 체크 Q1. 등록 후 forward 말고 redirect인 이유? | forward면 F5 때 리뷰가 계속 등록됨 | ✅ 정답. 보충: forward는 서버 안에서 JSP로 넘길 뿐이라 브라우저의 마지막 요청은 여전히 `POST /review/write` → F5 = POST 재전송. redirect는 브라우저가 `GET /review/{rno}`를 새로 보냄 → 마지막 요청이 GET이 되어 F5해도 조회만 (PRG) |
| M3 셀프 체크 Q2. redirect 후 Model 값이 사라지는 이유? flash는? | Model은 requestScope → redirect는 클라이언트의 새 요청이라 남는 게 없음. flash는 session을 써서 한 번만 사용 | ✅ 정답 (정확함). 보충: flash는 redirect 직전 세션에 잠깐 보관 → 다음 요청에서 Model로 옮겨지고 세션에서 바로 지워짐 → 그래서 F5하면 메시지가 사라짐 |
| M3 셀프 체크 Q3. 권한 검사를 Controller가 아니라 Service에 두는 이유? | 서비스가 하는 일이기 때문 | 🟡 방향은 맞지만 "왜 서비스 일인지"가 빠짐. ① **문이 여러 개**: 삭제·수정 폼·수정 저장 3곳 + 나중에 다른 Controller·REST API → Service는 모두가 지나가는 **한 곳**, Controller에 두면 한 곳만 빠뜨려도 뚫림 ② **비즈니스 규칙**(누가 고칠 수 있나)이지 HTTP 처리가 아님 ③ **DB 원본으로 비교**해야 함(`checkReviewMno`가 DAO로 조회) ④ 웹 없이 단위 테스트 가능. `<c:if>`는 버튼만 숨길 뿐 주소창 입력은 못 막음(브라우저 확인 3번) |
| 3-3 단계 A 2차 | delete·update에서 중복 6줄 삭제 → `checkReviewMno(...)` 호출 한 줄 + DAO 한 줄 (update는 `review.getRno()`) | ✅ **단계 A 통과** (컴파일 OK). 검사 규칙이 한 곳에만 있음. 남은 선택: 🟡 `log.warn`, 💅 이름(`checkOwner`)·`loginMno`·파라미터 순서·42~43행 주석 / 🤔 imageName 질문 미답 |

### 🛠️ 트러블슈팅

**`signUp_duplicateEmail` 실패 — `Expected IllegalArgumentException to be thrown, but nothing was thrown` (2026-11-17)**
- 원인(추정): 테스트가 DB에 `kim@matzip.com`이 있다고 가정 → 지금 DB에 없어서 중복 예외가 안 남 (Workbench `SELECT email FROM member;`로 확인)
- 해결 방향: DB 데이터에 기대지 말고 `@BeforeEach`의 `setMem` 이메일로 재가입해 중복 상황을 테스트 안에서 만든다

### ❓ 내가 한 질문

- `@ModelAttribute`의 역할은? → ① **바인딩**: 기본 생성자로 객체 생성 → 파라미터 이름과 같은 setter 호출 (이름 안 맞으면 조용히 null, 타입 안 맞으면 400) ② **Model에 자동 추가**: 클래스 이름 첫 글자 소문자(`member`) → 실패 후 폼에서 `${member.email}`로 입력값 유지. `@RequestParam`은 값 하나·없으면 400·Model 추가 X. 객체 파라미터는 생략해도 같은 동작. (메서드에 붙이면 공통 Model 값, 참고만)

- 회원가입 URL을 `GET /signUp-form` + `POST /signup`으로 나누는 게 좋나, `/signup`으로 합치는 게 좋나? → **합치기 권장**: ① 자원 하나에 URL 하나, 보여 주기/처리는 HTTP 메서드가 구분 (REST) ② 실패 시 뷰를 바로 반환하면 주소창에 POST URL이 남음 → 합쳐 두면 늘 같은 주소, 다시 열면 GET 폼 ③ 로그인과 같은 규칙 ④ URL은 소문자 + kebab-case (`signUp` 대문자 섞임 → 오타 404). 고칠 곳: `MemberController.java:24`, `index.jsp:13` (`signup.jsp` action은 이미 `/member/signup`)

- 없는 이메일과 틀린 비밀번호의 예외를 분리해야 하나? → **화면 메시지는 하나로** (나누면 계정 열거 공격: 가입된 이메일을 골라낼 수 있음). 원인 구분은 **서버 로그**(`warn`, 이메일만, 비밀번호는 절대 X)에서. 구조: `if` 둘로 나눠 로그만 다르게 + 같은 메시지로 `throw` (지금처럼 한 줄도 OK). 회원가입의 "이미 가입된 이메일"도 노출이지만 실서비스는 시도 횟수 제한·이메일 인증으로 보완

- 상세 링크에 `${status.count}`(목록의 줄 번호)를 써야 하나? → **아니다, `${item.rno}`(DB의 리뷰 번호)**. `status.count`는 이번 화면에서 몇 번째 줄인지(1, 2, 3…)일 뿐 → 검색 조건·삭제·정렬에 따라 같은 리뷰도 줄 번호가 바뀜. `rno`는 그 리뷰의 고유 번호(PK), 어디서 봐도 같음 → `selectDetail(rno)`의 `WHERE r.rno = #{rno}`와 짝. 비유: 줄 번호 = 대기표 순서, rno = 주민번호

- `insert`(`useGeneratedKeys="true" keyProperty="rno"`)의 반환값 `int`에는 무엇이? → **영향받은 행 수**(성공 시 `1`), 새 rno가 **아니다**. 새 rno는 **넘겨준 `Review` 객체의 `rno` 필드**에 MyBatis가 setter로 채움 → insert 호출 뒤 같은 객체에서 `getRno()`. 반환값 int는 update·delete와 같은 규칙(바뀐 행 수: 0이면 대상 없음). 흔한 실수: 반환값을 rno로 써서 늘 `/review/1`로 redirect

- `resultMap`을 쓴 mapper 메서드의 반환 타입은? → **`resultMap`의 `type`(= `Review`)**. `resultMap`은 "어떻게 채울지" 설명서일 뿐이고 결과 객체는 `Review` 그대로(`writer`가 채워진 Review). 한 건이면 `Review`, 여러 건이면 `List<Review>` (`resultType`일 때와 같은 규칙). `ReviewDao.selectDetail(int rno)`는 이미 `Review` → Service 상세 메서드도 `Review` 반환

### ⏭️ 남은 일

- [x] 3-1 로그인·로그아웃 (세션에 `loginUser`) ✅ (2026-11-17)
  - [x] 개념 질문 2개 ✅
  - [x] ① `MemberService.login(String email, String password)` → `Member` ✅ (2차 리뷰 통과) (요구사항 제시: guard clause + 같은 메시지?, `equals`, 반환 전 password 비우기, info 로그)
  - [x] `MemberServiceTest` ✅ (튜터 작성, 초록 5개): 성공(mno 같음·password null) / 없는 이메일 / 틀린 비밀번호 (`assertThrows`)
  - [x] ② `MemberController` ✅ (1차 통과, 로그아웃은 POST)
  - [x] ③ `member/login.jsp` + `index.jsp` 로그인 상태 표시 ✅ (요구사항 제시: signup.jsp 복사, input name = @RequestParam, `<c:choose>` + `${empty loginUser}`, 로그아웃은 POST 폼, 브라우저 확인 4가지)
- [ ] 3-2 리뷰 목록(검색 포함)·상세·작성·수정·삭제 Controller ← 진행 중 (화면 하나씩 관통)
  - [x] 개념 Q1: 상세는 `/review/3`(`@PathVariable`), 검색은 쿼리 스트링인 이유? ✅ (모르겠어 → 설명: 경로 = 어떤 것, 쿼리 = 어떻게 볼지)
  - [x] ① `ReviewService`(search) + `ReviewController` `GET /review/list`(`@ModelAttribute ReviewSearch`) + `review/list.jsp`(GET 검색 폼 + `<c:forEach>` + 0건 표시) + index 링크 → 브라우저 4가지 (빈 minRating `""` → Integer?) ✅ (2차 통과, 브라우저 5가지 통과)
  - [x] ② 상세 `GET /review/{rno}` ✅ (3차 통과, 브라우저 4가지) (Service `getDetail` → `selectDetail` 재사용, 없는 번호 처리, `@PathVariable int rno`, `review/detail.jsp`에 `${review.writer.name}`, 목록 제목 → 상세 링크)
  - [x] ③ 작성 `GET·POST /review/write` (작성자 = loginUser) ✅ (2026-11-18, 3차 통과, F5 중복 없음 확인, textarea 반영)
  - [x] ③-2 작성 후 "등록 완료" 메시지 `addFlashAttribute` ✅ (2026-11-18, 2차 통과)
  - [x] ④ 수정·삭제 → 3-3 작성자 검사와 함께 ✅
    - [x] 단계 A: `ForbiddenException` + Service `deleteReview`·`updateReview` + private `checkReviewMno` ✅ (2026-11-19)
    - [x] 단계 B: `POST /review/{rno}/delete` + 상세 삭제 버튼 + list.jsp `msg` ✅ (2026-11-19, 5차 통과, 브라우저 4가지)
    - [x] 단계 B-④: 삭제 버튼을 작성자에게만 (`<c:if>`, 보안 X·화면 편의) ✅ (3차 통과)
    - [x] 단계 C: 수정 `GET·POST /review/{rno}/edit` + `edit.jsp` ✅ (2026-11-22, 브라우저 5가지 통과)
      - (2026-11-22) ③ POST 1차 리뷰: 잘함 = 로그인 검사·`setRno` 위치·예외별 redirect, `redirect:/review/{rno}`(경로 변수 자동 치환). 고칠 것 = 🔴 try 뒤 `updateReview(rno, review)` 두 번째 호출(mno 자리에 rno → rno=mno일 땐 우연히 통과, 아니면 Forbidden 미처리 500) / 🟡 "수정 완료" flash 없음 / 💅 안 쓰는 `Model`, `eidtReview` 오타, TODO 주석. ⑤ 수정 링크 통과
      - (2026-11-22) 교육생 요청으로 튜터가 수정: 두 번째 `updateReview` 삭제 → "수정 완료" flash, `Model` 제거, `editReview` 이름, TODO 삭제 (변수명 통일은 안 함). 컴파일 OK, 브라우저 5가지 확인 남음(리뷰 2 수정 포함)
- [x] (M5로 미룸) 수정 시 `image_name`이 `null`로 덮어써지는 문제 → ✅ M5 5-2c에서 해결 (2026-11-22)
- [x] `@RequestParam` / `@ModelAttribute` / `@PathVariable` 바인딩 ✅ (로그인·검색·상세/수정/삭제에서 사용)
- [x] 등록·수정·삭제 후 PRG + `addFlashAttribute` ✅ (2026-11-22)
- [x] 작성자 본인 검사를 Service에 → 커스텀 예외 ✅ (2026-11-19)
- [x] 로그인 검사를 각 Controller 메서드에 직접 (M4 AOP 동기) ✅ (write·delete·edit GET/POST 5군데 중복)
- [x] (M2에서 미룸) `ReviewDaoTest` selectDetail·update·delete ✅ (2026-11-22, 교육생 요청으로 튜터 작성: `insertReview()` 헬퍼, association 확인, update는 다시 조회해 비교, delete 후 `assertNull`, 없는 번호 = 행 수 0 → 전체 16개 초록, DB 롤백 확인)
- [ ] (선택, M3 범위 밖으로 미룸) `@MybatisTest` + `@Mapper` 실험, 괄호 빨간불 실험
- [x] 셀프 체크 ✅ (2026-11-22, Q1·Q2 정답, Q3 🟡 보충): redirect 이유 / redirect 후 Model 값이 사라지는 이유 / 권한 검사를 Service에 두는 이유

### 📌 다음 세션 시작점

**M3 완료 ✅ (2026-11-22) → M4 챕터로 이동** (아래 M4의 📌 참고)

(이하 2026-11-19 기록) M3 **3-2-④ 단계 C: 리뷰 수정** 리뷰부터. 삭제 + 작성자 검사(Service `checkReviewMno` + `ForbiddenException`) 완료.
- 요구사항은 이미 제시함 (🙋 표 "단계 C Q" 근처 대화): ① Service `getReviewForEdit(rno, mno)` = `checkReviewMno` 반환값 그대로 ② `GET /review/{rno}/edit`: 로그인 검사 → 원본을 Model `review` → `review/edit`, 예외는 삭제와 같은 규칙(권한 → 상세, 없음 → 목록, flash `msg`) ③ `POST /review/{rno}/edit`: `Review` 바인딩 + 경로 `rno`를 `setRno` → `updateReview` → "수정 완료" + 상세 redirect ④ `edit.jsp`(write 복사, value 미리 채우기, textarea는 태그 사이) ⑤ `detail.jsp` 같은 `<c:if>` 안에 수정 링크
- **(2026-11-21) 데스크탑 이동**: 옛 PC 초안은 커밋 안 돼서 못 가져옴 → 교육생 요청으로 **튜터가 ①·②(GET)·④ 초안 작성**(인터페이스 `getReviewForEdit`, `editForm`, `edit.jsp`, 컴파일 OK). **남은 것: ③ POST `/{rno}/edit`(컨트롤러 맨 아래 `TODO`) + ⑤ `detail.jsp` 수정 링크 → 교육생 작성**. 새 PC DB엔 `test@gmail.com` 없음(mno 1·5·6만) → 남의 글 확인은 5·6번 계정으로
- (옛 PC 기록) **교육생이 작성 시작한 상태 (아직 미검토, 컴파일 OK)**: `ReviewServiceImpl.getReviewForEdit` 있음(인터페이스에는 아직 없는 듯), `GET /{rno}/edit`가 `selectDetail` + null 검사 사용 중(→ `getReviewForEdit`로 작성자 검사해야 함, `selectDetail`은 null이면 이미 예외), `return "/review/edit"` 앞 `/`, `edit.jsp` 초안(14줄), POST·수정 링크는 아직 없음
- 브라우저 확인 4가지: 본인 수정(값 채워짐·"수정 완료") / test 계정이 주소창 `/review/1/edit` → 상세 + "접근 할 수 없습니다." / `/review/9999/edit` → 목록 + 찾을 수 없음 / 수정 직후 F5
- 단계 C 뒤: M3 남은 일(셀프 체크 3개, M2에서 미룬 `ReviewDaoTest` selectDetail·update·delete) → M3 마무리·Notion 업로드
- 테스트 계정: `test@gmail.com`(mno=24). 리뷰는 rno 1·2(mno=1)만 남음
- 선택 💅(미반영): Service `log.warn`, `checkReviewMno` 이름·`loginMno`·파라미터 순서, `rediAttr` 이름, 42~43행 주석

---

## M4. 트랜잭션 + AOP — ✅ 완료 (2026-11-22) · [Notion](https://app.notion.com/p/4206412b0acd813daefbec847cc89f06)

### ✅ 한 일

- 4-1 회원 탈퇴: `ReviewDao.deleteByMno`, `MemberDao.delete`(+XML), `MemberService.deleteAccount`(리뷰 → 회원, `log.info`)
- 4-2 `MemberWithdrawTest`로 트랜잭션 없는 탈퇴의 실패 재현 (리뷰만 지워짐 🔴)
- 4-3 `@Transactional` 한 줄로 같은 테스트 🟢 (PLAN 완료 기준 앞부분 달성)
- 4-5 로그인 검사 중복 → Aspect / Interceptor / Filter 비교 토론 (👀), 셀프 체크 2문제 정답
- 4-4 `spring-boot-starter-aspectj` + `ExecutionTimeAspect`(`@Around`, try/finally) → Service 메서드마다 실행 시간 로그 (PLAN 완료 기준 뒷부분 달성)

### 📚 배운 개념

- **횡단 관심사를 어디에 둘까 (4-5)**: Filter(서블릿 단계, Spring 밖, 인코딩·CORS) → **Interceptor**(DispatcherServlet ↔ Controller 사이, URL 기준, request/response 사용 → 로그인 검사에 적합) → **AOP**(빈의 메서드 기준, HTTP와 무관 → 트랜잭션·실행 시간·Service 로깅). "웹 요청 단위로 막는 일 = Interceptor, 비즈니스 메서드 단위로 감싸는 일 = AOP"
- **XML의 SQL은 컴파일 때 검사되지 않는다**: `DELETE *`, `WHEN` 같은 오타는 쿼리를 처음 실행할 때 `BadSqlGrammarException`으로 드러난다 → DAO·Service 테스트가 필요한 이유
- **`@Test`만 테스트다**: `@BeforeEach`/`@AfterEach`는 각 테스트의 준비·정리. 정리에는 assert를 넣지 않고, 테스트가 실패해도 실행된다
- **트랜잭션 실험 테스트에는 `@Transactional`을 붙이지 않는다**: 붙이면 Service가 테스트 트랜잭션에 참여(REQUIRED)하고 rollback은 테스트 끝에 한 번 → 차이가 안 보인다. 대신 진짜 commit + `@AfterEach` 수동 정리 (샘플 FW_07 `MemberServiceTest`와 같은 구조)
- **commit/rollback은 Connection의 메서드**다. 트랜잭션이 없으면 DAO 호출마다 Connection을 따로 받고 auto-commit으로 바로 확정된다. 그래서 2번째 작업이 실패해도 1번째 작업은 이미 commit된 상태다 → 탈퇴하면 리뷰만 지워지고 회원은 남는다.
- **하나의 업무 = 하나의 Connection = 하나의 트랜잭션**. 업무 단위를 맡는 곳은 Service라서 트랜잭션도 Service에 건다. DAO는 쿼리 하나 단위다.
- `review.mno` FK에 `ON DELETE CASCADE`가 없다 → **리뷰를 먼저** 지워야 회원을 지울 수 있다 (순서가 바뀌면 FK 위반 예외가 난다).

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| Q1. 탈퇴 중 리뷰 삭제는 성공하고 회원 삭제에서 예외가 나면 DB 상태는? | 회원은 안 지워지고 리뷰만 지워짐 | ✅ 상태는 정답. 🟡 "왜"를 보충: DAO마다 Connection이 따로이고 각각 auto-commit이라 리뷰 삭제는 이미 확정됐다 (commit/rollback = Connection의 일) |
| Q2. 트랜잭션은 DAO와 Service 중 어디에? | Service. 회원 삭제라는 비즈니스 로직을 묶어서 원자적으로 수행해야 함 | ✅ 정답. "원자성"이라는 용어도 정확함. DAO = 쿼리 1개, Service = 업무 1개 |
| `@Param("pw") String password`일 때 XML에서 `#{password}` vs `#{pw}`? | `#{pw}` | ✅ 정답. 🟡 이유 보충: XML이 보는 이름은 Java 변수명이 아니라 `@Param`에 적은 **Map의 key**다 (변수명은 컴파일하면 사라질 수 있음) |
| 탈퇴 시 `memberDao.delete`가 0(없는 회원)이면? | (a) 그냥 둔다 (이유는 말하지 않음) | ✅ 타당한 선택. 튜터 보충: 탈퇴는 로그인한 본인만 호출하니 회원이 없을 일이 거의 없고, 이미 없다면 "없게 만든다"는 목적은 이미 이뤄진 상태다(삭제의 멱등성). 다음엔 이유도 한 줄 같이! |
| 4-3 Q1. `@Transactional`을 인터페이스 / Impl 클래스 / `deleteAccount` 메서드 중 어디에? | 메서드 위. 클래스에 붙이면 testBefore·testAfter에도 적용되기 때문 | 🟡 선택(메서드)은 OK, 이유는 대상이 섞임. 질문은 **`MemberServiceImpl`** 클래스였음 → 클래스에 붙이면 Impl의 public 메서드 전부(`signUp`·`login`·`deleteAccount`)에 적용된다. 테스트 클래스와는 무관. (테스트 클래스에 붙이면 안 된다는 감각 자체는 4-2와 맞음.) 메서드 위 = 여러 DAO를 묶어야 하는 업무에만 정확히 건다. 인터페이스는 비추천(Spring 문서도 구현 클래스 권장) |
| 4-3 Q2. 붙이고 `1/0` 그대로 두면 테스트 결과는? | 모르겠어 | 설명: proxy가 트랜잭션 시작 → 리뷰 삭제(아직 commit 전) → `1/0` = RuntimeException → proxy가 **rollback** 후 예외를 **그대로 다시 던짐** → `assertThrows` 통과 + 회원·리뷰 `assertNotNull` 통과 → **초록불**. 예외는 여전히 나지만 DB는 탈퇴 전 그대로 = 원자성 |
| 4-3 `1/0`이 있을 때 `회원 탈퇴 완료` 로그가 안 찍힌 이유는? | 1/0에서 에러가 나서 rollback되었기 때문 | 🟡 반만 맞음. 로그가 안 찍힌 진짜 이유 = 예외가 나면 **그 줄에서 메서드 실행이 멈추고** 아래 줄(`memberDao.delete`, `log.info`)은 실행되지 않는다 (Java 예외의 흐름). rollback은 메서드가 끝난 **뒤에** proxy가 하는 일이고, 되돌리는 것은 **DB 변경**뿐이다. 이미 실행된 Java 코드나 찍힌 로그는 되돌리지 않는다. 증거: `@Transactional`이 없던 4-2에서도 로그는 안 찍혔다 |
| 4-4 Q1. 실행 시간 측정에 `@Around`를 쓰는 이유는? | `@Before`에서 잰 시작 시간을 `@After`로 넘기려면 멤버 변수 같은 저장 공간이 필요 → `@Around`가 적합 | ✅ 정답. 보충: 그 멤버 변수는 실제로 **위험**하다. Aspect는 싱글톤 빈 1개라서 요청(스레드) 여러 개가 같은 필드를 덮어쓴다. `@Around`는 시작 시각을 **지역 변수**로 두므로 호출마다 따로 생긴다 |
| 4-4 Q2. Service 전체에 쓸 Pointcut 지정자는? | `execution(... service 패키지 ...)` (이유는 안 씀) | ✅ 좋은 선택. 계층(패키지) 단위로 한꺼번에 걸 때 `execution`(교안 지정자 가이드). `@within(Service)`도 정답(패키지가 바뀌어도 유지된다는 장점). 너무 넓게(`com.study..*`) 잡으면 Controller·DAO까지 걸린다 |
| `execution(* com.study.matzip.model.*.*(..))`는 `MemberServiceImpl.login`에 걸릴까? | 안 걸림. model 바로 아래 클래스만 보니까 | ✅ 정답. 보충: 마지막 `*`는 **메서드 이름**, 그 앞의 `model.*`이 "model 바로 안의 클래스 한 칸" → `model.service.MemberServiceImpl`은 한 칸 더 깊어서 실패. `model..*.*(..)`이면 걸린다 |
| 4-5 Q1. 로그인 검사를 Aspect로 옮기면 곤란한 점? | 모르겠어 | 설명: ① Aspect는 HTTP를 모른다 → 세션은 `RequestContextHolder`로 우회해서 꺼내야 함 ② 검사 대상(write·delete·edit)과 제외 대상(list·상세)을 메서드 시그니처로 골라야 해서 Pointcut이 지저분해짐(또는 커스텀 애너테이션 필요) ③ 막을 때 Controller 반환형(String 뷰 이름)에 맞춰 `"redirect:..."`를 돌려줘야 해서 Controller 구조에 묶임 |
| 4-5 Q2. DispatcherServlet이 Controller 직전에 끼어드는 장치와 대상 기준은? | 모르겠어 | 답: **HandlerInterceptor**의 `preHandle`. 기준은 **URL 경로**(`addPathPatterns("/review/write", "/review/*/edit", ...)` / `excludePathPatterns`). `request`·`response`를 받으므로 세션 꺼내기·`sendRedirect`가 자연스럽고, `false`를 반환하면 Controller까지 가지 않는다 |
| 셀프 체크 Q1. 같은 클래스의 `cleanUp()`이 `this.deleteAccount()`를 부르면 `@Transactional`이 동작할까? | 안 된다, this는 proxy가 아니라서 | ✅ 정답. 보충: proxy는 **바깥에서 들어오는 호출**만 가로챈다. `cleanUp()`까지는 proxy를 거쳐 들어왔지만(트랜잭션 없음) 그 안의 `this`는 진짜 `MemberServiceImpl`이라 `deleteAccount`의 advice가 실행되지 않음 → 리뷰·회원 삭제가 각각 auto-commit. 대책: 다른 빈으로 분리(교안 8장 추천) / `cleanUp()`에 `@Transactional`. 같은 이유로 `ExecutionTimeAspect`도 내부 호출은 시간을 재지 않는다 |
| 셀프 체크 Q2. `deleteAccount`에서 checked 예외(`throw new Exception`)를 던지면 rollback될까? | 안 된다, RuntimeException이 아니라서 | ✅ 정답. 보충: "rollback 안 됨" = **commit된다**(`completeTransactionAfterThrowing`의 else 분기) → 이미 지운 리뷰가 확정되고 예외는 그대로 던져짐. 대책: `@Transactional(rollbackFor = Exception.class)` 또는 RuntimeException 계열로 감싸 던지기. MyBatis의 DB 오류는 `DataAccessException`(RuntimeException)이라 기본 설정으로 rollback된다. 우리 커스텀 예외(`ForbiddenException`)도 RuntimeException 상속인지 확인해 둘 것 |

### 🛠️ 트러블슈팅

- **(2026-11-22) Aspect를 만들었는데 로그가 안 찍힘** → Pointcut 오타(`service.*...(..)`). 틀린 Pointcut은 **에러가 아니라 "매칭되는 메서드 0개"** 로 조용히 끝날 수 있다. 확인 방법: 테스트 실행 후 Console에서 Aspect 로그가 있는지, 또는 `AopUtils.isAopProxy(memberService)`(교안 4-5)

### ❓ 내가 한 질문

- **(2026-11-22) DAO 메서드 인자가 3개(`exampleFunction(int a, int b, int c)`)면 mapper.xml에서 어떻게 쓰나?**
  → 파라미터마다 `@Param("이름")`(`org.apache.ibatis.annotations.Param`)을 붙이고 XML에서 `#{이름}`으로 쓴다. 여러 개면 MyBatis가 내부적으로 Map으로 묶기 때문에 `parameterType`은 쓰지 않는다. `@Param`이 없으면 `#{arg0}`·`#{param1}` 같은 이름으로만 접근될 수 있다(컴파일 옵션 `-parameters`에 따라 달라짐) → 샘플(FW_07)처럼 **항상 `@Param`을 붙이는 것**이 안전하다. 값이 많거나 의미 있게 묶이면 DTO(예: `ReviewSearch`)로 넘기는 방법도 있다.
- **(2026-11-22) `@Param` 없이 `#{a}`, `#{b}`, `#{c}`로 바로 써도 되나?**
  → **이 프로젝트에서는 된다. 단, 조건이 맞을 때만.** ① MyBatis 설정 `useActualParamName`(기본값 true) ② 컴파일할 때 `-parameters` 옵션으로 변수명이 `.class`에 남아 있을 것. Boot parent pom이 `-parameters`를 켜 주고, 실제로 `javap -v ReviewDao.class`를 보면 `MethodParameters`(`review`, `rno` 등)가 남아 있다. 조건이 깨지면(다른 빌드 설정, 옛 프로젝트, 다른 IDE 설정) 실행할 때 `Parameter 'a' not found. Available parameters are [arg0, arg1, arg2, param1, param2, param3]` 에러가 난다 → 컴파일은 통과하고 **실행할 때 터진다**는 게 위험한 점이다. 그래서 `@Param`을 권장한다.
- **(2026-11-22) `update(Review review)`처럼 인자가 1개일 때도 `@Param`을 권장하나?**
  → **DTO 1개면 붙이지 않는다.** 붙이면 XML에서 `#{title}`이 아니라 `#{review.title}`로 써야 한다 (`@Param`을 붙이면 DTO가 Map 안의 값 하나가 되기 때문). 붙이지 않으면 DTO 자체가 파라미터라 `#{필드명}` → getter로 바로 읽힌다. **기본형·String 1개**(`int mno`)는 사실 이름과 상관없이 그 값 하나가 들어가지만, 의미를 드러내려고 붙여도 된다. 샘플 FW_07 관례: `insert(Member)`·`update(Member)`·`search(SearchCondition)`에는 붙이지 않고, `delete(@Param("mno") int mno)`·`select(@Param("email") String)`에는 붙인다.
  - (튜터 정정) 앞에서 "샘플은 1개여도 전부 붙였다"고 했는데 틀렸다 → 기본형·String에만 붙였다.
- **(2026-11-22) `@Transactional` 내부에서 `@Around`를 쓰는 코드를 볼 수 있나?**
  → `@Around` 애너테이션을 직접 쓰지는 않는다. Spring AOP의 **`MethodInterceptor`**(AOP Alliance) 인터페이스로 만든 **Around Advice**다. 실제 소스(spring-tx 7.0.10): `TransactionInterceptor.invoke(MethodInvocation)` → `TransactionAspectSupport.invokeWithinTransaction`. 그 안의 구조: `createTransactionIfNecessary`(시작) → `try { retVal = invocation.proceedWithInvocation(); }`(진짜 메서드, 소스 주석에도 "This is an around advice") → `catch (Throwable ex) { completeTransactionAfterThrowing(...); throw ex; }`(rollback 후 예외를 다시 던짐) → `commitTransactionAfterReturning`(commit). rollback 여부는 `DefaultTransactionAttribute.rollbackOn` = `ex instanceof RuntimeException || ex instanceof Error` → **checked 예외면 rollback 대신 commit** (`completeTransactionAfterThrowing`의 else 분기). AspectJ 용어와 대응: Pointcut = `TransactionAttributeSourcePointcut`(@Transactional 붙은 메서드), Advice = `TransactionInterceptor`, Advisor(=Aspect) = `BeanFactoryTransactionAttributeSourceAdvisor`, `invocation.proceed()` ≈ `joinPoint.proceed()`. STS에서 `Ctrl+Shift+T` → `TransactionInterceptor`로 열 수 있고, `invoke`에 breakpoint를 걸고 `Debug As > JUnit Test`로 따라가 볼 수 있다.
- **(2026-11-22) `spring-boot-starter-aop`를 지우고 `spring-boot-starter-aspectj`를 추가하면 되나?**
  → 맛집 노트 `pom.xml`에는 `spring-boot-starter-aop`가 **처음부터 없다**(grep 확인) → 지울 것 없이 `aspectj` 하나만 **추가**. 같은 기능의 옛 이름(Boot 3 이하)이라 둘 다 두지 않는다. 버전은 parent가 관리하므로 `<version>` 없이 `groupId`(`org.springframework.boot`)와 `artifactId`만 적는다. 추가 후 `Maven > Update Project`.
- **(2026-11-22) AOP 관련 문서는 어디서 찾나?**
  → ① 교안 Notion [스프링_AOP_정리] (4-3 의존성, 4-4 Aspect 작성, 5-3 execution 표, 6-5 `@Around`, 6-6 🔑 박스) ② 샘플 FW_04 `LoggingAspect`(구조 참고) ③ 공식 문서: Spring Framework Reference > Core > AOP (`docs.spring.io/spring-framework/reference/core/aop.html`, 하위 "@AspectJ support > Declaring a Pointcut / Declaring Advice"), Spring Boot Reference > AOP (`docs.spring.io/spring-boot/reference/features/aop.html`) ④ STS 안에서: 애너테이션에 마우스 올리기(Javadoc), `F3`/`Ctrl+클릭`으로 소스 열기
- **(2026-11-22) `spring-boot-starter-aspectj`에 `<version>4.1.2</version>`을 적어서 추가해도 되나?**
  → 동작은 한다(parent도 4.1.2라 값이 같음). 하지만 `<version>`은 **빼는 게 맞다**. parent(`spring-boot-starter-parent`)가 Boot 관련 의존성 버전을 한 곳에서 관리(dependency management)하므로, 직접 적으면 나중에 parent만 올렸을 때 이 줄만 옛 버전에 남아 **버전이 섞인다**. 다른 starter(`webmvc` 등)에도 버전이 없는 이유. STS도 "Overriding managed version" 경고를 띄운다. (`mybatis-spring-boot-starter`처럼 Boot가 관리하지 않는 라이브러리만 버전을 적는다)
- **(2026-11-22) execution의 `*`, `..` 뜻과 쓰는 법?**
  → 형식 `execution(반환형 [패키지.클래스.]메서드명(파라미터))` — 반환형·메서드명·괄호는 필수, 패키지.클래스는 생략 가능. `*` = 이름/타입 **한 덩어리**(반환형 아무거나, 클래스명 아무거나, `set*` = set으로 시작, 파라미터 자리에선 **정확히 1개**). `..` = **0개 이상**: 패키지 자리에선 하위 패키지 포함, 파라미터 자리에선 개수·타입 무관. `..`은 맨 앞에 못 온다. 예: `execution(* com.study.matzip.model.dao.*.*(..))` = dao 패키지(하위 제외)의 모든 클래스의 모든 메서드, `com.study.matzip..*.*(..)` = matzip 아래 전부(Controller·DAO까지 걸림 ⚠️)
- **(2026-11-22) `*`와 `..`의 차이를 잘 모르겠다**
  → 핵심: `*` = **딱 한 칸**(점과 점 사이 한 덩어리 / 파라미터 정확히 1개), `..` = **몇 칸이든**(0칸 포함, 하위 패키지 전부 / 파라미터 0개 이상). 폴더 비유: `model/*/` = model 바로 아래 폴더 1단계, `model/../` = model 아래 몇 단계든. 맛집 패키지 트리로 비교: `com.study.*.model` ❌(`matzip` 자리만 대체, 실제 경로와 다르면 실패) / `com.study..model` ✅. 파라미터: `(*)`는 `delete(int)` ✅·`login(String,String)` ❌·`findAll()` ❌, `(..)`는 셋 다 ✅
- **(2026-11-22) 실행 시간을 재는 함수는?**
  → ① `System.currentTimeMillis()`: 1970-01-01부터 지금까지 ms(`long`). 교안 5-7·6-6 예시가 이것. 단, "벽시계" 시각이라 서버 시간이 동기화로 바뀌면 값이 튈 수 있다 ② `System.nanoTime()`: ns 단위, **시간 간격 측정 전용**(값 자체는 의미 없음, 차이만 의미). 짧은 메서드(DB 없이 1ms 미만)도 0이 안 나온다. ms로 보려면 1,000,000으로 나눈다 ③ Spring `org.springframework.util.StopWatch`: `start()`/`stop()`/`getTotalTimeMillis()`, 구간 여러 개를 이름 붙여 잴 때 편함. 실습 추천: 교안대로 `currentTimeMillis` 또는 정확히 재려면 `nanoTime`
- **(2026-11-22) Service `deleteAccount(int mno)`의 반환형은 뭘로?**
  → **`void` 추천.** Service 반환값은 "Controller가 다음 화면을 그리는 데 필요한 것"이다. 탈퇴 후 Controller는 세션을 끊고 redirect만 하므로 줄 값이 없다. 실패는 반환값(0, -1)이 아니라 **예외**로 알린다 (M3 `ForbiddenException`과 같은 원칙, 4-2·4-3의 rollback도 예외가 있어야 동작한다). 지운 리뷰 개수 같은 정보는 Service 안의 `log.info`로 남긴다. DAO가 `int`(행 수)를 돌려주는 것과 Service의 반환형은 별개다. 참고: `public deleteAccount(int mno);`처럼 반환형을 비우면 컴파일 에러("Return type for the method is missing")가 난다. 샘플 FW_07 `MemberService.delete`도 `void`.

### ⏭️ 남은 일

- [x] 개념 질문 2개 ✅ (2026-11-22)
- [x] 4-1 회원 탈퇴 ✅ (2026-11-22) = 리뷰 전체 삭제 + 회원 삭제 (DAO: 회원의 리뷰 전체 삭제, 회원 삭제 / Service 탈퇴 메서드) ← 요구사항 제시함 (2026-11-22): `ReviewDao.deleteByMno`, `MemberDao.delete`, `MemberService.withdraw`(이름은 자유), `MemberServiceImpl`에 `ReviewDao` 주입, 리뷰 → 회원 순서, `@Transactional`은 아직 붙이지 않음
  - [x] ① `ReviewDao.deleteByMno` ✅ (2차 통과, `DELETE *` → `DELETE FROM` 수정) (2026-11-22 1차 리뷰): 잘함 = 인터페이스 선언(int 반환), `id`=메서드명, WHERE `mno`, 기존 `delete`와 같은 위치·형식. 🔴 `DELETE *` → MySQL 문법 오류(`DELETE`는 행 단위라 컬럼 목록이 없음, `DELETE *`는 MS Access 문법). XML SQL은 앱이 시작될 때 검사하지 않아서 **처음 실행할 때** `BadSqlGrammarException`이 난다
  - [x] ② `MemberDao.delete` ✅ (2차 통과, `WHEN` → `WHERE`) (2026-11-22 1차 리뷰): 인터페이스 ✅, `id="delete"`·`DELETE FROM member` ✅. 🔴 `WHEN mno = ...` → `WHERE` (WHEN은 CASE문 키워드)
  - [x] ③ `MemberService.deleteAccount` + Impl ✅ (3차 통과: 로그 `mno`로 수정, 행 수 0이면 (a) 그냥 둔다) (2026-11-22 1차 리뷰, 컴파일 OK): ✅ `void`, `ReviewDao` `final` 필드로 주입, 리뷰 → 회원 순서, 행 수를 변수로 받아 둠. 🟡 `log.info` 없음(받아 둔 `delReviewCnt` 활용) / 🟡(선택) `delMemberCnt == 0`이면 없는 회원 → 예외? / 💅 끝의 빈 줄 3개
  - (2026-11-22 2차 리뷰) ✅ 이름 `deleteAccount`(인터페이스·Impl 일치, `@Override` 유지), 빈 줄 정리, `log.info` 추가. 🔴 로그의 `회원번호={}` 자리에 `delMemberCnt`(지운 행 수 = 1)가 들어감 → 파라미터 `mno`여야 함 (변수 이름이 비슷해서 생긴 실수, 로그는 나중에 장애를 추적할 때 보는 증거라 값이 틀리면 안 됨). 보완 2(행 수 0일 때) 선택 답 아직 없음
- [x] 4-2 ✅ (2026-11-22, 🔴 재현 성공) ← 요구사항 제시함 (2026-11-22): 새 테스트 클래스(`@Transactional` 없음, `@BeforeEach` 회원+리뷰 insert / `@AfterEach` deleteByMno→delete 정리), Service 두 DAO 호출 사이에 임시 `1/0`, `assertThrows` 후 회원·리뷰 둘 다 `assertNotNull` 기대 → 빨간불이 정상. 중간에 예외를 일부러 넣어 — (2026-11-22 1차 리뷰) ✅ Service `1/0`(컴파일 OK, Unreachable 피함), 새 클래스·`@Transactional` 없음, 필드 저장, `@BeforeEach`에서 회원 insert. 🔴 `@Test` 메서드가 없음(검증을 `@AfterEach`에 씀 → JUnit이 실행할 테스트가 없음) / 🔴 리뷰 builder에 `.mno(m.getMno())` 없음(review.mno NOT NULL + FK → insert 실패, 회원만 commit돼서 남음) / 🔴 `@AfterEach`는 정리 전용: Service(지금은 항상 예외)가 아니라 DAO `deleteByMno` → `delete` / 🔴 기대값 반대: 실패 후엔 `assertNotNull` / 💅 `ReviewSearch` import 미사용, `1/0` TODO 주석 없음. 튜터는 테스트를 실행하지 않음(지금 실행하면 테스트 회원이 DB에 남음)
    - (2026-11-22) **교육생 요청으로 튜터가 수정**: `@Test deleteAccount_failInMiddle_rollbackAll` 새로 만듦(`assertThrows(ArithmeticException)` → 회원·리뷰1·리뷰2 `assertNotNull` + 메시지), 리뷰 builder에 `.mno(m.getMno())`, `@AfterEach`를 DAO 정리 전용으로(`deleteByMno` → `delete`), import 정리, 클래스 위에 `@Transactional`을 붙이지 않는 이유 주석, Service `1/0` 위에 TODO 주석
    - 실행 결과: `MemberWithdrawTest.java:76 리뷰1이 남아 있어야 한다 ==> expected: not <null>` → **회원은 남았는데 리뷰가 사라짐 = Q1에서 예상한 상태**. 회원 assert(75행)는 통과하고 리뷰에서 실패. 두 번 연속 실행해도 같은 실패(Duplicate 없음) → `@AfterEach` 정리 정상 **트랜잭션 없이 실패 재현** (리뷰만 지워짐) → 테스트로 확인
- [x] 4-3 ✅ (2026-11-22) ← 개념 Q 2개 답함 (2026-11-22). ✅ 교육생이 `deleteAccount` 메서드 위에 `@Transactional`(Spring import) → `1/0` 그대로 둔 채 🟢 통과(튜터 mvnw 재확인, `회원 탈퇴 완료` 로그 안 찍힘). 교육생이 `1/0` 제거(TODO 주석 한 줄은 남음 💅). **교육생 요청으로 튜터가** `deleteAccount_success`(회원·리뷰 `assertNull`) 추가 + 실패 테스트에 `@Disabled("실험용...")`. 전체 `mvnw test` 18개 중 17 통과·1 Skipped, 로그 `회원 탈퇴 완료: 회원번호=46 삭제된 리뷰 수=2`. `@Transactional`로 해결 → 같은 테스트 통과
- [x] 4-4 ✅ (2026-11-22) ← **교육생 요청으로 튜터가 Aspect 수정**: Pointcut `service.*.*(..)`, `public`, `start`는 try 밖 + `try { return proceed(); } finally { end·log.debug }`(catch 없음 → 예외 그대로 전파), `{}` 두 개 + `toShortString()`. 결과: 전체 18개 중 17 통과·1 Skipped, `MemberServiceImpl.signUp(..) 실행 시간 = 8ms` 등. MemberServiceTest에서 signUp 7회·login 3회 = **예외가 난 호출(중복 이메일, 틀린 이메일·비밀번호)도 시간 로그가 찍힘** → finally 효과 확인. ② Aspect 1차 리뷰 (2026-11-22): ✅ `aop` 패키지, `@Aspect @Component @Slf4j`, `ProceedingJoinPoint`·`Object`·`throws Throwable`, 지역 변수 start/end, `proceed()` 결과 받아서 `return`. 🔴 Pointcut `service.*...(..)` → 에러 없이 **아무 메서드에도 안 걸림**(MemberServiceTest 초록, Service 로그는 찍히는데 시간 로그 0줄) — 메서드 이름 자리가 `*`여야 함 / 🟡 예외 시 시간 로그 안 남음 → 교안생 결정: **예외가 나도 측정하겠다** (가이드: `try { proceed·return } finally { end·log }`, `start`는 try 밖, catch로 예외를 삼키지 않기 — 선택: `catch (Throwable e) { 실패 표시 로그; throw e; }`) / 💅 문자열 `+`와 `{}` 섞어 씀 → `{}` 두 개, `"실행 시간"` 앞 공백, 메서드 `public`(교안 관례). ① 의존성 ✅ (2026-11-22, `<version>` 없이 추가, aspectjweaver 1.9.25.1 받음) · 개념 Q 2개 답함, 요구사항 제시 (2026-11-22: pom `spring-boot-starter-aspectj` + Maven Update, `aop` 패키지에 `@Aspect @Component @Slf4j` 클래스, `@Around(execution 직접 작성)`, `ProceedingJoinPoint`·`Object` 반환·`throws Throwable`, `proceed()` 호출·반환, 예외가 나도 시간 로그 → try/finally 고민, 실행 결과 확인) ( 튜터가 교안 [스프링_AOP_정리] 1~6장·FW_04 확인, pom에 `spring-boot-starter-aspectj` 없음) Service 실행 시간 측정 `@Around` Aspect (`spring-boot-starter-aspectj` 의존성 확인)
- [x] 4-5 ✅ (2026-11-22, 👀 설명으로 마무리) ← 토론 시작 (2026-11-22): ReviewController 5곳(56·66·79·101·123행 근처) 같은 4줄 확인, 질문 2개 제시(방금 만든 Aspect로 옮기면 어떤 문제? / 어느 시점에서 막는 게 좋을까). 교안: Notion [Interceptor] 페이지, Spring MVC pt.1 실행 순서. M3의 로그인 검사 중복(write GET·POST, delete, edit GET·POST 5곳) → "한 곳으로 모으는 방법" 토론 (Interceptor는 👀 설명만)
- [x] 셀프 체크 ✅ (2026-11-22, Q1·Q2 정답): 같은 클래스 내부 호출에서 `@Transactional`이 안 먹는 이유 / checked 예외면 롤백될까?
- [x] 완료 기준 ✅: 탈퇴 테스트가 `@Transactional` 없이는 실패, 붙이면 통과 + 로그에 Service 실행 시간
- [ ] (💅 남음) `MemberServiceImpl.deleteAccount`의 `// TODO: 4-3 후 삭제` 주석 지우기 (줄 끝 공백 정리와 함께 커밋 안 된 상태)

### 📌 다음 세션 시작점

**M4 완료 ✅ (2026-11-22) → M5 마무리로 이동**. 커밋 `715bb00`(4-1~4-3), `a9cc062`(4-4)까지, push 안 함.
1. 먼저 정리: `MemberServiceImpl`의 `// TODO: 4-3 후 삭제` 주석 삭제(교육생) → 줄 끝 공백 변경과 함께 커밋, push 여부 확인
2. 튜터: Notion 교안 **Spring MVC pt.2**(업로드·`@ControllerAdvice`)·**DI** 다시 읽기, 샘플 `FW_05_mvc_basic_sol`의 `MvcConfigurer`·`MvcExceptionHandler`·`ControllerTest` 확인
3. M5 첫 개념 질문: "`ReviewService`가 `ImageStorage` 구현체(Local/Fake)를 바꿔도 코드를 안 고쳐도 되는 이유?" → `ImageStorage` 인터페이스 요구사항

#### (지난) M4 시작 시점 기록

**M4 시작** (M3 완료 2026-11-22, 커밋 `982979a`까지 push됨).
1. 튜터: Notion 교안 **[ Spring Framework ] > Spring Transaction** 다시 읽기, 샘플 `FW_07_mybatis_sol`의 `BasicMemberService.delete`·`@Transactional` 전파 테스트 확인(스크래치패드에 압축 해제)
2. 개념 질문부터: "탈퇴 중 리뷰는 지워졌는데 회원 삭제에서 예외가 나면 DB는 어떤 상태?" → 4-1 요구사항 제시
3. 현재 DB(새 PC): 회원 mno 1(`kim@matzip.com`)·5·6, 리뷰 rno 1·2(mno=1). 탈퇴 실험은 **테스트 코드 안에서 회원·리뷰를 만들어** 진행 (실데이터 보호)
- 환경 메모(새 PC): STS `C:\Project\ssafy\IDE\sts-5.0.1.RELEASE`, 워크스페이스는 `C:\Project\Oogie_Spring_Samples`로 열기. 명령줄 Maven은 `JAVA_HOME=C:\Users\woook\.jdks\ms-25.0.5.0.2` 필요. 앱 DB 계정은 `root`(CLAUDE.md의 ssafy 아님)

---

## M5. 마무리 — ✅ 완료 (2026-11-22) · [Notion](https://app.notion.com/p/4206412b0acd81159222f195eb8d5be2)

### ✅ 한 일

- 5-2a 리뷰 작성 시 사진 업로드: multipart 크기 설정, `write.jsp` `enctype` + `name="image"`, Controller `MultipartFile` 파라미터 + 예외별 redirect·flash `msg`, Service `save` → `setImageName` → insert
- 5-2b `WebConfig.addResourceHandlers("/upload/**")` + detail.jsp `<img>` → 사진 표시
- 5-2c 수정 시 사진 유지/교체(Service가 DB 원본 이름 사용), `InvalidImageException`으로 예외 의미 분리, edit.jsp 현재 사진 + 파일 입력
- 5-3 `MvcExceptionHandler`(`@ControllerAdvice(basePackages=controller)`: Forbidden → 403, Exception → 500 + log.error), `views/error/403·404·500.jsp`(404는 BasicErrorController 자동), 삭제 POST의 Forbidden catch 제거
- 5-4 `ReviewControllerTest`(`@WebMvcTest` + `MockMvc` + `@MockitoBean`): 남의 리뷰 삭제 → 403, 비로그인 작성 → 로그인 redirect + Service 미호출
- (M4 정리) `MemberServiceImpl.deleteAccount`의 `// TODO: 4-3 후 삭제` 주석 삭제 (교육생)
- 5-1 `ImageStorage` + `LocalImageStorage`(UUID 저장명, 확장자 화이트리스트, `UncheckedIOException`) + `FakeImageStorage` → 빈 충돌(`NoUniqueBeanDefinitionException`) 재현 → `@Profile("local"/"fake")` + `spring.profiles.active` → `ImageStorageTest` 4개 🟢, 빈 0개(`NoSuchBeanDefinitionException`) 실험

### 📚 배운 개념

- **Controller 테스트 (교안 MVC pt.2 Part 1)**: Controller는 DispatcherServlet을 거쳐 불리므로 직접 호출로는 매핑·바인딩·View·예외 변환을 검증 못 함 → Mock 환경(Tomcat만 가짜, DispatcherServlet~Controller는 진짜). `@WebMvcTest(X.class)` = 웹 계층만(Controller·Advice·WebMvcConfigurer, Service·DAO·DB 제외, Boot 4 import `org.springframework.boot.webmvc.test.autoconfigure`), `MockMvc` = 가짜 요청, `@MockitoBean` = 가짜 빈(`@MockBean`은 Boot 4에서 제거). 대사: `when(..).thenReturn(..)` / void는 `doThrow(..).when(mock).메서드(..)`, 호출 여부 `verify(mock, never())`. 요청 만들기 → `perform` → `andExpect`(Given-When-Then), `sessionAttr`로 로그인한 척. MockMvc는 JSP를 실행하지 않음 → 상태 코드·View 이름·Model·redirect까지만

- **예외 처리 (교안 MVC pt.2 Part 3)**: 처리 안 된 예외·404 → Tomcat이 `/error`로 내부 이동 → `BasicErrorController`가 `error/404.jsp` → `error/4xx.jsp` → `error.jsp` → Whitelabel 순서로 화면 선택(로깅·예외별 처리는 못 함). `@ControllerAdvice` + `@ExceptionHandler` = Controller에서 터진 예외를 한 곳에서(가장 구체적인 타입 우선, `@ResponseStatus` 없으면 200, 반환은 `ModelAndView`). 우선순위: Controller 안 try-catch → Advice → BasicErrorController. `basePackages`로 범위를 한정하면 404·405(Controller 선택 전 실패)는 Advice 밖 → BasicErrorController. 500 화면엔 내부 메시지 대신 고정 문구 + `log.error`. 사용자 입력값을 다시 보여 줄 땐 `<c:out>`(XSS 방지)

- **DI 진화 (교안 DI 4장)**: Step 1 직접 `new`(구체 클래스) → Step 2 인터페이스 선언 + 여전히 `new`(DIP 절반, OCP 위반) → Step 3 생성자로 주입 + 팩토리 → Spring 컨테이너가 빈 생성(싱글톤)·주입 = DI, 제어권 이동 = IoC. 생성자 주입이 권장(불변·누락 방지·테스트에서 `new X(new Fake())` 가능)
- **같은 타입 빈 2개**: `NoUniqueBeanDefinitionException` / 0개: `NoSuchBeanDefinitionException`. 해결: `@Primary`(구현체에, 기본값), `@Qualifier("이름")`(주입받는 쪽, 우선), `@Profile("이름")`(그 프로파일일 때만 빈 등록 → `spring.profiles.active`, 테스트는 `@ActiveProfiles`). `@Autowired` 선택 순서: 타입 → Qualifier → Primary → 이름
- **MultipartFile (교안 MVC pt.2 Part 4)**: `isEmpty`·`getOriginalFilename`·`getContentType`·`getSize`·`transferTo(File)`. 저장명은 UUID(파일명 충돌·경로 조작 방지), 확장자는 Spring `StringUtils.getFilenameExtension`, 폴더 없으면 `Files.createDirectories`, `transferTo`는 **절대 경로**

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| 5-1 Q1. `ReviewServiceImpl`에서 `new LocalImageStorage()`로 직접 만들면 Fake로 바꿀 때 어디를 고치나? | 서비스 코드를 고쳐야 함, Step 2 문제 | ✅ 정답. 인터페이스로 선언해도 `new`가 남아 있으면 DIP 절반 → 교체 때마다 Service 수정(OCP 위반) |
| 5-1 Q2. Local·Fake 둘 다 `@Component`면? 설정만으로 해결하려면? | 모호하다는 에러가 발생 | 🟡 방향 정답. 예외 이름 = `NoUniqueBeanDefinitionException`("expected single matching bean but found 2"). 두 번째 질문(설정만으로)은 답 없음 → **`@Profile`** (`@Primary`·`@Qualifier`는 코드에 붙여 고정) |
| 5-1 단계 B. `@Profile` 설계: ①`!test`/`test` vs ②`local`/`fake` + properties | ② properties 한 줄로 바꾸는 게 확인하기 쉬워서 | ✅ 완료 기준("Profile을 바꾸면 Fake로")을 보이기 좋은 선택. 함정: active를 지우거나 오타 → 빈 0개 → `NoSuchBeanDefinitionException` (실험으로 확인할 것) |
| 5-2 Q1. `enctype` 빠뜨리면 `MultipartFile`에는? | 모르겠어 | 설명: 브라우저가 urlencoded로 **파일 이름 글자만** 보냄 → multipart 요청이 아니라 Spring이 파일 파트를 못 만듦 → `required=false`면 **null**(에러 없이 사진 없는 리뷰로 저장 = 조용한 실패), `required=true`면 `MultipartException`("Current request is not a multipart request") 류 400 |
| 5-2 Q2. 사진 저장을 Controller가 아니라 Service에서? | 모르겠어 | 설명: "리뷰를 쓰면 사진도 저장하고 그 이름을 리뷰에 넣는다" = 업무 규칙 → Service. ① 작성·수정·(나중에) REST API 등 입구가 늘어도 한 곳 ② Controller는 HTTP(파라미터 받기·redirect)만 ③ 사진+DB를 한 업무 단위로(트랜잭션 경계 = Service) ④ Service 테스트에서 Fake로 검증 가능 |
| 5-2 Q3. 사진 저장 후 insert 실패로 rollback되면 파일은? | 사진 파일은 rollback 되지 않음 | ✅ 정답. rollback은 DB만 되돌림 → 디스크에 **고아 파일**이 남음. 대책(👀): 실패 시 catch에서 파일 삭제, 커밋 후 저장(`TransactionSynchronization`), 주기적 정리 배치. 반대로 파일 저장 실패(`UncheckedIOException`)는 RuntimeException이라 `@Transactional`이면 DB도 rollback |
| 5-3 Q1. Advice에 `@ExceptionHandler(ForbiddenException.class)`를 만들면 Controller의 catch 3곳은? | 모르겠어 | 설명: **지워도 된다**. Controller가 안 잡은 예외는 밖으로 던져지고 → DispatcherServlet이 Advice의 핸들러를 찾아 실행 → 403 페이지. Controller에는 성공 흐름만 남음(M4의 "횡단 관심사를 한 곳에"와 같은 생각). 단, catch가 남아 있으면 Controller가 먼저 잡아서 Advice까지 안 감(우선순위 1위 = Controller 안의 try-catch) |
| 5-3 Q2. 없는 주소 요청을 `basePackages` 지정 Advice의 `Exception` 핸들러가 처리? | 모르겠어 | 설명: **처리 못 한다**. 없는 URL은 우리 Controller가 선택되기 전에 실패(정적 리소스 Handler가 `NoResourceFoundException`) → 범위 밖 → `/error` → BasicErrorController → `views/error/404.jsp`. = M5 셀프 체크 Q2의 답 |
| 5-4 Q1. `@WebMvcTest`에서 `@MockitoBean ReviewService`를 빠뜨리면? | 모르겠어 | 설명: `@WebMvcTest`는 Service를 안 올림 → `ReviewController` 생성자에 넣을 `ReviewService` 빈이 0개 → **`NoSuchBeanDefinitionException`**(5-1 ⑤ 실험과 같은 예외) → 테스트 시작도 못 함 |
| 5-4 Q2. DB 없이 "남의 리뷰 삭제" 상황을 만들려면? | 모르겠어 | 설명: 진짜 Service가 DB를 보고 던지던 `ForbiddenException`을 **가짜 Service가 던지게 대사를 정함** → `doThrow(new ForbiddenException("...")).when(reviewService).deleteReview(1, 2)` (void라 `when().thenReturn()` 대신 doThrow 순서). Controller 입장에선 진짜와 구분 불가 → Controller·Advice만 격리 검증 |
| M5 셀프 체크 Q1. `ImageStorage` 구현체가 바뀌어도 `ReviewService`를 안 고치는 이유? | 모르겠어 | 설명: `ReviewServiceImpl`은 **인터페이스 타입**(`ImageStorage`)에만 의존하고 직접 `new` 하지 않음 → 어떤 구현체를 넣을지는 Spring 컨테이너가 `@Profile` 설정을 보고 결정해 **생성자로 주입**(DI). = DIP(둘 다 추상화에 의존) + OCP(새 구현체 추가는 열려 있고 Service 수정은 닫혀 있음). 5-1에서 properties 한 줄·`@ActiveProfiles`로만 바꿨던 것이 증거 |
| M5 셀프 체크 Q2. 404는 왜 Advice가 아니라 BasicErrorController? | 모르겠어 | 설명: `@ControllerAdvice(basePackages=controller)`는 **그 Controller가 실행되다가 던진 예외**만 담당. 없는 URL은 HandlerMapping에서 맞는 Controller를 못 찾아 정적 리소스 Handler가 `NoResourceFoundException` → **우리 Controller가 실행된 적 없음** → 범위 밖 → Tomcat이 `/error`로 → BasicErrorController가 `error/404.jsp` 선택. 405도 같은 이유 |

### 🛠️ 트러블슈팅

- **(2026-11-22) 에러 JSP 3개를 `MatzipNote/src/`(403·404·500.jsp)에 만듦** → ViewResolver는 `/WEB-INF/views/` + 이름 + `.jsp`(=`src/main/webapp/WEB-INF/views/error/403.jsp`)만 찾음, `src/` 바로 아래는 웹 경로도 클래스패스도 아님 → 그대로 두면 Advice는 500(뷰 못 찾음)·404는 Whitelabel. `views/error/` 폴더를 만들고 옮기기. → ✅ 옮김 확인(2026-11-22), `src/` 바로 아래 남은 파일 없음. 내용은 아직 STS 기본 틀(제목 "Insert title here", body 비어 있음) STS: Package Explorer에서 `src/main/webapp`이 안 보이면 Project Explorer 사용, 파일은 드래그로 이동

- **(2026-11-22) 업로드 후 500: `Unresolved compilation problem: The local variable rno may not have been initialized`**
  - 원인: `int rno;` 선언 → try 안에서만 대입 → catch 2개가 **비어 있어서** 예외가 나면 rno에 값이 없는 채로 아래 `"redirect:/review/" + rno`까지 내려감. Java의 **확정 대입(definite assignment)** 규칙 위반 = 컴파일 에러
  - 왜 실행은 됐나: STS(Eclipse 컴파일러)는 에러가 있어도 클래스를 만들고, 그 줄이 실행될 때 `java.lang.Error`를 던짐. Maven(`mvnw`)이면 빌드 자체가 실패. → STS의 빨간 X(Problems 탭)를 무시하고 실행하지 않기
  - 해결 방향: catch 안에서 **바로 return**(flash msg + 작성 폼으로 redirect) — M3 삭제의 "catch 뒤 계속 실행" 실수와 같은 패턴. 성공 코드는 try 안 또는 catch가 모두 return한 뒤

### ❓ 내가 한 질문

- **(2026-11-22) 저장 폴더가 없으면 만드는 방법?**
  → `java.nio.file.Files.createDirectories(Path)`: 중간 폴더까지 전부 만들고, **이미 있으면 아무 일도 안 함**(예외 없음). `createDirectory`(s 없음)는 부모가 없거나 이미 있으면 예외 → 쓰지 않기. `Path`는 `Path.of(문자열)`(또는 `Paths.get`)로 만들고, 파일 경로는 `폴더Path.resolve(저장명)` → `transferTo(Path)`도 가능. checked `IOException`을 던지므로 try-catch. 호출 시점: 저장할 때마다(간단) 또는 빈 생성 직후 한 번 `@PostConstruct`(DI 교안 생명주기). 옛 방식 `new File(경로).mkdirs()`는 실패해도 예외 없이 `false`만 반환
- **(2026-11-22) `MvcExceptionHandler`는 어디에 작성하나?**
  → `src/main/java/com/study/matzip/config`(샘플 FW_05도 `configure` 패키지에 `MvcConfigurer`와 나란히). 조건은 하나: `@ControllerAdvice`가 품은 `@Component` 덕분에 **컴포넌트 스캔 범위(= `MatzipNoteApplication`이 있는 `com.study.matzip` 아래)** 안이면 어디든 빈으로 등록됨. 적용 대상은 위치가 아니라 `basePackages`가 정함. JSP는 `src/main/webapp/WEB-INF/views/error/` (prefix `/WEB-INF/views/` + `"error/403"`)
- **(2026-11-22) 핸들러는 메서드로 작성하나?**
  → 네. Advice **클래스** 1개 안에 `@ExceptionHandler`가 붙은 **메서드**를 예외 종류별로 여러 개. 메서드 구성: `@ExceptionHandler(예외.class)`(무엇을) + `@ResponseStatus(HttpStatus.XXX)`(상태 코드, 없으면 200) + 반환형 `ModelAndView`(데이터+뷰 이름) + **파라미터 = 그 예외 객체**(Spring이 던져진 예외를 넣어 줌 → `e.getMessage()`, `log.error(.., e)`). 메서드 이름은 자유. Controller 메서드처럼 Spring이 대신 호출(직접 부르지 않음) = IoC. 클래스 애너테이션 ✅(`@ControllerAdvice(basePackages=...)`, `@Slf4j`)
- **(2026-11-22) `@Value`는 어떻게 쓰나?**
  → `org.springframework.beans.factory.annotation.Value`(Lombok `@Value`와 다름 ⚠️). `@Value("${키}")` = properties 값을 빈에 넣음(`${}`가 없으면 글자 그대로). 기본값 `${키:기본값}`, 키가 없고 기본값도 없으면 앱 시작 실패(`Could not resolve placeholder`). 타입은 자동 변환(int, List 등 — FW_03 `service.manager.age`, `service.roles`). 위치: ① 필드(샘플 FW_05 `SimpleService`·`MvcConfigurer`, `final` 아님) ② 생성자 파라미터. ⚠️ `@RequiredArgsConstructor` + `final` 필드에 `@Value`를 붙이면 Lombok이 만든 생성자 파라미터로 **복사되지 않아** 주입 실패 → 필드 방식(비final) 또는 생성자를 직접 작성. 빈(Spring이 만든 객체)에서만 동작, `new`로 만든 객체에선 null
- **(2026-11-22) `@Value("#{app.upload.path}")`로 쓰는 것 아닌가?**
  → ❌ `#{ }`는 **SpEL**(Spring Expression Language, 식을 계산), `${ }`는 **프로퍼티 자리표시자**(properties 값 읽기). `#{app.upload.path}`는 "`app`이라는 이름의 빈/변수의 upload.path 속성"으로 해석 → 앱 시작 시 `SpelEvaluationException: EL1008E: Property or field 'app' cannot be found` 류 에러. properties 값은 `${app.upload.path}`. (둘을 섞으면 `#{'${app.upload.path}'.trim()}`처럼 쓸 수 있지만 지금은 필요 없음.) JSP의 `${ }`(EL)와도 다른 문법. 💅 필드는 `private`
- **(2026-11-22) `writeReview(Review review)`의 `review`에 업로드한 사진이 자동으로 안 들어가나?**
  → **지금 구조로는 안 들어간다.** `@ModelAttribute` 바인딩은 **파라미터 이름 = DTO의 setter 이름**으로 짝지음(파일 파트도 대상). `Review`에는 `String imageName`(저장명)만 있고 `MultipartFile` 필드가 없음 → `name="image"` 파트는 짝이 없어 무시됨. (`name="imageName"`으로 보내면 `MultipartFile`→`String` 타입 불일치 → 바인딩 에러) `Review`에 `MultipartFile image` 필드를 추가하면 자동 바인딩은 **가능**하지만 비추천: `Review`는 DB 한 행을 담는 DTO(MyBatis·세션·JSP까지 감)인데 웹 업로드 전용 객체가 섞임. 실무에선 폼 전용 DTO(예: `ReviewForm`)를 따로 만들기도 함. 이번엔 **Controller 파라미터로 따로 받는** 방식(교안 23장과 같음)

### ⏭️ 남은 일

- (2026-11-22) **교육생 요청: M5부터는 교안을 미리 보지 않았으므로 튜터가 교안 내용을 먼저 설명한 뒤 질문** → 5-1 교안 설명(DI Step 1~3 → Spring, 같은 타입 빈 2개, `@Primary`·`@Qualifier`·`@Profile`) 후 확인 질문으로 다시 진행
- [x] 5-1 🔍 `ImageStorage` 인터페이스로 DI 체감 ✅ (2026-11-22, ⑤ 실험: properties 주석 처리 → `NoSuchBeanDefinitionException`(빈 0개) 확인 후 `local`로 복구) — **단계 A ✅ (2026-11-22)**: `ReviewServiceImpl`에 `private final ImageStorage imageStorage` 추가 → `ReviewDaoTest` 7개 전부 Error, `NoUniqueBeanDefinitionException: ... expected single matching bean but found 2: fakeImageStorage,localImageStorage` (빈 이름 = 클래스 이름 첫 글자 소문자). 원인 사슬: reviewController(생성자 파라미터 0) → reviewServiceImpl(파라미터 1) → ImageStorage 2개. ReviewDaoTest는 Service를 안 쓰는데도 실패 = `@SpringBootTest`는 컨텍스트 전체를 띄우고 싱글톤 빈을 시작할 때 미리(eager) 만든다. 단계 B(`@Profile` 설계) 질문 제시 → 교육생이 방법 ② 선택, 요구사항 제시: Local `@Profile("local")`·Fake `@Profile("fake")`, `spring.profiles.active=local`, 프로파일 로그 확인, `ImageStorageTest`(`@ActiveProfiles("fake")` + `assertInstanceOf` + `MockMultipartFile`로 save 검증), 0개 실험. → (2026-11-22) 교육생이 ①`@Profile("local")`/`@Profile("fake")` ②`spring.profiles.active=local` 작성 ✅. **교육생 요청으로 튜터가 `ImageStorageTest` 작성**(Fake 주입 확인 `assertInstanceOf`, `fake-cat.png`, 빈 파일·null → null) → 4개 🟢. 같은 실행에서 ImageStorageTest는 `profile is active: "fake"`, ReviewDaoTest는 `"local"` = `@ActiveProfiles`가 클래스 단위로 properties보다 우선. ReviewDaoTest 7개 🟢(충돌 해결). 남은 것: ⑤ properties를 fake로 바꿔 보기 + 주석 처리 실험(빈 0개 예외) → local로 복구 (2026-11-22 `FakeImageStorage` 1차 통과 ✅: null/empty 가드로 인터페이스 약속 지킴, 저장 안 하고 `"fake-" + 원래 이름`, `@Slf4j` 로그. 🟡 생각거리: `image_name`은 VARCHAR(50) → 원래 이름이 길면 Fake만 "Data too long"(Local은 UUID 36자+확장자라 OK) / Fake는 확장자 검사를 안 해서 Local과 동작이 다름. 💅 로그에 `Fake` 표시) (2026-11-22 `LocalImageStorage.save` 1차 리뷰) ✅ properties `.` 제거, Spring `@Value` import, `private`, null/empty 가드, `StringUtils.getFilenameExtension`, UUID 저장명, `createDirectories`의 반환 Path 활용. 🔴 `path.resolve(finalName);` 반환값 버림(Path는 불변 → 새 Path를 돌려줌) → 38행이 **폴더 경로**에 저장 시도 / 🔴 `transferTo`의 `IOException`이 try 밖 → 컴파일 에러 / 🔴 `return null` → 저장명 반환 / 🟡 `printStackTrace` + `new RuntimeException()`(메시지·원인 없음) → `UncheckedIOException("메시지", e)`, 로그는 SLF4J / 🟡 확장자 없으면 `uuid.null` / 💅 `Path path = null` 밖 선언 대신 try 안에 모두. → **교육생 요청으로 튜터가 수정**: `Path target = dir.resolve(finalName)`, 폴더 생성·resolve·`transferTo`를 한 try에, `UncheckedIOException("이미지 저장 실패: ...", e)`, `return finalName`, 확장자 화이트리스트(png/jpg/jpeg/gif, 소문자 비교, 없으면 `IllegalArgumentException`), `@Slf4j` 저장 로그. 컴파일 OK. (중간 확인) `@Value("${app.upload.path}")` 문법 ✅. 🔴 import가 `lombok.Value`(→ `org.springframework.beans.factory.annotation.Value`, 이대로면 컴파일 에러) / 🔴 properties 값 끝의 `.`(`matzip-uploads.`) 제거 / 💅 `private`. 작성 중: `Files.createDirectories(@Value )` → `Path.of(imagePath)`. (2026-11-22) 교육생 요청으로 단계 A 명세를 진행 상황 체크리스트와 함께 다시 제시 (import·`private` 수정 확인, 남은 것: Local ②~⑤, Fake, ReviewServiceImpl 주입, 충돌 확인) ← 개념 질문 제시 (2026-11-22, 튜터가 교안 [Framework - DI] 4장 Step 1~3·8장, [Spring Bean 등록 방법] 11장 `@Primary`·`@Profile` 확인)
  - `LocalImageStorage`(디스크 저장, UUID 파일명) / `FakeImageStorage`(저장 안 하고 이름만 반환)
  - 같은 타입 빈 2개 → `NoUniqueBeanDefinitionException` 확인 → `@Primary` 또는 `@Profile`로 교체
- [x] 5-2 🔍 ✅ (2026-11-22, 5-2c 브라우저 확인: 사진 없이 수정해도 원래 사진 유지 = M3에서 미룬 버그 해결. 확인 Q(hidden으로 원래 이름?)는 답 없이 넘어가 튜터 설명: hidden 값은 F12로 바꿀 수 있음 → 남의 사진 파일명을 내 리뷰에 연결하거나 엉뚱한 값 저장 가능 → "누구의/무엇의 원본"은 폼이 아니라 DB에서 — M3 작성자 mno와 같은 원칙) — (2026-11-22 5-2a 2차 리뷰) ✅ properties 접두사 수정, 업로드 성공: `~/matzip-uploads/5857157e-...png`(1.1MB → 기본 1MB를 넘었는데 저장됨 = `max-file-size` 설정 효과), catch마다 return → 컴파일 OK. 🔴 catch의 `return "review/list"` = redirect가 아닌 **뷰 이름(forward)** → flash는 redirect 때만 전달되므로 메시지 안 보임 + list.jsp에 필요한 목록 데이터 없음 → `redirect:/review/write` / 🟡 flash 키 `error` → M3에서 통일한 `msg` + write.jsp에 `<c:if>` 표시 / 🟡 `UncheckedIOException` 메시지(`이미지 저장 실패: uuid.png`)는 내부 정보 → 사용자용 문구 + 상세는 log / 💅 `int rno = 0` 초기화는 확정 대입 보호를 끔 → catch가 모두 return하니 `int rno;`로도 충분(또는 try 안으로). → **교육생 요청으로 튜터가 수정**: catch 두 곳 `return "redirect:/review/write"` + flash 키 `msg`, `UncheckedIOException`은 `log.error` + 사용자용 문구, `IllegalArgumentException`은 `e.getMessage()` 그대로, `int rno;`(초기값 제거), write.jsp 상단에 `<c:if test="${not empty msg}">`(빨간색). 컴파일 OK. → **5-2a ✅ (2026-11-22, 교육생 브라우저 확인: `.txt` → 폼 + 메시지, 사진 없이 → NULL, 업로드 → image_name = UUID)**. 5-2b 요구사항 제시(`config/WebConfig implements WebMvcConfigurer` + `addResourceHandlers("/upload/**")` + `Path.of(...).toUri()`, detail.jsp `<c:if>` + `<img>`) → **교육생 요청으로 튜터가 작성**: `WebConfig`(`@Configuration`, `@Value("${app.upload.path}")`, `toUri()` + 끝 `/` 보정, 매핑 로그), detail.jsp 표 아래 `<c:if test="${not empty review.imageName}">` + `<img width=300 alt>`. resultMap에 `image_name → imageName` 이미 있음(M2). 컴파일 OK. → **5-2b ✅ (2026-11-22, 교육생 브라우저 확인: 사진 잘 보임)**. Q1·Q2는 답 없이 넘어가 튜터가 설명: Q1 끝 `/` 없으면 `matzip-uploads` + `abc.png` = `matzip-uploadsabc.png` 같은 엉뚱한 경로(또는 폴더가 아니라 파일로 해석) → 404 / Q2 사진 요청은 ResourceHttpRequestHandler가 직접 응답, Controller·Service를 안 거침 → `execution(* ..service.*.*(..))`에 안 걸려 시간 로그 없음. 5-2c(수정 시 image_name null 덮어쓰기) 설명·요구사항 제시 → **교육생 요청으로 튜터가 작성**: Service `updateReview(mno, review, image)` — `checkReviewMno` 반환값(DB 원본)을 받아 새 저장명이 없으면 원본 `imageName` 유지(SQL은 그대로), 커스텀 예외 `InvalidImageException extends IllegalArgumentException`(LocalImageStorage가 던짐) → edit POST에서 **하위 타입 먼저** catch(→ 수정 폼) / `UncheckedIOException`(→ 수정 폼) / `IllegalArgumentException`(찾을 수 없음 → 목록) / Forbidden, write POST도 `InvalidImageException`으로, edit.jsp `enctype` + 현재 사진 미리보기 + 파일 입력 + msg. 전체 테스트 22개 중 21 통과·1 Skipped. 남은 것: 브라우저 확인 3가지 + 확인 질문(hidden으로 원래 이름 보내면 문제?) 답. (5-2a 1차 리뷰, 컴파일 OK) ✅ `enctype`, `name="image"`(DTO 필드명과 다르게), `accept`, `@RequestParam(required=false) MultipartFile image`, Service 시그니처(인터페이스·구현), save → setImageName → insert(if 없이 null 그대로), insert SQL에 `#{imageName}` 이미 있음. 🔴 properties `max-request-size = 50MB` 접두사 없음 → 모르는 키라 **에러 없이 무시**(기본 10MB 유지) → `spring.servlet.multipart.max-request-size` / 🟡(🌟) 이미지 아닌 파일 → `IllegalArgumentException` 미처리 → 500 화면 / 💅 `=` 앞뒤 공백은 허용되지만 파일 안 다른 줄과 통일. ← 교안 MVC pt.2 Part 4 설명 + 확인 Q 3개(2026-11-22), 5-2a 요구사항 제시(multipart 크기 설정, write.jsp `enctype`·`<input type=file name=image accept>`, Controller `@RequestParam(required=false) MultipartFile image`, Service `writeReview(review, image)`에서 `save` → `setImageName` → insert, 이미지 아닌 파일 → `IllegalArgumentException` 처리, DB·폴더 확인). 리뷰 작성 시 사진 업로드(`MultipartFile`) + `addResourceHandlers`로 화면 표시 + (M3에서 미룸) 수정 시 `image_name` null 덮어쓰기 해결
- [x] 5-3 👀 ✅ (2026-11-22, 교육생 브라우저 확인: 남의 리뷰 삭제 → 403 페이지, 없는 주소 → 404 페이지) ← 교안 MVC pt.2 Part 3 설명 + 확인 Q + 짧은 가이드 제시 (2026-11-22). `MvcExceptionHandler`(config 패키지) 1차 리뷰: ✅ 클래스 애너테이션·import·핸들러 2개의 `@ExceptionHandler`+`@ResponseStatus`+`ModelAndView` 반환. 🔴 파라미터(예외 객체) 없음, `return null`(빈 응답), ②에 `log.error` 없음 → **교육생 요청으로 튜터가 완성**: ① `handleForbidden(ForbiddenException e)` `log.warn` + `error/403` + `msg` ② `handleException(Exception e)` `log.error(.., e)` + `error/500` + 사용자용 고정 문구(내부 메시지 노출 X). 컴파일 OK. → **교육생 요청으로 튜터가 에러 JSP 3개 작성**(taglib + root, 403: 안내 + `${msg}` + 목록 링크 / 404: BasicErrorController의 `${path}`를 `<c:out>`으로 이스케이프 + 메인 링크 / 500: 고정 문구 `${msg}`만, 예외 정보 미노출). → **교육생 요청으로 튜터가 삭제 POST의 `catch (ForbiddenException e)` 제거**(이유 주석, `IllegalArgumentException` catch는 유지 → 없는 리뷰는 목록 + msg), 컴파일 OK. 수정 폼·수정 저장의 Forbidden catch 2곳은 그대로(상세 + msg). 남은 것: 브라우저 확인(남의 글 삭제 → 403, 없는 주소 → 404). `@ControllerAdvice` + `@ExceptionHandler`: 권한 예외 → 403 페이지, 그 외 → 500, `error/404.jsp`
- [x] 5-4 👀 ✅ (2026-11-22, **교육생 요청으로 튜터가 `ReviewControllerTest` 작성**: `@WebMvcTest(ReviewController.class)` + `MockMvc` + `@MockitoBean ReviewService` / ① `doThrow(ForbiddenException).when(reviewService).deleteReview(1, 2)` + `sessionAttr("loginUser")` → `status().isForbidden()`, `view().name("error/403")`, `model().attribute("msg", ...)` = Controller + Advice 함께 검증 ② 비로그인 `POST /review/write` → `redirectedUrl("/member/login")` + `verify(reviewService, never()).writeReview(any(), any())`. 2개 🟢, 전체 24개 중 23 통과·1 Skipped. DBConfig의 `@MapperScan`은 slice에서 제외돼 문제 없음) ← 교안 MVC pt.2 Part 1 설명 + 확인 Q + 가이드(삭제 남의 글 → 403 / 비로그인 작성 → 로그인 redirect) 제시 (2026-11-22). Boot 4 import `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`(샘플 FW_05 확인). `@WebMvcTest` + `MockMvc` + `@MockitoBean`으로 리뷰 Controller 테스트 1~2개
- [x] 셀프 체크 ✅ (2026-11-22, 두 문제 모두 "모르겠어" → 튜터 설명으로 정리): `ReviewService`는 `ImageStorage` 구현체가 바뀌어도 왜 코드를 고칠 필요가 없을까? / 404는 왜 `@ControllerAdvice`가 아니라 BasicErrorController가 처리할까?
- [x] 완료 기준 ✅: 사진 있는 리뷰가 화면에 보이고, `@Profile`을 바꾸면 `FakeImageStorage`로 동작. 남의 리뷰 삭제 시 403 페이지, MockMvc 테스트 통과

### 📌 다음 세션 시작점

**맛집 노트 M1~M5 전체 완료 ✅ (2026-11-22)** → (2026-11-22) 교육생 결정으로 **M6 Interceptor, M7 REST API 추가** (PLAN.md 참고). 다음 세션: M6 시작 — 튜터가 Notion [Interceptor] 교안을 먼저 설명(M5부터의 방식) → 확인 질문 → `LoginCheckInterceptor` 요구사항. 전체 테스트 24개(23 통과, 1 Skipped = M4 롤백 실험용 `@Disabled`).
- 선택 과제(원하면): ① M2·M3에서 미룬 `@MybatisTest` + `@Mapper` 실험 ② 로그인 검사 5곳을 `HandlerInterceptor`로 모으기(`WebConfig.addInterceptors`) ③ 수정 폼·수정 저장의 `catch (ForbiddenException)` 정리(Advice로 일원화) ④ 고아 사진 파일 정리(수정·삭제 시 옛 파일 삭제) ⑤ 셀프 체크 다시 풀어 보기(M4·M5)
- 환경 메모: `spring.profiles.active=local`(업로드는 `~/matzip-uploads`), 명령줄 Maven은 `JAVA_HOME=C:/Users/woook/.jdks/ms-25.0.5.0.2`

---

## M6. Interceptor — ✅ 완료 (2026-11-24 · 11-22 보류 → 11-23 재개) · [Notion](https://app.notion.com/p/4226412b0acd8190b882faa5995e9911)

### ✅ 한 일

- (2026-11-24) **브라우저 확인 5가지 통과**(교육생 확인) → **M6 완료**. PLAN 체크, Notion 업로드
- (2026-11-23) 교육생 요청으로 M6 재개. 로컬이 원격보다 11커밋 뒤처져 있어 M3 수정 초안을 `git stash`("M3 edit draft (superseded by origin)")로 보관 후 `git pull` → 최신 상태에서 6-1부터 다시 시작
- (2026-11-24) **6-3 `ReviewController` 정리 → 리뷰 통과**: 5곳 `if (loginUser == null)` 삭제, 작성 GET은 `HttpSession` 파라미터·꺼내는 줄까지 삭제(`reviewForm()`), 나머지 4곳은 mno용 꺼내는 줄 유지. 6-1 💅 로그 문구 + `{}` 완료. 전체 테스트 28개(1 Skipped) 🟢, `ReviewControllerTest` ② 테스트 수정 없이 통과 = 이제 Interceptor가 막음. 💅 `Ctrl+Shift+F` 포맷터가 99~100행 주석을 둘로 쪼갬
- (2026-11-24) **6-2 `WebConfig` 등록 → 리뷰 통과**: `private final LoginCheckInterceptor` + `@RequiredArgsConstructor`(`@Value` 필드는 non-final이라 생성자 대상 아님), `addInterceptors` → `addPathPatterns("/review/write", "/review/*/edit", "/review/*/delete")` = `ReviewController` 매핑(60·70·100·120·142행)과 정확히 일치, 목록·상세 제외. 6-1 💅 import 정리 완료(로그 문구는 아직). 전체 테스트 28개 중 `MemberDaoTest.selectByEmailTest` 1개 Error(아래 🛠️, M6와 무관)
- (2026-11-24) **6-1 `LoginCheckInterceptor` 작성 → 1차 리뷰 통과**: 명세 8개 모두 충족, 지난번 실수 3개(세션 null만 검사·`/Member` 대문자·`super.preHandle`) 모두 해결. 💅 안 쓰는 import 3줄, 로그 형식만 남음
- (2026-11-23) 교육생 요청으로 **개념 설명부터 다시**: 왜(중복 5곳) → 요청 흐름 속 위치 → 메서드 3개 → `preHandle` true/false + 직접 응답 → 등록(`addInterceptors`) + 경로 패턴 → Filter·AOP·Service 검사와의 역할 구분 → 확인 Q 3개 (교육생: 질문은 건너뛰고 바로 작성 시작 → 6-1~6-3 명세 제시)

### 📚 배운 개념

- **Interceptor = Controller 앞 검문소**: 중복된 로그인 검사(횡단 관심사)를 한 곳에 모으고 `addPathPatterns`로 세울 주소만 정함. DispatcherServlet이 직접 호출(`preHandle` → Controller → `postHandle` → View → `afterCompletion`). `preHandle` false면 응답을 **직접** 만들어야 함(redirect)
- **세션**: `getSession(false)`는 없으면 null(만들지 않음) → null 검사 먼저(`||` short-circuit). 세션이 있다 ≠ 로그인 → `loginUser`까지 확인. 세션은 브라우저마다 하나(`JSESSIONID`), Interceptor 빈은 싱글톤(필드에 사용자 정보 X)
- **`WebMvcConfigurer`**: 콜백 인터페이스(`default` 메서드). 빈이기만 하면 MVC가 `List`로 전부 받아 호출 → 여러 개면 누적. `@EnableWebMvc` 붙이지 않기
- **반복 가능한 테스트**: 테스트가 데이터를 직접 만들고(Given) `@Transactional` rollback, AUTO_INCREMENT는 `getMno()`와 비교

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| ① `preHandle`이 redirect 없이 false만 반환하면? | 빈 페이지로 이동한다 | ⭕ 거의 정답. 정확히는 "이동"이 아니라 **주소는 그대로, 내용 없는 200 응답**(Controller도 안 돌고 아무도 응답을 안 씀) → 그래서 막을 때는 `sendRedirect` 등으로 응답을 **직접** 만들어야 함 |
| ② 왜 `/review/**`가 아니라 세 경로만? | 다른 경로는 로그인이 필요 없는 서비스라서 | ⭕ 정답. 목록·상세는 비로그인도 봐야 함. 보충: 트레이드오프 — 새 로그인 필요 기능을 추가하면 경로도 추가해야 함(잊으면 무방비). 대안: `/review/**` + `excludePathPatterns("/review/list", ...)` |
| ③ 6-3에서 `loginUser` 꺼내는 줄은 왜 남기나? | 로그인 정보를 서비스에 넘겨야 해서 | ⭕ 정답. 보충: 작성자 mno는 폼이 아니라 **세션에서**(M3 hidden 사칭 방지), Service 작성자 검사에 씀. Interceptor는 "있나?"만 보고 값을 넘겨주지 않음. Interceptor가 null이 아님을 보장하므로 검사 없이 꺼내도 안전 |
| ④-a 조건 순서를 바꾸면? | 모르겠어 | 설명함: 세션 없는 첫 방문자 → `null.getAttribute()` → **NPE → 500**. `\|\|`는 왼쪽이 true면 오른쪽을 실행하지 않음(short-circuit) → null 검사가 앞이어야 보호막 |
| ④-b `@Transactional` 빼고 두 번 실행하면? | 모르겠어 | 설명함: 1회차 insert가 **커밋**돼 DB에 남음 → 2회차 같은 이메일 insert → `email UNIQUE` 위반 `DuplicateKeyException` → 실패. 테스트 쓰레기 데이터도 남음. rollback = **몇 번 돌려도 같은 결과**(반복 가능한 테스트) |
| ④-c `ImageStorage` 2개는 에러, `WebMvcConfigurer` 2개는 정상인 이유 한 문장 | 모르겠어 | 설명함: "받는 쪽이 **하나**를 원하면 고를 수 없어 에러, **전부(List)**를 원하면 다 주면 되니 정상" |

### 🛠️ 트러블슈팅

- (2026-11-24) 6-2 후 전체 테스트: `MemberDaoTest.selectByEmailTest:59` NPE(`m1` is null). 원인은 Interceptor가 아니라 **DB 데이터**: 현재 `matzip.member`에 mno 1(`woook43`)·24(test)만 있고 테스트가 기대하는 `kim@matzip.com`(mno=1, `schema.sql` 32행 테스트 데이터)이 없음. 교훈: **DB에 이미 있는 데이터에 기대는 테스트는 환경이 바뀌면 깨진다** → 테스트 안에서 insert 후 조회하는 방식이 안전(`@Transactional` rollback). 처리 방법은 교육생이 결정 → ② 선택, 튜터가 Given-When-Then으로 고쳐 작성(교육생 요청) → 🟢

### ❓ 내가 한 질문

- **(2026-11-22) Interceptor가 뭔지부터 설명해 줄래?**
  → "Controller 앞에 서 있는 **검문소**". DispatcherServlet이 요청에 맞는 Controller 메서드를 찾은 뒤, **부르기 직전**(`preHandle`)과 끝난 뒤(`postHandle`·`afterCompletion`)에 먼저 들르는 Spring 객체. 통과(`true`)면 Controller로, 막으면(`false`) Controller는 실행조차 안 됨. 왜 필요? 지금 Controller 5곳에 같은 "로그인 했나?" 코드가 복사돼 있음(횡단 관심사) → 검문소 하나에 모으고 어느 주소에 세울지(`addPathPatterns`)만 정하면 됨. 비교: Servlet Filter(같은 아이디어, 하지만 Spring 바깥·DispatcherServlet 앞) / AOP(빈 메서드 단위, HTTP 모름) / `@ControllerAdvice`(Controller가 **던진 예외** 처리 = 나간 뒤) vs Interceptor(Controller **들어가기 전** 검사). 등록은 `WebConfig.addInterceptors`
- **(2026-11-22) Interceptor도 AOP 느낌인가?**
  → **생각(목적)은 같다, 동작 방식은 다르다.** 공통: 횡단 관심사를 한 곳에 모으고 대상 코드는 손대지 않음 = AOP의 "관점" 아이디어(교안 AOP 1장 호텔 팻말 비유). 차이: Spring AOP는 **프록시**가 빈 메서드 호출을 가로챔(Pointcut = 메서드 시그니처, HTTP 모름) / Interceptor는 프록시 없이 **DispatcherServlet이 직접** 등록된 목록을 순서대로 호출(HandlerExecutionChain, 대상 = URL 패턴, request·response·handler 사용). 그래서 Interceptor는 Controller 앞에만, AOP는 아무 빈에나. `afterCompletion`은 `@After`, `preHandle`의 false는 `@Before`에서 예외로 막는 것과 비슷
- **(2026-11-24) `request.getSession(false)`의 false는 무슨 의미?**
  → 인자 `create`는 "세션이 없으면 새로 만들까?"라는 뜻. `getSession()` = `getSession(true)`: 없으면 **새 세션 생성**(+ `JSESSIONID` 쿠키 발급) / `getSession(false)`: 있으면 그 세션, 없으면 **null 반환, 만들지 않음**. Interceptor는 "로그인 했나?"를 **확인만** 하는 곳 → 비로그인 방문자마다 빈 세션을 만들면 서버 메모리 낭비이고 의미도 없음 → false. 대신 null이 올 수 있으므로 `session == null`을 **먼저** 검사(`||` short-circuit, 순서를 바꾸면 NPE). 다만 이 앱은 JSP가 기본으로 세션을 만들어서 비로그인이어도 세션이 있을 수 있음 → `loginUser` 속성까지 확인해야 함(지난번 실수). 대비: 로그인 처리(`MemberController`)는 `loginUser`를 **저장**해야 하므로 세션을 만드는 쪽이 맞음. 참고로 Controller 파라미터에 `HttpSession`을 받으면 Spring은 `getSession()`(true)으로 꺼내 준다
- **(2026-11-24) 여러 사람이 접속하는데 `session.getAttribute("loginUser")`에 여러 사람의 로그인 정보가 다 들어 있는 것 아닌가?**
  → 아니다. **세션은 사람(브라우저)마다 하나씩** 따로 있다. 비유: 옷 보관소. 서버(Tomcat)는 `세션ID → 세션 객체` 표를 들고 있고, 각 세션 객체 안에 **그 사람 전용** 속성 보관함이 있음. 첫 접속 때 세션을 만들며 `JSESSIONID` 쿠키(번호표)를 브라우저에 줌 → 이후 요청마다 브라우저가 번호표를 같이 보냄 → `request.getSession(false)`는 **이 요청의 번호표에 맞는 세션 하나**만 찾아 줌 → 그 안의 `loginUser` = 지금 요청한 사람 것. 그래서 키 이름(`"loginUser"`)은 모두 같아도 값은 사람마다 다름. 모두가 공유하는 저장소는 **application 스코프**(`ServletContext`, Servlet/JSP 4대 스코프 복습: page·request·session·application). 확인 방법: 일반 창에서 로그인 + 시크릿 창에서 같은 주소 → 시크릿 창은 비로그인(쿠키가 다름 = 세션이 다름). 주의: 반대로 **Interceptor 빈은 싱글톤이라 모든 사람이 공유** → 사용자 정보를 Interceptor **필드**에 저장하면 진짜로 섞임. 사용자 정보는 지역 변수·세션에
- **(2026-11-24) `WebMvcConfigurer`는 어떤 객체인가?**
  → 객체가 아니라 **인터페이스**(설정용 콜백). 메서드가 전부 `default`(빈 구현)라 필요한 것만 오버라이드. Boot의 MVC 자동 설정(`WebMvcAutoConfiguration` → `DelegatingWebMvcConfiguration`)이 앱 시작 때 **이 인터페이스를 구현한 빈을 모두 찾아** 각 메서드를 호출하며 등록부(`registry`)를 넘겨줌 → 우리는 그 등록부에 "덧붙이기"만 함(IoC: 내가 부르는 게 아니라 Spring이 부름). 그래서 `WebConfig`는 `@Configuration`(빈) + `implements WebMvcConfigurer`. M5에서 쓴 `addResourceHandlers`, 이번 `addInterceptors` 외에 `addViewControllers`·`addCorsMappings`·`addFormatters` 등. 주의: `@EnableWebMvc`를 붙이면 Boot 자동 설정이 꺼져 JSP·정적 리소스 설정을 직접 다 해야 함 → 붙이지 않는다
- **(2026-11-24) `WebMvcConfigurer`를 구현한 클래스는 따로 등록 안 해도 되나?**
  → "MVC에 따로 알려 주는 등록"은 필요 없다. 조건은 딱 하나: **빈이어야 함**. `@Configuration`은 안에 `@Component`를 품은 애너테이션 → `MatzipNoteApplication`의 `@SpringBootApplication`(= `@ComponentScan`)이 `com.study.matzip` 하위를 스캔하며 빈으로 등록 → MVC 자동 설정이 "`WebMvcConfigurer` 타입 빈 전부"를 주입받아 메서드 호출. 즉 등록은 **컴포넌트 스캔이 대신** 해 줌(M1·M5 DI와 같은 원리). 안 되는 경우: 애너테이션을 빼거나, 기본 패키지 **바깥**에 두면 스캔 대상이 아니라 설정이 조용히 무시됨(에러 없음!). 용어: 인터페이스는 상속(`extends`)이 아니라 **구현**(`implements`). 실험 제안: `@Configuration`을 잠깐 주석 처리 → 시작 로그의 "업로드 폴더 매핑" 줄이 사라지고 사진이 안 보임
- **(2026-11-24) `WebConfig1`, `WebConfig2` 두 개를 만들면?**
  → **둘 다 적용된다(에러 없음).** MVC 자동 설정은 `WebMvcConfigurer`를 1개가 아니라 **`List`로 전부** 주입받아(`WebMvcConfigurerComposite`) 각각의 메서드를 차례로 호출 → 같은 등록부에 **누적**. M5 `ImageStorage` 빈 2개 → `NoUniqueBeanDefinitionException`과 비교: 그때는 **한 개**를 달라고 했고, 이번엔 **전부** 달라고 하니 여러 개가 정상. 사실 이미 여러 개다: Boot 자체도 내부에 `WebMvcConfigurer`(JSP ViewResolver·정적 리소스 기본값)를 갖고 있고 우리 `WebConfig`가 거기 덧붙는 것. 주의: ① 둘 다 Interceptor를 등록하면 **실행 순서**가 클래스 순서에 좌우됨 → 순서가 중요하면 `@Order` 또는 등록 시 `.order()` ② 같은 경로를 두 곳에서 설정하면 어느 쪽이 이길지 헷갈림 → 역할별로 나누되 겹치지 않게 ③ 다른 패키지라도 **클래스 이름이 같으면** 빈 이름 충돌(`ConflictingBeanDefinitionException`). 실무에선 `WebConfig`(리소스) / `InterceptorConfig`처럼 나누기도 함. 맛집 노트는 하나로 충분
- **(2026-11-24) Interceptor는 DispatcherServlet과 Controller 사이에서 작동하죠?**
  → ⭕ 위치는 맞다. 정확히는 둘 사이에 **따로 끼어 있는 층이 아니라 DispatcherServlet이 직접 호출**(Filter는 Tomcat이 DispatcherServlet **앞**에서 호출). 흐름: 요청 → Filter → DispatcherServlet → HandlerMapping(어느 Controller 메서드인지 + 걸린 Interceptor 목록 = HandlerExecutionChain) → **`preHandle`** → HandlerAdapter → Controller → **`postHandle`** → View(JSP) 렌더링 → **`afterCompletion`**(예외가 나도 호출). 그래서 Interceptor는 ① 어느 Controller 메서드가 불릴지 안다(`Object handler` 파라미터) ② Spring 안이라 빈 주입 가능 ③ `preHandle`에서 던진 예외도 DispatcherServlet의 예외 처리 → `@ControllerAdvice`가 받을 수 있음. Filter는 셋 다 안 됨(DispatcherServlet 밖)

### ⏭️ 남은 일

- [x] 개념 설명 다시 (2026-11-23) — 확인 Q 3개는 교육생이 건너뜀 → 리뷰 때 셀프 체크로 물어보기
- [x] **6-1 🔍 `config/LoginCheckInterceptor`** (2026-11-24 1차 리뷰 통과, 컴파일 OK) — 💅 남은 정리 2개: 안 쓰는 import 3줄(`Nullable`·`ModelAndView`·`Member`, `Ctrl+Shift+O`) / 로그를 `{}` 자리표시자 + 설명 문구로
  - 명세: ① 빈 등록 애너테이션 ② `@Slf4j` ③ `preHandle`만 오버라이드(jakarta import) ④ `getSession(false)` ⑤ 세션 null **||** `loginUser` 속성 null (순서 = short-circuit) ⑥ 막을 때 로그(`getRequestURI()`) → `response.sendRedirect` → `return false` ⑦ 주소 = `getContextPath()` + `/member/login`(소문자) ⑧ 통과 `return true`
  - 지난번(11-22) 실수: `session == null`만 검사(JSP가 세션을 기본 생성 → 항상 통과), `/Member` 대문자, 자동 생성 `super.preHandle` 줄
- [x] **(끼어든 일) `MemberDaoTest.selectByEmailTest` 고치기** — ✅ 2026-11-24 **교육생 요청으로 튜터가 작성**, 전체 28개(1 Skipped) 초록, DB에 테스트 이메일 안 남음(rollback 확인). 💅 32·38행 `Member.builder()`로 교육생이 정리 완료. ← 교육생 선택 ② "테스트가 직접 insert 후 조회" (2026-11-24 가이드 제시)
  - 가이드: Given(테스트 전용 이메일로 `Member` 만들어 `insert`) → When(`selectByEmail(같은 이메일)`) → Then(`assertNotNull`, `mno`는 **숫자 1이 아니라 insert 후 채워진 `getMno()`와 비교**(`useGeneratedKeys`), email·name 비교) + 없는 이메일 → `assertNull`. 클래스 `@Transactional`이라 rollback. 💅 `new Member().builder()` → `Member.builder()`(static)
- [x] 6-2 🔍 (2026-11-24 리뷰 통과) `WebConfig`에 생성자 주입(`final` + `@RequiredArgsConstructor`, `@Value` 필드는 그대로) + `addInterceptors` → `addPathPatterns("/review/write", "/review/*/edit", "/review/*/delete")` (`/review/**` 전체 X: 목록·상세는 비로그인도 봄, `..` 쓰지 않기)
- [x] 6-3 🔍 (2026-11-24 리뷰 통과) `ReviewController` 5곳(작성 GET 62·POST 76, 삭제 102, 수정 GET 122·POST 149행)의 `if (loginUser == null)` 블록 삭제. `loginUser` 꺼내는 줄은 mno 때문에 유지, 단 작성 GET은 꺼내는 줄·`HttpSession` 파라미터까지 정리
- [x] (2026-11-24) 확인: 전체 JUnit 통과(`ReviewControllerTest` ② `write_notLoggedIn_redirectToLogin` 수정 없이 통과해야 함) + 브라우저 5가지(비로그인 목록·상세 보임 / 비로그인 `/review/write`·`/review/1/edit` → 로그인 화면 + 로그 / 로그인 후 작성·수정·삭제 정상 / test 계정 남의 글 삭제 → 여전히 Service가 차단)
- [x] 셀프 체크 (2026-11-24 ①②③ 정답, ④ 설명) ① `preHandle`이 false만 반환하면? (빈 화면 → 응답 직접) ② 어느 URL에 걸고 왜 `/review/**`가 아닌가? ③ 꺼내는 줄은 왜 남기나? (작성자 mno)
- [x] M6 완료 → PLAN 체크 + Notion [`M6. Interceptor`](https://app.notion.com/p/4226412b0acd8190b882faa5995e9911) 업로드 + 챕터 제목에 링크 (2026-11-24)
- [ ] (선택) 👀 `postHandle`·`afterCompletion` 활용, 여러 Interceptor 순서 / `handler` 로그 찍어 보기 / 💅 `ReviewController` 99~100행 쪼개진 주석

### 📌 다음 세션 시작점

**M6 완료 ✅ (2026-11-24) → 맛집 노트 M1~M7 전체 완료.** (2026-11-24) 새 샘플 + Notion 교안(Interceptor·REST API) 기반으로 **M8 Interceptor 심화 → M9 REST API 심화** 계획 추가(`PLAN.md`). Security·JWT·AI는 교안 대기 ⏸️. ~~다음: M8 8-1 `LoggingInterceptor`부터~~ → (2026-11-24 갱신) Security·JWT 교안 추가로 M11~M13 계획, 교육생 요청으로 **M8 예외 처리 다시 보기**를 끼워 넣고 이후 번호를 하나씩 밀었다(Interceptor 심화 = M9). **다음: 맨 아래 M8 챕터 📌**
- 현재 코드 상태: 로그인 검사는 Interceptor 한 곳에만. Controller 검사 코드 없음. 전체 테스트 28개(1 Skipped) 🟢
- 커밋 여부는 교육생에게 확인 중
- `MemberDaoTest.selectByEmailTest` 해결(직접 insert 후 조회) → 전체 테스트 28개(1 Skipped) 통과
- STS 팁 안내함: `New > Class`의 Interfaces `Add...`로 `HandlerInterceptor`, 클래스 안 `pre` + `Ctrl+Space`로 `preHandle` 오버라이드
- git: M3 수정 초안(원격 완성본으로 대체됨)은 `git stash`의 "M3 edit draft (superseded by origin)"에 보관 — 필요 없으면 `git stash drop`
- 테스트 계정: `test@gmail.com`(mno=24)

#### (지난) 2026-11-22 보류 시점 기록
**M6 보류 (2026-11-22)**: 교육생이 "Interceptor 파트는 넘어가겠다"고 결정. 개념 설명(검문소 비유, AOP와 비교)까지 완료, 구현은 1차 리뷰에서 멈춤. 이후 교육생 요청으로 `LoginCheckInterceptor.java` 삭제, `WebConfig` M5 상태로 복구. 1차 리뷰 내용: ✅ `@Component`·`preHandle`만·jakarta import·`getSession(false)`·`getContextPath()` + redirect + `return false` / 🔴 `session == null`만 검사 / 🔴 `/Member/login` 대문자 / WebConfig `"/review/.."`(Pointcut 문법 → 아무 주소에도 안 걸림)

---

## M7. REST API — ✅ 완료 (2026-11-22) · [Notion](https://app.notion.com/p/4206412b0acd8132a470d0ea33650126)

### ✅ 한 일

- 7-1 `restcontroller/ReviewRestController`(교육생 작성): `GET /api/review/{rno}` → 200, `POST /api/review`(`@RequestBody`, 세션 확인 401, 작성자 mno는 세션) → 201 + 저장된 리뷰. `/review` → `/api/review`로 주소 충돌(`Ambiguous mapping`) 해결
- 7-2 `config/RestExceptionHandler`(클래스 부분 교육생, 메서드 튜터): 404·500 `ProblemDetail`
- 7-3 `ReviewRestControllerTest`(튜터) 4개 → Jackson 3 역직렬화 버그 발견·수정

### 📚 배운 개념

- **REST API (교안 REST API 7·9·11·13·14·16장)**: 화면 대신 데이터(JSON), URL = 자원(명사·복수형), HTTP 메서드 = 행위, "화면·세션 이야기 하지 말자". `@RestController` = `@Controller` + `@ResponseBody`(객체 → Jackson → JSON). `@RequestBody`(JSON body → 객체) ↔ `@ModelAttribute`(폼): Content-Type과 짝(틀리면 필드 null 또는 415). `ResponseEntity`로 상태 코드(ok 200, CREATED 201, UNAUTHORIZED 401)
- **API 에러**: `@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`, `basePackageClasses`(그 클래스의 패키지 전체, 문자열보다 안전) + `@Order(HIGHEST_PRECEDENCE)`, 반환 `ProblemDetail`(RFC 7807/9457: type·title·status·detail·instance, Content-Type `application/problem+json`, status가 응답 코드). `basePackages`는 이름 앞부분 일치 → 하위 패키지 포함 → API는 형제 패키지 `restcontroller`
- **Advice 없이 예외가 나면**: Tomcat → `/error` → BasicErrorController → 브라우저(Accept: text/html)는 `error/500.jsp`, JSON 클라이언트는 기본 JSON(500) — 둘 다 원하는 결과 아님
- **`@ExceptionHandler` 동작**: `@Component`를 품은 Advice가 스캔으로 빈 등록 → `ExceptionHandlerExceptionResolver`가 시작 시 목록화 → 예외 시 범위 + 가장 가까운 예외 타입으로 골라 Spring이 호출 (Interceptor와 달리 별도 등록 불필요)
- **Jackson 3(Boot 4) 역직렬화**: `@AllArgsConstructor` + `-parameters` → 생성자 기반 생성 → JSON에 없는 기본형(int)은 null → `FAIL_ON_NULL_FOR_PRIMITIVES` 실패. GET(직렬화)은 무관, POST(역직렬화)만. 테스트로만 발견 가능했음(브라우저는 GET만)

### 🙋 내 답변과 피드백

| 질문 | 내 답 | 피드백 |
|---|---|---|
| M7 셀프 체크: 화면용 `@ControllerAdvice`와 API용 `@RestControllerAdvice`를 왜 나눌까? | ("다 했어요" — 답 없이 마무리) | 설명: 같은 예외라도 **받는 쪽이 원하는 형식이 다름**. 화면(브라우저)은 에러 **페이지**(HTML, `ModelAndView`), API(앱·JS)는 에러 **JSON**(`ProblemDetail`). 하나로 섞으면 API에 HTML이 가거나 화면에 JSON이 감 → 오늘 본 `/api/review/9999` → `500.jsp`. 그래서 패키지(`controller` / `restcontroller`)로 범위를 나누고 각자 다른 Advice가 담당 |
| M7 Q. `ReviewRestController`를 `controller.api`(하위 패키지)에 만들면? | 모르겠어 | 설명: `basePackages`는 **하위 패키지까지** 포함(M4 Pointcut의 `..`과 같은 개념) → 화면용 `MvcExceptionHandler`도 API Controller를 담당하게 됨 → 두 Advice가 동시에 해당, 화면용이 먼저 잡으면 API인데 **HTML 에러 페이지**(`error/500`)가 나감(교안 12장 "에러가 HTML로?"). 해결: 형제 패키지 `com.study.matzip.restcontroller`에 두고 `basePackageClasses`로 범위 분리(+ 필요하면 `@Order(Ordered.HIGHEST_PRECEDENCE)`) |

### 🛠️ 트러블슈팅

- **(2026-11-22) `POST /api/review`가 항상 500: `HttpMessageNotReadableException: JSON parse error: Cannot map \`null\` into type \`int\``** (튜터가 작성한 `ReviewRestControllerTest`가 발견)
  - 원인: Boot 4는 **Jackson 3**(`tools.jackson`). `Review`에 Lombok `@AllArgsConstructor`가 있고 `-parameters`로 파라미터 이름이 남아 있어서, Jackson이 setter 대신 **모든 필드를 받는 생성자**로 객체를 만듦 → JSON에 없는 `rno`(int) 자리에 null → 기본 설정 `FAIL_ON_NULL_FOR_PRIMITIVES`(true)로 실패. 그 예외를 `RestExceptionHandler`의 `Exception` 핸들러가 500으로 바꿈(원래 의미는 400)
  - GET 상세(직렬화: 객체 → JSON)는 문제없음, POST(역직렬화: JSON → 객체)만 실패
  - 해결(교육생 선택 A, 튜터 적용): `application.properties`에 `spring.jackson.deserialization.fail-on-null-for-primitives=false` → 없는 int는 0. 대안 B(`int`→`Integer`), C(테스트 JSON만 맞추기, 버그 은폐라 ❌)

- **(2026-11-22) `Ambiguous mapping. Cannot map 'reviewRestController' method ... There is already 'reviewController' bean method`** → 두 Controller가 같은 HTTP 메서드 + 같은 URL(`GET /review/{rno}`)을 매핑. HandlerMapping이 하나를 고를 수 없어 **앱 시작 시점에 실패**(빈 2개 `NoUnique`와 같은 종류의 "모호함"). API는 `/api/...`로 주소 공간을 분리

### ❓ 내가 한 질문

- **(2026-11-22) 예시 힌트 주세요** → 빈칸(`___`) 뼈대로 제공: ReviewRestController(클래스 애너테이션 3개, GET은 `ResponseEntity.ok`, POST는 세션 확인 → 401 / `setMno` → `writeReview(review, null)` → 201), RestExceptionHandler(`@RestControllerAdvice(basePackageClasses=..)` + `@Order`, 반환형 `ProblemDetail`, `forStatusAndDetail`), 테스트(`when().thenReturn/thenThrow`, `jsonPath("$.title").value(..)`)
- **(2026-11-22) `@ExceptionHandler`에 대해 설명해 줘**
  → "이 예외가 나면 이 메서드가 처리한다"는 **예외 전용 핸들러 메서드** 표시. Controller 밖으로 던져진 예외를 DispatcherServlet이 받아 → 맞는 `@ExceptionHandler`를 찾아 **Spring이 대신 호출**(= Controller 메서드처럼 IoC). 위치: Controller 안(그 Controller만) / `@ControllerAdvice`·`@RestControllerAdvice` 안(여러 Controller, 우리 방식). 선택 규칙: 예외 상속 구조에서 **가장 가까운 타입**(Forbidden 핸들러 > Exception 핸들러), 우선순위 Controller 안 try-catch > Controller 안 핸들러 > Advice > BasicErrorController. 파라미터: 처리할 예외 객체(+ request 등), 반환: 화면용 `ModelAndView`/뷰 이름, API용 `ProblemDetail`/`ResponseEntity`. try-catch와의 차이: try-catch는 메서드마다 복붙, 핸들러는 한 곳(횡단 관심사). 우리 프로젝트: `MvcExceptionHandler`(Forbidden→403, Exception→500), `RestExceptionHandler`(IllegalArgument→404, Exception→500)
- **(2026-11-22) `RestExceptionHandler`는 어디에 등록되고 어떻게 쓰이나?**
  → **따로 등록하는 코드가 없다.** ① 등록: `@RestControllerAdvice` 안에 `@ControllerAdvice` → 그 안에 `@Component` → `@SpringBootApplication`의 컴포넌트 스캔(`com.study.matzip` 아래)이 찾아 **빈으로 등록**(5-1 `@Component`와 같은 원리). ② 준비: 앱 시작 시 Spring MVC의 `ExceptionHandlerExceptionResolver`가 모든 Advice 빈과 그 안의 `@ExceptionHandler` 메서드 목록을 모아 둠. ③ 사용: Controller가 예외를 던지면 `DispatcherServlet` → Resolver가 "이 Controller가 범위(`basePackageClasses`)에 드는 Advice" 중 **가장 가까운 예외 타입**의 메서드를 골라 호출 → 반환한 `ProblemDetail`을 JSON으로. 대비: Interceptor는 `@Component`만으론 안 되고 `WebConfig.addInterceptors`에 직접 등록해야 했음(어느 URL에 세울지 정해야 하므로). Advice는 범위를 애너테이션 속성으로 적어 두니 자동
- **(2026-11-22) API Advice가 없을 때 `/api/review/9999`에서 500.jsp가 보이는 건 어디서 설정된 것?**
  → `MvcExceptionHandler`가 아님: `basePackages = "com.study.matzip.controller"`는 클래스 이름 **앞부분 일치**로 판단 → `com.study.matzip.restcontroller.ReviewRestController`는 `...controller`로 시작하지 않아 범위 밖. 실제 경로: 처리할 Advice가 없어 예외가 Tomcat까지 → `/error`로 내부 이동 → **BasicErrorController** → 브라우저는 `Accept: text/html`이라 `errorHtml()` → 5-3에서 만든 **`views/error/500.jsp`** 파일을 상태 코드로 찾아 사용(파일을 둔 것 자체가 설정). 그래서 `${msg}`가 비어 있음(Advice가 아니라 넣어 주는 사람이 없음). JSON 클라이언트(Accept: application/json)였다면 BasicErrorController의 `error()`가 기본 JSON(`timestamp, status, error, path`)을 줌 → 그래도 404가 아닌 500 → RestExceptionHandler가 필요한 이유

### ⏭️ 남은 일

- [x] 7-1 🔍 ✅ (2026-11-22 2차 통과: `/api/review`로 주소 분리 → 앱 시작 OK(MatzipNoteApplicationTests 통과), `.body(review)`로 201 + 새 rno. 💅 REST 규칙상 복수형 `/api/reviews` 권장(PLAN·테스트 힌트와 통일)) (2026-11-22 1차 리뷰, 컴파일 OK) ✅ 패키지 `restcontroller`, `@RestController`·`@RequiredArgsConstructor`, `@PathVariable`·`@RequestBody`, `ResponseEntity.ok`, 세션 확인 → 401, 작성자 mno는 세션에서, `writeReview(review, null)`, 201. 🔴 `@RequestMapping("/review")` → 화면용 `ReviewController`의 `GET /review/{rno}`와 **같은 주소** → 앱 시작 실패 `Ambiguous mapping. Cannot map 'reviewRestController' method`(컴파일은 통과, MatzipNoteApplicationTests Error로 확인) → `/api/reviews` / 🟡 201인데 `.build()`로 본문 없음 → 새 rno를 클라이언트가 모름 → `.body(review)` `restcontroller/ReviewRestController`(`@RestController`, `/api/reviews`): `GET /{rno}` → `ResponseEntity.ok(review)`, `POST`(`@RequestBody Review`, 세션 `loginUser` 없으면 401) → 201 Created ← 교안 [REST API] 7·9·11·13·14·16장 설명 + 확인 Q + 명세 제시 (2026-11-22)
- [x] 7-2 🔍 ✅ (2026-11-22) 교육생이 직접 작성하겠다고 해서 튜터 작성본 삭제 → **교육생이 클래스 부분 작성**(`@Slf4j`, `@RestControllerAdvice(basePackageClasses = ReviewRestController.class)`, `@Order(Ordered.HIGHEST_PRECEDENCE)`, import ✅) → 메서드는 교육생 요청으로 튜터가 채움(`noReview(IllegalArgumentException e)` → 404 `ProblemDetail`, `unexpectedError(Exception e)` → log.error + 500 고정 문구). 앱 시작 OK. (삭제 전 튜터 작성본 기록: `@RestControllerAdvice(basePackageClasses = ReviewRestController.class)` + `@Order(HIGHEST_PRECEDENCE)`, `IllegalArgumentException` → 404 `ProblemDetail`(log.warn), `Exception` → 500 고정 문구 + log.error. 앱 시작 OK. 👀 한계: JSON 형식이 틀리면 `HttpMessageNotReadableException` → Exception 핸들러가 500으로 바꿈(원래는 400) → 실무에선 400 핸들러 추가) `config/RestExceptionHandler`(`@RestControllerAdvice(basePackageClasses = ReviewRestController.class)`): `IllegalArgumentException` → 404 `ProblemDetail`, `Exception` → 500(고정 문구)
- [x] 7-3 🔍 ✅ (2026-11-22, **교육생 요청으로 튜터가 작성**: ① 상세 200 + `content().contentType(JSON)` + `jsonPath` ② 없는 번호 404 + `application/problem+json` + `$.status`·`$.detail` ③ 작성 201 + JSON의 mno=99(사칭)를 무시하고 세션 mno=2 ④ 비로그인 401 + Service 미호출. 처음 ③④가 500 → Jackson 3 역직렬화 버그 발견·수정 후 4개 🟢, 전체 28개 중 27 통과·1 Skipped) `ReviewRestControllerTest`(`@WebMvcTest`): 상세 200 + `jsonPath("$.title")`, 없는 번호 404 + `jsonPath("$.status")`
- [ ] 셀프 체크: 화면용 `@ControllerAdvice`와 API용 `@RestControllerAdvice`를 왜 나눌까?
- [ ] 완료 기준: `/api/reviews`로 JSON 조회·작성, 없는 리뷰는 ProblemDetail 404, jsonPath 테스트 통과

### 📌 다음 세션 시작점

**M7 완료 ✅ (2026-11-22) → 맛집 노트 실습 종료** (M1~M5, M7 완료 / M6 Interceptor 보류). 전체 테스트 28개(27 통과, 1 Skipped = M4 롤백 실험용 `@Disabled`).
- 선택 과제: ① M6 Interceptor 다시(📌 M6 챕터의 고칠 4가지) ② API 목록·수정·삭제(`GET /api/review`, `PUT`, `DELETE` 204) ③ JSON 형식 오류 → 400 핸들러(`HttpMessageNotReadableException`) ④ URL 복수형 `/api/reviews` ⑤ 👀 Swagger(springdoc)·CORS·RestClient 교안 읽기 ⑥ `@MybatisTest`/`@Mapper` 실험

---

## M8. 예외 처리 다시 보기 — ✅ 완료 (2026-11-27 · 11-24 시작) · [Notion](https://app.notion.com/p/4256412b0acd81b08da9cca7ac8a149b)

> 실습 안내서: [`guides/M8_예외처리.md`](guides/M8_예외처리.md) · 교안: Notion [Spring MVC pt.2] Part 3, [REST API] 12~14장

### ✅ 한 일
- (2026-11-24) 교육생 요청: "exceptionHandler를 다시 배우고 싶다, 기존 코드를 수정해서 다시 배울 수 있게 세팅해 달라"
- 튜터 세팅 (교육생 요청으로 `MatzipNote/` 수정):
  - `MvcExceptionHandler`·`RestExceptionHandler` → 애너테이션까지 비운 TODO 뼈대 (예전 코드는 커밋 `bc16023`에 있음, 다 쓴 뒤에만 비교)
  - `ReviewServiceImpl` "찾을 수 없는 리뷰" 2곳, `ReviewController` 맨 위에 `TODO` 주석 (로직은 그대로)
  - 목표 테스트 추가: `ReviewControllerTest` ③ 500·내부 정보 숨김, ④ 남의 글 수정 폼 403 / `ReviewRestControllerTest` ⑤ 500·내부 정보 숨김, ⑥ form 형식 415. ⑤(MVC)·⑦(REST)은 교육생 작성 TODO
  - 확인: 두 클래스 10개 중 🔴 6개(MVC ①③④, REST ②⑤⑥), 🟢 4개 — 설계대로
- 실습 안내서 `guides/M8_예외처리.md` 작성 (교안 MVC pt.2 13~19장 + REST 12~14장을 맛집 노트 코드에 맞춤)
- (2026-11-25) 8-1 관찰 표 예상(1~4번 교육생, 5~7번 튜터) + 피드백
- (2026-11-25) 8-2 `views/error/4xx.jsp` 작성 (`${status}`·`${error}`·`<c:out value="${path}">`) → 400·405가 Whitelabel 대신 4xx.jsp, 404는 404.jsp 확인. 리뷰 2회
- (2026-11-25) 8-2 실험용 `server.error.include-message=always`를 `application.properties`에 넣음 (curl 확인 전에 세션 종료)
- (2026-11-27) 8-2 `include-message` 실험: curl 결과 `message`·`trace` 확인 → Q1~Q3 튜터 설명 → 교육생이 `application.properties`에서 실험 줄 삭제 (STS 저장이 디스크에 안 들어가 두 번 만에 반영) → **8-2 완료**
- (2026-11-27) 8-3 `MvcExceptionHandler` 작성: 8-3-1 `@ControllerAdvice(basePackages=...controller)` + `@Slf4j`, 8-3-2 `handleForbidden`(교육생, 튜터가 같은 모양의 409 예시를 보여 줌), 8-3-3 `handleException`은 교육생이 `public`·View 이름까지 고친 뒤 **교육생 요청으로 튜터가 마무리**(error 로그 + `e` 인자, 고정 문구 msg) → 테스트 ①③ 🟢, ④는 8-5 대기
- (2026-11-27) 8-4 시작 (교육생 요청으로 8-3 생각해 보기는 미루고 진행)
- (2026-11-27) 8-4-1 `exception/RecordNotFoundException` 작성 (`extends RuntimeException`, 메시지 생성자 1개) → 한 번에 통과, 컴파일 OK
- (2026-11-27) 8-4-2 `ReviewServiceImpl` 36·77행 → `RecordNotFoundException` (import 포함) → 리뷰 통과, 컴파일 OK
- (2026-11-27) 8-4-3 `handleNotFound` 작성 (404, `error/404`, msg, warn) → 한 번에 통과. 테스트: MVC ①③ 🟢 · ④ 🔴(8-5 대기) / REST ② 🔴(가짜 Service가 아직 IAE → 8-4-5), ⑤⑥ 🔴(8-6) — 모두 예정대로
- (2026-11-27) 8-4-4 MVC 테스트 ⑤ `detail_notFound_404` — **교육생 요청으로 튜터 작성** (`when().thenThrow()`, 로그인 없이 GET, 404·`error/404`·msg) → 🟢, 콘솔에 `handleNotFound`의 WARN 로그 확인. MVC 5개 중 ④만 🔴(8-5 대기)
- (2026-11-27) 8-4-5 REST 테스트 ②의 가짜 Service 예외를 `RecordNotFoundException`으로 — **교육생 요청으로 튜터 수정**. 이제 실패 원인이 `RecordNotFoundException`(아무도 안 잡음)으로 바뀜 → 8-6에서 🟢 예정. REST 🔴 ②⑤⑥ 그대로
- (2026-11-27) 8-2 `4xx.jsp` 15행 문구 수정 + "누가 이 화면을 고르나" JSP 주석 추가 — **교육생 요청으로 튜터가 작성** ("페이지가 없습니다"(404 뜻) → "요청을 처리할 수 없습니다. 값이나 요청 방식을 확인")

### 📚 배운 개념

### 🙋 내 답변과 피드백
- **(2026-11-25) 8-1 관찰 표 "예상"** (1~4번은 교육생, 5~7번은 교육생 요청으로 튜터가 작성)

  | # | 요청 | 내 예상 | 튜터 피드백 (지금 = Advice 없음) | 실제 (앱 실행 후) | 누가 처리? |
  |---|---|---|---|---|---|
  | 1 | 남의 리뷰 삭제 | 403 | ❌ **500** `error/500.jsp`. 403은 **목표**다 (ForbiddenException을 잡는 곳이 없어 Tomcat까지 올라감) | | |
  | 2 | `/review/9999` | 500 | ❌ **200**, 상세 화면에 에러 문구. `selectDetail`의 catch가 IAE를 잡는다. 목표는 404 | | |
  | 3 | `/review/abc` | 400 | ⭕ 400. 화면은 400·4xx·error JSP가 없어 Whitelabel | | |
  | 4 | `/nope` | 404 | ⭕ 404 `error/404.jsp` | | |
  | 5 | GET `/review/1/delete` | (튜터) 405 Whitelabel | Controller 선택 전 실패 → 405.jsp·4xx.jsp가 없음 | | |
  | 6 | 브라우저 `/api/review/9999` | (튜터) 500 `error/500.jsp` (HTML) | `Accept: text/html` → BasicErrorController `errorHtml` | | |
  | 7 | curl `/api/review/9999` | (튜터) 500 기본 JSON `{timestamp,status,error,path}` | curl은 `Accept: */*` → `error()`가 JSON | | |

  - 피드백: 1·2번은 "**원래 이래야 하는 값**"을 적었다. 그 감각이 맞고, 그게 M8의 목표다. 8-1은 "**지금** 이렇게 된다"를 보는 단계여서, 둘의 차이가 바로 고칠 거리다

- **(2026-11-25) 8-2 `error/4xx.jsp` 1차 리뷰**
  - 👍 위치·이름(`views/error/4xx.jsp`) 정확, `status`·`error`·`path` 세 이름 정확, `500.jsp` 복사로 charset·taglib·`root` 유지
  - 🔧 9행 `<title>서버 오류` → 4xx는 **클라이언트** 오류 (복사 흔적)
  - 🔧 13행 `${msg}` → 여기 오는 건 BasicErrorController라 `msg`가 없음 → 항상 빈칸. 삭제
  - 🔧 16행 `${path}` → 사용자가 입력한 주소 = 외부 입력. EL `${}`는 HTML 이스케이프를 안 함 → `404.jsp`처럼 `<c:out>` (XSS 방지)
  - 💡 12행 `4xx` 고정 → `${status}`로 바꾸면 400/405가 구분됨, 값만 나열된 `<p>` 3줄은 사용자용 문장으로, "누가 이 화면을 보여 주나" JSP 주석 추가

- **(2026-11-25) 8-2 `4xx.jsp` 2차 리뷰** → ①②③④ 모두 반영 👍 (title, msg 삭제, `<c:out>`, h1에 `${status}`)
  - 🔧 15행 문구를 `404.jsp`에서 그대로 가져와 "페이지가 **없습니다**" → 4xx.jsp에 오는 건 400·405처럼 **주소는 있는데 요청 방식·값이 틀린** 경우 (404는 404.jsp가 먼저 잡음) → 4xx 전체에 맞는 문구로
  - 💡 "누가 이 화면을 보여 주나" JSP 주석은 아직 없음 (선택)

- **(2026-11-25) 8-2 `4xx.jsp` 적용 후 실행 확인** (8-1 "실제" 칸 일부 확인)
  - `/review/abc` → **400**, GET `/review/1/delete` → **405** → 둘 다 Whitelabel 대신 `4xx.jsp` ✅ (8-1 3·5번 예상 적중)
  - `/nope` → **404** → `404.jsp`가 `4xx.jsp`보다 먼저 선택됨 ✅ (정확한 코드 → 4xx 순서 확인)
  - 15행 문구("페이지가 없습니다")는 디스크상 아직 그대로 → 수정 남음

- **(2026-11-27) 8-2 `include-message` 실험 Q1~Q3** → 교육생 "모르겠어, 설명해줘" → 튜터 설명
  - Q1. `message`는 어디서? → `ReviewServiceImpl.java:36`의 `throw new IllegalArgumentException("찾을 수 없는 리뷰 입니다.")`. 생성자에 넘긴 문자열 = `e.getMessage()` → BasicErrorController가 JSON에 넣음. trace 첫 줄 `예외종류: 메시지`, 다음 줄 `at ...(파일:줄)`이 발생 위치
  - Q2. DB 오류였다면? → SQL 문장·테이블/컬럼 이름·DB 종류·매퍼 파일 위치 + trace의 패키지 구조·기술 스택. 누구나 API를 부를 수 있으니 **공격자도 본다** = 정보 노출(Information Disclosure). 일반 사용자에게는 쓸모없음
  - Q3. 기본값이 `never`인 이유 → 메시지 내용은 예외마다 달라 미리 알 수 없고 민감 정보가 섞일 수 있음 → **secure by default**, 필요하면 알고 켠다
  - 핵심: 사용자에겐 고정 문구, 개발자에겐 로그(스택 트레이스까지) — **정보를 버리는 게 아니라 보낼 곳을 나눈다** → 8-3-3·8-6-5 TODO와 연결
  - (교육생 정리) "개발자는 로그로 남겨서 보고, 바깥 사용자에게는 노출시키지 않으려는 것" → ⭕ 정확. 확인 문제 2번(500일 때 스택 트레이스는 어디로?)의 답 = 로그

- **(2026-11-27) 8-3 `MvcExceptionHandler` 1차 리뷰** (테스트: ① 🟢, ③ 🔴 `View name expected:<error/500> but was:<review/list>`)
  - 👍 `handleForbidden`: `@ExceptionHandler`+`@ResponseStatus(FORBIDDEN)`, `error/403`, msg 정확 → ① 통과. `exception =` 속성 이름 붙여 써도 같은 뜻
  - 🔧 39행 `"충돌: {}"`는 예시(409) 복사 흔적 → 403 뜻에 맞게
  - 🔧 `new ModelAndView()` 이름 비움 → Spring이 **요청 주소로 View 이름을 짐작**(`/review/list` → `review/list`) = ③ 실패 원인
  - 🔧 500에 `e.getMessage()`를 msg로 → 테스트가 던진 "SQLSyntaxErrorException..."이 화면에 노출 → 고정 문구
  - 🔧 `log.warn(e.getMessage())` → 서버 고장이니 `error`, 마지막 인자에 `e`를 넘겨야 스택 트레이스가 남음 (메시지만 넘기면 한 줄)

- **(2026-11-27) 8-3-4 실험: `handleForbidden`의 `@ResponseStatus`를 빼면?** → 교육생 실행 결과 **200** ⭕
  - 이유: `@ExceptionHandler`가 예외를 잡아 정상적으로 View를 돌려줌 → Spring 입장에선 "처리 완료" → 상태를 따로 안 정하면 기본값 200 OK
  - 문제: 화면은 에러인데 브라우저·검색 엔진·모니터링·API 호출 쪽은 "성공"으로 봄 → 상태 코드는 Advice에서 **반드시** 직접 정한다 (교안 Part 3 Q5)

- **(2026-11-27) 8-4 `Exception`도 다 잡는데 왜 `handleNotFound`로 가나?** → 교육생: "RecordNotFoundException이 가장 자식이라서 가깝다" ⭕ → 보충: 상속 단계가 가장 적게 떨어진 타입의 핸들러를 고름(0단계 vs 2단계). 메서드 **순서는 무관**
- **(2026-11-27) 8-4 개념: 부모를 IAE로 하면?** → `ReviewController` 53행 `catch (IllegalArgumentException e)`가 자식인 새 예외까지 잡아 Advice로 못 감 → 404 불가. `RuntimeException` 상속이면 IAE와 형제라 catch를 빠져나가 Advice로 간다 (튜터 설명)

- **(2026-11-27) 8-4-6 `404.jsp` 1차 리뷰** (실행: `/review/9999` → 404인데 `페이지(<code></code>)가 없습니다` = otherwise로 감)
  - 👍 `<c:choose>`/`<c:when>`/`<c:otherwise>` 구조, msg도 `<c:out>`, 기존 path 문장 유지
  - 🔧 18행 `test="${msg} != null"` → EL은 `${ }` **안만** 계산된다. 바깥의 ` != null`은 그냥 글자 → 결과가 "찾을 수 없는 리뷰 입니다. != null"이라는 **문자열** → boolean으로 바꾸면 "true"가 아니라서 항상 false. 조건 전체를 `${ }` 안에 (`not empty msg` 권장: null과 빈 문자열 둘 다 거름)
  - 💡 19행 msg를 `<code>`로 감쌈 → `<code>`는 주소·코드용, 문장은 `<p>`만. 12~13행 주석은 이제 Advice도 온다로 갱신
- **(2026-11-27) 8-4-6 `404.jsp` 2차 리뷰** → `${msg != null}`로 고침 ⭕. 실행: `/review/9999` → 404 + "찾을 수 없는 리뷰 입니다." / `/nope`(Accept: text/html) → 404 + path 문장 ✅ 두 길 모두 동작
  - 💡 `!= null`은 빈 문자열 `""`을 못 거름 → `not empty msg` 권장 (지금 코드에선 빈 msg가 올 일이 없어 동작은 같음). `<code>` 감싸기·12~13행 주석은 그대로 (선택)
  - 덤: curl로 `/nope`를 그냥 부르면 JSON(`Accept: */*` → `error()`), `-H "Accept: text/html"`이면 JSP → 8-1 6·7번과 같은 원리

- **(2026-11-27) 8-5 `ReviewController` 1차 리뷰** — 교육생이 판단 표를 쓰지 않고 **catch 10개를 전부 삭제** → MVC 테스트 5/5 🟢 (④ 포함)
  - ⭕ 1·4·5·9 (IAE catch) 삭제: 8-4-2 이후 Service가 IAE를 안 던져 **죽은 코드**였음 → 404는 Advice가 담당
  - ⭕ 6·10 (Forbidden catch) 삭제: 302 redirect가 사라져 403 + `error/403` → 테스트 ④ 🟢 = M5 셀프 체크 Q1의 답("Advice가 있으면 이 catch는 필요 없다")을 직접 확인
  - ❌ 3·7 (`InvalidImageException`) 삭제는 되돌려야 함: 사용자가 **다른 파일을 골라 다시 보내면 되는** 입력 오류 → 지금은 `handleException`이 잡아 **500 + "일시적인 오류"**(원인을 알 수 없음, 서버 잘못으로 기록, 쓴 내용도 잃음). 테스트가 초록인 건 이 경우를 검사하는 테스트가 없기 때문
  - → (2026-11-27) 3·7 `InvalidImageException` catch를 **교육생 요청으로 튜터가 복구** (`writeReview` → 작성 폼, `editReview` → 수정 폼 + flash msg). 컴파일·MVC 테스트 5/5 🟢
  - → (2026-11-27) 2·8 교육생 판단: **삭제 유지** (사진 저장 실패 → `handleException` 500). (이유 미기재)
  - → (2026-11-27) 💅 정리는 **교육생 요청으로 튜터가 수행**: 안 쓰는 import 2개(`UncheckedIOException`·`ForbiddenException`), `editForm`의 `rediAttr` 매개변수 삭제, 8-5 TODO 주석 → 정리 결과 주석, `detail.jsp` `error` 분기(`c:choose`) 제거 + 들여쓰기. 전체 테스트 33개 중 실패는 REST ②⑤⑥(8-6 예정)뿐, `/review/1` 상세 화면 정상
  - △ 2·8 (`UncheckedIOException`) 삭제: 정답 없음. 삭제하면 500 화면 + 작성 내용 잃음, 남기면 폼으로 돌아가 재시도. **이유 쓰기** 남음
  - 💅 안 쓰는 import(`UncheckedIOException`·`ForbiddenException`·`InvalidImageException`), `editForm`의 안 쓰는 `rediAttr` 매개변수, `int rno;` 확정 대입 주석이 이제 안 맞음(한 줄로 합칠 수 있음), `detail.jsp` 14~15행 `error` 분기는 이제 값을 넣는 곳이 없음

- **(2026-11-27) 8-6 `RestExceptionHandler` 중간 점검** (REST 테스트: ② 🟢, ⑤⑥ 🔴)
  - 👍 `@Order(Ordered.HIGHEST_PRECEDENCE)`, `@Slf4j`, 404 메서드 `ProblemDetail.forStatusAndDetail(NOT_FOUND, 메시지)` → 테스트 ② 통과
  - 🔧 `@ControllerAdvice` → `@RestControllerAdvice`: 지금은 Spring이 `ProblemDetail` 반환값을 `ResponseEntity`처럼 특별 취급해서 우연히 동작. 다른 객체를 반환하면 View 이름으로 해석될 수 있음 → API용이라는 뜻도 드러내기
  - 🔧 `basePackages="..."` 문자열 → TODO는 `basePackageClasses`(클래스로 지정): 오타면 컴파일 에러, 패키지 이름을 바꿔도 따라감
  - 🔧 404 메서드에 warn 로그, `public` / 💅 안 쓰는 import `HttpStatusCode`

- **(2026-11-27) 8-6 2차 리뷰** — 교육생이 1차 지적 반영(`@RestControllerAdvice(basePackageClasses = ReviewRestController.class)`, 404 warn 로그·`public`, import 정리) + 403·500 메서드 작성. 403 warn 로그·500 error 로그(`e` 인자)는 **교육생 요청으로 튜터 작성**
  - 테스트: ② 🟢 / ⑤ 🔴 `No value at JSON path "$.detail"` / ⑥ 🔴 `expected:<415> but was:<500>`
  - 🔧 500 메서드가 `ProblemDetail.forStatus(...)` → detail이 아예 없음. 테스트 ⑤는 "detail이 **있고** SQL이 없다"를 검사 → `forStatusAndDetail(..., 고정 문구)`
  - 💅 500 메서드가 8-6-4 TODO 주석 밑에 있음 → 8-6-5 주석 밑으로 옮기면 TODO와 코드가 맞음
  - ⑥이 500이 된 것 = 8-6-4 실험의 첫 관찰 ("모든 예외 → 500" 핸들러가 Spring 표준 예외까지 삼킴)

- **(2026-11-27) 8-6-4 실험 결과** — 500 detail을 `forStatusAndDetail`로 고쳐 **테스트 ⑤ 🟢**. 테스트 ⑥은 `expected:<415> but was:<500>`
  - `print()`의 `Resolved Exception` → `Type = org.springframework.web.HttpMediaTypeNotSupportedException` (Spring 표준 예외, 원래 Spring이 415로 바꿔 줌)
  - 콘솔에도 `ERROR ... API 처리 중 예상하지 못한 오류: Content-Type 'application/x-www-form-urlencoded;charset=UTF-8' is not supported` + 스택 트레이스 → 클라이언트 실수가 **서버 장애처럼** 기록됨
  - 원인: `@RequestBody`를 준비하다 난 예외 = Controller가 선택된 **뒤** → 범위 안 → 가장 가까운 메서드가 `Exception`뿐 → 500으로 삼킴 (교안 12장 "어색한 점 찾기"와 같은 현상)
  - 💡 detail `"Internal Server Error"`는 title과 겹침 → 사용자용 문장 권장 (선택)
  - → (2026-11-27) 8-6-4 `handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException)` — **교육생 요청으로 튜터 작성** (415, 사용자용 detail, warn 로그에 `e.getContentType()`), `handleException`은 8-6-5 주석 아래로 이동 → REST 6/6 🟢, 콘솔에 ERROR 대신 WARN 한 줄
  - → (2026-11-27) REST 테스트 ⑦ `detail_forbidden_403` — **교육생 요청으로 튜터 작성** (테스트 ② 본뜸: 403, problem+json, `$.status`, `$.detail`) → **전체 34개 BUILD SUCCESS** (1개는 원래 `@Disabled` 실험)

- **(2026-11-27) 8-7 전/후 비교** (튜터가 실행 중인 앱에 8-1의 요청을 다시 보냄. 1번은 테스트 ①로 확인)

  | # | 요청 | 전 (8-1, Advice 없음) | 지금 (M8 후) | 누가 처리? |
  |---|---|---|---|---|
  | 1 | 남의 리뷰 삭제 | 500 `error/500.jsp` | **403** `error/403.jsp` | `MvcExceptionHandler.handleForbidden` |
  | 2 | `/review/9999` | 200, 상세 화면에 에러 문구 | **404** `error/404.jsp` + msg | `MvcExceptionHandler.handleNotFound` |
  | 3 | `/review/abc` | 400 Whitelabel → 8-2 후 `4xx.jsp` | ⚠️ **500** `error/500.jsp` | `MvcExceptionHandler.handleException` (Spring 표준 예외를 삼킴) |
  | 4 | `/nope` | 404 `404.jsp` | 404 `404.jsp` (path 문장) | BasicErrorController (Controller 선택 전) |
  | 5 | GET `/review/1/delete` | 405 Whitelabel → 8-2 후 `4xx.jsp` | 405 `4xx.jsp` | BasicErrorController (Controller 선택 전) |
  | 6 | 브라우저 `/api/review/9999` | 500 `error/500.jsp` (HTML) | **404** ProblemDetail (JSON) | `RestExceptionHandler.handleRecordNotFoundException` |
  | 7 | curl `/api/review/9999` | 500 기본 JSON | **404** ProblemDetail (JSON) | 〃 |

  - 6·7번: 예전엔 Accept에 따라 HTML/JSON이 갈렸지만(BasicErrorController의 `errorHtml()`/`error()`), 이제는 **Advice가 먼저 처리**해서 둘 다 같은 JSON
  - 3번 ⚠️: 8-3에서 미룬 질문의 답. `/review/abc`의 변환 실패 예외는 Controller가 선택된 **뒤**에 나서 범위 안 → `Exception` 핸들러가 400을 500으로 바꿈. 8-6-4(415)와 같은 현상

- **(2026-11-27) M8 셀프 체크 1~7번 답과 피드백**
  - 1 "모르겠어" → BasicErrorController(`ErrorMvcAutoConfiguration`이 자동 등록). 아무도 안 잡은 예외/`sendError` → Tomcat이 `/error`로 내부 forward → BasicErrorController가 `error/{코드}` → `error/{4xx|5xx}` → `error` 순으로 화면 선택
  - 2 "404→404, 나머지 error.jsp" ⭕ (405는 405.jsp·4xx.jsp가 없고, 500도 500.jsp·5xx.jsp가 없어 마지막 기본 View `error`)
  - 3 "코드가 밖으로 누출" △ → 정확히는 **내부 정보**(예외 클래스 이름, SQL이 섞인 메시지, 스택 트레이스 = 패키지 구조·기술 스택)가 공격자에게 보임
  - 4 "모르겠어" → 부족한 점: 응답 모양이 고정, 예외 종류별로 상태를 못 바꿈(우리 예외도 전부 500), 메시지 노출이 설정·devtools에 좌우됨. 해결: `@ControllerAdvice`/`@RestControllerAdvice` + `@ExceptionHandler` (공통 필드만 더하려면 `ErrorAttributes`)
  - 5 "HttpStatus가 정의 안 됨" △ → 결과는 **200 OK** (예외가 "처리됨" → 정상 응답, 8-3-4 실험)
  - 6 ⭕ 더 가까운 타입이 이긴다
  - 7 ⭕ → 보충: Controller가 선택되기 전 실패라 범위 검사에 쓸 Controller가 없음 → BasicErrorController가 404.jsp

- **(2026-11-27) M8 셀프 체크 8~14번** — 교육생 "너가 정리해줘" → **튜터가 답 정리**
  - 8 `Accept` 헤더. BasicErrorController의 `/error`에는 메서드가 2개: `errorHtml()`(`produces = text/html`, ModelAndView → JSP)와 `error()`(그 밖, `ResponseEntity<Map>` → JSON). 브라우저는 `Accept: text/html,...`, curl은 `Accept: */*` → 같은 주소라도 다른 메서드가 고름
  - 9 **지운다.** Advice가 403 + `error/403`을 맡으니 Controller catch는 중복이고, 오히려 302 redirect로 바꿔 403을 숨긴다(8-5에서 catch 삭제 → 테스트 ④ 🟢)
  - 10 **반환 방식이 다르기 때문.** 화면용은 `ModelAndView`(View 이름 → JSP), API용은 `@ResponseBody`가 붙어 `ProblemDetail` → JSON. 합치면 ① 같은 예외에 HTML/JSON 중 하나만 고를 수 있음(API 호출에 HTML이 가거나 브라우저에 JSON이 감) ② 반환 타입이 섞여 메서드마다 따로 신경 써야 함 → 범위(`basePackages`/`basePackageClasses`)로 나눠서 각자 자기 Controller만 맡게 한다
  - 11 ❌ **그 클래스가 속한 패키지 전체**를 담당(하위 패키지 포함). 클래스는 "패키지를 가리키는 표지" 역할 — 문자열 대신 클래스를 써서 오타는 컴파일 에러로 잡히고 패키지 이름을 바꿔도 따라감. 그래서 API Controller는 화면 Controller와 **다른 패키지**에 있어야 의도대로 나뉜다. 딱 그 클래스만 지정하려면 `assignableTypes`
  - 12 IAE의 자식으로 만들면 `ReviewController`의 `catch (IllegalArgumentException e)`가 새 예외까지 잡아 **Advice로 못 감** → 404 불가. `RuntimeException`을 바로 상속하면 IAE와 형제라 catch를 빠져나가 Advice의 `handleNotFound`로 간다. 뜻도 다름: IAE = "입력값이 틀림", RecordNotFound = "대상이 없음"
  - 13 **사용자가 그 자리에서 고칠 수 있는 입력 오류**이기 때문(안내서 3장 표의 마지막 열). Controller에서 잡으면 가입 폼으로 돌아가 쓴 값 + "이미 가입된 이메일" 문구를 보여 주고 다른 이메일로 다시 시도하게 할 수 있음. Advice로 보내면 에러 페이지로 가서 입력한 내용을 잃는다 → 8-5의 `InvalidImageException` catch를 되살린 것과 같은 기준. 정리: **고칠 수 있으면 Controller catch, 고칠 수 없으면(없음·권한·서버 고장) Advice**
  - 14 (안내서 2장 그림) 415의 원인 `HttpMediaTypeNotSupportedException`은 `@RequestBody`를 준비하다 났다 = `ReviewRestController`가 **선택된 뒤** → 범위 안. 그래서 ③(Spring 표준 예외 → `sendError(415)`)까지 가기 전에 **②에서 `RestExceptionHandler`가 먼저 가로챔** → 이 예외에 가장 가까운 핸들러가 `Exception`뿐 → 500. 고친 방법: 그 예외 전용 메서드(415)를 추가 → 상속 단계가 더 가까워 이김. `/review/abc` 400 → 500(⏸️)도 같은 원리

### 🛠️ 트러블슈팅
- **(2026-11-27) properties의 `include-message`를 주석 처리했는데도 응답에 `message`와 `trace`(스택 트레이스 전체)가 나왔다**
  - 원인: `pom.xml`의 `spring-boot-devtools`가 실행 시 개발용 기본값으로 `server.error.include-message`·`include-stacktrace`를 `always`로 덮어씀. 운영(jar 실행)에서는 devtools가 꺼져 `never`로 돌아감
  - 교훈: 내 PC의 에러 응답 ≠ 운영의 에러 응답 → 무엇을 보여 줄지는 설정에 맡기지 말고 Advice(8-3·8-6)로 직접 정한다
- **(2026-11-24) 튜터가 비워 둔 `MvcExceptionHandler.java`가 예전(M5) 완성 코드로 되돌아가 있었다 + 33행 `Excep//tion` 컴파일 에러**
  - 추정 원인: STS 편집기 탭에 예전 내용이 열린 채로 저장됨 (파일이 밖에서 바뀌어도 열린 탭의 내용이 다시 덮어씀)
  - 해결: 교육생 선택으로 M8 뼈대로 다시 되돌림 → `test-compile` 통과 확인 후 커밋
  - 예방: Claude가 파일을 바꾼 뒤에는 STS에서 그 탭을 **저장하지 말고 닫고**, 프로젝트 `F5`(Refresh) 후 다시 연다

### ❓ 내가 한 질문
- **(2026-11-27) BasicErrorController는 내가 안 만들어도 존재하나?** → ⭕ Boot **자동 설정**이 만든다. webmvc starter가 있으면 `ErrorMvcAutoConfiguration`이 BasicErrorController를 빈으로 등록 (DispatcherServlet·DataSource를 직접 안 만드는 것과 같은 원리). `@ConditionalOnMissingBean(ErrorController.class)` 조건이 있어 **내가 `ErrorController` 구현 빈을 만들면 Boot 것은 물러난다**. `server.error.whitelabel.enabled=false`는 Whitelabel 화면만 끄고 컨트롤러는 남는다
- **(2026-11-27) RestExceptionHandler와 MvcExceptionHandler가 어떤 흐름으로 동작하는지 동적 시각화로 보여 줘** → 튜터가 `guides/M8_예외처리_흐름.html` 작성 (브라우저로 열기). 시나리오 8개(화면 403·404·500·Controller catch / API 404·403·500 / Advice 없음)를 단계별로 진행. 핵심 3가지: ① 어느 Advice? → Controller의 **패키지**(basePackages/basePackageClasses), 범위가 겹칠 때만 `@Order` ② 어느 메서드? → **상속 단계가 가장 가까운** 예외 타입 ③ Advice가 처리하면 "처리됨" → Tomcat `/error`까지 안 감. 화면용은 `ModelAndView` → ViewResolver → JSP, API용은 `ProblemDetail` → MessageConverter → JSON (상태가 ProblemDetail 안에 있어 `@ResponseStatus` 불필요)
- **(2026-11-27) trace가 뭐야?** → 스택 트레이스. 예외가 터진 곳(맨 위 `at`)부터 그곳을 부른 메서드들(아래로 갈수록 바깥 호출)을 차례로 적은 호출 스택 기록. STS 콘솔의 빨간 `at ...` 줄들이 바로 이것. 개발자에겐 버그 위치를 알려 주는 지도(로그에 남김), 외부엔 서버 내부 설계도(응답에 노출 금지)
- **(2026-11-25) 처음엔 내 Controller가 불리고, 예외를 던지면 ErrorController가 잡아서 에러 페이지로 가나?** → 반은 맞음. ① ErrorController는 예외를 '잡는' 게 아니다: 아무도 안 잡은 예외가 Tomcat까지 올라가면 Tomcat이 `/error`로 **두 번째 요청(내부 forward)**을 보낸다 → 그 요청을 받는 평범한 Controller가 BasicErrorController. 예외 정보는 request 속성으로 전달. ② 내 Controller가 **아예 안 불리는** 경우도 있다: `/nope`(404)·405는 Controller 선택 전 실패, `/review/abc`(400)는 선택은 됐지만 파라미터 변환에서 실패해 메서드 본문이 실행 안 됨 → 이 경우는 예외가 아니라 Spring이 `sendError(상태 코드)`
- **(2026-11-25) EL은 어떻게 쓰나?** → `${이름}`. 4개 scope(page→request→session→application)를 차례로 찾아 처음 나온 값을 출력, 없으면 빈 문자열(에러 X). Controller의 `Model`·BasicErrorController의 `ModelAndView` 값은 결국 **request 속성**이 된다 → 같은 `${이름}`으로 꺼냄. 이미 `500.jsp`의 `${msg}`, `${root}`가 EL
- **(2026-11-25) `BasicErrorController`는 어디 있나?** → 우리 코드가 아니라 라이브러리 jar 안. Boot 4.1.2 기준 `spring-boot-webmvc-4.1.2.jar`의 `org.springframework.boot.webmvc.autoconfigure.error` 패키지 (Boot 3까지는 `spring-boot-autoconfigure`의 `...autoconfigure.web.servlet.error`). `ErrorMvcAutoConfiguration`이 자동으로 빈 등록. STS `Ctrl+Shift+T`(Open Type)로 소스 열기. 핵심: `@RequestMapping("/error")` + `errorHtml()`(`produces=text/html`, ModelAndView) / `error()`(그 외, JSON) → 8-1 6·7번 차이의 정체
- **(2026-11-25) `error/` 폴더에 JSP만 만들면 자동으로 매핑되나?** → ⭕ 단, **BasicErrorController(`/error`)까지 온 에러만.** Boot의 `DefaultErrorViewResolver`가 `error/{코드}` → `error/{4xx|5xx}` 순서로 View 이름을 만들어 찾는다(이름 규칙 = 약속, Controller 코드 불필요). ❌ 안 되는 경우: Advice·Controller가 이미 처리한 예외(그땐 반환한 View 이름이 쓰인다), MockMvc 테스트(Tomcat이 없어 `/error`로 안 감). 폴더 위치는 ViewResolver prefix 기준 `WEB-INF/views/error/`
- **(2026-11-25) 자주 쓰이는 HTTP 상태 코드는?** → 2xx 성공(200·201·204), 3xx 이동(302 = PRG·로그인 리다이렉트, 304), 4xx 클라이언트 잘못(400·401·403·404·405·409·415), 5xx 서버 잘못(500·503). 헷갈리는 쌍: 401(누군지 모름) vs 403(누군지 알지만 권한 없음), 400(값이 틀림) vs 415(형식이 틀림), 404(대상 없음) vs 405(대상은 있는데 메서드가 틀림). 8-1 예상 칸 채울 때 참고
- **(2026-11-24) 각 챕터별 소요 시간은?** → `PLAN.md` 예상 기준: 남은 M8~M13 약 15~20시간. M8은 단계 합계 약 3시간(8-2·8-7을 👀로 줄이면 2시간 안쪽). M11·M12는 중간에 끊기면 앱이 반쯤 바뀐 상태라 하루에 이어서(합계 5~7시간)

### ⏭️ 남은 일
- [x] 8-1 관찰 표 7줄 (예상 먼저 쓰기) — 예상·피드백까지 함. **실제 실행 확인은 건너뜀** → 8-2에서 3·5·7번을 실행할 때 같이 확인
- [x] 8-2 `error/4xx.jsp` 작성·문구 수정, `include-message` 실험 후 줄 삭제 (2026-11-27). (선택) DefaultErrorAttributes는 건너뜀
- [ ] 8-3 `MvcExceptionHandler` → MVC ①③ 🟢 ✅ (2026-11-27). 8-3-4 실험 끝(200 확인 → `@ResponseStatus` 복구). 미룸: 39행 로그 문구 `"충돌"` → 403에 맞게, 브라우저 확인, `/review/abc` 생각해 보기(`Exception` 전체를 잡게 된 뒤 몇 번?)
- [x] 8-4 `RecordNotFoundException` + 404 + 테스트 ⑤ — 8-4-1~8-4-4 ✅ (2026-11-27). 8-4-5·8-4-6 ✅ → **8-4 완료** (2026-11-27)
- [x] 8-5 `ReviewController` catch 정리 판단 기록 → MVC ④ 🟢 (2026-11-27). 미룸: 브라우저로 남의 리뷰 수정 주소 → 403 확인
- [x] 8-6 `RestExceptionHandler` → REST ②⑤⑥⑦ 🟢 (2026-11-27). 선택 과제(8-6-6 `code` 필드, 깨진 JSON → 400)는 건너뜀
- [x] 8-7 전/후 비교 ✅, 예전 코드 비교 ✅, 잡는/못 잡는 예외 표 ✅ (2026-11-27). 셀프 체크 1~7 교육생 답 + 피드백, 8~14는 교육생 요청으로 튜터 정리 (2026-11-27)
- ⏸️ **알려진 한계 (교육생 판단으로 넘어감, 2026-11-27)**: `/review/abc`가 400 → 500. 숫자 변환 실패(Spring 표준 예외)를 `MvcExceptionHandler.handleException`이 삼킴. 고치려면 8-6-4처럼 그 예외 전용 400 메서드 추가

### 📌 다음 세션 시작점
~~(2026-11-27) 다음: M8 셀프 체크 8~14번 → M8 완료 → Notion 업로드 → M9.~~ → **(2026-11-27) M8 완료 ✅, Notion 업로드 → 맨 아래 M9 챕터로 이동.** 8-1~8-7 작업은 끝, 전체 테스트 34개 통과(1개는 원래 `@Disabled`).
1. 시작 전에: `git pull` → STS `MatzipNote` `F5` (튜터가 바꾼 파일이 많다: `ReviewController`·`RestExceptionHandler`·두 테스트·`detail.jsp`)
2. 셀프 체크 1~7번은 답·피드백 완료 (🙋 참고). **8~14번 답하기**: 8 BasicErrorController의 `errorHtml()`/`error()`, 9 → 8-5, 10 화면용/API용을 합치면?, 11 `basePackageClasses`는 클래스 하나만?, 12 → 8-4, 13 이메일 중복은 왜 Controller catch?, 14 → 8-6-4
3. M8 완료 처리: `PLAN.md` M8 제목에 ✅, STUDY_LOG M8 제목에 ✅ + Notion `🍜 맛집 노트 실습 기록` 아래 `M8. 예외 처리 다시 보기` 페이지
4. 미룬 것(선택): ⏸️ `/review/abc` 400→500 (변환 실패 예외 전용 400 메서드), 39행 로그 문구 `"충돌"`, 8-5 `UncheckedIOException` 삭제 이유 한 줄, `404.jsp` `not empty`·`<code>`·주석, REST 500 detail 문구(title과 같음), 8-6-6 `code` 필드, 깨진 JSON → 400, 브라우저로 남의 글 수정 403 확인

현재 상태 메모
- 흐름 시각화: `guides/M8_예외처리_흐름.html` (브라우저로 열기)
- `SampleDemo/FW_11_sec_sol.zip`은 `.gitignore` → 로컬에만 있음
- git stash의 예전 "M3 edit draft"는 아직 남아 있음

---

## M9. Interceptor 심화 — ✅ 완료 (2026-11-29 · 11-27 시작) · [Notion](https://app.notion.com/p/4276412b0acd8154af78d96f9e4f633e)

> 교안: Notion [Interceptor] 2~4·6·7·9장 · 샘플: FW_09 (`LoggingInterceptor`, `MvcConfigurer`, TODO 06·08)

### ✅ 한 일
- (2026-11-27) 개념 확인 1~4 (세 메서드 시점, 여러 개일 때 순서, 싱글톤 필드 위험, Advice 처리 시 `ex`)
- (2026-11-27) 9-1 `config/LoggingInterceptor` 작성 (`@Component`, preHandle 시작 로그 + `startTime` request 속성, afterCompletion 처리 시간 debug + `ex` error). 1차 리뷰 후 🔧 3개는 교육생 요청으로 튜터 수정. 컴파일 OK, **아직 `WebConfig` 미등록 → 동작 안 함**

### 📚 배운 개념
- **세 메서드의 시점**: `preHandle`(Controller 전, false면 중단) → Controller → `postHandle`(Controller가 **정상으로** 끝난 뒤, View 렌더링 전) → View 렌더링 → `afterCompletion`(모두 끝난 뒤, **예외가 나도** 호출, `ex`로 전달)
- **여러 개일 때**: pre는 등록 순, post·after는 역순 (양파 껍질 / 스택 LIFO). DispatcherServlet이 목록을 들고 앞에서부터·뒤에서부터 부른다
- **싱글톤 + 필드 = 위험**: Interceptor 빈은 객체 하나를 모든 요청(스레드)이 함께 씀 → 필드에 요청별 값을 두면 동시 요청이 덮어씀. 요청마다 새로 생기는 `request`에 `setAttribute`로 저장
- **(2026-11-29) `Object handler`의 정체**: "이 요청을 처리할 대상". Controller 메서드면 `HandlerMethod`(`getBeanType()`·`getMethod()`로 클래스·메서드 정보), 정적 리소스면 `ResourceHttpRequestHandler`, `addViewControllers`로 등록한 경로면 또 다른 타입(9-5) → 타입이 여러 개라 `Object`. **`instanceof`로 먼저 확인**하고 형변환해야 함
- **handler 로그 자리는 preHandle**: postHandle은 예외 시 건너뛰고, afterCompletion은 이미 끝난 뒤. preHandle은 handler가 정해진 직후·Controller 실행 전이라 항상 지나감

### 🙋 내 답변과 피드백
- **(2026-11-27) M9 개념 확인 1~4**
  - 1 "postHandle은 서비스를 끝내고 컨트롤러로 진행할 때, 예외면 postHandle만 호출" ❌ → postHandle은 **Controller가 정상으로 끝난 뒤·View 전**. 예외가 나면 반대로 **postHandle은 건너뛰고 afterCompletion만** 호출 (교안 2장 표 "특이사항" 열)
  - 2 "A.pre, B.pre, C.reHandle, C.post, B.post, C.post" △ → pre 순서 ⭕. 문제는 A·B 두 개뿐이고, afterCompletion이 빠짐. 정답: A.pre → B.pre → Controller → B.post → A.post → (View) → B.after → A.after
  - 3 "모르겠어" → 튜터 설명 (📚 싱글톤 + 필드)
  - 4 "들어오지 않는다" ⭕ → Advice가 처리하면 "정상 처리"로 봐서 `ex`는 null. 9-4에서 실제 확인 예정

- **(2026-11-27) 9-1 `LoggingInterceptor` 1차 리뷰** (컴파일 OK)
  - 👍 시작 시간을 필드가 아니라 **request 속성**에 저장 (3번 개념 바로 적용), 속성 이름 `"startTime"`(흔한 `"start"`보다 겹칠 위험 적음), `return true`, `(long)` 형변환
  - 🔧 `preHandle`에 요청 URI·HTTP 메서드 debug 로그가 없음
  - 🔧 34행 처리 시간을 `log.error` → 정상 요청도 매번 ERROR로 찍힘(모니터링 알람·로그 검색이 망가짐). 정보성 로그는 `debug`(또는 `info`)
  - 🔧 `ex != null`일 때 error 로그가 없음 → 여기가 `error` 자리, M8처럼 `ex`를 마지막 인자로
  - 💅 STS가 만든 `postHandle` 틀(`TODO Auto-generated`, super 호출만) → 하는 일이 없으니 지우기 (default 메서드라 안 써도 됨, 9-2에서 필요하면 다시)
  - (2026-11-27) 확인 문제 "LoginCheck가 앞이고 false면 Logging 로그는?" → "안 찍힌다" ⭕ 시작·끝 **둘 다** 안 찍힘: Logging의 preHandle까지 가지 않음 + afterCompletion은 **preHandle이 true였던 Interceptor만** 역순 호출 → 막힌 요청은 기록에 없음. 9-4에서 실제 확인
  - → (2026-11-27) 🔧 1·2·3 **교육생 요청으로 튜터 작성**: preHandle debug "요청 시작: 메서드 URI", 처리 시간 `error` → `debug`(메서드·URI 포함), `ex != null`이면 `log.error(..., ex)`. 컴파일 OK. 💅 `postHandle` 정리는 교육생 몫으로 남김

- **(2026-11-29) 9-2 개념 질문** (교육생이 `postHandle`에 `if(handler instanceof)`를 쓰다 멈춘 상태, 미완성이라 컴파일 안 됨)
  - Q1 "정적 리소스면 handler 타입은? 확인 없이 형변환하면?" → "모르겠어" → 튜터 설명: `ResourceHttpRequestHandler`. 바로 `(HandlerMethod)`로 형변환하면 `ClassCastException` → 이미지·CSS 요청마다 500 (📚 참고)
  - Q2 "Controller 예외 시 postHandle은?" → "실행 안 됨" ⭕. 이어서 "그럼 어디에?" → 튜터 설명: **preHandle**. Controller 실행 전에 이미 handler가 정해져 있고, 예외와 상관없이 항상 지나가는 자리
  - → (2026-11-29) 9-2 명세 2·3 **교육생 요청으로 튜터 작성**: preHandle에 `if (handler instanceof HandlerMethod hm)` + `debug("처리 대상: {}#{}", getBeanType().getSimpleName(), getMethod().getName())`. 명세 1(`postHandle` 미완성 줄·메서드 삭제)은 교육생 몫. 이 줄이 남아 있어 아직 컴파일 안 됨
  - (2026-11-29) 교육생: `postHandle` 메서드 통째로 삭제 → 컴파일 OK 👍. 💅 남은 정리: ① `HandlerMethod` import가 2줄 중복(같은 타입이라 컴파일은 되지만 불필요) ② 메서드 삭제 후 안 쓰는 `ModelAndView` import → `Ctrl+Shift+O`(Organize Imports)로 한 번에 정리

- **(2026-11-29) 9-3 `WebConfig` 등록 1차 리뷰** (컴파일 OK)
  - 질문 "경로 처리 어떻게?" → 튜터 설명: `*` = 한 칸, `**` = 모든 깊이, `/**` = 전체. `addPathPatterns` → `excludePathPatterns` → `.order()` 체이닝
  - 👍 `final` 필드 + `@RequiredArgsConstructor` 주입, `/**` 전체 + `/upload/**` 제외(`addResourceHandler`와 같은 문자열), `.order()`를 **양쪽 다** 명시, 필드 이름을 `loginCheckerInterceptor`로 역할이 드러나게 바꿈
  - 🔧 **순서가 반대**: LoginCheck `order(0)`, Logging `order(1)` → 작을수록 먼저라 LoginCheck가 앞. 비로그인 요청은 LoginCheck가 false로 막아서 Logging의 preHandle·afterCompletion 둘 다 안 불림 → **막힌 요청이 로그에 안 남음**(명세: Logging 먼저). 숫자 두 개를 맞바꾸면 됨
  - 💅 `LoggingInterceptor` import 정리(중복 `HandlerMethod`, 안 쓰는 `ModelAndView`) 아직 안 됨
  - (2026-11-29) 2차: Logging `order(0)` / LoginCheck `order(1)` ⭕ 9-3 완료. import 정리는 "했다"고 했지만 디스크 파일은 그대로 → STS에서 **저장(`Ctrl+S`) 안 한 상태**로 추정 (편집기 탭 이름 앞 `*` = 저장 안 됨)
  - (2026-11-29) 원인: `Ctrl+Shift+O`·`Ctrl+S`를 **다른 탭(`WebConfig`)에서** 누름 → Organize Imports는 지금 편집기 파일 하나만 정리. `LoggingInterceptor` 탭에서 다시 해서 정리 완료 ⭕ (중복 `HandlerMethod`·`ModelAndView` 삭제, `Nullable`은 `ex`에 쓰므로 남음)

- **(2026-11-29) 9-4 실행 전 예측** (비로그인 `/review/write`, Logging order 0 · LoginCheck order 1)
  - 교육생 예측: 1번째 요청 "요청 시작만 찍히고 처리 대상·요청 끝은 안 찍힘", 2번째 요청(리다이렉트) "요청 시작 찍힘"
  - 튜터 힌트(정답은 실행 후 확인): ① "처리 대상"은 LoginCheck보다 **앞**인 Logging의 preHandle 안에 있음 ② afterCompletion 조건 = "**자기** preHandle이 true였나" (막은 건 LoginCheck)
- **(2026-11-29) 9-4 실제 로그** → 예측: 1번째 요청 ❌ (처리 대상·요청 끝 **둘 다 찍힘**), 2번째 요청 ⭕
  ```
  [exec-2] Logging  요청 시작: GET /review/write
  [exec-2] Logging  처리 대상: ReviewController#reviewForm
  [exec-2] LoginChk 로그인정보가 존재하지 않습니다 - /review/write   ← false
  [exec-2] Logging  요청 끝: GET /review/write - 1ms
  [exec-3] Logging  요청 시작: GET /member/login
  [exec-3] Logging  처리 대상: MemberController#loginForm
  [exec-3] Logging  요청 끝: GET /member/login - 191ms
  ```
  - ① handler는 **Interceptor 체인 전에** 이미 정해짐 → Controller가 실행되지 않아도 "처리 대상"은 찍힘 (`reviewForm`은 결국 실행 안 됨)
  - ② LoginCheck가 false여도 Logging은 이미 true를 반환 → Logging의 afterCompletion은 불림. LoginCheck 자신의 afterCompletion은 안 불림
  - ③ 2번째 요청은 `/member/login` → LoginCheck 경로가 아니라 Logging만 동작
  - ④ 스레드 이름 `exec-2` → `exec-3`: 요청마다 다른 스레드가 **같은 Interceptor 객체**를 씀 → 필드 대신 request 속성에 저장한 이유를 실제로 확인
  - ⑤ 1ms vs 191ms: 막힌 요청은 화면을 안 그림, 로그인 페이지는 JSP 렌더링(첫 요청이면 JSP 컴파일까지) 포함
  - 이번 로그엔 `/favicon.ico`·`/error`가 없음(브라우저 캐시 등) → `instanceof` Q는 아직 미답
  - (2026-11-29) Q "`/upload/**`를 빼도 `instanceof` 확인이 필요한가?" → "필요하다. 정적 리소스가 아니어도 HandlerMethod가 아닐 수 있다" ⭕ 보충: Boot 기본 정적 리소스 매핑(`/**` → `static/`)이 `/favicon.ico`·없는 `/abc.png`를 `ResourceHttpRequestHandler`로 받음, `addViewControllers` 경로는 `ParameterizableViewController`(9-5). exclude 목록은 언제든 빠질 수 있으니 **방어 코드는 남긴다**
- **(2026-11-29) 👀 9-5 `addViewControllers` 판단 질문**
  - Q1 "바꾸면 잃는 것은?" → "모르겠어" → 튜터 설명: `MainController.home()`의 `log.debug("... 실행")` 한 줄 (PLAN에 적힌 "로그 줄도 사라짐"). 그 외 나중에 Model·Service가 필요해지면 다시 Controller로 돌아와야 함
  - Q2 "바꾼 뒤 `/`에서 '처리 대상'이 찍힐까?" → "안 찍힌다. 메서드로 가는 호출이 아니라서" ⭕ handler = `ParameterizableViewController` → `instanceof HandlerMethod` 거짓. "요청 시작·요청 끝"은 찍힘 → Q1의 잃는 로그를 LoggingInterceptor가 대신 남김

- **(2026-11-29) 👀 9-5 결정: 바꾼다** → 교육생이 `WebConfig.addViewControllers()`에 `addViewController("/").setViewName("index")` 추가, `MainController.java` 삭제 👍 (import `ViewControllerRegistry` 정상, 컴파일 OK, 테스트 전부 통과 · 1 skipped는 기존). 메인에 데이터가 붙으면 Controller로 되돌린다

- **(2026-11-29) 셀프 체크 (교안 Interceptor 9장 Q1~Q5)** — 4/5 (Q1 △, Q4 ❌)
  - Q1 "H-I 1 pre, H-I 2 pre" △ → **H-I 1 afterCompletion**이 빠짐. preHandle이 true였던 H-I 1만 역순으로 after 호출 (9-4 로그의 "요청 끝"과 같은 장면)
  - Q2 "적용된다" ⭕ 이유: `*`는 한 칸 안에서만 → `/check/*Help`는 `/check/someHelp`만 제외. `/check/a/someHelp`는 두 칸이라 제외 안 됨, `/check/**`에만 걸림
  - Q3 "다른 스레드 요청이 필드의 start를 덮어씀" ⭕ (9-4 로그의 `exec-2`/`exec-3`)
  - Q4 "exception?" ❌ → **null**. Advice가 처리하면 "정상 처리"로 봄. `ex`가 채워지는 건 아무도 처리 못 했을 때만 (11-27 개념 확인 4번에선 맞혔음 → 헷갈리기 쉬운 지점)
  - Q5 ① Filter ② Interceptor ③ AOP ⭕

### 🛠️ 트러블슈팅

### ❓ 내가 한 질문
- **(2026-11-27) LoginCheck와 Logging 중 뭐가 앞인지 어디서 정하나?** → `WebConfig.addInterceptors()` 한 곳. ① 기본: `registry.addInterceptor(...)`를 **호출한 순서** ② 직접: `.order(n)`(작을수록 먼저, 안 쓰면 0 → 등록 순). Interceptor 클래스에 `@Order`를 붙이는 방식이 아님. 지금은 `LoggingInterceptor`가 아직 미등록이라 LoginCheck만 동작 → 9-3에서 정한다
- **(2026-11-29) afterCompletion은 예외가 나도 실행되나?** → ⭕ 실행된다. 단, 조건은 "예외 여부"가 아니라 **그 Interceptor의 preHandle이 true였는가**. ① Controller 예외 + Advice 처리 → 호출, `ex` = null ② 아무도 처리 못 한 예외 → 호출, `ex` = 그 예외 (이후 `/error`로 다시 디스패치돼 Interceptor가 한 번 더 돌 수 있음 → 9-4에서 관찰) ③ 자기 preHandle이 false·예외 → 호출 안 됨. `postHandle`은 예외면 항상 건너뜀. 그래서 "시작 시간 꺼내기·리소스 정리"는 postHandle이 아니라 afterCompletion 자리

- **(2026-11-29) 현업에서 `addViewControllers`는 어떻게 쓰이나?** → ① 로직 없는 화면(로그인 폼·도움말·약관·에러 안내) ② `addRedirectViewController`(옛 URL → 새 URL), `addStatusController`(상태 코드만 응답) ③ 단, 화면을 React 등 프론트가 그리고 서버는 REST API만 하는 구조가 많아 쓰임이 줄었음 ④ 팀에 따라 "URL은 전부 Controller에서 찾게" 하려고 일부러 안 쓰기도 함 → 정답은 없고 **팀 규칙 + 앞으로 로직이 붙을지**로 판단

### ⏭️ 남은 일
- [x] 개념 확인 1~4 (2026-11-27)
- [x] 9-1 `LoggingInterceptor` (시작 시간 → request 속성, `afterCompletion`에서 처리 시간 + `ex`) (2026-11-29 postHandle 삭제로 마무리)
- [x] 9-2 `handler`가 `HandlerMethod`일 때만 "Controller#메서드" 로그 (2026-11-29, import 정리까지 완료)
- [x] 9-3 `WebConfig` 등록 (전체 + 정적 리소스 제외, `.order()`) (2026-11-29, Logging 0 · LoginCheck 1)
- [x] 9-4 순서 실험 (비로그인 `/review/write`) (2026-11-29)
- [x] 👀 9-5 `addViewControllers`로 `MainController` 대체 판단 (2026-11-29, 대체함)
- [x] 셀프 체크 (교안 9장 Q1~Q5) (2026-11-29, 4/5)

### 📌 다음 세션 시작점
~~(2026-11-27) M9 시작: 개념 확인 → 9-1 명세 제시 단계~~
~~(2026-11-27 세션 종료) 다음: 9-1 마무리 → 9-2~~ → (2026-11-29) 9-1~9-5·셀프 체크 완료

**M9 완료 ✅ (2026-11-29) → 다음: M10 REST API 심화** (`PLAN.md` M10)
1. 교안 REST API 6·11·14·17·19~35장 다시 읽고, FW_10 샘플(`MemberRestController`, `RestExceptionHandler`, `SwaggerConfig`) 관례 확인
2. 개념 확인부터 (M7에서 만든 `ReviewRestController` 상세·작성 복습 → CRUD 전체로 넓히기 10-1)
3. (선택) `/error` 재디스패치 때 `LoggingInterceptor`가 한 번 더 도는지 관찰 — M9에서 못 본 것

<details><summary>지난 📌 (M9 진행 중)</summary>

1. 교육생: `LoggingInterceptor`의 💅 `postHandle` 빈 틀(`TODO Auto-generated` + super 호출) 지우기 → 컴파일 확인 → 9-1 체크
2. 9-2 명세 제시: `handler`가 `HandlerMethod`일 때만 "Controller#메서드" 로그 (교안 Interceptor 해당 장 다시 읽고, FW_09 `LoggingInterceptor` 관례 확인). 개념 Q: "정적 리소스 요청이면 handler는 무슨 타입일까?"
3. 이어서 9-3 `WebConfig.addInterceptors()` 등록 + 순서(`.order()` 또는 호출 순서) — 앞서 한 질문(❓) 이어서
</details>

---

## M10. REST API 심화 — ✅ 완료 (2026-11-30 · 11-29 시작) · Notion: 학습 정리 스레드에서 업로드 예정

> 교안: Notion [REST API] 4·5·6·11·14·17~35장 · 샘플: FW_10 (`MemberRestController`/`AuthRestController`, `RestExceptionHandler`, `SwaggerConfig`, `EtcRestController`, `BingClient`)

### ✅ 한 일
- (2026-11-29) 시작: 교안 4·5·17장 설명 (URL 규칙, 메서드별 동작, PUT vs PATCH, TODO 04~07 표)
- (2026-11-29) 10-1 CRUD 완성(목록·수정·삭제 + 테스트 11개 통과), 10-2 `/api/v1/reviews` + 👀 API Versioning
- (2026-11-30) 10-3 Swagger: pom springdoc 3.0.3 → `SwaggerConfig`(`@OpenAPIDefinition`, `@Bean reviewApi()` 그룹) → `@Tag`·`@Operation`·`@Schema`(Review)
- (2026-11-30) 10-4 CORS: Console fetch로 CORS 에러·preflight 재현 → `WebConfig.addCorsMappings`(`/api/v1/**`, GET·POST·PUT·DELETE, `http://localhost:8080`) → GET 배열·DELETE 401 확인
- (2026-11-30) 10-5 `restcontroller/EtcRestController.bingImage()`(`GET /api/v1/etc/bingimage`, RestClient로 Bing proxy) + `SwaggerConfig.etcApi()` → Swagger Execute로 `images` 배열 확인. 👀 HTTP Interface 설명
- (2026-11-30) 셀프 체크 5문항 (⭕1 △2 ❌2) + Q1 복습

### 📚 배운 개념
- **URL = 자원(명사, 복수형), 행위 = HTTP 메서드**: `POST /review/1/delete`(MVC 방식) → `DELETE /reviews/1`(REST 방식). 목록 `/reviews` / 하나 `/reviews/{rno}`. 필터·정렬·페이지는 쿼리스트링
- **메서드별 받는 방법·응답**: 목록·검색 GET → `@ModelAttribute`(body 없음) 200 / 상세 GET `@PathVariable` 200·404 / 작성 POST `@RequestBody` 201 / 수정 PUT `/{rno}` + `@RequestBody` 200 / 삭제 DELETE `/{rno}` 204
- **PUT vs PATCH**: PUT = 통째로 교체(안 보낸 필드는 규약상 null), PATCH = 보낸 필드만. 멱등: GET·PUT·DELETE ⭕, POST ❌

- **(2026-11-29) Swagger (교안 19~20장)**: 코드(어노테이션)를 읽어 **API 명세서를 자동으로** 만들고, 화면에서 바로 호출(Execute)까지. OpenAPI = 표준 형식, Swagger = 도구(UI), SpringDoc = Spring 코드 → OpenAPI 문서 + Swagger UI 붙여 주는 라이브러리. `/v3/api-docs`(원본 JSON) → `/swagger-ui.html`(화면). **Boot 4 ↔ springdoc 3.x** 버전 짝 주의. `GroupedOpenApi` + `pathsToMatch`로 경로별 그룹, 어느 그룹에도 안 걸리면 문서에 안 나옴

- **(2026-11-30) CORS (교안 25·26장)**: SOP = 브라우저 JS는 **같은 Origin(프로토콜+도메인+포트)** 응답만 읽음. `localhost` ≠ `127.0.0.1`, 8080 ≠ 5173. 이유: 로그인된 은행 API를 악성 사이트 JS가 읽어 가는 것 방지 → **브라우저만** 지킴(Talend·Swagger·서버 간 호출은 해당 없음). CORS = **받는 서버**가 `Access-Control-Allow-Origin` 헤더로 허락. JSON·PUT·DELETE는 preflight(OPTIONS) 먼저, 허락 없으면 실제 요청 안 감. 설정: `@CrossOrigin`(컨트롤러별) / `addCorsMappings`(전역, 보통 이것). `"*"`는 실습용, `allowCredentials(true)`면 `"*"` 불가. 로그인 Interceptor가 OPTIONS를 막으면 실패 → 우리 `LoginCheckInterceptor`는 MVC 주소만이라 해당 없음

- **(2026-11-30) RestClient (교안 27~30장)**: proxy = 남의 서버(Bing)는 CORS를 못 바꿈 → 브라우저는 우리 서버(같은 Origin)만 부르고, 우리 서버가 **RestClient로 대신 호출**(서버→서버는 SOP 없음). API 키를 서버에만 두는 보너스. RestClient = 서버의 fetch: `create(uri)` → `.get()` → `.retrieve()` → `.body(타입)`. 4xx·5xx면 `retrieve()`가 예외(fetch와 반대). `UriComponentsBuilder.fromUriString().queryParam()...encode().toUriString()`(?·&·인코딩 자동). `Map<String,Object>`로 받을 땐 타입 소거 때문에 `new ParameterizedTypeReference<...>() {}`

### 🙋 내 답변과 피드백
- **(2026-11-29) M10 개념 확인**
  - Q1 "검색 GET은 왜 `@ModelAttribute`?" → "GET은 body가 없어서" ⭕ 보충: 검색 조건은 **쿼리스트링**(`?keyword=라멘`)으로 옴 → `@ModelAttribute`가 파라미터 이름 = 필드 이름(setter)으로 객체에 채움. MVC `/review/list`와 똑같은 방식. `@RequestBody`는 body의 JSON을 읽는 것이라 body가 없으면 400
  - Q2 "삭제 성공은 왜 204?" → "돌려줄 데이터가 없어서" ⭕ (교안 18장 Q4와 같음). `ResponseEntity.noContent().build()`
  - Q3 "PUT은 왜 `/{rno}`?" → 답 없이 넘어감 → 튜터 설명: URL = 자원의 주소. 조회·삭제는 `/review/3`인데 수정만 `/review`면 "3번 리뷰"라는 같은 자원이 다른 주소가 됨. URL만 보고(로그·권한 검사·Interceptor 경로 패턴) 대상을 알 수 있음. body의 rno는 **URL 값으로 덮어쓴다**(둘이 다르면 URL이 기준)

- **(2026-11-29) 10-1-① 목록 API 리뷰**
  - 1차: 메서드(`@GetMapping` 경로 없음, `@ModelAttribute ReviewSearch`, `ResponseEntity.ok(list)`) ⭕ 그런데 **`controller` 패키지에 같은 이름의 새 클래스**로 만듦 → 🔧 ① 예외 담당이 `MvcExceptionHandler`로 바뀌어 에러가 HTML로 나감(교안 17장 ⚠️) ② 같은 빈 이름 `reviewRestController` ③ 한 자원의 API가 두 파일로 나뉨 → 기존 `restcontroller/ReviewRestController`로 옮기기
  - 2차: 옮겼지만 **기존 `detail()`(GET `/{rno}`) 자리를 덮어씀** → 상세 API가 사라지고 목록 메서드 이름이 `detail`. `PathVariable` import는 남았지만 안 씀 → 🔧 상세 메서드 복구(git diff로 원래 코드 확인 가능), 목록 메서드 이름은 `list`/`searchReview`처럼 하는 일대로

  - (2026-11-29) 교육생 요청: "앞으로 메서드명도 튜터가 지어 줘" → 명세마다 이름 명시. M10 이름표: `list`·`detail`·`write`·`update`·`delete`
  - 3차: `list` 이름 변경 + `detail`(GET `/{rno}`) 복구 ⭕ (STS 자동 빌드로 class 갱신 확인). 💅 순서가 detail → list (목록을 위로 올리면 읽기 좋음, 동작엔 영향 없음). JUnit 결과는 교육생 확인 대기

- **(2026-11-29) 10-1-② `update` 1차 리뷰**
  - 👍 `@PutMapping("/{rno}")`, `@PathVariable`+`@RequestBody`+`HttpSession`, `review.setRno(rno)`(URL 기준), image `null`, 수정 후 `selectDetail`로 다시 조회 → `ok`
  - 🔧 59행 `return` 빠짐 → 401 응답을 만들기만 하고 버림 → 비로그인도 아래로 계속 진행
  - 🔧 62행 `updateReview(rno, ...)` → 첫 인자는 **로그인 회원 번호(mno)**. 지금은 리뷰 번호를 작성자 번호로 넘김 → 권한 검사가 "리뷰 작성자 == 리뷰 번호"를 비교. 예: 3번 회원이 쓴 3번 리뷰는 **비로그인 누구나** 수정 가능(59행과 겹쳐서), 내 리뷰는 오히려 403
  - 💅 반환 타입 `ResponseEntity<Object>` → `write`처럼 `ResponseEntity<Review>` (`.build()`도 그대로 됨). 변수 이름 `member` → 다른 메서드와 같은 `loginUser`

  - 2차: `return` 추가, `updateReview(loginUser.getMno(), ...)`, `ResponseEntity<Review>`, `loginUser`로 통일 → 4개 모두 ⭕ (STS 빌드 17:51 갱신). **10-1-② 완료**

- **(2026-11-29) 10-1-③ `delete` 리뷰** — `@DeleteMapping("/{rno}")`, 401 `return`, `deleteReview(rno, loginUser.getMno())` **순서 맞음**(update와 반대인 걸 확인), `noContent().build()` ⭕ 💅 반환 타입 `ResponseEntity<Review>` → 명세는 `<Void>`(본문 없음을 타입으로 표시, 컴파일은 둘 다 됨), `loginUser	 ==` 공백. **CRUD 5개 완성** → 다음: 테스트 ⑧~⑪

- **(2026-11-29) 10-1-④ 테스트 ⑧~⑪ — 교육생 요청으로 튜터 작성**: ⑧ `list_ok`(`$.length()`, `$[0].title`, `argThat`으로 keyword 바인딩 확인) ⑨ `update_ok`(body rno=99여도 URL 1 기준, `verify(updateReview(eq(2), argThat(rno==1), isNull()))`) ⑩ `update_forbidden_403`(void → `doThrow().when().updateReview(anyInt(), any(), any())`) ⑪ `delete_noContent`(204, `verify(deleteReview(1, 2))`). 실행 결과는 교육생 STS 확인 대기
  - → 교육생 STS JUnit: **11개 전부 통과** ✅ **10-1 완료**

- **(2026-11-29) 10-2 URL 정리** — 교육생: `@RequestMapping("/api/v1/reviews")` ⭕ (클래스 한 줄로 API 5개 전부 바뀜). 테스트 URL 11곳 + 주석 1곳은 **교육생 요청으로 튜터 변경**. 👀 `configureApiVersioning()`(`usePathSegment(1, ...)`, `addSupportedVersions`, `setDefaultVersion`)은 설명만, 설정은 안 넣음(교안 "소개에 의의", Swagger 미지원, FW_10도 URL에 v1 직접). 확인 Q(v2를 만들면 v1 앱은?) → 답 없이 넘어감 → 튜터 설명: v1 주소·메서드를 **그대로 두면** 옛 앱은 계속 v1을 호출해 안 깨짐, 새 앱만 v2. 사용자가 다 옮기면 v1을 공지 후 종료. JUnit 재실행 **11개 통과** ✅ **10-2 완료**

- **(2026-11-30) 10-3-① pom** — `<dependency>`(springdoc-openapi-starter-webmvc-ui, version `${springdoc-openapi-starter-webmvc-ui-version}`)는 **교육생 요청으로 튜터 추가**. `<properties>`의 버전 키(3.0.3)도 **교육생 요청으로 튜터 추가** → 10-3-① 완료. 다음: `SwaggerConfig` 작성

- **(2026-11-30) 10-3-② `SwaggerConfig` 확인 보고** — 제목 "맛집 노트 API 명세서" ⭕(`@OpenAPIDefinition` 적용), API 5개·MVC 주소 없음, Execute **200** ✅(DB 계정 root로 복구 확인). ⚠️ 튜터 예상("`@Bean` 없으면 MVC 주소 섞임") **정정**: springdoc은 기본값으로 `@RestController`/`@ResponseBody` 메서드만 문서화하고 뷰 이름을 돌려주는 `@Controller`는 뺌 + REST 컨트롤러가 `ReviewRestController` 하나뿐 → 그룹 유무와 상관없이 5개. `@Bean` 누락 확인 방법은 **"Select a definition" 드롭다운에 "리뷰 API" 그룹이 있는가**로 바꿈. 할 일: `reviewApi()`에 M2 복습 애너테이션 추가, description 실제 설명으로
  - 교육생: "M시리즈 예제를 모른다, 상세히 알려 달라" → 이후 지난 마일스톤을 안다고 가정하지 않고 개념부터 설명. 튜터 설명: 빈 = 스프링이 만들어 보관하는 객체 / 만드는 법 ① 클래스에 `@Controller`·`@Service` 등 ② 라이브러리 클래스(`GroupedOpenApi`)는 직접 못 붙이니 **객체를 반환하는 메서드** / `@Configuration`(클래스: 빈 만드는 메서드가 있다) + **`@Bean`**(메서드: 앱 시작 때 실행해 반환값을 빈으로 보관). `@Bean`이 없으면 아무도 `reviewApi()`를 호출하지 않음 → 그룹 없음. 할 일: `@Bean` 붙이기, description 수정, 드롭다운 확인
  - 2차: `@Bean` + import ⭕ → "Select a definition"에 "리뷰 API" 그룹 확인 ✅. 💅 description "자유 기입" 남음
- **(2026-11-30) 10-3-③ 👀 교안 21~23장 설명**: `@Tag`(클래스, 섹션 제목) / `@Operation(summary, description)`(메서드) + `@ApiResponses`(상태 코드별 설명, **문서용일 뿐** 실제 코드는 ResponseEntity·핸들러) / `@Schema(description, requiredMode, example)`(DTO, `REQUIRED`도 문서 표시만 → 검증은 `@NotBlank`+`@Valid`) / +α `@Parameter`, `@ParameterObject`. 과제(맛보기): 클래스 `@Tag("리뷰 API")`, `list`·`write`에 `@Operation`, `Review`의 `title`·`rating`에 `@Schema` → 결과 대기
  - 교육생: 클래스에 `@Tag(name = "리뷰 관리")` ⭕(description 없음), `delete` 반환 타입 `<Void>`로 고침 ⭕. `@Operation`은 **교육생 요청으로 튜터가 5개 메서드 모두 작성**(summary + 실제 동작·상태 코드 201/204/401/403을 description에). 남은 것: `Review`의 `@Schema`
  - `@Tag` description도 교육생 요청으로 튜터 추가("맛집 리뷰 목록 검색·상세 조회·작성·수정·삭제 API")
  - `Review` `@Schema`도 교육생 요청으로 튜터 작성: 클래스 `title="Review(리뷰)"`, REQUIRED+example = `title`·`content`·`rating`(1~5, JSP 폼의 required와 맞춤), NOT_REQUIRED = `rno`·`mno`·`imageName`·`createdAt`·`writer`(설명에 "누가 채우는지": 자동 채번/로그인 정보/DB/조회 시). 재시작 후 Schemas `*`·예시값 확인 대기

- **(2026-11-30) 10-4-① CORS 에러 재현** — `localhost:8080` 화면 Console에서 `fetch('http://127.0.0.1:8080/api/v1/reviews')` → `blocked by CORS policy: No 'Access-Control-Allow-Origin' header` + ⭐ `net::ERR_FAILED 200 (OK)`(서버는 정상 200, 브라우저가 JS에 안 넘김) + `TypeError: Failed to fetch`(JS는 이유를 모름 → 위 빨간 줄을 봐야 함). 단순 GET이라 preflight 없음. 다음: `addCorsMappings` 작성 → 재실행·Network 탭 헤더 확인
- **(2026-11-30) 10-4-② preflight 실험** — `fetch(.../reviews/9999, {method:'DELETE'})` → 브라우저 `Response to preflight request doesn't pass access control check` + `DELETE ... net::ERR_FAILED`(상태 코드 없음). 서버 로그: `OPTIONS /api/v1/reviews/9999` 시작·끝(0ms)만. 교육생 Q "메서드는 실행됐나?" → ❌. 증거: ① DELETE 줄 없음 ② M9의 **"처리 대상:" 줄 없음**(handler가 `HandlerMethod`가 아님 = Spring이 preflight 전용 처리) ③ 0ms. GET 실험은 `ReviewRestController#list`가 찍혔던 것과 대비
- **(2026-11-30) 10-4-③ `addCorsMappings` 리뷰** — 교육생 작성: `WebConfig`에 `@Override addCorsMappings`, `addMapping("/api/v1/**")`·`allowedMethods("GET","POST","PUT","DELETE")`·`allowedOrigins("http://localhost:8080")` → **수정 없음 ⭕** (API만 엶, PATCH 없음 맞음, `*` 대신 정확한 주소). 다음: 재시작 후 GET 배열·DELETE 9999 상태 코드(예상 401)·서버 로그 확인
  - 결과: GET → 리뷰 배열 ✅, DELETE 9999 → **401** ✅ (preflight 통과 → 실제 DELETE가 `delete()`까지 가서 비로그인 401)
- **(2026-11-30) "브라우저가 localhost이고 Spring 서버는 127.0.0.1에 있는 건가?"** → 서버는 **8080 포트에 하나**. `localhost`·`127.0.0.1` = 같은 컴퓨터의 이름/IP. Origin은 브라우저가 **주소 문자열**로 비교: 화면을 연 주소(`localhost:8080`) vs fetch 대상(`127.0.0.1:8080`) → 글자가 달라 다른 Origin. 허락받은 건 "localhost 주소로 연 화면". Network 탭: 요청 `Origin` 헤더 / 응답 `Access-Control-Allow-Origin`. 확인 Q: 127.0.0.1로 화면 열고 localhost로 fetch하면? → 교육생 "실패한다" ⭕ (화면 Origin = `127.0.0.1:8080`, 허락 목록에 없음). **10-4 완료**

- **(2026-11-30) 10-5-① `EtcRestController`** — 교육생: 클래스(`@RequestMapping("/api/v1/etc")`·`@RestController`·`@Tag("기타 API", description 빈 값)`)와 `bingImage()` 시그니처(`@GetMapping("/bingimage")`·`@Operation`·`ResponseEntity<Map<String,Object>>`) 작성. **본문과 import 6개는 교육생 요청으로 튜터 작성**(UriComponentsBuilder → RestClient get/retrieve/body(ParameterizedTypeReference) → ok). `@Tag` description도 교육생 요청으로 튜터 작성. 교육생: `SwaggerConfig.etcApi()`(`@Bean`, "기타 API", `/api/v1/etc/**`) ⭕ 처음부터 `@Bean` 붙임. Swagger Execute → 응답에 `images` 배열 ✅ **10-5 RestClient 완료**. 확인 Q: 화면에서 `fetch('/api/v1/etc/bingimage')` → CORS 에러? → 교육생 "안 난다, 브라우저를 거치지 않으면 상관없다" — 결론 ⭕, 이유 보충: 이 fetch도 브라우저를 거침. ① 브라우저→우리 서버는 `/`로 시작 = **같은 Origin**이라 검사 불필요 ② 서버→Bing은 RestClient라 브라우저를 안 거침(학생 설명은 이 구간). Network 탭엔 bing.com 요청 **안 찍힘**
- **(2026-11-30) 10-5-② 👀 HTTP Interface 설명(교안 31~34장)**: MyBatis Mapper와 같은 발상(interface 선언 → proxy 구현체). `@HttpExchange`(기본 주소)·`@GetExchange`(보낸다 ↔ `@GetMapping` 받는다)·`@RequestParam`(값을 넣음, 반대 방향). `RestClient` → `RestClientAdapter` → `HttpServiceProxyFactory` → `createClient()` → `@Bean`. 컨트롤러는 주입받아 한 줄 호출, `ParameterizedTypeReference` 불필요, `@MockitoBean`으로 테스트 쉬움. API 1~2개 RestClient / 여러 개·자주 HTTP Interface. 맛집 노트는 Bing 하나라 설명만

- **(2026-11-30) M10 셀프 체크 (⭕1 △2 ❌2)**
  - Q1 리뷰 3번 삭제 REST 방식? → "POST /api/review/v1/delete, 201" ❌ → `DELETE /api/v1/reviews/3`, **204**(URL=자원 명사, 행위=메서드 / 201은 생성용, 삭제는 돌려줄 게 없음 = `noContent()`)
  - Q2 새 `/api/v1/members`가 Swagger에 안 보임 → "SwaggerConfig" △ → 정확히는 `GroupedOpenApi`의 `pathsToMatch`에 안 걸림 → `memberApi()` 그룹 추가
  - Q3 `@Schema(REQUIRED)`인 title 없이 POST → 400? → "400 발생" ❌ → 안 남. 문서 표시뿐, 막으려면 `@NotBlank`+`@Valid`
  - Q4 Talend는 되는데 React(5173)는 에러 → "CORS 설정" △ → 어디: `WebConfig.addCorsMappings`의 `allowedOrigins`에 `http://localhost:5173` 추가
  - Q5 Bing 바탕화면 → "우리 서버를 거쳐 Bing으로 요청" ⭕ (+ RestClient, 브라우저는 같은 Origin만, proxy)
  - 복습 Q: 리뷰 3번 제목만 수정 / 새 리뷰 작성 → 교육생 요청으로 튜터 답: `PATCH /api/v1/reviews/3` 200(일부 수정, 맛집 노트엔 PUT만 있어 전체를 보내야 함) / `POST /api/v1/reviews` 201. 6개 메서드 표로 정리
- **(2026-11-30) 브라우저→A→B(proxy)면 결국 B에 접근하는 건데, 브라우저→B 직접과 보안상 뭐가 다른가?** → SOP가 지키는 건 B가 아니라 **B에 로그인된 사용자의 신분(쿠키)**. 브라우저는 B 요청에 사용자의 B 쿠키를 **자동으로 붙임** → 직접 fetch면 악성 페이지가 사용자 행세로 개인 정보를 읽을 수 있어 막음. proxy면 A **서버**가 보낸 요청이라 사용자 쿠키가 없음 → A 자신으로 접근, A가 원래 가져올 수 있던 것(공개 데이터·A의 API 키)만. B는 로그인·API 키·권한·횟수 제한·IP 차단으로 스스로 지킴(proxy면 A IP로 책임 소재 명확). 은행 예시. M11 CSRF와 연결(쿠키 자동 첨부)
- **(2026-11-30) Talend에서 되는 건 브라우저를 안 거쳐서인가?** → ⭕ SOP는 **웹 페이지 안의 JS**에 거는 제한. Talend는 도구(Chrome 확장이지만 확장은 이 검사를 안 받는 권한) → Talend·Postman·curl·RestClient는 에러 없음, 화면 fetch만 막힘

### 🛠️ 트러블슈팅
- **(2026-11-30) Chrome Console 붙여넣기 경고** ("Type 'allow pasting'"): 에러 아님, Self-XSS 방지 장치. 이해한 코드만 실행 → `allow pasting` 직접 타이핑 후 붙여넣기 or 코드 직접 타이핑
- **(2026-11-29) 튜터 쪽 검증 도구 문제**: 이 세션 후반에 Claude가 PowerShell로 돌린 `mvnw` 결과(compile EXIT=0, surefire 리포트)가 **실제로 새로 실행된 결과가 아니었음**(리포트가 옛것: `ReviewRestControllerTest` 4개로 나옴, 실제 7개). → 9-5 "테스트 전부 통과", M9 마지막 compile OK는 **검증 안 된 것**으로 정정. 앞으로 테스트는 교육생이 STS `Run As > JUnit Test`로 돌린 결과를 기준으로. 원인: 이 PC의 명령줄엔 **JDK가 없음**(`java -version` 출력 없음, `C:\Program Files\Java` 없음) → `mvnw`가 아무것도 못 하고 끝남. STS는 자체 JRE로 빌드하므로 STS의 자동 빌드(`.class` 갱신 시각)와 JUnit 창이 유일한 실행 근거
- **(2026-11-30) Swagger에서 `GET /api/v1/reviews` → 500**: 응답은 `application/problem+json` + `"detail":"Internal Server Error"`(M8 8-6-5 핸들러가 내부 정보 숨김 ⭕). Swagger 화면의 **Server response**(실제 결과) vs **Responses**(명세서: 200·500 나열)를 헷갈림 → 실제는 500. STS Console의 `Caused by:` = `Access denied for user 'ssafy'@'localhost' to database 'matzip'` → **Swagger 문제가 아니라 DB 권한 문제**. `application.properties` 계정이 `root/1234` → `ssafy/ssafy`로 바뀌었는데 MySQL의 `ssafy` 계정엔 `matzip` 권한이 없음. 교훈: 응답이 숨기면 **로그의 Caused by**가 진짜 원인 / "방금 바꾼 것"부터 의심

### ❓ 내가 한 질문

- **(2026-11-29) 수정 후 왜 `selectDetail(rno)`로 다시 꺼내나? 파라미터 `review`를 반환하면 안 되나?** → 파라미터 `review` = **클라이언트가 보낸 것**, 다시 조회 = **DB에 실제로 저장된 것**. ① body에 없는 필드는 비어 있음: `{title, content, rating}`만 보내면 `mno` 0, `createdAt` null ② UPDATE SQL이 바꾸는 건 `title·content·rating·image_name` 4개뿐 → body에 `"createdAt":"2000-01-01"`·`"mno":99`를 넣어 보내면 응답엔 그대로 나오지만 DB는 안 바뀜 = **응답이 거짓말** ③ 대가는 SELECT 1번 더. 실무에선 다시 조회(정확) / 204만(본문 없음) / body 그대로(간단, 위험 감수) 중 팀이 고름 → 맛집 노트는 다시 조회

- **(2026-11-30) `SwaggerConfig` 없이도 Swagger가 뜨는 이유는?** → **Boot 자동 구성(Auto-Configuration)**. starter jar 안의 `META-INF/spring/...AutoConfiguration.imports`에 springdoc 설정 클래스가 등록돼 있어서, 의존성만 추가해도 Boot가 `/v3/api-docs`·`/swagger-ui` 빈을 알아서 만든다(DataSource·MyBatis가 properties만으로 되는 것과 같은 원리). 이때 문서는 **기본값**: 제목 "OpenAPI definition", 버전 "v0", 그룹 없이 **모든 Controller**를 스캔. `SwaggerConfig`는 "띄우는" 코드가 아니라 **기본값을 바꾸는** 코드(제목·버전 = `@OpenAPIDefinition`, 보여 줄 범위 = `GroupedOpenApi`). 자동 구성은 `@ConditionalOnMissingBean` 같은 조건으로 "내가 만든 빈이 있으면 내 것 우선"

- **(2026-11-30) `@Bean` 붙이기 전엔 그룹이 아니라 모든 REST API를 보여 준 건가?** → ⭕ 그룹이 없으면 springdoc이 **기본 문서 하나**에 JSON 반환 API 전부를 담음. 지금은 REST 컨트롤러가 하나라 같아 보였을 뿐. 컨트롤러가 늘면(예: `/api/v1/members`) 그룹 없음 = 한 문서에 섞임 / 그룹 있음 = `pathsToMatch`로 걸러 그룹별 문서. `GroupedOpenApi` = "이 문서에 어떤 주소를 담을지" 필터

- **(2026-11-30) `@Schema`·`@Tag`·`@Operation`을 쓰는 이유는?** → API를 쓰는 사람(프론트·앱·다른 팀, 코드를 못 봄)이 **문서만 보고 바로 쓰게**. 동작은 안 바뀌고 문서만 바뀜. 없으면: 섹션 이름 = 클래스 이름 / API 옆 설명 없음(로그인 필요?, 403?, 응답 body?) / 필드가 전부 같아 보임(mno도 보내야 하나? rating 범위?), Try it out이 `"string"`·`0`. 따로 쓴 문서(엑셀·노션)는 코드가 바뀌면 거짓말이 되지만, 애너테이션은 코드 옆에 있고 서버 켤 때마다 **최신 코드로 문서 재생성**. ⚠️ 문서에 적을 뿐 강제 안 함 → 코드 바꾸면 설명도 같이

- **(2026-11-30) SOP는 브라우저에 구현돼 있나?** → ⭕ 브라우저(Chrome·Edge 등)의 보안 규칙. 서버는 요청을 **정상 처리하고 200을 보냄** → 브라우저가 응답에 허락 헤더가 없으면 JS에 안 넘김 → 에러는 **브라우저 Console에만**(서버 로그엔 요청이 찍힘). Talend·curl·서버→서버(`RestClient`)는 해당 없음. 해결: 내 서버면 CORS 헤더(`addCorsMappings`), 남의 서버면 proxy(10-5). 확장 프로그램은 내 브라우저에서만 통함
- **(2026-11-30) `fetch(...)` 한 줄은 무슨 코드라서 서버가 할 일이 있나?** → 브라우저 JS가 HTTP 요청을 보내는 함수. Swagger Execute·Talend와 **같은 `GET /api/v1/reviews` 요청** → 서버는 평소대로 Interceptor 로그 → `list()` → Service → MyBatis → 200 JSON. 차이는 응답 도착 **후 브라우저**에서(다른 Origin + 허락 헤더 없음 → JS에 안 넘김). 실무: React 화면(5173)이 API(8080)를 fetch할 때 → API 서버가 허락
- **(2026-11-30) "그럼 서버 코드는 실행된 거잖아요"** → ⭕ SOP/CORS는 **읽기**를 막지 실행을 막지 않음. 단순 요청(GET, form POST)은 서버 코드 실행됨(원래 form·img로도 보낼 수 있던 요청). PUT·DELETE·JSON POST는 **preflight(OPTIONS)에서 허락 없으면 실제 요청을 안 보냄** → 서버 코드 실행 안 됨. ⚠️ CORS는 서버 보안이 아니라 브라우저 사용자 보호 → Talend·curl은 그냥 보냄. 서버 보호는 401·403 검사, Spring Security. `allowedMethods` = preflight에서 허락할 메서드
- **(2026-11-30) 쓰기 요청은 아예 서버에 가기 전에 막히나?** → 기준은 읽기/쓰기가 아니라 **단순 요청 여부**. JSON POST(`write`)·PUT·DELETE = preflight 대상 → 거절되면 실제 요청 안 보냄. ⚠️ form 형식 POST는 쓰기인데도 단순 요청 → 서버 실행됨(CSRF는 Security에서 따로 막음, M11). OPTIONS 자체는 서버에 감(서버가 거절 응답 → 브라우저가 본 요청 생략). 선택 실험: `DELETE /api/v1/reviews/9999` fetch → Network 탭에 OPTIONS만
- **(2026-11-30) `allowedOrigins`의 localhost:8080은 나중에 프론트가 올라갈 포트?** → ⭕ 개념상 **API를 fetch하는 화면(프론트)의 주소**를 적음(API 서버 자신 아님). 지금은 실험용(JSP 화면 localhost:8080 → 127.0.0.1로 일부러 다른 Origin). JSP가 같은 Origin으로 부르면 CORS 불필요. React·Vue 개발 = `http://localhost:5173`, 배포 = 실제 도메인. API 서버는 계속 8080. 여러 개 쉼표 가능, `"*"`는 실습용
- **(2026-11-30) CORS 설정은 어디서?** → **API를 가진 서버**(허락 헤더는 응답에 실림). 맛집 노트: `config/WebConfig`에 `addCorsMappings` `@Override`. 3가지 위치: ① `@CrossOrigin`(컨트롤러·메서드) ② `addCorsMappings`(WebMvcConfigurer, 보통) ③ `CorsConfigurationSource` 빈(Security 사용 시, Filter 단계라 MVC 설정보다 먼저 막을 수 있음 → M13에서 이동)

### ⏭️ 남은 일
- [x] 10-1 CRUD 완성: 목록·검색 GET / 수정 PUT / 삭제 DELETE 204 / 남의 글 403 테스트 / `ReviewRestControllerTest` 추가 (2026-11-29, 테스트 11개 통과)
- [x] 10-2 URL `/api/v1/reviews` + 👀 API Versioning (2026-11-29)
- [x] 10-3 Swagger (springdoc 3.x) + `@Tag`·`@Operation`·`@Schema` (2026-11-30)
- [x] 10-4 CORS (👀 + `addCorsMappings`) (2026-11-30)
- [x] 10-5 RestClient (Bing proxy) + 👀 HTTP Interface (2026-11-30)
- [x] 셀프 체크 (교안 18·24·35장) (2026-11-30)
- [ ] Notion 업로드 → 학습 정리 스레드 담당
- ⏸️ (선택, 안 함) `index.jsp` 배경에 Bing 이미지 / HTTP Interface 🔍 직접 구현

### 📌 다음 세션 시작점
**(2026-11-30) M10 완료 ✅ → M11 챕터로 이동** (아래 M11의 📌 참고)

다음 세션 시작할 때:
1. Notion [ Spring Framework ] → **Spring Security pt.1**(요약 페이지 → 상세 페이지) 먼저 읽고, 교육생은 교안을 미리 안 읽었으니 **개념부터 설명**(지난 마일스톤 예제를 안다고 가정하지 말 것)
2. 연결고리: M10에서 나온 "쿠키가 자동으로 붙는다"(proxy 보안 질문) → CSRF, CORS 설정은 M13에서 `CorsConfigurationSource`로 이동
3. M10 Notion 페이지는 학습 정리 스레드에서 올림 → 링크가 생기면 M10 제목에 추가
- 짚을 사소한 것(선택): `EtcRestController`는 요청마다 `RestClient.create()` → 실무에선 빈으로 한 번만(교안 30장 💡)
- 검증: 명령줄 JDK 없음 → STS 결과 기준. M10 커밋은 아직 안 함(교육생이 요청하면)

<details><summary>지난 📌 (2026-11-30 오전, M10 10-3 진행 중)</summary>

**(2026-11-30) M10 10-3 진행 중: ① pom 완료(교육생 요청으로 튜터 추가) · ② `SwaggerConfig` 교육생 작성(리뷰 전) · DB 500 트러블슈팅 해결 → 다음: `SwaggerConfig` 리뷰**

다음 세션 시작할 때:
1. **DB 확인**: `application.properties` 계정이 `root`/`1234`로 돌아가 있음(교육생이 (A) 선택한 것으로 보임). 서버 재시작 → Swagger `GET /api/v1/reviews` Execute → **Server response Code 200** 확인부터. 남은 확인 Q: "DB 권한 문제일 때 MVC `/review/list`도 에러가 날까?"(답: 난다 — 같은 Service·Mapper·DataSource를 씀, 차이는 HTML 에러 화면 vs ProblemDetail)
2. **`config/SwaggerConfig` 리뷰** (2026-11-30 교육생 작성, 아직 리뷰 안 함)
   - 👍 `@Configuration`, `@OpenAPIDefinition(info=@Info(title·version·description))`, builder 체인(`group`·`pathsToMatch`·`build`), import 정확
   - 🔧 `reviewApi()`에 **`@Bean`이 없음** → 그냥 메서드라 스프링이 호출하지 않음 → 그룹이 안 생기고 기본 문서(모든 Controller)가 그대로 나옴. 교육생이 직접 원인 찾게: "제목은 바뀌었는데 MVC 주소가 아직 보인다 → 왜?" (M2 `@Configuration`+`@Bean` 복습)
   - 💅 `public` 생략(동작엔 무관), description "자유 기입"은 실제 설명으로
   - 이후 보고 받기: 제목, API 개수(5개), Execute Code
3. 관찰 과제(2026-11-30 냄, 답 대기): 기본 Swagger(SwaggerConfig 없을 때)의 제목·버전, MVC 주소 섞임 여부 → `pathsToMatch` 필요성과 연결
4. 👀 `@Tag`·`@Operation`·`@Schema`(교안 21~23장) 설명 → 교안 24장 확인 Q
5. 그다음 10-4 CORS → 10-5 RestClient → 셀프 체크 → Notion 업로드
- 짚을 사소한 것(선택): `ReviewRestController.delete` 반환 타입 `<Review>` → 명세 `<Void>`, `loginUser	==` 탭 문자
- 검증: 명령줄에 JDK가 없어 `mvnw`가 안 돌아감 → STS 결과 기준. MySQL CLI 조회는 권한 분류기에 막힘(앱 계정 사용) → DB 상태도 교육생 화면 기준

</details>

<details><summary>지난 📌 (2026-11-29)</summary>

**(2026-11-29) M10 진행: 10-1·10-2 완료, 10-3 Swagger는 개념 설명(교안 19·20장)과 명세까지 전달함 → 다음: 교육생이 10-3 작성**

다음 세션 시작할 때:
1. 10-3 명세를 짧게 다시 보여 주고 교육생이 작성하게 한다.
   - ① `pom.xml`: `<properties>`에 `springdoc-openapi-starter-webmvc-ui-version` = `3.0.3`. 의존성은 `org.springdoc:springdoc-openapi-starter-webmvc-ui`, version은 `${...}`로 참조
   - ② `config/SwaggerConfig`(`@Configuration`): `@OpenAPIDefinition(info=@Info(title="맛집 노트 API 명세서", version="v1", description 자유))`, 빈 메서드 `reviewApi()` → `GroupedOpenApi.builder().group("리뷰 API").pathsToMatch("/api/v1/reviews/**").build()`
   - ③ 서버 완전 재시작 → `/swagger-ui/index.html` → API 5개 확인 → `GET /api/v1/reviews` Try it out → Execute
   - 교육생이 보고할 것: 제목, API 개수, Execute 결과 상태 코드
2. 리뷰한 뒤 👀 `@Tag`·`@Operation`·`@Schema`(교안 21~23장)를 설명하고, 교안 24장 확인 Q를 낸다.
3. 그다음 10-4 CORS → 10-5 RestClient → 셀프 체크 → Notion 업로드 순서로 간다.
- 짚을 사소한 것(선택): `ReviewRestController.delete`의 반환 타입이 `ResponseEntity<Review>`인데 명세는 `<Void>`였음, delete의 `loginUser	==` 사이 탭 문자
- 커밋: M10 변경(10-1·10-2)은 2026-11-29 세션 끝에 로컬 커밋함(푸시는 안 함)
- 검증: 명령줄에 JDK가 없어 `mvnw`가 안 돌아감 → 테스트는 교육생의 STS JUnit 결과를 기준으로

</details>

---

## M11. Spring Security 기초 — ✅ 완료 (2026-12-01) · Notion: 학습 정리 스레드에서 업로드 예정

> 교안: Notion [Spring Security pt.1] Part A(입문 요약) + Part B 5·6장 · 샘플: FW_11 (⚠️ `SampleDemo/`에 FW_11 zip이 없음 → 의존성은 FW_13 pom으로 확인)

### ✅ 한 일
- (2026-12-01) 11-1 👀 개념 설명 (Part A 1~4장)

### 📚 배운 개념
- **지금 맛집 노트의 방식**: 로그인 = `MemberService.login` 비교 → 세션 `loginUser` / 막기 = `LoginCheckInterceptor` / 작성자 = Service mno 비교 403. 문제: 비밀번호 평문, 막을 경로를 손으로 관리 → Security가 표준 방식으로 대신
- **인증(Authentication)** = 너 누구야(로그인) / **인가(Authorization)** = 해도 돼(권한). 출입증 발급 vs 문 열기, 인증이 먼저. Principal(사용자)·Credentials(비밀번호)·Role/Authority(`ROLE_USER`)
- **Security는 Filter**: DispatcherServlet 앞의 `SecurityFilterChain`에서 동작 (Interceptor는 MVC 안) → MVC에 닿기 전에 막음. M10 "CORS를 Security로 옮기는 이유"와 연결
- **인증 흐름**: 인증 Filter → `AuthenticationManager` → `AuthenticationProvider` → `UserDetailsService`(조회) + `PasswordEncoder`(비교) → 성공 시 `SecurityContext`에 저장 (세션 `loginUser` 자리). 우리가 등록하는 건 두 부품
- **인가**: `AuthorizationFilter`가 URL 규칙(`hasRole`·`authenticated`·`permitAll`)으로 검사. 로그인 안 함 = **302**(로그인 화면), 로그인했지만 권한 없음 = **403**

### 🙋 내 답변과 피드백
- **(2026-12-01) 11-1 확인 Q**
  - Q1 `LoginCheckInterceptor`는 인증/인가? → "인증" △ → **인가**에 가까움: 비밀번호 확인 없이 세션 `loginUser` 유무로 접근 허락 결정 = `authenticated()` 규칙과 같음. 진짜 인증은 `MemberController` 로그인 POST + `MemberService.login`. → 인가는 `SecurityFilterChain`(M11), 인증은 `UserDetailsService`+`PasswordEncoder`(M11 연습 → M12 DB)
  - Q2 로그인한 USER가 ADMIN 주소 → "403" ⭕
- **(2026-12-01) 11-2 pom 리뷰** — `spring-boot-starter-security` ⭕, `spring-security-test`(test) ⭕, 주석 ⭕. 🔧 세 번째 artifactId `spring-boot-starter-taglibs` → **`spring-security-taglibs`** (groupId `org.springframework.security` = Security 프로젝트 라이브러리라 `spring-security-` 접두사, `spring-boot-starter-`는 Boot 스타터용). 💅 들여쓰기 탭·공백 혼용

### 🛠️ 트러블슈팅
- **(2026-12-01) `@WithMockUser` 테스트가 전부 302로 실패**: Boot 4에서 Security용 MockMvc 연결이 `spring-boot-security-test`로 분리됨 → `spring-boot-starter-security-test`(test)로 교체. 교훈: Boot 4는 테스트 지원이 모듈별 `-test` 스타터로 나뉨(`webmvc-test`와 같은 패턴), 교안·샘플이 Boot 3식이면 확인 필요
- **(2026-12-01) `기본 클래스 com.study.matzip.MatzipNoteApplication을(를) 찾거나 로드할 수 없습니다` (ClassNotFoundException)**: pom 세 번째 artifactId를 `spring-starter-taglibs`로 (또 잘못) 고침 → Maven이 못 찾음 → STS 컴파일 중단 → `target/classes/com/study/matzip/` 자체가 없음 → 실행할 class 없음. 교훈: 이 에러는 코드가 아니라 **빌드 실패** 신호 → pom 빨간 줄·Problems 탭부터. 해결: `spring-security-taglibs` + `Maven > Update Project` (+ `Project > Clean`)

- **(2026-12-01) 11-2 관찰** — 교육생: `/` → 로그인 화면, Swagger → 로그인 요구, `/logout` → 로그아웃 확인 화면 ✅ (generated password·`user` 로그인은 보고 없음)
- **(2026-12-01) 의존성만 넣었는데 왜 전부 막혔나** → Boot 자동 구성(Swagger와 같은 원리): 모든 요청 인증 필요, 기본 `/login`·`/logout`, 사용자 `user` + 실행마다 새 password(메모리). `@ConditionalOnMissingBean` → 같은 종류 빈을 만들면 기본값 대체. 바꿀 빈 표: PasswordEncoder(11-3) / UserDetailsService(11-4→M12) / SecurityFilterChain(11-5)
- **(2026-12-01) 11-3 설명·명세**: PasswordEncoder = `encode`·`matches`, 평문 저장의 위험, `createDelegatingPasswordEncoder()` = bcrypt + `{bcrypt}` 접두사(방식 교체 쉬움), salt로 매번 다른 암호문 → `matches`로 비교. 👀 RoleHierarchy = ADMIN이 USER 권한 포함 → `hasRole("USER")` 하나로. 명세: `security.config.SecurityConfig`(`@Configuration`+`@EnableWebSecurity`), `passwordEncoder()`, `roleHierarchy()`(`withDefaultRolePrefix().role("ADMIN").implies("USER").build()`). 확인 Q: 재시작 후 브라우저에서 달라지는 것?

- **(2026-12-01) 11-3 `SecurityConfig` 리뷰** — `@Configuration`+`@EnableWebSecurity`, `passwordEncoder()`(`createDelegatingPasswordEncoder()`), `roleHierarchy()`(`withDefaultRolePrefix().role("ADMIN").implies("USER").build()`), import ⭕. 🔧 위치 `com.study.matzip.config` → 명세 `security.config`(M12의 `security.dto`·`security.service`와 모으기, Refactor > Move). 교육생 관찰 "로그인 과정이 없어졌다" → 이 코드 때문 아님(SecurityFilterChain 미변경 = 기본값 유지). 추정: **devtools가 재시작 시 세션을 저장·복원** → 아까 `user` 로그인 세션 유지. 확인 요청: 시크릿 창, generated password 여전히 출력?, (선택) `user` 로그인 시 PasswordEncoder 빈 때문에 실패 가능성

  - 확인: 세션 지우니 다시 로그인 요구 ✅ (devtools 세션 복원이 원인이었음), `security.config`로 이동 ✅ → **11-3 완료**
- **(2026-12-01) 11-4 설명·명세**: `UserDetailsService.loadUserByUsername` → `UserDetails`(아이디, 암호화된 비밀번호, 권한) → `PasswordEncoder.matches`. 이 빈을 만들면 기본 `user`·generated password 사라짐. `User.builder().username().password(encode 필수, 평문이면 "no PasswordEncoder mapped for id null").roles()(ROLE_ 자동).build()`. 명세: `userDetailsService(PasswordEncoder passwordEncoder)` → `InMemoryUserDetailsManager(user@matzip.com/1234 USER, admin@matzip.com/1234 ADMIN)`. 테스트 `security.UserDetailsServiceTest`(`@SpringBootTest`) `loadUser_admin()`: notNull / matches / ROLE_ADMIN(stream anyMatch). 확인: JUnit, generated password 사라짐, user@matzip.com 로그인(화면 로그인 상태는 M12에서 연결)

- **(2026-12-01) 11-4 `userDetailsService` 리뷰** — (교육생 "사용자 2명 어떻게 넣어?" → 3단계 가이드: UserDetails 변수 + User.builder 체인 / admin 같은 방식 / 생성자에 user, admin) → 작성: `UserDetails admin/user = User.builder().username().password(passwordEncoder.encode("1234")).roles().build()`, `new InMemoryUserDetailsManager(admin, user)`, import ⭕ **수정 없음**. 💅 user 블록 들여쓰기 한 칸 더. `security/UserDetailsServiceTest.loadUser_admin()`(notNull / matches / ROLE_ADMIN)은 **교육생 요청으로 튜터 작성** → STS JUnit 결과·generated password 사라짐 확인 대기. 선택 실험: ROLE_USER 검사 추가 시 실패(RoleHierarchy는 해석 규칙)

  - → 교육생 STS JUnit: `UserDetailsServiceTest` **통과** ✅ **11-4 완료**
- **(2026-12-01) 11-5 설명·명세** (교안 6-3·6-6·6-7): `SecurityFilterChain` = 기본값 대신 우리 규칙, `HttpSecurity` 메서드 = 필터 스위치(authorizeHttpRequests→AuthorizationFilter, formLogin, logout). ① 위에서부터 처음 맞는 규칙 하나(구체적→넓은, `anyRequest()` 맨 끝) ② 직접 만들면 기본 기능 꺼짐 → `formLogin`·`logout`을 `Customizer.withDefaults()`로 다시 켜기. 명세: `securityFilterChain(HttpSecurity http) throws Exception` → `/review/write`, `/review/*/edit`, `/review/*/delete` → `hasRole("USER")` / `anyRequest().permitAll()` / formLogin·logout withDefaults / `http.build()`. 확인: `/`·목록·Swagger 200, `/review/write` → `/login`, user 로그인 후 write 화면. ⚠️ POST 폼·Swagger 쓰기 요청은 **CSRF로 403**(M12), 화면 로그인 표시는 세션 `loginUser` 기준이라 안 바뀜

- **(2026-12-01) 11-5 `securityFilterChain` 리뷰** — `requestMatchers(3개).hasRole("USER")` → `anyRequest().permitAll()`(맨 끝) → formLogin·logout withDefaults → `http.build()` **수정 없음 ⭕**. 브라우저 확인 대기

  - 브라우저: 비로그인 `/review/write` → Security `/login` ✅ → user 로그인 후 `/review/write` → **`/member/login`(옛 로그인창)** → 원인: 문지기 2명. ① Security Filter는 `SecurityContext` 보고 통과 ② `LoginCheckInterceptor`는 세션 `loginUser`를 봄(Security 로그인은 안 넣음) → redirect. **11-5 완료**
- **(2026-12-01) 11-6 명세**: `WebConfig`에서 `addInterceptor(loginCheckerInterceptor)...order(1)` 문장과 필드 삭제, `LoggingInterceptor`는 유지, 클래스 파일은 M12에서 정리. 확인: 로그인 후 write 화면 열림, 등록 시 CSRF 403. Controller는 아직 세션 `loginUser`로 mno → M12 `@AuthenticationPrincipal`

- **(2026-12-01) 11-6** — 교육생: `WebConfig`의 `LoginCheckInterceptor` 필드·등록 문장을 **주석 처리** ⭕ (LoggingInterceptor 유지). 삭제는 M12에서 클래스와 함께. 브라우저 확인(로그인 후 write 화면, 등록 시 403)은 보고 없음
- **(2026-12-01) 11-7 명세**: `security/SecurityConfigTest` `@SpringBootTest`+`@AutoConfigureMockMvc`(`org.springframework.boot.webmvc.test.autoconfigure`). `anonymous_access()`(/ 200, /review/list 200, /review/write 3xx) / `user_canWrite()` @WithMockUser USER 200 / `admin_canWrite()` ADMIN 200(RoleHierarchy) / `guest_forbidden()` GUEST 403. **테스트 코드는 교육생 요청으로 튜터 작성**(@AutoConfigureMockMvc 패키지 4.1.x jar에서 확인). JUnit 결과 대기 → 다음: 전체 테스트 돌려 깨지는 것 원인 보기

- **(2026-12-01) 11-7 1차 실행**: `anonymous_access`만 통과, `@WithMockUser` 3개 실패. 원인: **Boot 4는 MockMvc ↔ Security 테스트 연결(SecurityMockMvc customizer)을 `spring-boot-security-test` 모듈로 분리** → `spring-security-test`만으로는 `@WithMockUser` 정보가 Filter에 안 넘어감 → 302. (튜터 안내 실수: 교안·샘플의 Boot 3식 의존성을 그대로 안내) 해결: pom의 `spring-security-test`를 **`org.springframework.boot:spring-boot-starter-security-test`(test)** 로 교체 (= spring-security-test + spring-boot-security-test, Maven Central 4.1.2 pom 확인)

  - → pom 교체 후 `SecurityConfigTest` **4개 모두 통과** ✅. 다음: 전체 테스트 실행, 실패 클래스·메서드·Failure Trace 첫 줄 보고 요청(예상: `@WebMvcTest` 슬라이스는 `SecurityConfig`(@Configuration)를 안 띄워 Boot 기본 보안 = 모든 요청 인증 + CSRF)

- **(2026-12-01) 11-7 전체 테스트: 16개 실패** = `ReviewControllerTest` 5 + `ReviewRestControllerTest` 11 (`@WebMvcTest` 전부). 원인: 슬라이스는 `SecurityConfig`(@Configuration)를 안 띄움 → Boot 기본 보안(모든 요청 인증 + CSRF) → GET 401/302, 쓰기 403, `sessionAttr("loginUser")`는 Security가 모름. `@SpringBootTest`(DAO·Service)는 HTTP 요청이 아니라 무관. 처방(M11 임시): 두 클래스에 **`@AutoConfigureMockMvc(addFilters = false)`** → Filter(Security) 없이 컨트롤러 로직만 검사, 보안 규칙은 `SecurityConfigTest`. M12에서 컨트롤러를 `@AuthenticationPrincipal`로 바꿀 때 제거 + `user(...)`·`csrf()`로 전환

  - 교육생: `addFilters = false` 추가 → 실패 16 → **1** (`ReviewControllerTest.write_notLoggedIn_redirectToLogin`). 원인: 이 테스트는 `LoginCheckInterceptor`의 `/member/login` redirect를 검사하던 것 → Interceptor 제거(11-6) + Filter 끔 → 컨트롤러까지 들어가 `loginUser` null → NPE → 500. "역할이 끝난 테스트": 비로그인 차단은 Security가 하고 `SecurityConfigTest.anonymous_access`가 검사 → **삭제** 지시. REST `write_notLoggedIn_unauthorized`(401)는 컨트롤러가 직접 null 검사라 통과(M12에서 정리)

  - 교육생: 테스트 삭제 → **전체 테스트 통과** ✅ **11-7 완료, M11 실습 완료**
- **(2026-12-01) M11 셀프 체크** (5문항)
  - Q1 (a) 비로그인 /review/write, (b) GUEST → "(a) 인증 302 (b) 인가 403" ⭕
  - Q2 `formLogin` 빼먹으면? → "모르겠다" → 로그인 화면·`POST /login` 처리 필터가 없음 → 보낼 곳이 없어 403. 직접 만든 체인엔 `http.xxx()`로 켠 필터만, 기본 설정은 `@ConditionalOnMissingBean`으로 통째로 빠짐 → withDefaults로 다시 켬
  - Q3 `anyRequest().permitAll()` 다음 `requestMatchers` → "들어가짐, permitAll이 먼저라서" ⭕ (실제로는 anyRequest 뒤 규칙은 시작 시 에러)
  - Q4 encode 없이 password → "안 됨, encode해야 하고 matches로 비교" △ → 이유: `{bcrypt}` 접두사 없음 → "no PasswordEncoder mapped for id null" / salt로 매번 다른 암호문 + 단방향이라 equals 불가
  - Q5 Filter 장점 + 문지기 → "더 앞단에서 막는다, 문지기 2명이라 2번 로그인" △ → 보충: 모든 요청(정적·JSP)을 MVC 전에, 검증된 표준(로그인·세션·CSRF·암호화). 두 문지기가 **다른 출입증**(`SPRING_SECURITY_CONTEXT` vs `loginUser`)
  - 결과: ⭕2 △2 ❌1

### ❓ 내가 한 질문
- **(2026-12-01) 로그인 처리를 Filter로 막으면 좋은 점?** → ① MVC 전에 끊음(비로그인 큰 파일 업로드를 multipart 해석 전에 차단) ② DispatcherServlet을 안 거치는 요청까지 모든 요청을 한 규칙 표로(addPathPatterns 누락 위험 없음) ③ 로그인·로그아웃·CSRF·세션·Remember-Me·302/403이 체인으로 이미 구성(직접 만들면 누락) ④ 관심사 분리(WebConfig=MVC, SecurityConfig=보안, 컨트롤러는 로그인 확인 안 함). 단점: Advice가 못 잡음, 메서드 단위는 모름 → 메서드 보안(M12). 실무: 로그인·권한 = Security, 로그 등 = Interceptor
- **(2026-12-01) Security의 로그인 정보는 어디에 저장되나?** → ① 계정 목록(비교 대상): 지금 `InMemoryUserDetailsManager` = 서버 메모리 → M12에서 member 테이블 ② 로그인 상태: `Authentication`(principal, authorities) → `SecurityContext` → 요청 처리 중엔 `SecurityContextHolder`(ThreadLocal), 요청 사이엔 **세션 `SPRING_SECURITY_CONTEXT`**, 브라우저는 `JSESSIONID`. 매 요청 Filter가 세션에서 꺼내 올리고 끝나면 비움. 옛 `loginUser`와 비교표. 설명되는 것: 로그인 후 `/member/login`, 쿠키 삭제·시크릿 창, devtools 세션 복원
- **(2026-12-01) `securityFilterChain` 코드 한 줄씩?** → `authorizeHttpRequests(authorize -> ...)` = AuthorizationFilter 규칙(람다: 규칙 적는 종이) / `requestMatchers(3개)` = 대상(`*` 한 칸, `**` 여러 칸, GET·POST 모두) / `hasRole("USER")` = 조건(ROLE_ 자동, 계층) / `anyRequest().permitAll()` = 나머지 누구나, 맨 끝 / `formLogin(withDefaults())` = UsernamePasswordAuthenticationFilter, GET·POST `/login` / `logout(withDefaults())` = LogoutFilter, `/logout` 확인 화면 / `http.build()` = 체인 완성
- **(2026-12-01) 그렇다면 Interceptor `postHandle()`이 수행되나?** → ❌ 건너뜀(컨트롤러가 **정상으로** 끝났을 때만). preHandle ✅ → 💥 → postHandle ⏭️ → 예외 핸들러 ✅ → afterCompletion ✅(ex = null, 핸들러가 처리했으니). 못 잡은 예외일 때만 ex에 값. M9에서 `LoggingInterceptor`가 postHandle을 지우고 pre + afterCompletion만 둔 이유
- **(2026-12-01) Service에서 예외가 나면 ExceptionHandler로 던지나?** → 결과적으로 거기로 가지만, Service는 그냥 `throw`. 예외는 자바 규칙대로 **호출의 반대 방향으로** 올라감(Service → Controller → DispatcherServlet) → DispatcherServlet이 맞는 `@ExceptionHandler`를 **찾아서 넘김**. ① Service는 누가 처리할지 모름(부른 컨트롤러 패키지에 따라 Mvc/Rest 핸들러) ② 중간 try-catch가 잡으면 거기서 끝 ③ 처리를 한 곳에 모아 Controller가 깔끔(M8)
- **(2026-12-01) (예외) Handler는 프레임워크 어느 단계에?** → "handler" = 컨트롤러 메서드(M9 `Object handler`)와 구분. 예외 핸들러는 **DispatcherServlet 안, 컨트롤러가 예외를 던진 직후의 HandlerExceptionResolver 단계**: 1) `@ExceptionHandler`(@(Rest)ControllerAdvice) 2) 예외 클래스 `@ResponseStatus` 3) Spring 기본 처리. 못 잡으면 컨테이너 → `/error`(BasicErrorController). 전체: Filter(Security) → DispatcherServlet → HandlerMapping → Interceptor pre → Controller → 💥 → ★예외 핸들러 → 렌더링 → afterCompletion → (못 잡으면 /error). Security 403을 Advice가 못 잡는 이유, afterCompletion ex가 null인 이유(M9)와 연결
- **(2026-12-01) `MvcExceptionHandler` 없이 `error/403.jsp`만 있으면 ForbiddenException 때 자동으로 가나?** → 지금은 ❌ `500.jsp`. Boot `/error`(BasicErrorController)는 **상태 코드**로 `error/403` → `error/4xx` → Whitelabel 순으로 찾음. `ForbiddenException`은 평범한 RuntimeException이라 500 취급. 클래스에 `@ResponseStatus(HttpStatus.FORBIDDEN)`를 붙이면 자동으로 403.jsp. 차이: 그 경우 `msg` 없음(Boot 값 status·error·path, message는 기본 숨김), 로그 없음, 화면/REST 구분 없음 → 핸들러를 만든 이유. 보충(정정): Security 403은 `sendError(403)` → Boot `/error`가 이어받아 `error/403.jsp`가 뜰 수 있음(`@ControllerAdvice`는 안 거침)
- **(2026-12-01) GET 빼고 다 막힌 상태?** → CSRF 토큰 없는 POST·PUT·PATCH·DELETE가 403. 예외: Security 기본 `/login`·`/logout` 화면은 토큰 자동 포함. 메서드 금지가 아니라 "토큰 확인 실패로 거절"
- **(2026-12-01) `RestExceptionHandler.handleForbiddenException`은 REST용인가?** → ⭕ `basePackageClasses = ReviewRestController.class` → restcontroller 패키지만, JSON ProblemDetail. 화면 쪽은 `MvcExceptionHandler` → `error/403`. 던지는 곳: `ReviewServiceImpl` 작성자 아님. ⭐ Security 403(CSRF·hasRole)은 **Filter에서** 응답을 끝내서 `@(Rest)ControllerAdvice`(DispatcherServlet 안)가 못 잡음. Security = 주소에 들어올 자격(role), Service = 이 리뷰의 주인인지 → Service 검사는 계속 필요. Security 403 응답 모양 바꾸기는 M13 `SecurityExceptionHandlingFilter`
- **(2026-12-01) 지금은 GET 요청만 되나?** → 정확히는 **POST·PUT·PATCH·DELETE는 CSRF 토큰 없으면 403**, GET·HEAD·OPTIONS는 검사 안 함. CSRF = 쿠키 자동 첨부를 악용해 악성 페이지가 로그인 사용자 이름으로 POST(form POST는 CORS도 못 막음). 방어: 서버가 화면에 예측 불가 토큰(`_csrf`) → 쓰기 요청에서 확인. Security 기본 `/login`은 토큰 자동 포함이라 ✅, 우리 JSP form·Swagger·fetch 쓰기는 ❌ 403. GET으로 데이터를 바꾸면 안 되는 이유. M12에서 정리(교안: csrf 비활성화 + 토큰은 설명)
- **(2026-12-01) `RoleHierarchyImpl...role("ADMIN").implies("USER")`는 ADMIN에게 USER 권한을 부여하나?** → 결과적으로 ⭕, 하지만 사용자에게 `ROLE_USER`를 실제로 붙이는 게 아니라 **권한 검사 때 해석 규칙**. admin의 `getAuthorities()`는 `ROLE_ADMIN`만, `hasRole("USER")` 검사는 계층으로 확장해 통과. `withDefaultRolePrefix()` = ROLE_ 자동, implies = 포함(ADMIN ⊃ USER, 반대는 아님)
- **(2026-12-01) 세션 초기화는?** → ① `/logout` ② 브라우저 `JSESSIONID` 쿠키 삭제(F12 Application > Cookies) 또는 **시크릿 창** ③ 서버 완전 정지 후 재실행(devtools가 저장한 세션), 필요하면 Project > Clean
- **(2026-12-01) password는 Console에 나오는데 아이디는?** → 기본 사용자 아이디는 항상 `user`로 고정이라 출력 안 함. 비밀번호만 실행마다 새로 생성돼 출력

### ⏭️ 남은 일
- [x] 11-1 👀 개념 (2026-12-01)
- [x] 11-2 의존성 (security, security-test, taglibs) + 설정 없이 실행 (2026-12-01)
- [x] 11-3 `SecurityConfig` + `PasswordEncoder` + 👀 `RoleHierarchy` (2026-12-01)
- [x] 11-4 메모리 사용자 + 조회 테스트 (2026-12-01)
- [x] 11-5 `SecurityFilterChain` 맛집 노트 규칙 (2026-12-01)
- [x] 11-6 `LoginCheckInterceptor` 등록 해제 (2026-12-01, 주석 처리)
- [x] 11-7 테스트 (302/200/403) (2026-12-01, SecurityConfigTest 4개 + @WebMvcTest addFilters=false + 역할 끝난 테스트 1개 삭제, 전체 통과)
- [x] 셀프 체크 (2026-12-01, ⭕2 △2 ❌1)
- [ ] Notion 업로드 → 학습 정리 스레드 담당

### 📌 다음 세션 시작점
**(2026-12-01) M11 완료 ✅ → M12 챕터로 이동** (아래 M12의 📌, M11 정리 목록은 아래 그대로 유효)

다음 세션 시작할 때:
1. Notion **Spring Security pt.2** 먼저 읽고 개념부터 설명 (교육생은 교안 미리 안 읽음, 지난 마일스톤 안다고 가정 말 것)
2. M11이 남긴 "반쯤 바뀐 상태" 정리 목록
   - `InMemoryUserDetailsManager`(user@matzip.com / admin@matzip.com) → `CustomUserDetailsService`(member 테이블)로 교체 (UserDetailsService 빈 2개 금지)
   - Controller·JSP의 세션 `loginUser` → `@AuthenticationPrincipal` / sec 태그
   - `ReviewRestController.write()` 등의 직접 `loginUser == null` 401 검사 정리
   - CSRF: 우리 JSP form은 토큰이 없어 POST 403 (교안: csrf 비활성화 + 토큰 설명)
   - 테스트: `ReviewControllerTest`·`ReviewRestControllerTest`의 `@AutoConfigureMockMvc(addFilters = false)` 제거 → `user(...)`·`csrf()`로
   - `WebConfig`의 주석 처리된 `LoginCheckInterceptor` 줄과 클래스 파일 삭제
   - `UserDetailsServiceTest`는 DB 사용자 기준으로 수정
3. Boot 4 테스트 의존성: Security MockMvc 연결은 `spring-boot-starter-security-test`(이미 교체함)
- 커밋: M11 변경은 아직 커밋 안 함(교육생 요청 시. 이전처럼 main에 커밋 후 푸시, Claude 서명 없음, `application.properties` 줄바꿈 변경은 제외)

---

## M12. DB 회원으로 Security 로그인 — ✅ 완료 (2026-12-02 · 12-01 시작) · Notion: 학습 정리 스레드에서 업로드 예정

> 교안: Notion [Spring Security pt.2] (TODO 07~13) · 샘플: FW_11 (⚠️ zip 없음)

### ✅ 한 일
- (2026-12-01) M12 큰 그림 설명 + 12-1-① 명세

### 📚 배운 개념
- **M12 변화표**: 계정 메모리 → member 테이블 / 비밀번호 평문 → bcrypt / 로그인 화면 Security 기본 → 우리 login.jsp / 로그인 처리 Controller+`MemberService.login` → Security / 상태 `loginUser` → `SPRING_SECURITY_CONTEXT` / 컨트롤러 `getAttribute` → `@AuthenticationPrincipal` / JSP `${loginUser}` → sec 태그
- **`CustomUserDetails`** = Member를 감싸 `UserDetails`(아이디·비밀번호·권한) 모양으로 보여 주는 어댑터 / **`CustomUserDetailsService`** = `loadUserByUsername(email)` → MemberDao 조회 → CustomUserDetails. 비밀번호 비교는 Security
- 준비 재료 2개: role 컬럼(권한), 비밀번호 암호화

### 🙋 내 답변과 피드백
- **(2026-12-01) 12-1-① 명세**: `ALTER TABLE member ADD role VARCHAR(10) NOT NULL DEFAULT 'USER'`(교육생 Workbench 실행) + 본인 테스트 계정 ADMIN `UPDATE` + `schema.sql`·`Member.role` 반영. 값은 ROLE_ 없이 USER/ADMIN

- **(2026-12-01) 12-1-① 리뷰** — (교육생 요청으로 ALTER/UPDATE **문법 예시**(review.view_count 예) 제공) DB role 추가 ✅, `Member.role` ⭕. 🔧 `schema.sql`: 맨 위 `DROP DATABASE IF EXISTS matzip;` 추가 → 제거(실행하면 전체 데이터 삭제, 자동 실행 설정은 없음 확인) / 끝에 붙인 `ALTER TABLE member ADD role ...` → `CREATE TABLE member` 안으로(schema.sql = 처음부터 만들 때의 최종 모양, ALTER는 기존 DB 변경용). ADMIN 지정·SELECT 결과 대기

  - 교육생: ADMIN 계정 `wook@matzip.com`(평문 123)을 INSERT로 추가 (1차: `VALUES` 빠짐 + 컬럼 목록 없음 → 설명). schema.sql 수정 2개는 아직
- **(2026-12-01) 12-1-② 명세**: 평문이면 `{bcrypt}` 없어 전원 로그인 실패 → 일괄 암호화. `MemberDao.selectAll()`(List<Member>)·`updatePassword(Member)`(int) + member.xml(select / update WHERE mno). `security/PasswordEncodingTest.encodeAllPasswords()`(`@SpringBootTest`): `{`로 시작하면 건너뛰고, **각자 현재 평문을 encode**(교안은 전원 1234 → 우리는 원래 비밀번호 유지 + 재실행 안전). Q: 왜 `@Transactional`을 붙이면 안 되나? 확인: SELECT로 `{bcrypt}` 확인

  - 교육생: `MemberDao.selectAll()`·`updatePassword(Member)` + member.xml ⭕. 🔧 `updatePassword` SQL `SET password = #{password};` → **세미콜론 제거**(MyBatis는 한 문장으로 보냄 → 지금은 문법 에러, allowMultiQueries였다면 WHERE 없는 UPDATE로 전원 비밀번호 덮어쓰기). `PasswordEncodingTest`는 **교육생 요청으로 튜터 작성**(건너뛰기·각자 평문 encode·전원 {bcrypt} assert, @Transactional 없는 이유 주석). 실행·SELECT 확인 대기

  - 교육생: `;` 제거 후 실행 → DB 비밀번호 전부 암호문 확인 ✅ (기존 회원 해결)
- **(2026-12-01) 12-1-③ 명세**: `MemberServiceImpl`에 `private final PasswordEncoder passwordEncoder;`(@RequiredArgsConstructor 생성자 주입) + `signUp()`의 중복 검사 뒤·insert 앞에서 `setPassword(encode(...))`(중복이면 느린 암호화 불필요). 생각 Q: 암호문이면 로그에 남겨도 되나? 확인: `MemberServiceTest`(login 테스트는 12-2에서 정리)

  - 교육생: `private final PasswordEncoder passwordEncoder` + 중복 검사 뒤 `encodedPassword` → `setPassword` ⭕ **수정 없음**
  - 생각 Q "암호문은 로그에 남겨도 되나?" → "남겨도 될 것 같다, match할 때 암호화를 푸는 값이 매번 달라지니까" ❌ → **남기지 않음**. 오해 정정: bcrypt는 단방향(복호화 없음), `matches` = 암호문 안의 salt로 입력값을 똑같이 encode해 비교(`{bcrypt}$2a$10$` + salt 22자 + 해시 31자). 남기면 안 되는 이유: 오프라인 대입 공격(약한 비밀번호 123은 금방), 로그는 퍼지고 접근 제한이 약함 → 평문·암호문 모두 로그·화면·응답에 금지

  - 교육생: `MemberServiceTest` 전부 통과 → **12-1 완료**. ⚠️ `login_success`는 **우연한 통과**: signUp이 같은 객체 `setMem`의 비밀번호를 암호문으로 바꿈 → login에 암호문을 넘겨 equals 통과. 실제 평문 입력이면 실패 = `MemberService.login`은 쓸모없어짐. 교훈: 초록불이어도 무엇을 넘기는지 확인
- **(2026-12-01) 12-2-① 명세**: `security.dto.CustomUserDetails implements UserDetails`(@Data, @RequiredArgsConstructor, `@NonNull Member member`) — `getUsername()`=email, `getPassword()`, `getAuthorities()`=`SimpleGrantedAuthority("ROLE_"+role)` (role null 체크). `security.service.CustomUserDetailsService implements UserDetailsService`(@Service, MemberDao) — `loadUserByUsername`: selectByEmail → null이면 `UsernameNotFoundException` → `new CustomUserDetails(member)`. 비밀번호 비교는 Security. ⚠️ 빈 2개 상태라 서버 실행은 다음 단계 후

- **(2026-12-01) 12-2-① 리뷰** — `CustomUserDetailsService` **수정 없음 ⭕**. `CustomUserDetails`: 👍 구조·getPassword·ROLE_·import. 🔧 `getUsername()`이 `getName()` → **`getEmail()`**(로그인 아이디 = 사용자 찾는 열쇠, P.K 역할. 이름이면 Remember-Me 재조회 실패, 이름은 중복 가능) / 🔧 `role != ""` → 문자열은 `!=`가 주소 비교 → `!role.isBlank()`(isEmpty) / 💅 변수 `role` 재사용

- **(2026-12-01) 12-2-② InMemory 빈 사용 중지** — 교육생이 `SecurityConfig.userDetailsService()`를 주석 처리(처음엔 STS 미저장 → 저장 요청), 설명 주석은 **교육생 요청으로 튜터 작성**(CustomUserDetailsService가 대신, 빈 2개 금지, 비교는 passwordEncoder, M12 끝에 블록·import 정리). 다음: DB 계정(wook@matzip.com/123) 로그인 확인, 틀린 비밀번호 ?error, 옛 메모리 계정 실패. `UserDetailsServiceTest`는 admin@matzip.com이라 실패 예정 → DB 계정 기준으로 수정

  - 2차 리뷰: `getUsername()` → `getEmail()` ⭕. 🔧 `role != null && role.isEmpty()` → **`!` 빠짐**(비어 있을 때만 추가 = USER/ADMIN은 권한 0개 → 로그인은 되지만 hasRole("USER")에서 403). 💅 `member.getRole()` 대신 변수 `role`

  - → `UserDetailsServiceTest` 2개 통과 ✅ (교육생이 비밀번호를 실제 값 "111"로 수정, 주석은 123 그대로) **12-2 완료**
- **(2026-12-02) 12-3 명세** (교안 6장): 화면은 우리(`GET /member/login` 유지), 처리는 Security(필터가 컨트롤러 전에 가로챔). ① SecurityConfig: `csrf(disable)`(우리 form에 토큰 없음, 실무는 csrfInput), `formLogin(loginPage·loginProcessingUrl "/member/login", usernameParameter "email", failureUrl "/member/login?error", defaultSuccessUrl "/", permitAll)`, `logout(logoutUrl "/member/logout", invalidateHttpSession, logoutSuccessUrl "/")` ② MemberController: POST login·logout 삭제, `loginForm(@RequestParam(required=false) String error, Model)` → "error" 문구 (`?error`는 빈 문자열) ③ login.jsp 그대로(생각 Q: 왜?). 확인 4가지, index.jsp 로그인 표시는 12-4

- **(2026-12-02) 12-3 리뷰** — `csrf(disable -> disable.disable())`, formLogin(loginProcessingUrl·usernameParameter·failureUrl·defaultSuccessUrl·permitAll), logout(logoutUrl·invalidateHttpSession·logoutSuccessUrl), `loginForm(error, Model)`, POST login·logout 주석 처리 + "Spring Security로 대체" ⭕. 🔧 `loginPage("member/login")` → **`/` 빠짐**("LoginPage must begin with '/'"로 시작 실패 또는 상대 경로). 생각 Q 답: login.jsp는 action·method가 loginProcessingUrl과, input name이 usernameParameter("email")·기본 password와 같아서 그대로 동작 = 화면 그대로, 받는 쪽만 컨트롤러 → Security

  - → `/` 수정 후 `/review/write` → **우리 login.jsp** 도착 ✅ (나머지 3개 확인 요청)
- **(2026-12-02) 12-3 마무리 명세**: `MemberServiceImpl.login()` + 인터페이스에 `@Deprecated`, 본문 `throw new UnsupportedOperationException("로그인은 Spring Security가 처리합니다 ...")`(교안은 RuntimeException, 이름으로 뜻이 드러나는 쪽). `MemberServiceTest`의 login 테스트 3개 삭제(UserDetailsServiceTest·SecurityConfigTest가 대체). 다음 12-4

  - 교육생: MemberServiceTest 통과. `MemberServiceImpl.login()`에 `@Deprecated`만 붙음 → 본문 UnsupportedOperationException 교체·인터페이스 @Deprecated 남음
- **(2026-12-02) 12-4-① 명세** (교안 7-1): Security 로그인엔 세션 `loginUser`가 없음 → 컨트롤러 NPE. `@AuthenticationPrincipal CustomUserDetails loginUser`(비로그인이면 null) → `loginUser.getMember().getMno()`. 대상 7곳: ReviewController(writeReview·deleteReview·editForm·editReview, null 검사 불필요 = URL 규칙), ReviewRestController(write·update·delete, `/api/**`는 permitAll이라 401 null 검사 유지 → M13). 테스트(sessionAttr)는 12-4 마지막에 정리

- **(2026-12-02) 12-4-① 1차 리뷰** — `ReviewController` 4곳 ⭕(지역 변수 `mno`로 꺼냄, import, null 검사 없음), MemberService 인터페이스 @Deprecated ⭕. 💅 파라미터 줄바꿈 스타일 editForm만 다름. 남은 것: `ReviewRestController` 3곳(401 null 검사 유지), 안 쓰는 import(HttpSession·Member), `login()` 본문 교체

- **(2026-12-02) 12-4-② 명세** (교육생 관찰 "로그인했는데 메인에 로그인 버튼" → index.jsp가 세션 `loginUser`를 봄): sec taglib(`http://www.springframework.org/security/tags`), `<sec:authorize access="isAuthenticated() / !isAuthenticated()">`, `<sec:authentication property="principal.member.name|mno" var>`(principal = CustomUserDetails). index.jsp: c:choose → authorize 2개, `${name}`, 로그아웃 form 그대로. detail.jsp: `loginMno` 꺼내 c:if 비교. 화면 숨김은 보안 아님(서버 URL 규칙 + Service 403)

- **(2026-12-02) 12-4-② index.jsp 리뷰** — 🔧 두 `access` 조건이 **뒤바뀜**(isAuthenticated 안에 로그인 링크, !isAuthenticated 안에 환영·로그아웃) → 로그인 전엔 principal이 문자열 "anonymousUser"라 `principal.member.name`에서 에러 가능, 로그인 후엔 로그인 링크. 처방: access 값만 서로 교체. 👍 taglib, `sec:authentication ... var="name"`, 로그아웃 form 유지, 옛 코드를 JSP 주석(`<%-- --%>`, 실행·전송 안 됨)으로 보관

- **(2026-12-02) 12-4-①② 리뷰** — index.jsp access 교정 ⭕, ReviewRestController 3곳(@AuthenticationPrincipal, 401 유지, mno) ⭕. detail.jsp 🔧 ① `principal.member.nmo` 오타 → mno ② `<sec:authentication>`을 **감싸는 태그로 씀** → 이 태그는 body를 그리지 않고 var는 닫힐 때 설정 → 버튼이 영영 안 보임 → `.../>` 한 줄로 먼저 꺼내고 아래에 c:if. 👍 isAuthenticated()로 감싼 것. 남은 정리: 안 쓰는 import(HttpSession·Member), login() 본문

  - → detail.jsp 수정 ⭕(mno, 한 줄 authentication + 아래 c:if), ReviewController import 정리 ⭕. (ReviewRestController import·login() 본문은 아직)
- **(2026-12-02) 12-4-③ 명세**: 테스트의 `sessionAttr("loginUser")` 6곳(ReviewControllerTest 51·88, ReviewRestControllerTest 95·204·227·239) → `.with(user(new CustomUserDetails(loginUser)))`(SecurityMockMvcRequestPostProcessors.user, SecurityContext에 우리 principal). **결정 변경**: `addFilters = false`는 유지(지우면 슬라이스엔 기본 보안 → 비로그인 GET까지 깨짐, 이 테스트 = 컨트롤러 로직 / URL 규칙 = SecurityConfigTest. 필터 꺼도 user()는 SecurityContext에 직접 넣어 @AuthenticationPrincipal 동작). 주석 수정. 확인: 전체 테스트 전/후 비교
  - 고치기 전 전체 테스트: **6개 실패** = sessionAttr 6곳과 정확히 일치. 예상 메시지: 화면 테스트는 null → NPE → 500, REST는 null 검사 → 401
  - 6곳 `user(new CustomUserDetails(loginUser))` 전환 + import + addFilters 설명 주석은 **교육생 요청으로 튜터 수정**. 비로그인 테스트는 그대로(null → 401).
  - ❌ 여전히 6개 실패 → **튜터 안내 오류 정정**: `user()`는 세션 저장소에 넣고 `SecurityContextHolderFilter`가 꺼내 주길 기다림 → addFilters=false면 꺼내 줄 Filter 없음 → principal null. 수정(튜터): 두 테스트에 헬퍼 `loginAs(Member)`(RequestPostProcessor 안에서 `TestSecurityContextHolder.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(CustomUserDetails, null, authorities))`, 테스트마다 자동 정리) → `.with(loginAs(loginUser))`. → **전체 테스트 통과** ✅ **12-4 완료**

- **(2026-12-02) 작은 정리 2개** — ReviewRestController 안 쓰는 import 제거 ⭕, `login()` 본문 → `UnsupportedOperationException("로그인은 Spring Security가 처리")` ⭕ (💅 메시지에 CustomUserDetailsService 언급 제안)
- **(2026-12-02) 12-5 명세** (교안 8장): JSESSIONID는 브라우저 종료 시 사라짐 → `remember-me` 쿠키(유효기간) → `RememberMeAuthenticationFilter`가 자동 로그인(쿠키 속 이메일로 loadUserByUsername 재호출 = getUsername()이 이메일이어야 하는 이유). `http.rememberMe(c -> c.tokenValiditySeconds(60))`, login.jsp 체크박스 `name="remember-me"`. 확인: 일반 창, 쿠키 2개, 브라우저 완전 종료 후 1분 안/후, 체크 안 하면 쿠키 없음

  - → 교육생: Remember-Me 전부 정상 동작(쿠키 2개, 종료 후 1분 내 자동 로그인, 만료 후 로그인 화면) ✅ **12-5 완료**
- **(2026-12-02) 12-6 👀 메서드 보안 설명** (교안 9장): `@EnableMethodSecurity(securedEnabled, prePostEnabled)`. `@Secured("ROLE_ADMIN")`(전체 이름) / `@PreAuthorize`(실행 전, SpEL, `#파라미터`) / `@PostAuthorize`(실행 후, `returnObject`, 조회에만 안전). 권한 없으면 403. URL 규칙 = 큰 단위·한 곳, 메서드 보안 = 세밀. 맛집 노트의 작성자 검사는 DB 조회가 필요해 Service if가 자연스러움 → 바꾸지 않음. 선택 🔍 GET /admin + @Secured + 테스트(안 함)
  - 확인 Q1 `@Secured("ADMIN")`이면 ADMIN 통과? → "통과" ❌ → 글자 그대로 비교, 권한은 "ROLE_ADMIN" → 403. hasRole만 ROLE_ 자동. Q2 삭제에 @PostAuthorize → "실행 후 검사라 false여도 삭제됨" ⭕ **12-6 완료**
- **(2026-12-02) M12 셀프 체크** (⭕0 △3 ❌1, Q5 미답)
  - Q1 비밀번호 비교는 누가? → "CustomUserDetailsService" ❌ → Security(`DaoAuthenticationProvider`)가 `PasswordEncoder.matches`. 우리는 찾기만(③), 비교는 Security(④). 실수하기 쉬운 보안 코드는 검증된 쪽에
  - Q2 loginProcessingUrl이면 왜 @PostMapping 불필요? → "Security login을 쓰니까" △ → **Filter가 컨트롤러보다 먼저 가로채 인증·응답을 끝냄** → 컨트롤러까지 안 감
  - Q3 세션에 무엇이? → "SECURITY_CONTEXT" △ → `SPRING_SECURITY_CONTEXT` = SecurityContext(Authentication → principal CustomUserDetails → Member + 권한), Security가 자동 저장 vs 예전 loginUser(Member, 직접 setAttribute)
  - Q4 버튼 숨기면 남의 리뷰 삭제 완전 불가능? → "네" △ → 결과는 맞지만 이유는 서버: URL 규칙(302) + Service ForbiddenException(403). 버튼 숨김은 편의(Talend로 직접 POST 가능)
  - Q5 (미답) 평문이면 `{bcrypt}` 없어 no PasswordEncoder mapped → PasswordEncodingTest로 각자 평문 encode(건너뛰기, @Transactional 없음, 1회), 가입은 signUp에서 encode

### 🛠️ 트러블슈팅
- **(2026-12-02) `.with(user(...))`로 바꿔도 @WebMvcTest 6개 실패**: `addFilters = false`라 세션의 로그인 정보를 SecurityContext로 올려 줄 Filter가 없음 → `TestSecurityContextHolder`로 직접 넣는 `loginAs` 헬퍼로 해결 시도. 교훈: "세션에 넣고 Filter가 꺼낸다"는 Security 구조가 테스트에도 그대로 적용
- **(2026-12-01) 아이디·비밀번호가 틀려도 403**: 유력 원인 = 앞서 성공한 로그인(권한 0개, `!` 버그)이 세션에 남음 → 같은 JSESSIONID면 로그인 화면 없이 바로 권한 검사 → 403. 실패한 로그인 시도는 기존 로그인 상태를 지우지 않음. 정상이면 틀린 비밀번호 = `/login?error`. 확인: 시크릿 창 전부 닫기(시크릿끼리 쿠키 공유) 또는 `/logout` → 재시도
  - 이후: 교육생 "맞는 비밀번호로도 로그인 안 됨". 코드(`!` 수정 포함)는 정상 → 진단: `logging.level.org.springframework.security=debug` 임시 추가, 로그인 후 URL·Console 실패 문구·DB `LEFT(password,15)` 확인 요청 (UsernameNotFound / Bad credentials / no PasswordEncoder mapped 표)
  - 교육생 질문 "getAuthorities가 문제인가?" → 아님(로그인 성공 후 ⑤ 단계, 틀리면 로그인 후 403). 지금 증상은 ③·④
  - debug 로그: `InternalAuthenticationServiceException`, "Authentication service failed internally for user 'user@matzip.com'" → Bad credentials·UsernameNotFound 아님 = **③ loadUserByUsername 안에서 예상 못 한 예외**(DB 오류·NPE 등을 Security가 감쌈). 입력이 메모리 연습 계정(user@)인데도 UsernameNotFound가 아니라 내부 실패 → 회원 조회 과정 자체가 깨짐. 요청: 스택 트레이스 맨 마지막 `Caused by:`, wook@matzip.com으로도 시도
  - ✅ **교육생이 직접 원인 발견**: `CustomUserDetailsService`의 `private MemberDao memberDao;`에 **`final` 없음** → `@RequiredArgsConstructor`가 빈 생성자 생성 → 주입 안 됨(앱은 정상 시작) → `memberDao` null → NPE → Security가 InternalAuthenticationServiceException으로 감쌈. 교훈: 생성자 주입 = final + @RequiredArgsConstructor 세트(final이면 누락 시 컴파일 에러), 감싼 예외는 Caused by를 따라가기. 다음: wook 로그인·?error 확인, security debug 줄 삭제
  - → `final` 추가 후 **wook@matzip.com/123 로그인 → 글쓰기 화면 ✅, 틀린 비밀번호 → ?error ✅** (DB 회원 Security 로그인 성공)
- **(2026-12-01) 12-2 마무리 명세**: `UserDetailsServiceTest.loadUser_admin()`을 DB 계정 기준으로(이메일 wook@matzip.com, matches "123", ROLE_ADMIN 유지, 주석 수정) → CustomUserDetailsService+CustomUserDetails+DB 암호문 통합 확인. **교육생 요청으로 튜터 수정**: wook@/123, instanceof CustomUserDetails, getUsername()=이메일 검사 추가, 새 `loadUser_notFound()`(없는 이메일 → UsernameNotFoundException). JUnit 결과 대기 → 다음 12-3

### ❓ 내가 한 질문
- **(2026-12-02) 테스트 통과했는데 뭐가 문제였나?** → 1단계: 컨트롤러가 SecurityContext를 보는데 테스트는 세션 loginUser → null. 2단계: `user()`는 세션 저장소에 넣고 Filter가 SecurityContext로 올려 주는 방식 → addFilters=false면 올려 줄 Filter 없음. 해결: `TestSecurityContextHolder`로 직접. 실제 앱 구조(세션 저장 → Filter가 꺼냄 → 컨트롤러 사용)가 테스트에도 그대로. SecurityConfigTest는 Filter가 켜져 있어 @WithMockUser 동작
- **(2026-12-02) 쿠키는 페이지마다 분리되나?** → 탭이 아니라 **사이트(도메인) 단위**, 모든 탭이 공유(시크릿 창은 일반과 별도, 시크릿끼리 공유). 브라우저는 "요청이 가는 곳"의 쿠키를 붙이고 "보낸 페이지"는 원래 안 따짐 → CSRF 원인. 악성 JS는 쿠키 값을 못 읽음(SOP) → 보내기는 되고 읽기는 안 됨 → 토큰 방어 성립. 보충: SameSite(Lax 기본 = 다른 사이트 POST엔 쿠키 안 붙임)로 어려워졌지만 토큰이 여전히 기본 방어
- **(2026-12-02) CSRF 배웠나?** → M11에서 개념(쿠키 자동 첨부 악용, 토큰 방어, GET 미검사, 우리 form 403) 배움. 토큰 직접 넣는 실습은 교안도 미룸 → 12-3은 교안대로 csrf disable
- **(2026-12-02) form에 토큰을 숨기면 단순 URL 접근은 막히나?** → ① 주소창·링크·img = **GET → 검사 안 함(통과)** → 데이터 바꾸는 기능을 GET으로 만들면 보호 못 받음(`<img src=".../delete">` 공격) = 삭제를 POST로 만든 이유 ② 토큰 없는 POST·PUT·DELETE → 403. 악성 사이트는 우리 화면을 안 거쳐 토큰 값을 모름. 보충: UPDATE는 SQL, HTTP는 PUT/PATCH / form은 GET·POST만, PUT·DELETE(fetch)는 헤더 `X-CSRF-TOKEN`(`<sec:csrfMetaTags>`)
- **(2026-12-01) 지금 하는 작업 흐름을 차근차근?** → 목표 / 12-1-①~12-2-② 표 / 로그인 순서 ①POST /login ②필터 ③`loadUserByUsername`(없으면 UsernameNotFound) ④`matches`(Bad credentials → /login?error) ⑤`getAuthorities` → 세션 저장 ⑥원래 주소 + hasRole. 오늘 문제를 흐름에 대 봄(403 = ⑤ 버그, 틀린 비밀번호 403 = 세션 잔존, 지금 = ③ or ④ 미확인)
- **(2026-12-01) `new CustomUserDetails(member)` — 생성자가 없는데 어떻게?** → `@RequiredArgsConstructor`가 **final 필드 + Lombok `@NonNull` 필드**를 받는 생성자를 컴파일 때 생성(+ null 검사). Service들의 `final` 필드 생성자 주입과 같은 패턴(차이: CustomUserDetails는 빈이 아니라 new). STS Outline 뷰로 확인, `@Data`가 getMember/setMember
- **(2026-12-01) 로그인 실패로 403 페이지에 가면 왜 "리뷰 목록" 링크가 있나?** → 그 화면은 M8의 `error/403.jsp`(마지막 줄 링크). 상황 정정: 로그인 **실패**면 `/login?error`, 지금은 **로그인 성공 + 권한 0개**(`!` 버그) → `hasRole("USER")` 거절 → Security `sendError(403)` → Advice 안 거치고 Boot `/error` → 상태 코드로 `error/403.jsp`(`msg` 없음). 예측대로 동작. 💅 403.jsp 주석에 "Security 403도 이 화면" 보태기 제안
- **(2026-12-01) PasswordEncodingTest는 왜 일부러 롤백이 안 되게 하나?** (교육생은 "붙이나요?"로 질문 → 붙이지 않음으로 정정) → 테스트의 `@Transactional` = 끝나면 무조건 롤백(검사 후 원상복구가 목적). 이 테스트는 **DB를 실제로 바꾸는 작업**이 목적 → 붙이면 안의 assert는 통과(같은 트랜잭션)하지만 롤백돼 DB는 평문 그대로 = 초록불인데 아무것도 안 바뀜. 테스트로 만든 이유: Spring 빈을 쓰며 STS에서 한 번 실행하기 편해서(실무는 마이그레이션 스크립트 등)
- **(2026-12-01) `UserDetailsService`는 어디 있나?** → ① 우리 코드: `SecurityConfig.userDetailsService()` 빈(역할=인터페이스, 구현체=`InMemoryUserDetailsManager`) ② 인터페이스 정의: `org.springframework.security.core.userdetails.UserDetailsService`(STS F3), 메서드는 `loadUserByUsername` 하나 → 12-2에서 `CustomUserDetailsService`가 구현

### ⏭️ 남은 일
- [x] 12-1 role 컬럼 + 비밀번호 암호화(DAO·PasswordEncodingTest) + 회원가입 encode (2026-12-01)
- [x] 12-2 `CustomUserDetails` + `CustomUserDetailsService`, InMemory 빈 삭제 (2026-12-01·02) — `MemberService.login` 은퇴는 12-3으로
- [x] 12-3 csrf disable, logout·formLogin을 우리 주소로, MemberController 로그인 POST·로그아웃 제거 (2026-12-02, login() 본문 교체만 남음)
- [x] 12-4 `@AuthenticationPrincipal`(Review·ReviewRest), JSP sec 태그(index·detail), 테스트 `loginAs`(TestSecurityContextHolder), addFilters=false 유지 (2026-12-02)
- [x] 12-5 Remember-Me (2026-12-02)
- [x] 12-6 👀 메서드 보안 (2026-12-02)
- [x] 셀프 체크 (2026-12-02, ⭕0 △3 ❌1 + Q5 미답)
- [ ] Notion 업로드 → 학습 정리 스레드 담당
- [ ] 정리(M13 전 또는 시작 때): schema.sql 2곳(DROP DATABASE 제거, role을 CREATE TABLE 안으로), 주석 블록 삭제(SecurityConfig InMemory·import, MemberController login·logout, index.jsp 옛 c:choose), LoginCheckInterceptor 클래스·WebConfig 주석 삭제, UserDetailsServiceTest 주석 비밀번호 123→111

### 📌 다음 세션 시작점
**(2026-12-02) M12 완료 ✅ → 다음: M13 JWT로 REST API 인증** (`PLAN.md` M13). (2026-12-02 추가: JWT 심화 교안 3개 → 이어서 **M14 Refresh·Swagger 토큰**, **M15 GitHub OAuth2** 편성. M15는 GitHub OAuth App 등록·client-secret 환경 변수가 준비물) 시작 전 위 ⏭️ 정리 목록부터. 교안 Notion [JWT] 먼저 읽고 개념(Session vs JWT)부터 설명. 샘플 FW_13(zip 있음). ADMIN 계정 wook@matzip.com / 111. 커밋: M11·M12는 2026-12-02 `1c7c0f6`으로 main 푸시 완료(application.properties 줄바꿈 변경은 계속 제외, guides/로그인_3단계_흐름.html 포함). 이 기록 갱신은 다음 커밋에 포함

<details><summary>지난 📌 (M12 진행 중)</summary>

**(2026-12-02) M12: 12-1~12-4 완료(전체 테스트 통과). 다음: 12-5 Remember-Me → 12-6 메서드 보안(설명) → 셀프 체크. 남은 정리: ReviewRestController 안 쓰는 import(HttpSession·Member), MemberServiceImpl.login() 본문 → UnsupportedOperationException, schema.sql 2곳, M12 끝에 SecurityConfig·MemberController·index.jsp 주석 블록과 LoginCheckInterceptor·WebConfig 주석 정리. ⚠️ ADMIN 계정 비밀번호는 "111"(교육생이 테스트에서 수정)**

</details>

<details><summary>이전 📌</summary>

**(2026-12-01) M12: 12-1 완료(DB 비밀번호 암호화됨, ADMIN = wook@matzip.com / 123). 12-2 거의 완료 — DB 회원 Security 로그인 성공(Security 기본 /login 화면). `UserDetailsServiceTest` DB 계정 기준 수정 대기 → 다음 12-3(우리 login.jsp, MemberController 로그인·로그아웃 제거, MemberService.login 은퇴, csrf).** `application.properties`의 security debug 줄 삭제 확인. schema.sql 수정 2개(DROP DATABASE 제거, ALTER → CREATE TABLE 안) 아직
</details>
