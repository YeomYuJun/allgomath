# AllgoMath

**Site**: [https://allgomath.com](https://allgomath.com/)

수학·알고리즘 시각화 사이트의 계산 API 서버. 요청을 받아 결과를 계산해 JSON 으로 돌려준다. 데이터베이스는 쓰지 않는다.

**Backend**: Spring Boot 3.4.3 + Java 17 + Gradle | **Cache**: Redis + Spring Cache | **Frontend**: [front_allgo](https://github.com/YeomYuJun/front_allgo)

---

## API

| 경로 | 내용 |
| --- | --- |
| `/api/algorithms/automata` | 셀룰러 오토마타 |
| `/api/algorithms/backtracking` | N-Queens 백트래킹 탐색 |
| `/api/algorithms/bezier` | 베지에 곡선 |
| `/api/algorithms/bfs` | 미로 BFS 최단 경로 |
| `/api/algorithms/crypto` | 타원곡선 스칼라 곱, RSA 거듭제곱, SHA-256 라운드 |
| `/api/algorithms/dfs` | 미로 DFS |
| `/api/algorithms/dp` | 격자 경로 DP |
| `/api/algorithms/flow` | 플로우 필드 |
| `/api/algorithms/fourier` | 푸리에 급수, 푸리에 변환 |
| `/api/algorithms/greedy` | 인터벌 스케줄링 |
| `/api/algorithms/lissajous` | 리사주 곡선 |
| `/api/algorithms/mst` | 최소 신장 트리의 Kruskal 과 Prim |
| `/api/algorithms/octree` | 옥트리(평면은 쿼드트리) 만들기, 최근접 탐색 |
| `/api/algorithms/pathfinding` | 비용이 있는 격자의 Dijkstra 와 A*, 음수 간선이 있는 방향 그래프의 Bellman-Ford 와 Floyd-Warshall |
| `/api/algorithms/pendulum` | 이중 진자 |
| `/api/algorithms/plotter` | 곡면 샘플링, 경사하강 |
| `/api/algorithms/segment-tree` | 세그먼트 트리 만들기, 구간 질의, 한 칸 갱신 |
| `/api/algorithms/sort` | 정렬 |
| `/api/algorithms/voronoi` | 보로노이 다이어그램 |
| `/api/algorithms/problems` | 문제 플러그인 |
| `/api/monte-carlo` | 몬테카를로 적분 |
| `/api/telemetry` | 프런트 사용 지표 수집(`POST /pv`)과 기간 집계 조회(`GET /stats`, 열쇠 헤더 필요) |

`/api/fractal`(Mandelbrot·Julia 서버 계산, 타일 캐시, WebP 인코딩)은 `allgomath.fractal.enabled=true` 일 때만 등록된다. 기본은 등록하지 않는다. Fractal 페이지가 브라우저에서 계산하게 된 뒤로 프런트는 이 API 를 부르지 않는다.

---

## 구조

기능마다 같은 3층이다: `XController`(라우팅, `@Valid`, 요청 DTO 를 파라미터로 변환) → `XService`(계산) → `dto/`(Java `record`).

- 서비스 대부분은 `simulation` 패키지의 두 인터페이스 중 하나를 구현한다. `Computer<P,R>` 는 한 번 계산해 결과를 돌려주고, `BatchSimulator<P,S>` 는 N 단계를 계산해 `SimulationResponse<S>` 로 돌려준다.
- 검증은 두 단계다. 요청 DTO 의 bean-validation 애노테이션이 HTTP 경계에서 걸러 내고, 서비스가 수치와 형태를 검사해 `InvalidParameterException` 을 던진다.
- `PlotterService.surface` 와 `FourierService.compute` 의 결과는 Redis 에 1시간 캐시한다(`config/CacheConfig`).

## 개발

```bash
./gradlew build            # 컴파일과 전체 테스트
./gradlew build -x test    # 테스트 없이 컴파일
./gradlew test             # 전체 테스트
./gradlew bootRun          # :8080 에서 실행
```

- `bootRun` 은 `localhost:6379` 의 Redis 가 필요하다. 테스트는 `test` 프로파일(`spring.cache.type=none`)을 써서 Redis 없이 돈다.
- 테스트는 기능마다 두 파일이다. `*ServiceTest` 는 Spring 컨텍스트 없이 서비스를 직접 만들어 계산 결과를 확인하고, `*CharacterizationTest` 는 `MockMvc` 로 HTTP 응답(상태 코드, JSON 형태, 검증 거절)을 확인한다.

## 배포

`master` 에 `src/**`, `build.gradle`, `Dockerfile`, `.github/workflows/deploy-backend.yml` 변경이 push 되면 GitHub Actions 가 빌드해 서버에 배포한다.

`allgomath_docker/` 에 운영 호스트의 컨테이너 구성이 있다.

- `docker-compose-production.yml`: `allgomath-api`(이 서버), `allgomath-ai`(AI Problem Lab 서비스), `redis`, 그리고 `monitoring` 프로파일을 줄 때만 뜨는 `prometheus`·`grafana`
- `nginx/`: 앞단 nginx 설정
- `monitoring/`: Prometheus 수집 설정과 알림 규칙, Grafana 대시보드
