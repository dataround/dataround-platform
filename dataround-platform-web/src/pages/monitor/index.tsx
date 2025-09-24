import { Form, Select, Tabs, TabsProps } from "antd";
import { FC, memo } from "react";
import { useTranslation } from 'react-i18next';
import MonitorHost from "./host";
const { Item } = Form;
// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IProps {}

const M: FC<IProps> = () => {
  const { t } = useTranslation();
  
  const items: TabsProps["items"] = [
    {
      key: "key1",
      label: t('monitor.hostMonitoring'),
      children: <MonitorHost />,
    }
  ];

  return (
    <div className="module">
      <Tabs
        defaultActiveKey="1"
        items={items}
      />
    </div>
  );
};

const MonitoringAlarm = memo(M);

export default MonitoringAlarm;