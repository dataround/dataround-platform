# Dataround Platform

Dataround Platform is a cloud-native data platform that unifies Spark compute, Iceberg lakehouse, Doris real-time warehouse, Kafka+Flink streaming compute, and Ranger ACL in a single Kubernetes stack.

This project provides a unified deployment and operations platform for big data and stream processing on Kubernetes, integrating compute, storage, governance, observability, and auditing capabilities with production-ready manifests and examples.

**Core Objectives**
- Unified Kubernetes Deployment: Declarative YAML manifests for one-click deployment of all components
- Compute-Storage Decoupling: Spark/Flink compute integrates with HDFS/Iceberg/Doris and other storage options
- Streaming and Batch Processing Fusion: Kafka + Flink real-time computing alongside Spark offline computing
- Security and Audit Governance: Ranger integration with Hive/Spark for fine-grained ACL and auditing
- Full-Stack Observability: Prometheus + Grafana monitoring, Fluentd + OpenSearch log retrieval


**Directory Structure and Main Modules**
- `dataround-platform-app/`: Kubernetes deployment manifests and configurations for each component
  - `zookeeper/`, `kafka/`: Messaging and coordination services, including CMAK management interface
  - `hdfs/`: Storage layer (NameNode, DataNode, HTTPFS)
  - `hive/`: Metastore with Ranger ACL support (`metastore-ranger-configmap.yaml`)
  - `spark/`: Spark ThriftServer and configurations
  - `flink/`: Flink runtime examples and configurations
  - `ranger/`: Security governance and permission auditing
  - `opensearch/` + `fluentd/`: Log collection and retrieval (including Dashboards Ingress)
  - `prometheus/` + `grafana/`: Monitoring and visualization (with Grafana Ingress)
  - `postgresql/`: Relational database for platform and business components
  - `longhorn/`: Cloud-native persistent storage solution (Ingress & node iSCSI initialization)
  - `dolphinscheduler/`: Task orchestration and scheduling (Schema initialization Job)
  - `ozone/`: Optional object/block storage stack (OM/SCM/DataNode/S3 Gateway)
- `dataround-platform-svc/`: Platform backend service (Spring Boot), interfaces with Kubernetes API and resource orchestration
- `dataround-platform-common/`: Service common dependencies and utilities
- `dataround-platform-web/`: Frontend management console (Vite + React + TypeScript)


**Support and Roadmap**
- Implemented: Spark, Hive Metastore (with Ranger ACL), HDFS, Kafka, Flink, Zookeeper, PostgreSQL, OpenSearch+Fluentd, Prometheus+Grafana, Longhorn, DolphinScheduler, Ozone (optional)
- Planned:
  - Iceberg Lakehouse: Catalog integration (REST/HiveMetastore), seamless integration with Spark/Flink
  - Doris Real-time Data Warehouse: Kubernetes Operator/Helm manifests, integration with Flink/Spark ecosystem


## Quick Start (Local and Cluster)

**Prerequisites**
- Kubernetes 1.24+ (production recommends 1.26+) and `kubectl`
- Nodes with persistent storage capabilities; if using Longhorn, complete iSCSI initialization first
- Java 17 and Maven 3.8+ (for building backend)
- Node.js 18+ and pnpm/npm (for building frontend)

**Build Backend Service**
- Execute in project root directory:
  - `mvn clean package -DskipTests`
  - Development mode: `mvn -pl dataround-platform-svc spring-boot:run`
  - Production run example: `java -jar dataround-platform-svc/target/*.jar`

**Start Frontend Console**
- Navigate to frontend directory: `cd dataround-platform-web`
- Install dependencies: `npm install` (or `pnpm install`)
- Start development server: `npm run dev`
- Production build: `npm run build`, output located at `dataround-platform-web/dist`


## Deploy Core Components in Kubernetes

The following manifests are ordered by dependencies and common deployment sequence. Adjust namespaces and storage classes according to your environment.

- Storage and Database:
  - Longhorn node initialization: `kubectl apply -f dataround-platform-app/longhorn/longhorn-iscsi-installation.yaml`
  - Longhorn control plane and Ingress: refer to `dataround-platform-app/longhorn/*.yaml`
  - PostgreSQL: `kubectl apply -f dataround-platform-app/postgresql/`

- Coordination and Messaging:
  - Zookeeper: `kubectl apply -f dataround-platform-app/zookeeper/`
  - Kafka: `kubectl apply -f dataround-platform-app/kafka/` (includes `kafka-cmak.yaml` management)

- Storage Layer:
  - HDFS: `kubectl apply -f dataround-platform-app/hdfs/`
  - Ozone (optional): `kubectl apply -f dataround-platform-app/ozone/`

- Metadata and Governance:
  - Ranger: `kubectl apply -f dataround-platform-app/ranger/`
  - Hive Metastore: `kubectl apply -f dataround-platform-app/hive/` (`metastore-ranger-configmap.yaml` enables ACL)

