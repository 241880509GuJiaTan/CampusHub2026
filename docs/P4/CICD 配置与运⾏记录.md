# CI/CD 配置与运行记录
## CI/CD 配置
`backend.yml`
```yml
# 使用带 JDK 17 的 Maven 镜像
image: maven:3.9-eclipse-temurin-17

stages:
  - compile
  - unit-test
  - integration-test
  - build

variables:
  MAVEN_OPTS: "-Dmaven.repo.local=$CI_PROJECT_DIR/.m2/repository"

cache:
  key: "$CI_COMMIT_REF_SLUG"
  paths:
    - .m2/repository/

before_script:
  - mkdir -p ~/.m2
  - echo '<settings>
      <mirrors>
        <mirror>
          <id>aliyunmaven</id>
          <mirrorOf>*</mirrorOf>
          <name>阿里云公共仓库</name>
          <url>https://maven.aliyun.com/repository/public</url>
        </mirror>
      </mirrors>
    </settings>' > ~/.m2/settings.xml

# 编译阶段
backend-compile:
  stage: compile
  script:
    - cd backend
    - mvn compile

# 单元测试（排除集成测试）
backend-unit-test:
  stage: unit-test
  script:
    - cd backend
    - mvn test -Dtest="!com.campushub.IntegrationTests"
  artifacts:
    when: always
    reports:
      junit:
        - backend/target/surefire-reports/TEST-*.xml
    paths:
      - backend/target/surefire-reports/

# 集成测试（单独运行，设置超时）
backend-integration-test:
  stage: integration-test
  script:
    - cd backend
    - ( mvn test -Dtest="com.campushub.IntegrationTests" -DtrimStackTrace=false 2>&1 ) &
    - PID=$!
    - while kill -0 $PID 2>/dev/null; do echo "Maven test still running..."; sleep 30; done
    - wait $PID
  timeout: 6h
  artifacts:
    when: always
    reports:
      junit:
        - backend/target/surefire-reports/TEST-*.xml
    paths:
      - backend/target/surefire-reports/


# 打包构建（确保可以生成可部署的 jar）
backend-build:
  stage: build
  script:
    - cd backend
    - mvn package -DskipTests
  artifacts:
    paths:
      - backend/target/*.jar
    expire_in: 1 week
  only:
    - main
```
`frontend.yml`
```yml
# 使用 Node.js 24 镜像
image: node:20-alpine     

stages:
  - install
  - lint
  - build

cache:
  paths:
    - frontend/node_modules/

before_script:
  - cd frontend

install-deps:
  stage: install
  script:
    - npm ci
  artifacts:
    paths:
      - frontend/node_modules/
    expire_in: 1 hour

lint:
  stage: lint
  script:
    - npm run lint
  dependencies:
    - install-deps

build:
  stage: build
  script:
    - npm run build
  dependencies:
    - install-deps
  artifacts:
    paths:
      - frontend/dist/
    expire_in: 1 week
```
## 运行记录
### 前端流水线运行结果
![Img](./FILES/CD%20配置与运⾏记录.md/img-20260601174358.png)
### 后端编译作业运行结果
![Img](./FILES/CD%20配置与运⾏记录.md/img-20260601174447.png)
### 后端单元测试与集成测试运行结果
![Img](./FILES/CD%20配置与运⾏记录.md/img-20260601174322.png)
### 后端构建作业运行结果
![Img](./FILES/CD%20配置与运⾏记录.md/img-20260601174956.png)
