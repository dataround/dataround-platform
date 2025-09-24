/**
 * @author: yuehan124@gmail.com 
 * @since: 2025-09-22
 **/
import { CheckOutlined, FolderOutlined, PoweroffOutlined, ProjectOutlined, QuestionCircleOutlined, SettingOutlined, UserOutlined } from '@ant-design/icons';
import { Avatar, Col, Dropdown, Layout, Menu, MenuProps, Row, Space } from 'antd';
import { SubMenuType } from 'antd/es/menu/interface';
import { FC, memo, useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { doLogout } from '../../api/login';
import { getMyProjects, updateSelected } from '../../api/user';
import useRequest from '../../hooks/useRequest';
import './index.less';
import logoImage from '../../assets/logo.v20250728.png';
import { useTranslation } from 'react-i18next';
import LanguageSwitcher from '../../components/LanguageSwitcher';

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IProps { }

const { Header: AntHeader } = Layout;

type MenuItem = Required<MenuProps>['items'][number];

const H: FC<IProps> = () => {
  const navigate = useNavigate();
  const { pathname } = useLocation();
  const { t } = useTranslation();
  let selected = '/app/hdfs';
  const [current, setCurrent] = useState(selected);

  const items: MenuItem[] = [
    {
      label: t('menu.dataPlatform'),
      key: '/'
    },
    {
      label: t('menu.doc'),
      key: 'doc'
    }
  ];

  const onClick: MenuProps['onClick'] = (e) => {
    setCurrent(e.key);
    console.log(e.key);
    if (e.key === 'doc')
      window.open('https://dataround.io/doc', '_blank');
  };

  return (
    <AntHeader className="layout-header" style={{ padding: 0 }}>
      <Row>
        <Col span={4}>
          <a href='/'><img src={logoImage}></img></a>
        </Col>
        <Col span={12}>
          <Menu style={{ backgroundColor: 'transparent' }} onClick={onClick} selectedKeys={[current]} items={items} mode="horizontal">
          </Menu>
        </Col>
        <Col span={8} style={{ textAlign: 'right', paddingRight: '20px' }}>
          <LanguageSwitcher />
        </Col>
      </Row>
    </AntHeader>
  );
};

const Header = memo(H);

export default Header;
