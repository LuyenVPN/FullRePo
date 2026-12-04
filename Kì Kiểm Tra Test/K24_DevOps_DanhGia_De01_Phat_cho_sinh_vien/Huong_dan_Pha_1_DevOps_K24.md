# Hướng dẫn Pha 1 -- Đề đánh giá năng lực DevOps K24

> Tài liệu ôn tập và kiểm chứng Pha 1 (Intern + Fresher) cho repository
> ShopLite.\
> **Lưu ý:** Theo đề, Pha 1 là AI-0. Tài liệu này dùng để ôn tập/đối
> chiếu sau khi tự làm; không sử dụng AI trong thời gian thi Pha 1 nếu
> quy định yêu cầu AI-0.

## 1. Tổng quan

  Phần    Nội dung                 File / đầu ra
  ------- ------------------------ -----------------------------------------
  4.1.1   Git                      Git history, `.gitignore`, tag `v1.0.0`
  4.1.2   Chạy Nginx               `intern/run_nginx.sh`
  4.1.3   Chạy PostgreSQL          `intern/run_db.sh`
  4.2.1   Dockerfile multi-stage   `app/Dockerfile`
  4.2.2   Docker Compose           `docker-compose.yml`, `.env.example`
  4.2.3   GitHub Actions CI        `.github/workflows/ci.yml`

> Các lệnh và cấu hình dưới đây là mẫu tham khảo. Đối chiếu tên branch,
> commit, JAR, cổng, cấu hình Spring Boot và tiêu chí chính xác trong
> đề/repository thực tế trước khi áp dụng.

------------------------------------------------------------------------

# 2. 4.1.1 -- Dọn lịch sử Git

## 2.1. Kiểm tra repository

``` bash
git status
git branch -a
git log --oneline --graph --all
```

Nếu branch `feature/bao-cao` chỉ có trên remote và chưa có local branch:

``` bash
git fetch origin
git branch --track feature/khuyen-mai origin/feature/khuyen-mai
```

## 2.2. Merge feature vào main

``` bash
git checkout main
git pull origin main
git merge --no-ff feature/khuyen-mai
```

Nếu có conflict ở `CHANGELOG.md`:

1.  Mở `CHANGELOG.md`.
2.  Xóa các dấu đánh dấu conflict `<<<<<<<`, `=======`, `>>>>>>>`.
3.  Giữ lại nội dung cần thiết từ cả hai nhánh theo yêu cầu đề.
4.  Kiểm tra nội dung cuối cùng rồi hoàn tất merge.

``` bash
git add CHANGELOG.md
git commit
```

Nếu Git tự mở trình soạn thảo để tạo merge commit, lưu và đóng trình
soạn thảo.

## 2.3. Revert commit đã tắt test

Tìm đúng commit theo nội dung trong lịch sử, không đoán commit ID:

``` bash
git log --oneline --all
```

Sau khi xác định commit đã tắt test:

``` bash
git revert <COMMIT_ID>
```

Nếu có conflict khi revert, giải quyết file theo trạng thái mong muốn,
sau đó:

``` bash
git add <FILE_DA_SUA>
git revert --continue
```

Kiểm tra `app/build.gradle` hoặc `app/build.gradle.kts` để chắc chắn
test không bị vô hiệu hóa. Ví dụ cấu hình JUnit Platform (nếu dự án dùng
JUnit 5):

``` gradle
tasks.named('test') {
    useJUnitPlatform()
}
```

Không để cấu hình vô hiệu hóa test như:

``` gradle
enabled = false
```

> Không chép nguyên cấu hình Gradle ví dụ nếu dự án đang dùng Kotlin DSL
> hoặc cấu hình test khác. Mục tiêu là khôi phục test theo cấu trúc hiện
> có.

## 2.4. Bỏ theo dõi `.env`

Thêm vào `.gitignore`:

``` gitignore
.env
.env.*
!.env.example
```

Nếu `.env` đang được Git theo dõi:

``` bash
git rm --cached .env
```

Lệnh này bỏ file khỏi Git index nhưng vẫn giữ file trên máy. Kiểm tra:

``` bash
git status
git check-ignore -v .env
git ls-files .env
```

Lệnh cuối không nên trả về `.env`.

## 2.5. Tạo annotated tag `v1.0.0`

Sau khi hoàn thành các thay đổi Git theo yêu cầu:

``` bash
git status
git tag -a v1.0.0 -m "Release v1.0.0"
git show v1.0.0
```

Push branch và tag:

