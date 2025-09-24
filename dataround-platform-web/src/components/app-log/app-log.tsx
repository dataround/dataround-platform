/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { FC, memo, useEffect, useState } from "react";
import { Spin, Form, Input, Tabs, TabsProps } from "antd";
import useRequest from "../../hooks/useRequest";
import { getAppPodNames } from "../../api/component";
import LogViewer from "./logviewer";
import "./index.less";

interface IProps {
  appName: string;
}

interface TabData {
  key: string;
  label: string;
  children: any;
}

const S: FC<IProps> = ({ appName }) => {
  const [form] = Form.useForm();
  const [tabsData, setTabsData] = useState<TabData[]>([]);

  const formatData = (res: any) => {
    const tabData: TabData[] = [];
    res.forEach(function (value: string, index: any, array: any) {
      tabData.push({
        key: index,
        label: value,
        children: <div>loading...</div>,
      });
    });
    setTabsData(tabData);
    // request first tab logs
    if (tabData.length > 0) {
      onChange(tabData[0].key);
    }
    return tabData;
  };

  const list = useRequest(getAppPodNames, { wrapperFun: formatData });
  useEffect(() => {
    list.caller(appName);
  }, []);

  const onChange = async (key: string) => {
    const tabIndex = parseInt(key, 10);
    if (tabIndex >= 0) {
      const tab = tabsData[tabIndex];
      try {
        setTabsData((prev) => {
          return prev.map((tab, idx) => {
            if (idx === tabIndex) {
              return {
                ...tab,
                loading: false,
                children: <LogViewer appName={appName} podName={tab.label} />,
              };
            }
            return tab;
          });
        });
      } catch (error) {
        console.error(error);
      }
    }
  };

  return (
    <div className="log">
      <Spin spinning={list.loading}>
        <Tabs
          defaultActiveKey="1"
          tabPosition="left"
          items={tabsData}
          onChange={onChange}
        />
      </Spin>
    </div>
  );
};

const AppLog = memo(S);

export default AppLog;