- Compute:
  - Spark: `kubectl apply -f dataround-platform-app/spark/`
  - Flink: `kubectl apply -f dataround-platform-app/flink/`

- Task Orchestration:
  - DolphinScheduler: `kubectl apply -f dataround-platform-app/dolphinscheduler/dolphinscheduler.yaml`

- Observability and Logging:
  - Prometheus: refer to `dataround-platform-app/prometheus/manifests_v0.13/`
  - Grafana: `kubectl apply -f dataround-platform-app/grafana/` (includes `grafana-ingress.yaml`)
  - OpenSearch: `kubectl apply -f dataround-platform-app/opensearch/`
  - Fluentd DaemonSet: `kubectl apply -f dataround-platform-app/fluentd/fluentd-daemonset-opensearch.yaml`

Note: Default credentials and service names in manifests are for development environments only (e.g., PostgreSQL connection with default `admin/postgres123`). Change all default passwords and Ingress domains for production.


## Access and Entry Points

- Grafana: See domain/path configured in `dataround-platform-app/grafana/grafana-ingress.yaml`
- OpenSearch Dashboards: See `dataround-platform-app/opensearch/opensearch-dashboards-ingress.yaml`
- Longhorn UI: See `dataround-platform-app/longhorn/longhorn-ingress.yaml`
- Kafka CMAK: See `dataround-platform-app/kafka/kafka-cmak.yaml`
- DolphinScheduler Web: Add corresponding Ingress/Service (ClusterIP/NodePort) for external access
- For other components' Service/Ingress, refer to comments and port definitions in `*.yaml` files in each directory


## Platform Backend API (Examples)

The backend service provides application-level resource orchestration and status query interfaces. Frontend calls via REST API.
- `GET /app/{appName}/overview`: Application overview
- `GET /app/{appName}/config`: Application configuration and manifest snippets
- `GET /app/{appName}/podNames`: Current Pod list
- `GET /app/{appName}/logs?podName=xxx&count=100&offset=0`: Fetch logs
- `POST /app/pod/restart?ns=xxx&podName=xxx`: Restart specified Pod (requires permissions)

Note: Actual paths should refer to `baseAPI` configuration in `dataround-platform-web/src/utils`.


## Typical Architecture

- Compute Layer:
  - Spark ThriftServer (JDBC/SQL access), batch processing and interactive queries
  - Flink (stream processing), integrates with Kafka for real-time data
- Storage Layer:
  - HDFS and Ozone (optional) provide object/block storage capabilities
  - PostgreSQL as platform metadata/business database
  - Iceberg (planned) supports table format and snapshots, integrates with Spark/Flink
  - Doris (planned) provides real-time data warehouse and high-concurrency queries
- Governance and Permissions:
  - Ranger manages Hive/Spark access control policies and audit logs
- Observability:
  - Prometheus collects metrics, Grafana displays dashboards
  - Fluentd collects container logs, persists to OpenSearch and enables search via Dashboards
- Scheduling and Orchestration:
  - DolphinScheduler handles task orchestration, workflows, and dependency management


## Configuration and Security Recommendations

- Change all default passwords and certificates for production; use Secrets for sensitive information
- Configure separate namespaces and resource quotas (`ResourceQuota`/`LimitRange`) for each component
- Configure storage class and PV/PVC capacity, access modes, and replica policies
- Configure TLS for Ingress, enable WAF/security gateway
- Define fine-grained permission policies in Ranger, enable auditing and regular audit reports


## Development and Contribution

- Frontend: Vite + React + TypeScript, located at `dataround-platform-web/`
  - `npm run dev` starts local development; `npm run build` produces static assets
- Backend: Spring Boot (Java 17), located at `dataround-platform-svc/`
  - `mvn spring-boot:run` for local debugging; `mvn package` for packaging
- Manifests and Configurations: Located at `dataround-platform-app/`, following declarative and minimal viable principles
- Contributions welcome via Issue/PR for new component manifests and best practices (e.g., Iceberg/Doris integration)


## Troubleshooting (FAQ)

- Longhorn node iSCSI not ready: Apply `longhorn-iscsi-installation.yaml` first and confirm service status
- PostgreSQL connection failed: Check `Service` name and credentials, update ConfigMap/Secret if necessary
- Hive Metastore startup failed: Confirm database is initialized and `hive-site.xml` and Ranger configurations are correct
- Flink/Spark cannot access storage: Confirm HDFS/Ozone configuration mounts and network policies allow access
- Logs not searchable in OpenSearch: Check Fluentd DaemonSet and index templates


## License

This repository is licensed under the Dataround Open Source License, based on Apache 2.0 with additional conditions.


For enterprise production deployment consultation and integration support, please contact us or submit an Issue in the repository.