``` bash
git push origin main
git push origin v1.0.0
```

Kiểm tra tag đã được đẩy:

``` bash
git ls-remote --tags origin
```

**Kết quả cần kiểm chứng:**

-   Merge có merge commit (nếu đề yêu cầu `--no-ff`).
-   Conflict đã được giải quyết, nội dung cần giữ vẫn còn.
-   Commit tắt test đã được revert.
-   `.env` không còn được Git theo dõi và đã được ignore.
-   `v1.0.0` là annotated tag và đã push lên remote.

------------------------------------------------------------------------

# 3. 4.1.2 -- Chạy Nginx

Tạo file `intern/run_nginx.sh`:

``` sh
#!/bin/sh

set -e

ROOT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)

# Xóa container cũ để script có thể chạy lại.
docker rm -f web-tinh >/dev/null 2>&1 || true

docker run -d \
  --name web-tinh \
  --restart unless-stopped \
  -p 8081:80 \
  -v "$ROOT_DIR/intern/site:/usr/share/nginx/html:ro" \
  nginx:1.27-alpine
```

Cấp quyền và chạy:

``` bash
chmod +x intern/run_nginx.sh
./intern/run_nginx.sh
```

Kiểm tra:

``` bash
docker ps
docker logs web-tinh
docker inspect web-tinh
curl -i http://localhost:8081
```

Kiểm tra mount read-only:

``` bash
docker inspect web-tinh --format '{{json .Mounts}}'
```

**Giải thích các tùy chọn:**

  -----------------------------------------------------------------------
  Tùy chọn                            Ý nghĩa
  ----------------------------------- -----------------------------------
  `-d`                                Chạy container ở chế độ nền

  `--name web-tinh`                   Đặt tên container

  `--restart unless-stopped`          Tự khởi động lại trừ khi bị dừng
                                      chủ động

  `-p 8081:80`                        Host port 8081 chuyển tiếp vào
                                      container port 80

  `-v ...:ro`                         Mount thư mục site ở chế độ chỉ đọc

  `nginx:1.27-alpine`                 Image Nginx theo yêu cầu
  -----------------------------------------------------------------------

Chạy lại script lần thứ hai để xác nhận không bị lỗi trùng tên:

``` bash
./intern/run_nginx.sh
```

------------------------------------------------------------------------

# 4. 4.1.3 -- Chạy PostgreSQL

Tạo file `intern/run_db.sh`:

``` sh
#!/bin/sh

set -e

# Xóa container cũ nhưng không xóa named volume.
docker rm -f db-thu >/dev/null 2>&1 || true

docker run -d \
  --name db-thu \
  --restart unless-stopped \
  -p 5433:5432 \
  -e POSTGRES_DB=shoplite \
  -e POSTGRES_USER=shoplite \
  -e POSTGRES_PASSWORD=thu123 \
  -v pgdata-thu:/var/lib/postgresql/data \
  postgres:16-alpine
```

Chạy:

``` bash
chmod +x intern/run_db.sh
./intern/run_db.sh
```

Kiểm tra container và log:

``` bash
docker ps
docker logs db-thu
docker inspect db-thu
docker volume ls
```

Kiểm tra kết nối PostgreSQL:

``` bash
docker exec -it db-thu psql -U shoplite -d shoplite
```

Trong PostgreSQL chạy:

``` sql
SELECT current_database();
SELECT current_user;
```

Kết quả mong đợi:

``` text
shoplite
shoplite
```

Thoát psql:

``` sql
\q
```

Chạy script lần thứ hai:

``` bash
./intern/run_db.sh
```

**Lưu ý về dữ liệu:** Script xóa và tạo lại container nhưng giữ named
volume `pgdata-thu`, do đó dữ liệu vẫn được lưu. Không chạy
`docker volume rm pgdata-thu` nếu muốn giữ dữ liệu.

------------------------------------------------------------------------

# 5. 4.2.1 -- Dockerfile multi-stage

Tạo `app/Dockerfile`.

Ví dụ dưới đây giả định dự án tạo JAR tên `shoplite.jar` tại
`app/build/libs/`. Cần kiểm tra tên JAR thật trong dự án và chỉnh dòng
`COPY` tương ứng.

