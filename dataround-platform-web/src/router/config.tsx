import { ReactNode } from "react";
import {
  BlockOutlined,
  SettingOutlined,
  DatabaseOutlined,
  DashboardOutlined,
  FundProjectionScreenOutlined,
  UserOutlined, FolderOutlined,
  DesktopOutlined
} from "@ant-design/icons";
import AppLayout from "../layout/index";
import { lazyReactElement } from "../utils/index";
import { useTranslation } from "react-i18next";

export interface IMenu {
  name?: string;
  path?: string;
  children?: IMenu[];
  icon?: ReactNode;
  element?: ReactNode | null;
  hidden?: boolean;
}

const fallback = <div>loading</div>;

export const useRoutes = () => {
  const { t } = useTranslation();

  const routes: IMenu[] = [
    {
      element: (
          <AppLayout />
      ),
      children: [
        {
          name: "app",
          path: "/",
          element: lazyReactElement(() => import("../pages/home"), fallback),
          children: [
            {
              path: "/",
              name: t('menu.overview'),
              icon: <DashboardOutlined />,
              element: lazyReactElement(
                () => import("../pages/dashboard/index"),
                fallback
              ),
            },
            {
              path: "/app",
              name: t('menu.apps'),
              icon: <BlockOutlined />,
              children: [
                {
                  path: "/app/hdfs",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "hdfs"
                  ),
                  name: "HDFS",
                },
                {
                  path: "/app/metastore",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "metastore"
                  ),
                  name: "Hive Metastore",
                },
                {
                  path: "/app/spark",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "spark"
                  ),
                  name: "Spark",
                },
                {
                  path: "/app/dophinScheduler",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "dolphinscheduler"
                  ),
                  name: "DophinScheduler",
                },
                {
                  path: "/app/seatunnel",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "seatunnel"
                  ),
                  name: "Seatunnel",
                },
                {
                  path: "/app/flink",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "flink"
                  ),
                  name: "Flink",
                },
                {
                  path: "/app/kafka",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "kafka"
                  ),
                  name: "Kafka",
                },
                {
                  path: "/app/prometheus",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "prometheus"
                  ),
                  name: "Prometheus",
                },
                {
                  path: "/app/grafana",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "grafana"
                  ),
                  name: "Grafana",
                },
                {
                  path: "/app/fluentd",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "fluentd"
                  ),
                  name: "Fluentd",
                },
                {
                  path: "/app/zookeeper",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "zookeeper"
                  ),
                  name: "Zookeeper",
                },
                {
                  path: "/app/postgres",
                  element: lazyReactElement(
                    () => import("../pages/app"),
                    fallback,
                    "postgres"
                  ),
                  name: "Postgres",
                },
              ],
            },
            {
              path: "/k8s/list",
              element: lazyReactElement(
                () => import("../pages/k8s"),
                fallback
              ),
              name: "Kubernetes",
              icon: <DatabaseOutlined />,
            },
            {
              path: "/monitor",
              element: lazyReactElement(
                () => import("../pages/monitor"),
                fallback
              ),
              icon: <FundProjectionScreenOutlined />,
              name: t('menu.monitoring'),
            },
            {
              path: "/k8s/host",
              element: lazyReactElement(
                () => import("../pages/host"),
                fallback
              ),
              icon: <DesktopOutlined />,
              name: t('menu.hosts'),
            },
          ],
        }        
      ],
    }
  ];
  return routes;
};