# Dataround Platform

Dataround Platform 是一个云原生数据平台，在单一 Kubernetes 技术栈中统一了 Spark 计算、Iceberg 数据湖、Doris 实时数仓、Kafka+Flink 流计算以及 Ranger 访问控制。

本项目提供在 Kubernetes 上统一部署与运维的大数据与流处理平台，集成计算、存储、治理、可观测与审计能力，面向生产环境的可复用清单与示例。

**核心目标**
- 统一 Kubernetes 部署：以声明式 YAML 清单一键部署各组件
- 计算与存储解耦：Spark/Flink 计算对接 HDFS/Iceberg/Doris 等多种存储
- 流式与批处理融合：Kafka + Flink 实时计算与 Spark 离线计算并存
- 安全与审计治理：Ranger 接入 Hive/Spark，实现细粒度 ACL 与审计
- 全栈可观测：Prometheus + Grafana 监控，Fluentd + OpenSearch 日志检索


**目录结构与主要模块**
- `dataround-platform-app/`：各组件的 Kubernetes 部署清单与配置
  - `zookeeper/`, `kafka/`：消息与协调服务，含 CMAK 管理界面
  - `hdfs/`：存储层（NameNode、DataNode、HTTPFS）
  - `hive/`：Metastore，支持 Ranger ACL（`metastore-ranger-configmap.yaml`）
  - `spark/`：Spark ThriftServer 与配置
  - `flink/`：Flink 运行时示例与配置
  - `ranger/`：安全治理与权限审计
  - `opensearch/` + `fluentd/`：日志采集与检索（含 Dashboards Ingress）
  - `prometheus/` + `grafana/`：监控与可视化（带 Grafana Ingress）
  - `postgresql/`：平台与业务组件的关系型数据库
  - `longhorn/`：云原生持久化存储方案（Ingress & 节点 iSCSI 初始化）
  - `dolphinscheduler/`：任务编排与调度（Schema 初始化 Job）
  - `ozone/`：可选对象/块存储栈（OM/SCM/DataNode/S3 Gateway）
- `dataround-platform-svc/`：平台后端服务（Spring Boot），对接 Kubernetes API 与资源编排
- `dataround-platform-common/`：服务公共依赖与工具包
- `dataround-platform-web/`：前端管理控制台（Vite + React + TypeScript）


**支持与路线图**
- 已实现：Spark、Hive Metastore（含 Ranger ACL）、HDFS、Kafka、Flink、Zookeeper、PostgreSQL、OpenSearch+Fluentd、Prometheus+Grafana、Longhorn、DolphinScheduler、Ozone（可选）
- 规划中：
  - Iceberg Lakehouse：提供 Catalog 集成（REST/HiveMetastore），与 Spark/Flink 无缝对接
  - Doris 实时数仓：引入 Kubernetes Operator/Helm 清单，实现与 Flink/Spark 生态结合


## 快速开始（本地与集群）

**环境准备**
- Kubernetes 1.24+（生产建议 1.26+）与 `kubectl`
- 节点具备持久化存储能力；如使用 Longhorn，需先完成 iSCSI 初始化
- Java 17 与 Maven 3.8+（用于构建后端）
- Node.js 18+ 与 pnpm/npm（用于构建前端）

**构建后端服务**
- 在项目根目录执行：
  - `mvn clean package -DskipTests`
  - 开发模式：`mvn -pl dataround-platform-svc spring-boot:run`
  - 生产运行示例：`java -jar dataround-platform-svc/target/*.jar`

**启动前端控制台**
- 进入前端目录：`cd dataround-platform-web`
- 安装依赖：`npm install`（或 `pnpm install`）
- 启动开发服务：`npm run dev`
- 打包构建：`npm run build`，产物位于 `dataround-platform-web/dist`


## 在 Kubernetes 中部署核心组件

以下清单按依赖关系与常见顺序示例，具体命名空间与存储类可根据实际环境调整。

- 存储与数据库：
  - Longhorn 节点初始化：`kubectl apply -f dataround-platform-app/longhorn/longhorn-iscsi-installation.yaml`
  - Longhorn 控制面与 Ingress：参考 `dataround-platform-app/longhorn/*.yaml`
  - PostgreSQL：`kubectl apply -f dataround-platform-app/postgresql/`

- 协调与消息：
  - Zookeeper：`kubectl apply -f dataround-platform-app/zookeeper/`
  - Kafka：`kubectl apply -f dataround-platform-app/kafka/`（含 `kafka-cmak.yaml` 管理）

- 存储层：
  - HDFS：`kubectl apply -f dataround-platform-app/hdfs/`
  - Ozone（可选）：`kubectl apply -f dataround-platform-app/ozone/`

- 元数据与治理：
  - Ranger：`kubectl apply -f dataround-platform-app/ranger/`
  - Hive Metastore：`kubectl apply -f dataround-platform-app/hive/`（`metastore-ranger-configmap.yaml` 开启 ACL）