``` dockerfile
# Stage 1: Build
FROM gradle:8.10.2-jdk17 AS build

WORKDIR /app

COPY . .

RUN gradle bootJar --no-daemon

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring

COPY --from=build /app/build/libs/shoplite.jar app.jar

RUN chown spring:spring app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

## 5.1. Cách hoạt động

-   Stage `build` sử dụng JDK 17 và Gradle để biên dịch ứng dụng, tạo
    JAR.
-   Stage runtime sử dụng JRE 17, chỉ nhận file JAR từ stage build.
-   `USER spring` giúp ứng dụng không chạy bằng root.
-   `EXPOSE 8080` mô tả cổng ứng dụng trong container.

## 5.2. Build và kiểm tra

Từ thư mục gốc repository:

``` bash
docker build -t shoplite app
```

Kiểm tra image và dung lượng:

``` bash
docker images shoplite
docker image inspect shoplite --format='{{.Size}}'
```

Nếu giới hạn đề là 350 MB theo đơn vị MB thập phân, dung lượng byte phải
nhỏ hơn `350000000`. Nếu đề quy định cách tính khác, áp dụng đúng cách
tính trong đề.

Chạy thử độc lập (chỉ thành công nếu ứng dụng có profile `local` và cấu
hình DB phù hợp):

``` bash
docker run -d \
  --name shoplite-test \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=local \
  shoplite
```

Kiểm tra:

``` bash
docker logs shoplite-test
curl -i http://localhost:8080/actuator/health
docker exec shoplite-test whoami
```

User mong đợi là `spring`.

Dọn container:

``` bash
docker rm -f shoplite-test
```

> Nếu JAR có tên khác, hãy dùng `ls app/build/libs/` để xác định. Nếu
> ứng dụng cần PostgreSQL, chạy độc lập không có DB có thể không đạt
> health UP; cần cấu hình môi trường đúng theo source và tiêu chí đề.

------------------------------------------------------------------------

# 6. 4.2.2 -- Docker Compose

## 6.1. Tạo `.env.example`

Ví dụ gồm bốn biến cấu hình:

``` dotenv
DB_NAME=shoplite
DB_USER=shoplite
DB_PASSWORD=shoplite123
APP_PORT=8080
```

Tạo file `.env` dùng tại máy local:

``` bash
cp .env.example .env
```

Không commit `.env` nếu file chứa thông tin bí mật. Chỉ commit
`.env.example`.

## 6.2. Tạo `docker-compose.yml`

``` yaml
services:
  db:
    image: postgres:16-alpine
    container_name: shoplite-db
    restart: unless-stopped
    environment:
      POSTGRES_DB: ${DB_NAME}
      POSTGRES_USER: ${DB_USER}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - shoplite-network

  app:
    build:
      context: ./app
      dockerfile: Dockerfile
    container_name: shoplite-app
    restart: on-failure
    ports:
      - "${APP_PORT}:8080"
    environment:
      DB_HOST: db
      DB_PORT: 5432
      DB_NAME: ${DB_NAME}
      DB_USER: ${DB_USER}
      DB_PASSWORD: ${DB_PASSWORD}
    depends_on:
      - db
    networks:
      - shoplite-network

volumes:
  postgres-data:

networks:
  shoplite-network:
    driver: bridge
```

> Đây là cấu hình mẫu cơ bản. Tên biến môi trường mà Spring Boot thực sự
> đọc phải khớp với cấu hình trong source. Nếu ứng dụng dùng
> `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
> `SPRING_DATASOURCE_PASSWORD` hoặc tên biến khác, hãy điều chỉnh theo
> dự án. `depends_on` dạng ngắn chỉ đảm bảo thứ tự khởi chạy, không đảm
> bảo DB đã sẵn sàng nhận kết nối; nếu đề yêu cầu readiness, cần bổ sung
> healthcheck và `condition: service_healthy`.

## 6.3. Giải thích

  Thành phần        Công dụng
  ----------------- --------------------------------
  `services`        Khai báo các dịch vụ
  `db`              PostgreSQL
  `app`             Spring Boot
  `build.context`   Thư mục build Docker image
  `environment`     Truyền biến môi trường
  `ports`           Mapping cổng host và container
  `volumes`         Lưu dữ liệu lâu dài
  `networks`        Mạng riêng giữa các service
  `depends_on`      Khai báo quan hệ phụ thuộc
  `restart`         Chính sách khởi động lại

Trong mạng Compose, app kết nối DB qua hostname `db`, không dùng
`localhost`, vì `localhost` bên trong container app trỏ về chính
container app.

## 6.4. Kiểm chứng Compose

``` bash
docker compose config
docker compose up -d --build
docker compose ps
docker compose logs db
docker compose logs app
```

Kiểm tra health endpoint (đường dẫn phải khớp với ứng dụng):

