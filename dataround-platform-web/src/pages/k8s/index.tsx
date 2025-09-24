/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { Button, Card, Col, Dropdown, message, Modal, Row, Space, Spin, Table, Tabs, TabsProps } from 'antd';
import {
  FC,
  memo,
  useEffect,
  useState
} from 'react';
import { useTranslation } from 'react-i18next';
import ComponentManage from './app-mgmt';
import './index.less';
import K8sForm from '../../components/k8sForm';
import { CheckCircleOutlined, CloseCircleOutlined, DownOutlined, PlayCircleOutlined, PlusOutlined, SyncOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import InstallLogs from './install-log';
import useRequest from '../../hooks/useRequest';
import { delK8s, getK8sInfo } from '../../api/cluster';

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IProps {
}

const C: FC<IProps> = () => {
  const { t } = useTranslation();
  const navigate = useNavigate();
  
  const columns = [
    {
      key: 'hostName',
      title: t('k8s.hostName'),
      dataIndex: 'hostName',
    },
    {
      key: 'ip',
      title: 'IP',
      dataIndex: 'ip',
    },
    {
      key: 'role',
      title: t('k8s.role'),
      render: (_: any, record: any) => {
        return (
          record.role == "M" ? "Master" : "Worker"
        );
      }
    },
    {
      key: 'cpu',
      title: t('k8s.cpu'),
      dataIndex: 'cpu',
    },
    {
      key: 'memory',
      title: t('k8s.memory'),
      render: (_: any, record: any) => {
        return (
          record.memory / 1024
        );
      }
    },
    {
      key: 'status',
      title: t('k8s.status'),
      render: (_: any, record: any) => {
        return (
          record.status === 1 ? <CheckCircleOutlined className="success" /> : <CloseCircleOutlined className="warning" />
        );
      }
    },
  ];

  const [showInstallLog, setShowInstallLog] = useState(false);
  const [showDelCluster, setShowDelCluster] = useState(false);
  const [showNewCluster, setShowNewCluster] = useState(false);
  const [showEditCluster, setShowEditCluster] = useState(false);
  const [hasCluster, setHasCluster] = useState<boolean>(false);
  const [k8sInfo, setK8sInfo] = useState<any>();
  const [doInstall, setDoInstall] = useState<boolean>(false);

  useEffect(() => {
    reqK8sInfo.caller()
  }, []);

  const reqK8sInfo = useRequest(getK8sInfo, {
    wrapperFun: (res: any) => {
      console.log("k8s req:", res);
      setK8sInfo(res);
      setHasCluster(res != null);
      return res;
    }
  });

  const reqDelK8s = useRequest(delK8s, {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success(t('k8s.deleteSuccess'));
        window.location.reload();
      }
      return res;
    }
  });

  const handleDelCluster = (k8sId: any) => {
    reqDelK8s.caller(k8sId);
  };

  const handleOperate = (key: string, id: string) => {
    if (key === 'viewLog') {
      setDoInstall(false);
      setShowInstallLog(true);
    } else if (key === 'install') {
      setDoInstall(true);
      setShowInstallLog(true);
    } else if (key === 'editK8s') {
      setShowEditCluster(true);
    } else if (key === 'deleteK8s') {
      setShowDelCluster(true);
    } else {
      message.error(`Clicked item ${key} ${id}`);
    }
  };

  const getItemsByInfo = (info: any) => {
    let items: any = [];
    if (info.status === 0) {
      items = [
        { key: 'install', label: t('k8s.installCluster') }
      ]
    } else if (info.status === 1 || info.status === 3) {
      items = [
        { key: 'viewLog', label: t('k8s.viewInstallLog') }
      ]
    } else if (info.status === 4) {
      items = [
        { key: 'install', label: t('k8s.reinstall') },
        { key: 'viewLog', label: t('k8s.viewInstallLog') }
      ]
    }
    items.push({ key: 'editK8s', label: t('k8s.editCluster') });
    items.push({ key: 'deleteK8s', label: t('k8s.deleteCluster') });
    return items;
  }

  return (
    <div className='cluster module'>
      <Spin spinning={reqK8sInfo.loading}>
        <Tabs defaultActiveKey="cluster" >
          <Tabs.TabPane key="cluster" tab={t('k8s.clusterInfo')} >
            <div className='cluster'>
              {
                hasCluster === false && (
                  <>
                    <div style={{ textAlign: 'center', marginTop: '50px' }}>
                      <Space size={20}>
                        <Button
                          type="primary"
                          shape="circle"
                          icon={<PlusOutlined style={{ fontSize: '20px' }} />}
                          size="large"
                          onClick={() => {
                            setShowNewCluster(true);
                          }}
                        />
                        <div>{t('k8s.noClusterTip')}</div>
                      </Space>
                    </div>
                    <Modal title={t('k8s.createCluster')} width="65%" open={showNewCluster} onCancel={() => { setShowNewCluster(false) }}
                      cancelButtonProps={{ style: { display: 'none' } }}
                      okButtonProps={{ style: { display: 'none' } }} >
                      <K8sForm k8s={{ hosts: [{}, {}, {}] }} onClose={() => { setShowNewCluster(false) }}></K8sForm>
                    </Modal>
                  </>
                )
              }
              {
                hasCluster === true && (
                  <>
                    <div>
                      <Row>
                        <Col span={20}>
                          <span className='cluster-name'>{k8sInfo.name}</span>
                          {
                            k8sInfo.status === 0 ? (
                              <>
                                <PlayCircleOutlined style={{ fontSize: '15px', marginLeft: 12, marginRight: 5 }} />
                              </>
                            ) : k8sInfo.status === 1 ? (
                              <>
                                <SyncOutlined spin style={{ fontSize: '15px', marginLeft: 12, marginRight: 5 }} />
                              </>
                            ) : k8sInfo.status === 3 ? (
                              <>
                                <CheckCircleOutlined className="success" style={{ fontSize: '15px', marginLeft: 12 }} />
                              </>
                            ) : (
                              <></>
                            )
                          }
                        </Col>
                        <Col span={4}>
                          <Dropdown menu={{ items: getItemsByInfo(k8sInfo), onClick: ({ key }) => handleOperate(key, k8sInfo.id) }}>
                            <Button>
                              <Space>
                                {t('k8s.operations')}
                                <DownOutlined />
                              </Space>
                            </Button>
                          </Dropdown>
                        </Col>
                      </Row>
                      <Row>
                        <Col span={2}>
                          <Space>{t('k8s.k8sServiceSubnet')}：</Space>
                        </Col>
                        <Col span={6}>{k8sInfo.svcSubnet}</Col>
                        <Col span={2}>
                          <Space>{t('k8s.podSubnet')}：</Space>
                        </Col>
                        <Col span={6}>{k8sInfo.podSubnet}</Col>
                        <Col span={3}>
                          <Space>{t('k8s.containerDataDir')}：</Space>
                        </Col>
                        <Col span={3}>{k8sInfo.containerDataDir}</Col>
                      </Row>
                      <Row>
                        <Col span={2}>
                          <Space>{t('k8s.createTime')}：</Space>
                        </Col>
                        <Col span={6}>{k8sInfo.createTime}</Col>
                        <Col span={2}>
                          <Space>{t('k8s.updateTime')}：</Space>
                        </Col>
                        <Col span={6}>{k8sInfo.updateTime}</Col>
                      </Row>
                    </div>
                    <Card bodyStyle={{ padding: '0' }}>
                      <Table columns={columns} className='k8s-table' dataSource={k8sInfo.hosts} rowKey="id" pagination={false} size="small" />
                    </Card>

                    <Modal title={t('k8s.editCluster')} width="65%" open={showEditCluster} onCancel={() => { setShowEditCluster(false) }}
                      cancelButtonProps={{ style: { display: 'none' } }}
                      okButtonProps={{ style: { display: 'none' } }} >
                      <K8sForm k8s={k8sInfo} onClose={() => { setShowEditCluster(false) }}></K8sForm>
                    </Modal>
                    <Modal title={t('k8s.operationConfirm')} open={showDelCluster} onOk={() => { handleDelCluster(k8sInfo.id) }} onCancel={() => { setShowDelCluster(false) }}>
                      <p>{t('k8s.deleteConfirm')}</p>
                      <p>{t('k8s.deleteWarning')}</p>
                    </Modal>
                    <Modal title={t('k8s.installLog')} width="75%" open={showInstallLog} onOk={() => { setShowInstallLog(false) }} onCancel={() => { setShowInstallLog(false) }}>
                      <InstallLogs doInstall={doInstall} />
                    </Modal>
                  </>
                )
              }
            </div>
          </Tabs.TabPane>
          {
            hasCluster === true && (
              <Tabs.TabPane key="apps" tab={t('k8s.containerApps')} children={<ComponentManage />} />
            )
          }
        </Tabs>
      </Spin>
    </div>
  );
};

const K8sCluster = memo(C);

export default K8sCluster;