- 计算：
  - Spark：`kubectl apply -f dataround-platform-app/spark/`
  - Flink：`kubectl apply -f dataround-platform-app/flink/`

- 任务编排：
  - DolphinScheduler：`kubectl apply -f dataround-platform-app/dolphinscheduler/dolphinscheduler.yaml`

- 可观测与日志：
  - Prometheus：参考 `dataround-platform-app/prometheus/manifests_v0.13/`
  - Grafana：`kubectl apply -f dataround-platform-app/grafana/`（含 `grafana-ingress.yaml`）
  - OpenSearch：`kubectl apply -f dataround-platform-app/opensearch/`
  - Fluentd DaemonSet：`kubectl apply -f dataround-platform-app/fluentd/fluentd-daemonset-opensearch.yaml`

提示：各组件默认凭据与服务名以清单为准（例如 PostgreSQL 连接与默认 `admin/postgres123` 仅用于开发环境），生产需更改所有默认密码与 Ingress 域名。


## 访问与入口

- Grafana：参见 `dataround-platform-app/grafana/grafana-ingress.yaml` 配置的域名/路径
- OpenSearch Dashboards：参见 `dataround-platform-app/opensearch/opensearch-dashboards-ingress.yaml`
- Longhorn UI：参见 `dataround-platform-app/longhorn/longhorn-ingress.yaml`
- Kafka CMAK：参见 `dataround-platform-app/kafka/kafka-cmak.yaml`
- DolphinScheduler Web：如需外部访问请添加对应 Ingress/Service（ClusterIP/NodePort）
- 其余组件的 Service/Ingress，请阅读各目录中的 `*.yaml` 注释与端口定义


## 平台后端 API（示例）

后端服务提供应用级别的资源编排与运行状况查询接口，前端通过 REST API 调用。
- `GET /app/{appName}/overview`：应用概览
- `GET /app/{appName}/config`：应用配置与清单片段
- `GET /app/{appName}/podNames`：当前 Pod 列表
- `GET /app/{appName}/logs?podName=xxx&count=100&offset=0`：拉取日志
- `POST /app/pod/restart?ns=xxx&podName=xxx`：重启指定 Pod（需具备权限）

注：实际路径以 `dataround-platform-web/src/utils` 中的 `baseAPI` 配置为准。


## 典型架构说明

- 计算层：
  - Spark ThriftServer（JDBC/SQL 接入），批处理与交互式查询
  - Flink（流处理），对接 Kafka 实时数据
- 存储层：
  - HDFS 与 Ozone（可选）提供对象/块存储能力
  - PostgreSQL 作为平台元数据/业务数据库
  - Iceberg（规划）支持表格式与快照，接入 Spark/Flink
  - Doris（规划）提供实时数仓与高并发查询
- 治理与权限：
  - Ranger 管理 Hive/Spark 等访问控制策略与审计日志
- 可观测：
  - Prometheus 采集指标，Grafana 展示大盘
  - Fluentd 采集容器日志，落地到 OpenSearch 并通过 Dashboards 检索
- 调度编排：
  - DolphinScheduler 负责任务编排、工作流与依赖管理


## 配置与安全建议

- 为生产环境更改所有默认密码与证书；建议使用 Secret 管理敏感信息
- 为各组件配置单独命名空间与资源配额（`ResourceQuota`/`LimitRange`）
- 配置存储类与 PV/PVC 的容量、访问模式与副本策略
- 为 Ingress 配置 TLS，开启 WAF/安全网关
- Ranger 中定义细粒度权限策略，开启审计并定期审计报表


## 开发与贡献

- 前端：Vite + React + TypeScript，位于 `dataround-platform-web/`
  - `npm run dev` 启动本地开发；`npm run build` 产出静态资源
- 后端：Spring Boot（Java 17），位于 `dataround-platform-svc/`
  - `mvn spring-boot:run` 本地调试；`mvn package` 打包
- 清单与配置：位于 `dataround-platform-app/`，遵循声明式与最小可用原则
- 欢迎通过 Issue/PR 贡献新组件清单与最佳实践（如 Iceberg/Doris 集成）


## 故障排查（FAQ）

- Longhorn 节点 iSCSI 未就绪：请先应用 `longhorn-iscsi-installation.yaml` 并确认服务状态
- PostgreSQL 连接失败：检查 `Service` 名称与凭据，必要时更新 ConfigMap/Secret
- Hive Metastore 启动失败：确认数据库已初始化且 `hive-site.xml` 与 Ranger 配置正确
- Flink/Spark 无法访问存储：确认 HDFS/Ozone 的配置挂载与网络策略放行
- 日志无法在 OpenSearch 中检索：检查 Fluentd DaemonSet 与索引模板


## License

This repository is licensed under the Dataround Open Source License, based on Apache 2.0 with additional conditions.


若需企业级生产落地咨询与集成支持，请与我们联系，或在仓库提交 Issue 反馈需求。