``` bash
curl -i http://localhost:8080/actuator/health
```

Nếu ứng dụng có API sản phẩm, kiểm tra endpoint theo đúng API và payload
của source. Ví dụ:

``` bash
curl -i http://localhost:8080/api/products
```

## 6.5. Kiểm tra persistence

1.  Tạo một bản ghi qua API hoặc SQL.
2.  Ghi lại ID/nội dung bản ghi.
3.  Dừng và xóa container nhưng giữ volume:

``` bash
docker compose down
```

4.  Khởi động lại:

``` bash
docker compose up -d
```

5.  Truy vấn lại bản ghi.

Dữ liệu phải còn. Không dùng `docker compose down -v` trong bài kiểm tra
persistence vì `-v` xóa named volume.

------------------------------------------------------------------------

# 7. 4.2.3 -- GitHub Actions CI

Tạo file `.github/workflows/ci.yml`:

``` yaml
name: ShopLite CI

on:
  push:
    branches:
      - main
  pull_request:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout source code
        uses: actions/checkout@v4

      - name: Setup JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
          cache: gradle

      - name: Grant execute permission
        working-directory: app
        run: chmod +x gradlew

      - name: Run tests
        working-directory: app
        run: ./gradlew test --no-daemon

      - name: Build JAR
        working-directory: app
        run: ./gradlew bootJar --no-daemon

      - name: Upload JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: shoplite-jar
          path: app/build/libs/shoplite.jar
          if-no-files-found: error
```

> Đường dẫn artifact `app/build/libs/shoplite.jar` phải khớp tên JAR
> thực tế. Nếu tên file thay đổi theo version, có thể dùng glob phù hợp,
> nhưng phải đảm bảo artifact được upload và không upload nhầm nhiều
> file.

## 7.1. Ý nghĩa các bước

  Action/step                    Chức năng
  ------------------------------ -------------------------------
  `actions/checkout@v4`          Checkout source code
  `actions/setup-java@v4`        Cài JDK 17
  `cache: gradle`                Cache Gradle dependencies
  `chmod +x gradlew`             Cấp quyền chạy Gradle Wrapper
  `./gradlew test`               Chạy test
  `./gradlew bootJar`            Build JAR
  `actions/upload-artifact@v4`   Upload JAR làm artifact

## 7.2. Chạy thử CI tại máy local

``` bash
cd app
chmod +x gradlew
./gradlew test --no-daemon
./gradlew bootJar --no-daemon
cd ..
```

Kiểm tra JAR:

``` bash
ls -lh app/build/libs/
```

## 7.3. Push để kích hoạt workflow

``` bash
git add .github/workflows/ci.yml
git add app/Dockerfile docker-compose.yml .env.example intern/
git commit -m "feat: complete fresher devops tasks"
git push origin main
```

Trên GitHub:

1.  Mở repository.
2.  Chọn tab **Actions**.
3.  Chọn workflow **ShopLite CI**.
4.  Mở lần chạy tương ứng với commit vừa push.
5.  Xác nhận các bước checkout, setup JDK, test, build JAR và upload
    artifact đều thành công.
6.  Mở phần Artifacts và xác nhận có `shoplite-jar`.

------------------------------------------------------------------------

# 8. Cấu trúc repository sau khi hoàn thành Pha 1

Cấu trúc tham khảo:

``` text
shoplite/
├── .github/
│   └── workflows/
│       ├── ci.yml
│       └── release.yml
├── .gitignore
├── .env.example
├── CHANGELOG.md
├── docker-compose.yml
├── app/
│   ├── Dockerfile
│   ├── build.gradle
│   ├── gradlew
│   ├── gradle/
│   └── src/
└── intern/
    ├── site/
    │   └── index.html
    ├── run_nginx.sh
    └── run_db.sh
```

Các thư mục/file khác có sẵn trong starter project cần được giữ nguyên.
Không xóa `junior/`, `.devcontainer/` hoặc `bai_lam.md` nếu đề yêu cầu
dùng ở Pha 2.

------------------------------------------------------------------------

# 9. Checklist tự kiểm chứng Pha 1

Đánh dấu chỉ sau khi đã thực sự chạy lệnh và kiểm tra kết quả.

## 9.1. Intern -- Git

-   [ ] DO-I1: Merge feature bằng merge commit.
-   [ ] DO-I2: `CHANGELOG.md` hết conflict và giữ đủ nội dung yêu cầu.
-   [ ] DO-I3: Revert commit tắt test.
-   [ ] DO-I4: `.env` không còn được theo dõi và có trong `.gitignore`.
-   [ ] DO-I5: Annotated tag `v1.0.0` đã được push.

