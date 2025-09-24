/**
 * @auth: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { Empty, Select, Tabs, TabsProps } from 'antd';
import {
  FC,
  memo,
  useState,
} from 'react';
import { useTranslation } from 'react-i18next';
import AppOverview from '../../components/app-overview/app-overview';
import AppConfig from '../../components/app-setting/app-setting';
import AppLog from '../../components/app-log/app-log';

interface IProps {
  appName: string;
}

const S: FC<IProps> = ({appName}) => {
  const { t } = useTranslation();
  
  const [activeKey, setActiveKey] = useState('overview');

  const items: TabsProps['items'] = [
    {
      key: 'overview',
      label: t('app.overview'),
      children: <AppOverview appName={appName} />,
    },
    {
      key: 'setting',
      label: t('app.config'),
      children: <AppConfig appName={appName} />,
    },
    {
      key: 'log',
      label: t('app.log'),
      children: <AppLog appName={appName} />,
    },
  ];

  const onChange = (key: string) => {
    setActiveKey(key);
  };

  return (
    <div className="module">
      <Tabs
        activeKey={activeKey}
        items={items}
        onChange={onChange}
      />
    </div>
  );
};

const ServiceComponent = memo(S);

export default ServiceComponent;