## 9.2. Intern -- Nginx

-   [ ] DO-I6: Trang tĩnh truy cập được qua host port `8081`.
-   [ ] DO-I7: Đúng container, mount read-only và restart
    `unless-stopped`.

## 9.3. Intern -- PostgreSQL

-   [ ] DO-I8: Đúng image, database, user, password, port và named
    volume.
-   [ ] DO-I9: Script chạy lần thứ hai không lỗi; volume vẫn được giữ.

## 9.4. Fresher -- Dockerfile

-   [ ] DO-F1: Dockerfile build thành công.
-   [ ] DO-F2: Runtime chỉ dùng JRE, image nhỏ hơn giới hạn 350 MB.
-   [ ] DO-F3: Container chạy bằng user thường, không phải root.
-   [ ] DO-F4: Ứng dụng chạy độc lập theo cấu hình/profile đề yêu cầu và
    health UP.

## 9.5. Fresher -- Docker Compose

-   [ ] DO-F5: App kết nối DB và health DB UP.
-   [ ] DO-F6: Dữ liệu còn sau `docker compose down` rồi `up`.
-   [ ] DO-F7: Đủ bốn biến `.env`, có volume và network; không commit
    mật khẩu thật.

## 9.6. Fresher -- CI

-   [ ] DO-F8: Workflow chạy khi push và pull request vào `main`.
-   [ ] DO-F9: CI xanh tại commit/mốc đánh giá theo yêu cầu đề.
-   [ ] DO-F10: Có test, Gradle cache và artifact JAR.

------------------------------------------------------------------------

# 10. Các lỗi thường gặp

### Lỗi 1: Spring Boot không kết nối PostgreSQL

Sai:

``` yaml
DB_HOST: localhost
```

Trong Docker Compose, app nên kết nối qua tên service:

``` yaml
DB_HOST: db
```

Đồng thời xác nhận biến môi trường thực tế khớp với cấu hình Spring Boot
trong source.

### Lỗi 2: CI chạy nhưng không tìm thấy Gradle Wrapper

Kiểm tra:

-   `app/gradlew` có tồn tại không.
-   File có quyền thực thi không.
-   `working-directory: app` đã được đặt đúng chưa.
-   `gradle-wrapper.properties` có hợp lệ không.

### Lỗi 3: CI không tìm thấy artifact

Kiểm tra tên JAR:

``` bash
ls -lh app/build/libs/
```

Sau đó sửa `path` trong `upload-artifact` cho khớp.

### Lỗi 4: Docker build không tìm thấy JAR

Kiểm tra:

``` bash
ls -lh app/build/libs/
```

Sửa nguồn `COPY --from=build` trong Dockerfile cho đúng tên file được
tạo.

### Lỗi 5: Dữ liệu PostgreSQL bị mất

Kiểm tra named volume đã được khai báo và mount đúng chưa. Tránh
`docker compose down -v` khi cần giữ dữ liệu.

------------------------------------------------------------------------

# 11. Lệnh kiểm tra nhanh cuối Pha 1

``` bash
# Git
git status
git log --oneline --graph --all
git show v1.0.0

# Nginx
docker ps
curl -i http://localhost:8081

# PostgreSQL
docker exec db-thu pg_isready -U shoplite -d shoplite
docker volume ls

# Dockerfile
docker build -t shoplite app
docker images shoplite

# Compose
docker compose config
docker compose up -d --build
docker compose ps
curl -i http://localhost:8080/actuator/health

# CI
cd app
./gradlew test --no-daemon
./gradlew bootJar --no-daemon
```

## 12. Nguyên tắc kiểm chứng

-   Không đánh dấu hoàn thành chỉ vì đã tạo file.
-   Mỗi yêu cầu phải có bằng chứng: lệnh chạy, output, log hoặc trạng
    thái GitHub Actions.
-   Không ghi mật khẩu thật vào Git.
-   Không xóa volume khi kiểm tra persistence.
-   Không thay đổi tùy tiện cấu trúc source có sẵn.
-   Đối chiếu chính xác tiêu chí và mốc commit trong đề thi trước khi
    kết luận đạt.

**Mục tiêu cuối cùng:** Toàn bộ tiêu chí bắt buộc của Intern và Fresher
đều có bằng chứng kiểm chứng được trên repository và môi trường chạy
thực tế.
